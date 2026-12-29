package com.example.data

import android.util.Log
import com.example.BuildConfig
import com.example.util.ImageAttachmentHelper
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeout
import retrofit2.HttpException

private const val TAG = "ChatRepository"
private const val DEFAULT_IMAGE_PROMPT = "Что изображено на этом фото?"
private const val HISTORY_IMAGE_NOTE = "[Прикреплённое фото]"
private const val PRIMARY_TIMEOUT_MS = 25_000L
private const val FALLBACK_TIMEOUT_MS = 35_000L

const val MODEL_GEMINI_4_CARBON = "gemini-4-carbon"
const val MODEL_GEMINI_4_HYDROGEN = "gemini-4-hydrogen"
const val MODEL_GEMINI_3_8_FLASH = "gemini-3.8-flash"
const val MODEL_GEMINI_3_5_FLASH_LITE = "gemini-3.5-flash-lite"

private val TRANSIENT_HTTP_CODES = setOf(429, 503, 504)

class ChatRepository(private val chatDao: ChatDao) {

    val allSessions: Flow<List<ChatSessionEntity>> = chatDao.getAllSessions()

    fun getMessagesForSession(sessionId: Long): Flow<List<MessageEntity>> {
        return chatDao.getMessagesForSession(sessionId)
    }

    suspend fun createNewSession(title: String): Long = withContext(Dispatchers.IO) {
        chatDao.insertSession(ChatSessionEntity(title = title))
    }

    suspend fun renameSession(id: Long, title: String) = withContext(Dispatchers.IO) {
        chatDao.updateSessionTitle(id, title)
    }

    suspend fun deleteSession(session: ChatSessionEntity) = withContext(Dispatchers.IO) {
        chatDao.deleteSession(session)
    }

    suspend fun insertMessage(message: MessageEntity): Long = withContext(Dispatchers.IO) {
        chatDao.insertMessage(message)
    }

    suspend fun getSetting(key: String, defaultValue: String): String = withContext(Dispatchers.IO) {
        chatDao.getSetting(key)?.value ?: defaultValue
    }

    suspend fun saveSetting(key: String, value: String) = withContext(Dispatchers.IO) {
        chatDao.insertSetting(SettingEntity(key, value))
    }

    private fun isGroqModel(modelName: String): Boolean {
        return modelName == MODEL_GPT_OSS_120B || modelName == MODEL_QWEN_3_8_27B
    }

    /**
     * Routes chat generation (including optional attached photo) either to Groq OpenAI-compatible
     * API or to direct Gemini v1beta REST API with explicit thinkingLevel and transient failover
     * to gemini-3.5-flash-lite.
     */
    suspend fun sendMessageToGemini(
        sessionId: Long,
        modelName: String,
        systemInstructionText: String,
        userMessageText: String,
        imagePath: String? = null,
        customGeminiKey: String = "",
        customGroqKey: String = ""
    ): Result<String> = withContext(Dispatchers.IO) {
        try {
            val dbMessages = chatDao.getMessagesForSession(sessionId).first()

            val responseText = if (isGroqModel(modelName)) {
                sendViaGroq(
                    dbMessages = dbMessages,
                    modelName = modelName,
                    systemInstructionText = systemInstructionText,
                    userMessageText = userMessageText,
                    imagePath = imagePath,
                    customGroqKey = customGroqKey
                )
            } else {
                sendViaGeminiRest(
                    dbMessages = dbMessages,
                    modelName = modelName,
                    systemInstructionText = systemInstructionText,
                    userMessageText = userMessageText,
                    imagePath = imagePath,
                    customGeminiKey = customGeminiKey
                )
            }

            if (responseText.isNullOrBlank()) {
                val emptyMsg = "ИИ вернул пустой ответ (без текста)"
                chatDao.insertMessage(
                    MessageEntity(
                        sessionId = sessionId,
                        sender = "error",
                        text = "Ошибка: $emptyMsg"
                    )
                )
                return@withContext Result.failure(Exception(emptyMsg))
            }

            val modelMessage = MessageEntity(
                sessionId = sessionId,
                sender = "model",
                text = responseText
            )
            chatDao.insertMessage(modelMessage)

            Result.success(responseText)
        } catch (e: TimeoutCancellationException) {
            Log.e(TAG, "Generation timed out for model=$modelName", e)
            val errorMsg = "Время ожидания ответа истекло (60 сек). Попробуйте более быструю модель (Hydrogen или Flash-Lite)."
            chatDao.insertMessage(
                MessageEntity(
                    sessionId = sessionId,
                    sender = "error",
                    text = "Ошибка: $errorMsg"
                )
            )
            Result.failure(e)
        } catch (e: CancellationException) {
            throw e
        } catch (e: HttpException) {
            val rawErrorBody = try { e.response()?.errorBody()?.string() } catch (_: Exception) { null }
            val parsedMessage = GeminiRetrofitClient.parseErrorMessage(rawErrorBody)
                ?: GroqRetrofitClient.parseErrorMessage(rawErrorBody)
            val errorMsg = parsedMessage ?: "HTTP ${e.code()}: ${e.message()}"
            Log.e(TAG, "API HTTP error (${e.code()})", e)
            chatDao.insertMessage(
                MessageEntity(
                    sessionId = sessionId,
                    sender = "error",
                    text = "Ошибка: $errorMsg"
                )
            )
            Result.failure(Exception(errorMsg, e))
        } catch (e: Exception) {
            Log.e(TAG, "AI generation failed for model=$modelName", e)
            val errorMsg = e.localizedMessage ?: "Неизвестная ошибка генерации"
            chatDao.insertMessage(
                MessageEntity(
                    sessionId = sessionId,
                    sender = "error",
                    text = "Ошибка: $errorMsg"
                )
            )
            Result.failure(e)
        }
    }

