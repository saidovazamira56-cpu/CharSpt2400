package com.example.data

import android.util.Log
import com.example.BuildConfig
import com.example.util.ImageAttachmentHelper
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeout
import retrofit2.HttpException
import java.net.URI

private const val TAG = "ChatRepository"
private const val DEFAULT_IMAGE_PROMPT = "Что изображено на этом фото?"
private const val HISTORY_IMAGE_NOTE = "[Прикреплённое фото]"
private const val REQUEST_TIMEOUT_MS = 60_000L

const val PROVIDER_GEMINI = "GEMINI"
const val PROVIDER_OPENAI_COMPATIBLE = "OPENAI_COMPATIBLE"
const val DEFAULT_OPENAI_BASE_URL = GROQ_BASE_URL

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

    private data class GenerationOutput(
        val text: String?,
        val sources: List<WebSource> = emptyList()
    )

    /**
     * Sends a prompt (with optional photo and optional Gemini Google Search grounding) directly to
     * the user's configured custom model — either native Gemini v1beta REST or any OpenAI-compatible
     * chat completions endpoint.
     */
    suspend fun sendMessageToCustomModel(
        sessionId: Long,
        provider: String,
        modelId: String,
        baseUrl: String,
        systemInstructionText: String,
        userMessageText: String,
        imagePath: String? = null,
        customGeminiKey: String = "",
        customOpenAiKey: String = "",
        enableWebSearch: Boolean = false
    ): Result<String> = withContext(Dispatchers.IO) {
        try {
            val trimmedModelId = modelId.trim()
            if (trimmedModelId.isEmpty()) {
                throw IllegalStateException(
                    "ID модели не указан. Откройте Настройки → Пользовательская модель и введите ID модели."
                )
            }

            val dbMessages = chatDao.getMessagesForSession(sessionId).first()

            val output = if (provider == PROVIDER_OPENAI_COMPATIBLE) {
                val text = sendViaOpenAiCompatible(
                    dbMessages = dbMessages,
                    modelId = trimmedModelId,
                    baseUrl = baseUrl,
                    systemInstructionText = systemInstructionText,
                    userMessageText = userMessageText,
                    imagePath = imagePath,
                    customOpenAiKey = customOpenAiKey
                )
                GenerationOutput(text = text)
            } else {
                sendViaGeminiRest(
                    dbMessages = dbMessages,
                    modelId = trimmedModelId,
                    systemInstructionText = systemInstructionText,
                    userMessageText = userMessageText,
                    imagePath = imagePath,
                    customGeminiKey = customGeminiKey,
                    enableWebSearch = enableWebSearch
                )
            }

            val responseText = output.text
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
                text = responseText,
                sourcesJson = WebSourceSerializer.toJson(output.sources)
            )
            chatDao.insertMessage(modelMessage)

            Result.success(responseText)
        } catch (e: TimeoutCancellationException) {
            Log.e(TAG, "Generation timed out for provider=$provider model=$modelId", e)
            val errorMsg = "Время ожидания ответа истекло (60 сек). Проверьте ID модели или соединение."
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
            Log.e(TAG, "AI generation failed for provider=$provider model=$modelId", e)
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

    private suspend fun sendViaOpenAiCompatible(
        dbMessages: List<MessageEntity>,
        modelId: String,
        baseUrl: String,
        systemInstructionText: String,
        userMessageText: String,
        imagePath: String?,
        customOpenAiKey: String
    ): String? {
        val apiKey = customOpenAiKey.trim().ifBlank { BuildConfig.GROQ_API_KEY.trim() }
        if (apiKey.isBlank() || apiKey == "MY_GROQ_API_KEY") {
            throw IllegalStateException(
                "API ключ не настроен. Вставьте свой ключ в Настройки → Пользовательская модель."
            )
        }

        val service = GroqRetrofitClient.serviceFor(baseUrl)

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
            model = modelId,
            messages = messages,
            temperature = 0.7
        )

        val response = withTimeout(REQUEST_TIMEOUT_MS) {
            service.createChatCompletion(
                authorization = "Bearer $apiKey",
                request = request
            )
        }

        return response.choices?.firstOrNull()?.message?.content
    }

    private suspend fun sendViaGeminiRest(
        dbMessages: List<MessageEntity>,
        modelId: String,
        systemInstructionText: String,
        userMessageText: String,
        imagePath: String?,
        customGeminiKey: String,
        enableWebSearch: Boolean
    ): GenerationOutput {
        val apiKey = customGeminiKey.trim().ifBlank { BuildConfig.GEMINI_API_KEY.trim() }
        if (apiKey.isBlank() || apiKey == "MY_GEMINI_API_KEY") {
            throw IllegalStateException(
                "API ключ Gemini не настроен. Вставьте свой ключ в Настройки → Пользовательская модель."
            )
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

        val systemContent = if (systemInstructionText.trim().isNotEmpty()) {
            GeminiContent(parts = listOf(GeminiPart(text = systemInstructionText.trim())))
        } else {
            null
        }

        val requestTools = if (enableWebSearch) {
            listOf(GeminiTool(googleSearch = GeminiGoogleSearchTool))
        } else {
            null
        }

        val request = GeminiGenerateRequest(
            contents = contents,
            systemInstruction = systemContent,
            generationConfig = GeminiGenerationConfig(temperature = 0.7),
            tools = requestTools
        )

        val response = withTimeout(REQUEST_TIMEOUT_MS) {
            GeminiRetrofitClient.service.generateContent(
                model = modelId,
                apiKey = apiKey,
                request = request
            )
        }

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

        val extractedSources = candidate?.groundingMetadata?.groundingChunks
            .orEmpty()
            .mapNotNull { chunk ->
                val uri = chunk.web?.uri?.trim().orEmpty()
                val lower = uri.lowercase()
                if (lower.startsWith("https://") || lower.startsWith("http://")) {
                    val rawTitle = chunk.web?.title?.trim().orEmpty()
                    val displayTitle = rawTitle.ifBlank {
                        try {
                            URI(uri).host?.removePrefix("www.") ?: uri
                        } catch (_: Exception) {
                            uri
                        }
                    }
                    WebSource(title = displayTitle, uri = uri)
                } else {
                    null
                }
            }
            .distinctBy { it.uri }
            .take(8)

        return GenerationOutput(text = text, sources = extractedSources)
    }
}
