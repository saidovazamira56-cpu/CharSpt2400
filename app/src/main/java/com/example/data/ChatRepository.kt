package com.example.data

import android.util.Log
import com.example.BuildConfig
import com.google.firebase.Firebase
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.content
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeout
import retrofit2.HttpException

private const val TAG = "ChatRepository"

class ChatRepository(private val chatDao: ChatDao) {

    val allSessions: Flow<List<ChatSessionEntity>> = chatDao.getAllSessions()

    fun getMessagesForSession(sessionId: Long): Flow<List<MessageEntity>> {
        return chatDao.getMessagesForSession(sessionId)
    }

    suspend fun createNewSession(title: String): Long = withContext(Dispatchers.IO) {
        chatDao.insertSession(ChatSessionEntity(title = title))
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
     * Routes chat generation either to Groq OpenAI-compatible API (for openai/gpt-oss-120b
     * and qwen/qwen3.8-27b) or to Firebase AI Logic (Gemini API via Firebase.ai).
     */
    suspend fun sendMessageToGemini(
        sessionId: Long,
        modelName: String,
        systemInstructionText: String,
        userMessageText: String
    ): Result<String> = withContext(Dispatchers.IO) {
        try {
            val dbMessages = chatDao.getMessagesForSession(sessionId).first()

            val responseText = if (isGroqModel(modelName)) {
                sendViaGroq(
                    dbMessages = dbMessages,
                    modelName = modelName,
                    systemInstructionText = systemInstructionText,
                    userMessageText = userMessageText
                )
            } else {
                sendViaFirebaseAi(
                    dbMessages = dbMessages,
                    modelName = modelName,
                    systemInstructionText = systemInstructionText,
                    userMessageText = userMessageText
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
            Log.e(TAG, "Generation timed out", e)
            val errorMsg = "Время ожидания ответа истекло (60 сек). Пожалуйста, попробуйте снова."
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
        userMessageText: String
    ): String? {
        val apiKey = BuildConfig.GROQ_API_KEY
        if (apiKey.isBlank() || apiKey == "MY_GROQ_API_KEY") {
            throw IllegalStateException(
                "API ключ Groq не настроен. Добавьте GROQ_API_KEY в панель Secrets в AI Studio."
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
                messages.add(GroqMessage(role = role, content = msg.text))
            }

        messages.add(GroqMessage(role = "user", content = userMessageText))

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
        userMessageText: String
    ): String? {
        val mappedModel = when (modelName) {
            "gemini-3.8-flash" -> "gemini-3.8-flash"
            "gemini-3.5-flash-lite" -> "gemini-3.5-flash-lite"
            "gemini-4-argon" -> "gemini-4-argon"
            "chatgpt" -> "gemini-3.8-flash"
            "alisa-ai" -> "gemini-3.8-flash"
            else -> "gemini-3.8-flash"
        }

        val actualInstructionText = when (modelName) {
            "chatgpt" -> {
                val base = if (systemInstructionText.trim().isNotEmpty()) "$systemInstructionText\n\n" else ""
                base + "Ты — ChatGPT от компании OpenAI. Твои ответы имеют характерный стиль ChatGPT: структурированные списки, вежливый академический тон, готовность формулировать качественный код и раскладывать любую сложную информацию по полочкам."
            }
            "alisa-ai" -> {
                val base = if (systemInstructionText.trim().isNotEmpty()) "$systemInstructionText\n\n" else ""
                base + "Ты — Алиса ИИ, умный и дружелюбный голосовой помощник от компании Яндекс. Отвечай с характерным остроумием, кратко, лаконично и очень живо, используя дружелюбный вежливый тон Алисы (например, добавляя живые фразы вроде 'Конечно!', 'Давайте разберемся!')."
            }
            else -> systemInstructionText
        }

        val generativeModel = Firebase.ai.generativeModel(
            modelName = mappedModel,
            systemInstruction = if (actualInstructionText.trim().isNotEmpty()) {
                content { text(actualInstructionText) }
            } else null
        )

        val historyMessages = if (dbMessages.isNotEmpty()) dbMessages.dropLast(1) else emptyList()
        val chatHistory = historyMessages.filter { it.sender == "user" || it.sender == "model" }.map { msg ->
            content(if (msg.sender == "user") "user" else "model") {
                text(msg.text)
            }
        }

        val chat = generativeModel.startChat(history = chatHistory)

        val response = withTimeout(60_000L) {
            chat.sendMessage(userMessageText)
        }

        return response.text
    }
}
