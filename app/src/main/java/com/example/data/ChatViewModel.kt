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

    // Custom Model configuration (provider + model ID + optional OpenAI-compatible base URL)
    val customProvider = MutableStateFlow(PROVIDER_GEMINI)
    val customModelId = MutableStateFlow("")
    val customBaseUrl = MutableStateFlow(DEFAULT_OPENAI_BASE_URL)

    // Active design theme choice
    val activeTheme = MutableStateFlow("DARK")

    // User name setting
    val userName = MutableStateFlow("")

    // Personal API keys stored locally on device (override BuildConfig if set)
    val geminiApiKey = MutableStateFlow("")
    val openAiApiKey = MutableStateFlow("")

    // Live web search toggle (supported when provider == PROVIDER_GEMINI)
    val webSearchEnabled = MutableStateFlow(false)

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
        viewModelScope.launch {
            val loadedInstruction = repository.getSetting(
                "system_instruction",
                "Ты ИИ-ассистент Qito Ai, невероятно умный и отзывчивый собеседник. Отвечай подробно, профессионально и понятно на русском языке."
            )
            systemInstruction.value = loadedInstruction
                .replace("ChatSptAi", "Qito Ai")
                .replace("S-Ai", "Qito Ai")

            val savedProvider = repository.getSetting("custom_provider", PROVIDER_GEMINI)
            customProvider.value = if (savedProvider == PROVIDER_OPENAI_COMPATIBLE) {
                PROVIDER_OPENAI_COMPATIBLE
            } else {
                PROVIDER_GEMINI
            }
            customModelId.value = repository.getSetting("custom_model_id", "")
            customBaseUrl.value = repository.getSetting("custom_base_url", DEFAULT_OPENAI_BASE_URL)
                .ifBlank { DEFAULT_OPENAI_BASE_URL }

            val savedTheme = repository.getSetting("active_theme", "DARK")
            activeTheme.value = if (savedTheme in listOf("DARK", "LIGHT", "DARK_OLED")) savedTheme else "DARK"
            userName.value = repository.getSetting("user_name", "")
            geminiApiKey.value = repository.getSetting("gemini_api_key", "")
            openAiApiKey.value = repository.getSetting("groq_api_key", "")
            webSearchEnabled.value = repository.getSetting("web_search_enabled", "false") == "true"
        }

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

    fun saveSystemInstruction(instruction: String) {
        viewModelScope.launch {
            systemInstruction.value = instruction
            repository.saveSetting("system_instruction", instruction)
        }
    }

    fun saveCustomModelConfig(
        provider: String,
        modelId: String,
        baseUrl: String,
        geminiKey: String,
        openAiKey: String
    ) {
        viewModelScope.launch {
            val normalizedProvider = if (provider == PROVIDER_OPENAI_COMPATIBLE) {
                PROVIDER_OPENAI_COMPATIBLE
            } else {
                PROVIDER_GEMINI
            }
            val cleanModelId = modelId.trim()
            val cleanBaseUrl = baseUrl.trim().ifBlank { DEFAULT_OPENAI_BASE_URL }
            val cleanGeminiKey = geminiKey.trim()
            val cleanOpenAiKey = openAiKey.trim()

            customProvider.value = normalizedProvider
            customModelId.value = cleanModelId
            customBaseUrl.value = cleanBaseUrl
            geminiApiKey.value = cleanGeminiKey
            openAiApiKey.value = cleanOpenAiKey

            repository.saveSetting("custom_provider", normalizedProvider)
            repository.saveSetting("custom_model_id", cleanModelId)
            repository.saveSetting("custom_base_url", cleanBaseUrl)
            repository.saveSetting("gemini_api_key", cleanGeminiKey)
            repository.saveSetting("groq_api_key", cleanOpenAiKey)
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

    fun toggleWebSearch() {
        setWebSearchEnabled(!webSearchEnabled.value)
    }

    fun setWebSearchEnabled(enabled: Boolean) {
        viewModelScope.launch {
            webSearchEnabled.value = enabled
            repository.saveSetting("web_search_enabled", enabled.toString())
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

            repository.sendMessageToCustomModel(
                sessionId = sessionId,
                provider = customProvider.value,
                modelId = customModelId.value,
                baseUrl = customBaseUrl.value,
                systemInstructionText = systemInstruction.value,
                userMessageText = trimmed,
                imagePath = if (hasImage) imagePath else null,
                customGeminiKey = geminiApiKey.value,
                customOpenAiKey = openAiApiKey.value,
                enableWebSearch = webSearchEnabled.value
            )

            isGenerating.value = false
        }
    }
}
