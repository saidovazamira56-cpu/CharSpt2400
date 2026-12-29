package com.example.data

import android.util.Log
import com.example.BuildConfig
import com.example.util.ImageAttachmentHelper
import com.google.firebase.Firebase
import com.google.firebase.ai.GenerativeModel
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.Content
import com.google.firebase.ai.type.QuotaExceededException
import com.google.firebase.ai.type.RequestTimeoutException
import com.google.firebase.ai.type.ServerException
import com.google.firebase.ai.type.ThinkingLevel
import com.google.firebase.ai.type.content
import com.google.firebase.ai.type.generationConfig
import com.google.firebase.ai.type.thinkingConfig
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

private val TRANSIENT_HTTP_STATUS_REGEX = Regex("\\b(?:429|503|504)\\b")
private val NON_TRANSIENT_HTTP_STATUS_REGEX = Regex("\\b(?:400|401|403)\\b")
private val TRANSIENT_SERVER_ERROR_PHRASES = listOf(
    "unavailable",
    "overloaded",
    "high demand",
    "resource exhausted",
    "resource_exhausted",
    "quota",
    "rate limit",
    "too many requests",
    "deadline exceeded"
)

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

    private fun isTransientAiFailure(e: Exception): Boolean {
        if (e is RequestTimeoutException || e is QuotaExceededException) {
            return true
        }
        if (e is ServerException) {
            val message = e.message.orEmpty().lowercase()
            if ("app check" in message || NON_TRANSIENT_HTTP_STATUS_REGEX.containsMatchIn(message)) {
                return false
            }
            return TRANSIENT_HTTP_STATUS_REGEX.containsMatchIn(message) ||
                TRANSIENT_SERVER_ERROR_PHRASES.any { phrase -> phrase in message }
        }
        return false
    }

    private fun createFirebaseModel(
        modelName: String,
        level: ThinkingLevel,
        systemInstructionText: String
    ): GenerativeModel {
        return Firebase.ai.generativeModel(
            modelName = modelName,
            generationConfig = generationConfig {
                thinkingConfig = thinkingConfig {
                    thinkingLevel = level
                }
            },
            systemInstruction = if (systemInstructionText.trim().isNotEmpty()) {
                content { text(systemInstructionText.trim()) }
            } else {
                null
            }
        )
    }

    /**
     * Routes chat generation (including optional attached photo) either to Groq OpenAI-compatible
     * API or to Firebase AI Logic (Gemini API via Firebase.ai) with explicit thinkingConfig
     * and split-timeout transient failover to gemini-3.5-flash-lite.
     */
    suspend fun sendMessageToGemini(
        sessionId: Long,
        modelName: String,
        systemInstructionText: String,
        userMessageText: String,
        imagePath: String? = null
    ): Result<String> = withContext(Dispatchers.IO) {
        try {
            val dbMessages = chatDao.getMessagesForSession(sessionId).first()

            val responseText = if (isGroqModel(modelName)) {
                sendViaGroq(
                    dbMessages = dbMessages,
                    modelName = modelName,
                    systemInstructionText = systemInstructionText,
                    userMessageText = userMessageText,
                    imagePath = imagePath
                )
            } else {
                sendViaFirebaseAi(
                    dbMessages = dbMessages,
                    modelName = modelName,
                    systemInstructionText = systemInstructionText,
                    userMessageText = userMessageText,
                    imagePath = imagePath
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
            val parsedMessage = GroqRetrofitClient.parseErrorMessage(rawErrorBody)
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
            val rawMsg = e.localizedMessage ?: "Неизвестная ошибка генерации"
            val hint = when {
                rawMsg.contains("App Check", ignoreCase = true) || rawMsg.contains("403") ->
                    " (Ошибка App Check / доступа. Проверьте, что проект собран с актуальным google-services.json.)"
                modelName == MODEL_GEMINI_4_CARBON && rawMsg.contains("billing", ignoreCase = true) ->
                    " (Модель Gemini 4 Carbon требует подключённого биллинга в Google Cloud. Выберите Gemini 4 Hydrogen или Flash-Lite.)"
                else -> ""
            }
            val errorMsg = "$rawMsg$hint"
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
        imagePath: String?
    ): String? {
        val apiKey = BuildConfig.GROQ_API_KEY
        if (apiKey.isBlank() || apiKey == "MY_GROQ_API_KEY") {
            throw IllegalStateException(
                "API ключ Groq не настроен. Добавьте GROQ_API_KEY в панель Secrets в AI Studio или выберите модель Gemini."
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

    private suspend fun sendViaFirebaseAi(
        dbMessages: List<MessageEntity>,
        modelName: String,
        systemInstructionText: String,
        userMessageText: String,
        imagePath: String?
    ): String? {
        val mappedModel = when (modelName) {
            MODEL_GEMINI_4_CARBON -> MODEL_GEMINI_4_CARBON
            MODEL_GEMINI_4_HYDROGEN -> MODEL_GEMINI_4_HYDROGEN
            MODEL_GEMINI_3_8_FLASH -> MODEL_GEMINI_3_8_FLASH
            MODEL_GEMINI_3_5_FLASH_LITE -> MODEL_GEMINI_3_5_FLASH_LITE
            "chatgpt" -> MODEL_GEMINI_4_HYDROGEN
            "alisa-ai" -> MODEL_GEMINI_4_HYDROGEN
            else -> MODEL_GEMINI_4_HYDROGEN
        }

        // gemini-4-carbon, gemini-4-hydrogen and gemini-3.8-flash reject MINIMAL with HTTP 400; use LOW.
        // gemini-3.5-flash-lite supports MINIMAL for ultra-fast responses.
        val primaryThinkingLevel = if (mappedModel == MODEL_GEMINI_3_5_FLASH_LITE) {
            ThinkingLevel.MINIMAL
        } else {
            ThinkingLevel.LOW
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

        val historyMessages = if (dbMessages.isNotEmpty()) dbMessages.dropLast(1) else emptyList()
        val chatHistory: List<Content> = historyMessages
            .filter { it.sender == "user" || it.sender == "model" }
            .mapNotNull { msg ->
                val contentText = when {
                    msg.text.isNotBlank() && !msg.imagePath.isNullOrBlank() -> "$HISTORY_IMAGE_NOTE\n${msg.text}"
                    msg.text.isNotBlank() -> msg.text
                    !msg.imagePath.isNullOrBlank() -> HISTORY_IMAGE_NOTE
                    else -> null
                } ?: return@mapNotNull null

                content(if (msg.sender == "user") "user" else "model") {
                    text(contentText)
                }
            }

        val attachedBitmap = if (!imagePath.isNullOrBlank()) {
            ImageAttachmentHelper.loadBitmap(imagePath)
        } else {
            null
        }

        val effectivePrompt = if (userMessageText.isBlank() && attachedBitmap != null) {
            DEFAULT_IMAGE_PROMPT
        } else {
            userMessageText
        }

        val primaryModel = createFirebaseModel(mappedModel, primaryThinkingLevel, actualInstructionText)
        val fallbackModel = if (mappedModel != MODEL_GEMINI_3_5_FLASH_LITE) {
            createFirebaseModel(MODEL_GEMINI_3_5_FLASH_LITE, ThinkingLevel.MINIMAL, actualInstructionText)
        } else {
            null
        }

        suspend fun executeAttempt(model: GenerativeModel): String? {
            val chat = model.startChat(history = chatHistory)
            val response = if (attachedBitmap != null) {
                chat.sendMessage(
                    content {
                        image(attachedBitmap)
                        text(effectivePrompt)
                    }
                )
            } else {
                chat.sendMessage(effectivePrompt)
            }
            return response.text
        }

        return try {
            if (fallbackModel == null) {
                withTimeout(PRIMARY_TIMEOUT_MS + FALLBACK_TIMEOUT_MS) {
                    executeAttempt(primaryModel)
                }
            } else {
                try {
                    withTimeout(PRIMARY_TIMEOUT_MS) {
                        executeAttempt(primaryModel)
                    }
                } catch (e: TimeoutCancellationException) {
                    currentCoroutineContext().ensureActive()
                    Log.w(TAG, "Primary model $mappedModel timed out; falling back to $MODEL_GEMINI_3_5_FLASH_LITE", e)
                    withTimeout(FALLBACK_TIMEOUT_MS) {
                        executeAttempt(fallbackModel)
                    }
                } catch (e: CancellationException) {
                    throw e
                } catch (e: Exception) {
                    if (!isTransientAiFailure(e)) {
                        throw e
                    }
                    Log.w(TAG, "Primary model $mappedModel hit transient error; falling back to $MODEL_GEMINI_3_5_FLASH_LITE", e)
                    withTimeout(FALLBACK_TIMEOUT_MS) {
                        executeAttempt(fallbackModel)
                    }
                }
            }
        } finally {
            attachedBitmap?.recycle()
        }
    }
}