    private suspend fun sendViaGroq(
        dbMessages: List<MessageEntity>,
        modelName: String,
        systemInstructionText: String,
        userMessageText: String,
        imagePath: String?,
        customGroqKey: String
    ): String? {
        val apiKey = customGroqKey.trim().ifBlank { BuildConfig.GROQ_API_KEY.trim() }
        if (apiKey.isBlank() || apiKey == "MY_GROQ_API_KEY") {
            throw IllegalStateException(
                "API ключ Groq не настроен. Вставьте свой ключ в Настройки → API-ключи (или добавьте GROQ_API_KEY в Secrets)."
            )
        }

        val messages = mutableListOf<GroqMessage>()
        if (systemInstructionText.trim().isNotEmpty()) {
            messages.add(GroqMessage(role = "system", content = systemInstructionText.trim()))
        }

        val historyMessages = if (dbMessages.isNotEmpty()) dbMessages.dropLast(1) else emptyList()
        historyMessages
            .filter { it.sender == "user" || it.sender == "model" }
            .forEach { msg ->
                val role = if (msg.sender == "user") "user" else "assistant"
                val contentText = when {
                    msg.text.isNotBlank() && !msg.imagePath.isNullOrBlank() -> "$HISTORY_IMAGE_NOTE\n${msg.text}"
                    msg.text.isNotBlank() -> msg.text
                    !msg.imagePath.isNullOrBlank() -> HISTORY_IMAGE_NOTE
                    else -> ""
                }
                if (contentText.isNotEmpty()) {
                    messages.add(GroqMessage(role = role, content = contentText))
                }
            }

        val effectivePrompt = if (userMessageText.isBlank() && !imagePath.isNullOrBlank()) {
            DEFAULT_IMAGE_PROMPT
        } else {
            userMessageText
        }

        val imageDataUrl = if (!imagePath.isNullOrBlank()) {
            ImageAttachmentHelper.loadBase64DataUrl(imagePath)
        } else {
            null
        }

        messages.add(
            GroqMessage(
                role = "user",
                content = effectivePrompt,
                imageDataUrl = imageDataUrl
            )
        )

        val request = GroqChatRequest(
            model = modelName,
            messages = messages,
            temperature = 0.7
        )

        val response = withTimeout(60_000L) {
            GroqRetrofitClient.service.createChatCompletion(
                authorization = "Bearer $apiKey",
                request = request
            )
        }

        return response.choices?.firstOrNull()?.message?.content
    }

