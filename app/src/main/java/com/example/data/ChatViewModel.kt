package com.example.data

import android.app.Application
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.util.ImageAttachmentHelper
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

@OptIn(ExperimentalCoroutinesApi::class)
class ChatViewModel(application: Application) : AndroidViewModel(application) {

    private val repository: ChatRepository

    init {
        val database = AppDatabase.getDatabase(application)
        repository = ChatRepository(database.chatDao())
    }

    // System instruction (prompts chatbot roles)
    val systemInstruction = MutableStateFlow(
        "Ты ИИ-ассистент Qito Ai, невероятно умный и отзывчивый собеседник. Отвечай подробно, профессионально и понятно на русском языке."
    )

    // Default model to run (Gemini 4 Hydrogen is the fast default)
    val activeModel = MutableStateFlow(MODEL_GEMINI_4_HYDROGEN)

    // Active design theme choice
    val activeTheme = MutableStateFlow("DARK")

    // User name setting
    val userName = MutableStateFlow("")

    // Optional personal API keys stored locally on device (override BuildConfig if set)
    val geminiApiKey = MutableStateFlow("")
    val groqApiKey = MutableStateFlow("")

    // List of chat sessions stored locally in Room
    val sessions: StateFlow<List<ChatSessionEntity>> = repository.allSessions
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Active Chat Session ID
    val activeSessionId = MutableStateFlow<Long?>(null)

    // Current state showing whether AI is generating text
    val isGenerating = MutableStateFlow(false)

    // Reactive Flow of messages of current session
    val activeMessages: StateFlow<List<MessageEntity>> = activeSessionId
        .flatMapLatest { sessionId ->
            if (sessionId != null) {
                repository.getMessagesForSession(sessionId)
            } else {
                flowOf(emptyList())
            }
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    init {
        // Load saved configurations from local Room database
        viewModelScope.launch {
            val loadedInstruction = repository.getSetting(
                "system_instruction",
                "Ты ИИ-ассистент Qito Ai, невероятно умный и отзывчивый собеседник. Отвечай подробно, профессионально и понятно на русском языке."
            )
            systemInstruction.value = loadedInstruction
                .replace("ChatSptAi", "Qito Ai")
                .replace("S-Ai", "Qito Ai")
            val savedModel = repository.getSetting("active_model", MODEL_GEMINI_4_HYDROGEN)
            activeModel.value = when (savedModel) {
                "gemini-4-argon" -> MODEL_GEMINI_4_CARBON
                else -> savedModel
            }
            val savedTheme = repository.getSetting("active_theme", "DARK")
            activeTheme.value = if (savedTheme in listOf("DARK", "LIGHT", "DARK_OLED")) savedTheme else "DARK"
            userName.value = repository.getSetting("user_name", "")
            geminiApiKey.value = repository.getSetting("gemini_api_key", "")
            groqApiKey.value = repository.getSetting("groq_api_key", "")
        }

        // Automatically load or create active session
        viewModelScope.launch {
            sessions.collect { list ->
                if (activeSessionId.value == null) {
                    if (list.isNotEmpty()) {
                        activeSessionId.value = list.first().id
                    } else {
                        createNewSession("Новый диалог")
                    }
                }
            }
        }
    }

    fun selectSession(id: Long) {
        activeSessionId.value = id
    }

    fun createNewSession(title: String) {
        viewModelScope.launch {
            val newId = repository.createNewSession(title)
            activeSessionId.value = newId
        }
    }

    fun deleteSession(session: ChatSessionEntity) {
        viewModelScope.launch {
            repository.deleteSession(session)
            if (activeSessionId.value == session.id) {
                activeSessionId.value = null
            }
        }
    }

    fun saveSettings(instruction: String, model: String) {
        viewModelScope.launch {
            systemInstruction.value = instruction
            activeModel.value = model
            repository.saveSetting("system_instruction", instruction)
            repository.saveSetting("active_model", model)
        }
    }

    fun saveTheme(themeKey: String) {
        viewModelScope.launch {
            activeTheme.value = themeKey
            repository.saveSetting("active_theme", themeKey)
        }
    }

    fun saveUserName(name: String) {
        viewModelScope.launch {
            userName.value = name
            repository.saveSetting("user_name", name)
        }
    }

    fun saveApiKeys(geminiKey: String, groqKey: String) {
        viewModelScope.launch {
            val cleanGemini = geminiKey.trim()
            val cleanGroq = groqKey.trim()
            geminiApiKey.value = cleanGemini
            groqApiKey.value = cleanGroq
            repository.saveSetting("gemini_api_key", cleanGemini)
            repository.saveSetting("groq_api_key", cleanGroq)
        }
    }

    suspend fun importPickedPhoto(uri: Uri): String? {
        return ImageAttachmentHelper.saveImageFromUri(getApplication(), uri)
    }

    fun sendMessage(text: String, imagePath: String? = null) {
        val sessionId = activeSessionId.value ?: return
        val trimmed = text.trim()
        val hasImage = !imagePath.isNullOrBlank()
        if ((trimmed.isEmpty() && !hasImage) || isGenerating.value) return

        viewModelScope.launch {
            repository.insertMessage(
                MessageEntity(
                    sessionId = sessionId,
                    sender = "user",
                    text = trimmed,
                    imagePath = if (hasImage) imagePath else null
                )
            )

            // Auto-rename session on the first message from default name
            val currentSession = sessions.value.find { it.id == sessionId }
            if (currentSession != null && currentSession.title == "Новый диалог") {
                val rawTitle = trimmed.ifEmpty { "Фото" }
                val shortTitle = if (rawTitle.length > 25) rawTitle.substring(0, 22) + "..." else rawTitle
                repository.renameSession(sessionId, shortTitle)
            }

            isGenerating.value = true

            repository.sendMessageToGemini(
                sessionId = sessionId,
                modelName = activeModel.value,
                systemInstructionText = systemInstruction.value,
                userMessageText = trimmed,
                imagePath = if (hasImage) imagePath else null,
                customGeminiKey = geminiApiKey.value,
                customGroqKey = groqApiKey.value
            )

            isGenerating.value = false
        }
    }
}
