package com.example.data

import android.app.Application
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.util.ImageAttachmentHelper
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.auth
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

@OptIn(ExperimentalCoroutinesApi::class)
class ChatViewModel(application: Application) : AndroidViewModel(application) {

    private val repository: ChatRepository
    private val firestoreSyncRepository: FirestoreSyncRepository

    // Current Firebase Auth user
    val currentUser = MutableStateFlow<FirebaseUser?>(Firebase.auth.currentUser)

    init {
        val database = AppDatabase.getDatabase(application)
        repository = ChatRepository(database.chatDao())
        firestoreSyncRepository = FirestoreSyncRepository(application)

        // Listen for Firebase auth state changes
        Firebase.auth.addAuthStateListener { auth ->
            currentUser.value = auth.currentUser
            val user = auth.currentUser
            if (user != null) {
                viewModelScope.launch {
                    val name = user.displayName ?: user.email ?: "Пользователь"
                    firestoreSyncRepository.saveUserProfile(name)
                }
            }
        }
    }

    // System instruction (prompts chatbot roles)
    val systemInstruction = MutableStateFlow("Ты ИИ-ассистент Qito Ai, невероятно умный и отзывчивый собеседник. Отвечай подробно, профессионально и понятно на русском языке.")

    // Default model to run (Gemini 4 Hydrogen is the fast free-tier default)
    val activeModel = MutableStateFlow(MODEL_GEMINI_4_HYDROGEN)

    // Active design theme choice
    val activeTheme = MutableStateFlow("DARK")

    // User name setting
    val userName = MutableStateFlow("")

    // List of chat sessions from history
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
        // Load saved configurations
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
            if (currentUser.value != null) {
                firestoreSyncRepository.syncSession(newId, title, activeModel.value)
            }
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
            if (currentUser.value != null) {
                firestoreSyncRepository.saveUserProfile(name)
            }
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
            // Save prompt locally including optional persisted photo path
            val userMsgId = repository.insertMessage(
                MessageEntity(
                    sessionId = sessionId,
                    sender = "user",
                    text = trimmed,
                    imagePath = if (hasImage) imagePath else null
                )
            )

            if (currentUser.value != null) {
                val syncText = when {
                    trimmed.isNotEmpty() && hasImage -> "[Фото] $trimmed"
                    hasImage -> "[Фото]"
                    else -> trimmed
                }
                firestoreSyncRepository.syncMessage(sessionId, userMsgId, "user", syncText)
            }

            // Auto-rename session on the first message from default name
            val currentSession = sessions.value.find { it.id == sessionId }
            if (currentSession != null && currentSession.title == "Новый диалог") {
                val rawTitle = trimmed.ifEmpty { "Фото" }
                val shortTitle = if (rawTitle.length > 25) rawTitle.substring(0, 22) + "..." else rawTitle
                repository.renameSession(sessionId, shortTitle)
                if (currentUser.value != null) {
                    firestoreSyncRepository.syncSession(sessionId, shortTitle, activeModel.value)
                }
            }

            isGenerating.value = true

            val result = repository.sendMessageToGemini(
                sessionId = sessionId,
                modelName = activeModel.value,
                systemInstructionText = systemInstruction.value,
                userMessageText = trimmed,
                imagePath = if (hasImage) imagePath else null
            )

            result.onSuccess { modelReply ->
                if (currentUser.value != null) {
                    firestoreSyncRepository.syncMessage(sessionId, System.currentTimeMillis(), "model", modelReply)
                }
            }

            isGenerating.value = false
        }
    }
}