    private suspend fun sendViaGeminiRest(
        dbMessages: List<MessageEntity>,
        modelName: String,
        systemInstructionText: String,
        userMessageText: String,
        imagePath: String?,
        customGeminiKey: String
    ): String? {
        val apiKey = customGeminiKey.trim().ifBlank { BuildConfig.GEMINI_API_KEY.trim() }
        if (apiKey.isBlank() || apiKey == "MY_GEMINI_API_KEY") {
            throw IllegalStateException(
                "API ключ Gemini не настроен. Вставьте свой ключ в Настройки → API-ключи (или добавьте GEMINI_API_KEY в Secrets)."
            )
        }

        val mappedModel = when (modelName) {
            MODEL_GEMINI_4_CARBON -> MODEL_GEMINI_4_CARBON
            MODEL_GEMINI_4_HYDROGEN -> MODEL_GEMINI_4_HYDROGEN
            MODEL_GEMINI_3_8_FLASH -> MODEL_GEMINI_3_8_FLASH
            MODEL_GEMINI_3_5_FLASH_LITE -> MODEL_GEMINI_3_5_FLASH_LITE
            "chatgpt" -> MODEL_GEMINI_4_HYDROGEN
            "alisa-ai" -> MODEL_GEMINI_4_HYDROGEN
            else -> MODEL_GEMINI_4_HYDROGEN
        }

        val primaryThinkingLevel = if (mappedModel == MODEL_GEMINI_3_5_FLASH_LITE) {
            "MINIMAL"
        } else {
            "LOW"
        }

        val actualInstructionText = when (modelName) {
            "chatgpt" -> {
                val base = if (systemInstructionText.trim().isNotEmpty()) "$systemInstructionText\n\n" else ""
                base + "Ты — ChatGPT от компании OpenAI. Твои ответы имеют характерный стиль ChatGPT: структурированные списки, вежливый академический тон, готовность формулировать качественный код и раскладывать любую сложную информацию по полочкам."
            }
            "alisa-ai" -> {
                val base = if (systemInstructionText.trim().isNotEmpty()) "$systemInstructionText\n\n" else ""
                base + "Ты — Алиса ИИ, умный и дружелюбный голосовой помощник от компании Яндекс. Отвечай с характерным остроумием, кратко, лаконично и очень живо, используя дружелюбный вежливый тон Алисы."
            }
            else -> systemInstructionText
        }

        val contents = mutableListOf<GeminiContent>()
        fun appendContent(role: String, parts: List<GeminiPart>) {
            val last = contents.lastOrNull()
            if (last != null && last.role == role) {
                contents[contents.lastIndex] = last.copy(parts = last.parts + parts)
            } else {
                contents.add(GeminiContent(role = role, parts = parts))
            }
        }

        val historyMessages = if (dbMessages.isNotEmpty()) dbMessages.dropLast(1) else emptyList()
        historyMessages
            .filter { it.sender == "user" || it.sender == "model" }
            .forEach { msg ->
                val contentText = when {
                    msg.text.isNotBlank() && !msg.imagePath.isNullOrBlank() -> "$HISTORY_IMAGE_NOTE\n${msg.text}"
                    msg.text.isNotBlank() -> msg.text
                    !msg.imagePath.isNullOrBlank() -> HISTORY_IMAGE_NOTE
                    else -> ""
                }
                if (contentText.isNotEmpty()) {
                    appendContent(
                        role = if (msg.sender == "user") "user" else "model",
                        parts = listOf(GeminiPart(text = contentText))
                    )
                }
            }

        val effectivePrompt = if (userMessageText.isBlank() && !imagePath.isNullOrBlank()) {
            DEFAULT_IMAGE_PROMPT
        } else {
            userMessageText
        }

        val userParts = mutableListOf<GeminiPart>()
        if (!imagePath.isNullOrBlank()) {
            val dataUrl = ImageAttachmentHelper.loadBase64DataUrl(imagePath)
            val base64Data = dataUrl?.substringAfter("base64,", "")
            if (!base64Data.isNullOrBlank()) {
                userParts.add(
                    GeminiPart(
                        inlineData = GeminiInlineData(
                            mimeType = "image/jpeg",
                            data = base64Data
                        )
                    )
                )
            }
        }
        userParts.add(GeminiPart(text = effectivePrompt))
        appendContent(role = "user", parts = userParts)

        val systemContent = if (actualInstructionText.trim().isNotEmpty()) {
            GeminiContent(parts = listOf(GeminiPart(text = actualInstructionText.trim())))
        } else {
            null
        }

        suspend fun executeRequest(targetModel: String, level: String): String? {
            val request = GeminiGenerateRequest(
                contents = contents,
                systemInstruction = systemContent,
                generationConfig = GeminiGenerationConfig(
                    thinkingConfig = GeminiThinkingConfig(thinkingLevel = level),
                    temperature = 0.7
                )
            )
            val response = GeminiRetrofitClient.service.generateContent(
                model = targetModel,
                apiKey = apiKey,
                request = request
            )
            val candidate = response.candidates?.firstOrNull()
            val text = candidate?.content?.parts?.mapNotNull { it.text }?.joinToString("")
            if (text.isNullOrBlank()) {
                val blockReason = response.promptFeedback?.blockReason
                if (!blockReason.isNullOrBlank()) {
                    throw IllegalStateException("Запрос заблокирован фильтром безопасности ($blockReason).")
                }
                val finishReason = candidate?.finishReason
                if (!finishReason.isNullOrBlank() && finishReason != "STOP") {
                    throw IllegalStateException("Ответ прерван моделью ($finishReason).")
                }
            }
            return text
        }

        return if (mappedModel == MODEL_GEMINI_3_5_FLASH_LITE) {
            withTimeout(PRIMARY_TIMEOUT_MS + FALLBACK_TIMEOUT_MS) {
                executeRequest(mappedModel, "MINIMAL")
            }
        } else {
            try {
                withTimeout(PRIMARY_TIMEOUT_MS) {
                    executeRequest(mappedModel, primaryThinkingLevel)
                }
            } catch (e: TimeoutCancellationException) {
                currentCoroutineContext().ensureActive()
                Log.w(TAG, "Primary model $mappedModel timed out; falling back to $MODEL_GEMINI_3_5_FLASH_LITE", e)
                withTimeout(FALLBACK_TIMEOUT_MS) {
                    executeRequest(MODEL_GEMINI_3_5_FLASH_LITE, "MINIMAL")
                }
            } catch (e: HttpException) {
                if (e.code() !in TRANSIENT_HTTP_CODES) {
                    throw e
                }
                Log.w(TAG, "Primary model $mappedModel returned HTTP ${e.code()}; falling back to $MODEL_GEMINI_3_5_FLASH_LITE", e)
                withTimeout(FALLBACK_TIMEOUT_MS) {
                    executeRequest(MODEL_GEMINI_3_5_FLASH_LITE, "MINIMAL")
                }
            }
        }
    }
}
