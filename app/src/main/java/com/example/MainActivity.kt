package com.example

import android.app.Activity
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.FormatListBulleted
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Done
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.ModalDrawerSheet
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.rememberDrawerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.view.WindowCompat
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.data.ChatSessionEntity
import com.example.data.ChatViewModel
import com.example.ui.components.BottomInputPanel
import com.example.ui.components.ChangeNameDialog
import com.example.ui.components.ChatEmptyState
import com.example.ui.components.ChatMessageItem
import com.example.ui.components.LiquidGlassBackdrop
import com.example.ui.components.OnboardingNameDialog
import com.example.ui.components.TypingIndicator
import com.example.ui.components.frostedGlass
import com.example.ui.theme.LocalAppThemeColors
import com.example.ui.theme.MyApplicationTheme
import com.example.ui.theme.ThemeOptionsList
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val viewModel: ChatViewModel = viewModel()
            val activeTheme by viewModel.activeTheme.collectAsState()
            MyApplicationTheme(themeKey = activeTheme) {
                val colors = LocalAppThemeColors.current
                val view = LocalView.current
                if (!view.isInEditMode) {
                    SideEffect {
                        val window = (view.context as? Activity)?.window ?: return@SideEffect
                        val controller = WindowCompat.getInsetsController(window, view)
                        controller.isAppearanceLightStatusBars = !colors.isDark
                        controller.isAppearanceLightNavigationBars = !colors.isDark
                    }
                }
                MainContentScreen(viewModel)
            }
        }
    }
}

private data class ModelChoice(
    val key: String,
    val title: String,
    val badge: String
)

private val AvailableModels = listOf(
    ModelChoice("gemini-4-carbon", "Gemini 4.0 Carbon", "Старшая • текст и фото"),
    ModelChoice("gemini-4-hydrogen", "Gemini 4.0 Hydrogen", "Рекомендуемый • текст и фото"),
    ModelChoice("gemini-3.8-flash", "Gemini 3.8 Flash", "Младшая • текст и фото"),
    ModelChoice("gemini-3.5-flash-lite", "Gemini 3.5 Flash-Lite", "Самая быстрая • фото"),
    ModelChoice("openai/gpt-oss-120b", "Groq: GPT-OSS 120B", "Groq API (нужен ключ)"),
    ModelChoice("qwen/qwen3.8-27b", "Groq: Qwen 3.8 27B", "Groq API (нужен ключ)"),
    ModelChoice("chatgpt", "ChatGPT", "Стиль OpenAI • фото"),
    ModelChoice("alisa-ai", "Алиса ИИ", "Стиль Yandex • фото")
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainContentScreen(viewModel: ChatViewModel) {
    val colors = LocalAppThemeColors.current
    val sessions by viewModel.sessions.collectAsState()
    val activeSessionId by viewModel.activeSessionId.collectAsState()
    val messages by viewModel.activeMessages.collectAsState()
    val isGenerating by viewModel.isGenerating.collectAsState()
    val systemInstruction by viewModel.systemInstruction.collectAsState()
    val activeModel by viewModel.activeModel.collectAsState()
    val activeTheme by viewModel.activeTheme.collectAsState()
    val userName by viewModel.userName.collectAsState()
    val geminiApiKey by viewModel.geminiApiKey.collectAsState()
    val groqApiKey by viewModel.groqApiKey.collectAsState()
    val coroutineScope = rememberCoroutineScope()

    var showNameDialog by remember { mutableStateOf(false) }
    var showModelMenu by remember { mutableStateOf(false) }

    val drawerState = rememberDrawerState(initialValue = DrawerValue.Closed)
    val keyboardController = LocalSoftwareKeyboardController.current
    val focusManager = LocalFocusManager.current

    // Continuous atmospheric frosted-glass canvas behind the whole screen
    Box(modifier = Modifier.fillMaxSize()) {
        LiquidGlassBackdrop()

        ModalNavigationDrawer(
            drawerState = drawerState,
            scrimColor = colors.background.copy(alpha = 0.52f),
            drawerContent = {
                val drawerShape = RoundedCornerShape(topEnd = 28.dp, bottomEnd = 28.dp)
                ModalDrawerSheet(
                    modifier = Modifier
                        .width(326.dp)
                        .fillMaxHeight()
                        .frostedGlass(
                            shape = drawerShape,
                            colors = colors,
                            baseColor = colors.background.copy(alpha = if (colors.isDark) 0.88f else 0.90f),
                            borderWidth = 1.2.dp,
                            elevation = 24.dp
                        ),
                    drawerContainerColor = Color.Transparent,
                    drawerShape = drawerShape
                ) {
                    DrawerPanelContent(
                        sessions = sessions,
                        activeSessionId = activeSessionId,
                        onSelectSession = { id ->
                            viewModel.selectSession(id)
                            coroutineScope.launch { drawerState.close() }
                        },
                        onDeleteSession = { session ->
                            viewModel.deleteSession(session)
                        },
                        onCreateSession = {
                            viewModel.createNewSession("Новый диалог")
                            coroutineScope.launch { drawerState.close() }
                        },
                        currentModel = activeModel,
                        currentInstruction = systemInstruction,
                        onSaveSettings = { instruction, model ->
                            viewModel.saveSettings(instruction, model)
                        },
                        currentTheme = activeTheme,
                        onSelectTheme = { key ->
                            viewModel.saveTheme(key)
                        },
                        currentGeminiKey = geminiApiKey,
                        currentGroqKey = groqApiKey,
                        onSaveApiKeys = { geminiKey, groqKey ->
                            viewModel.saveApiKeys(geminiKey, groqKey)
                        }
                    )
                }
            }
        ) {
            Scaffold(
                topBar = {
                    TopAppBar(
                        title = {
                            Box {
                                val shortModelDisplay = when (activeModel) {
                                    "gemini-4-carbon" -> "Carbon 4.0"
                                    "gemini-4-hydrogen" -> "Hydrogen 4.0"
                                    "gemini-3.8-flash" -> "Flash 3.8"
                                    "gemini-3.5-flash-lite" -> "Lite 3.5"
                                    "openai/gpt-oss-120b" -> "GPT-OSS"
                                    "qwen/qwen3.8-27b" -> "Qwen 3.8"
                                    "chatgpt" -> "ChatGPT"
                                    "alisa-ai" -> "Алиса ИИ"
                                    else -> "Hydrogen 4.0"
                                }
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier
                                        .minimumInteractiveComponentSize()
                                        .frostedGlass(
                                            shape = RoundedCornerShape(22.dp),
                                            colors = colors,
                                            baseColor = colors.glassBg,
                                            borderWidth = 1.dp,
                                            elevation = 10.dp
                                        )
                                        .clickable { showModelMenu = true }
                                        .padding(horizontal = 14.dp, vertical = 8.dp),
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Text(
                                        text = "Qito Ai",
                                        color = colors.textPrimary,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 15.sp,
                                        maxLines = 1
                                    )
                                    Text(
                                        text = shortModelDisplay,
                                        color = colors.primary,
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Icon(
                                        imageVector = Icons.Default.KeyboardArrowDown,
                                        contentDescription = "Выбрать модель",
                                        tint = colors.textSecondary,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }

                                DropdownMenu(
                                    expanded = showModelMenu,
                                    onDismissRequest = { showModelMenu = false },
                                    containerColor = colors.surface.copy(alpha = 0.96f),
                                    shape = RoundedCornerShape(20.dp),
                                    border = BorderStroke(1.dp, colors.glassRimTop)
                                ) {
                                    AvailableModels.forEach { choice ->
                                        val isSelected = activeModel == choice.key
                                        DropdownMenuItem(
                                            text = {
                                                Column {
                                                    Text(
                                                        text = choice.title,
                                                        color = if (isSelected) colors.primary else colors.textPrimary,
                                                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                                        fontSize = 14.sp
                                                    )
                                                    Text(
                                                        text = choice.badge,
                                                        color = colors.textSecondary,
                                                        fontSize = 11.5.sp
                                                    )
                                                }
                                            },
                                            onClick = {
                                                viewModel.saveSettings(systemInstruction, choice.key)
                                                showModelMenu = false
                                            }
                                        )
                                    }
                                }
                            }
                        },
                        navigationIcon = {
                            Box(
                                modifier = Modifier
                                    .padding(start = 8.dp)
                                    .frostedGlass(
                                        shape = CircleShape,
                                        colors = colors,
                                        baseColor = colors.glassBg,
                                        borderWidth = 1.dp,
                                        elevation = 8.dp
                                    )
                            ) {
                                IconButton(
                                    onClick = {
                                        coroutineScope.launch {
                                            if (drawerState.isClosed) drawerState.open() else drawerState.close()
                                        }
                                    },
                                    modifier = Modifier.testTag("menu_settings_button")
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Settings,
                                        contentDescription = "Настройки и Промпты",
                                        tint = colors.textPrimary,
                                        modifier = Modifier.size(21.dp)
                                    )
                                }
                            }
                        },
                        colors = TopAppBarDefaults.topAppBarColors(
                            containerColor = Color.Transparent,
                            titleContentColor = colors.textPrimary
                        ),
                        actions = {
                            Box(
                                modifier = Modifier
                                    .padding(end = 8.dp)
                                    .minimumInteractiveComponentSize()
                                    .clickable { showNameDialog = true },
                                contentAlignment = Alignment.Center
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(38.dp)
                                        .frostedGlass(
                                            shape = CircleShape,
                                            colors = colors,
                                            baseColor = colors.glassBg,
                                            borderWidth = 1.2.dp,
                                            elevation = 8.dp,
                                            accentBorderTint = colors.primary.copy(alpha = 0.45f)
                                        ),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .matchParentSize()
                                            .background(
                                                Brush.linearGradient(
                                                    colors = listOf(
                                                        colors.primary.copy(alpha = 0.35f),
                                                        colors.secondary.copy(alpha = 0.25f)
                                                    )
                                                )
                                            )
                                    )
                                    if (userName.trim().isNotEmpty()) {
                                        Text(
                                            text = userName.trim().take(1).uppercase(),
                                            color = colors.textPrimary,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 15.sp
                                        )
                                    } else {
                                        Icon(
                                            imageVector = Icons.Default.Person,
                                            contentDescription = "Личный Профиль",
                                            tint = colors.textPrimary,
                                            modifier = Modifier.size(19.dp)
                                        )
                                    }
                                }
                            }
                        }
                    )
                },
                containerColor = Color.Transparent,
                contentWindowInsets = WindowInsets.safeDrawing,
                modifier = Modifier.fillMaxSize()
            ) { innerPadding ->
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                ) {
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth()
                    ) {
                        if (messages.isEmpty()) {
                            ChatEmptyState(
                                userName = userName,
                                onPromptClicked = { promptText ->
                                    viewModel.sendMessage(promptText)
                                }
                            )
                        } else {
                            val lazyListState = rememberLazyListState()

                            LaunchedEffect(messages.size, isGenerating) {
                                val target = messages.size + if (isGenerating) 1 else 0
                                if (target > 0) {
                                    lazyListState.animateScrollToItem(target - 1)
                                }
                            }

                            LazyColumn(
                                state = lazyListState,
                                modifier = Modifier.fillMaxSize(),
                                contentPadding = PaddingValues(horizontal = 14.dp, vertical = 12.dp),
                                verticalArrangement = Arrangement.spacedBy(16.dp)
                            ) {
                                items(messages, key = { it.id }) { message ->
                                    ChatMessageItem(message = message)
                                }
                                if (isGenerating) {
                                    item {
                                        TypingIndicator()
                                    }
                                }
                            }
                        }
                    }

                    if (isGenerating) {
                        LinearProgressIndicator(
                            color = colors.primary,
                            trackColor = colors.secondary.copy(alpha = 0.14f),
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 24.dp, vertical = 2.dp)
                                .height(3.dp)
                                .clip(RoundedCornerShape(4.dp))
                        )
                    }

                    BottomInputPanel(
                        onSendMessage = { text, imagePath ->
                            viewModel.sendMessage(text, imagePath)
                            keyboardController?.hide()
                            focusManager.clearFocus()
                        },
                        onImportPhoto = { uri ->
                            viewModel.importPickedPhoto(uri)
                        },
                        isGenerating = isGenerating
                    )
                }
            }
        }
    }

    if (userName.trim().isEmpty()) {
        OnboardingNameDialog(
            currentName = "",
            onSave = { newName ->
                viewModel.saveUserName(newName)
            }
        )
    } else if (showNameDialog) {
        ChangeNameDialog(
            currentName = userName,
            onDismiss = { showNameDialog = false },
            onSave = { newName ->
                viewModel.saveUserName(newName)
            }
        )
    }
}

@Composable
fun DrawerPanelContent(
    sessions: List<ChatSessionEntity>,
    activeSessionId: Long?,
    onSelectSession: (Long) -> Unit,
    onDeleteSession: (ChatSessionEntity) -> Unit,
    onCreateSession: () -> Unit,
    currentModel: String,
    currentInstruction: String,
    onSaveSettings: (String, String) -> Unit,
    currentTheme: String,
    onSelectTheme: (String) -> Unit,
    currentGeminiKey: String,
    currentGroqKey: String,
    onSaveApiKeys: (String, String) -> Unit
) {
    val colors = LocalAppThemeColors.current
    var isSettingsTabSelected by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding()
            .navigationBarsPadding()
            .padding(horizontal = 16.dp, vertical = 14.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            modifier = Modifier.padding(bottom = 16.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(38.dp)
                    .frostedGlass(
                        shape = CircleShape,
                        colors = colors,
                        baseColor = colors.glassBg,
                        accentBorderTint = colors.primary.copy(alpha = 0.4f)
                    ),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "Qito",
                    color = colors.textPrimary,
                    fontWeight = FontWeight.Black,
                    fontSize = 11.sp
                )
            }
            Column {
                Text(
                    text = "Qito Ai",
                    fontWeight = FontWeight.Bold,
                    fontSize = 20.sp,
                    color = colors.textPrimary
                )
                Text(
                    text = "Матовое жидкое стекло",
                    fontSize = 11.5.sp,
                    color = colors.textSecondary
                )
            }
        }

        // Frosted segmented tabs
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .frostedGlass(
                    shape = RoundedCornerShape(16.dp),
                    colors = colors,
                    baseColor = colors.inputFill,
                    borderWidth = 1.dp
                )
                .padding(4.dp),
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            listOf(false to "Чаты", true to "Настройки").forEach { (isSettings, label) ->
                val selected = isSettingsTabSelected == isSettings
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .weight(1f)
                        .minimumInteractiveComponentSize()
                        .clip(RoundedCornerShape(12.dp))
                        .background(if (selected) colors.activePill else Color.Transparent)
                        .border(
                            width = if (selected) 1.dp else 0.dp,
                            color = if (selected) colors.primary.copy(alpha = 0.4f) else Color.Transparent,
                            shape = RoundedCornerShape(12.dp)
                        )
                        .clickable { isSettingsTabSelected = isSettings }
                        .padding(vertical = 10.dp)
                ) {
                    Text(
                        text = label,
                        color = if (selected) colors.primary else colors.textSecondary,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 14.sp
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        if (!isSettingsTabSelected) {
            Column(modifier = Modifier.weight(1f)) {
                Button(
                    onClick = onCreateSession,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = colors.primary,
                        contentColor = colors.onPrimary
                    ),
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("btn_create_chat")
                ) {
                    Icon(
                        imageVector = Icons.Default.Add,
                        contentDescription = null,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Новый чат",
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp
                    )
                }

                Spacer(modifier = Modifier.height(14.dp))

                if (sessions.isEmpty()) {
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "История диалогов пуста.\nНачните общение!",
                            color = colors.textSecondary.copy(alpha = 0.7f),
                            textAlign = TextAlign.Center,
                            fontSize = 14.sp
                        )
                    }
                } else {
                    LazyColumn(
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.fillMaxSize()
                    ) {
                        items(sessions, key = { it.id }) { session ->
                            val isActive = session.id == activeSessionId
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .frostedGlass(
                                        shape = RoundedCornerShape(16.dp),
                                        colors = colors,
                                        baseColor = if (isActive) colors.activePill else colors.glassBg.copy(alpha = 0.45f),
                                        borderWidth = if (isActive) 1.dp else 0.75.dp,
                                        accentBorderTint = if (isActive) colors.primary.copy(alpha = 0.45f) else null
                                    )
                                    .clickable { onSelectSession(session.id) }
                                    .padding(start = 12.dp, top = 4.dp, bottom = 4.dp, end = 2.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Filled.FormatListBulleted,
                                    contentDescription = null,
                                    tint = if (isActive) colors.primary else colors.textSecondary,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(10.dp))
                                Text(
                                    text = session.title,
                                    color = if (isActive) colors.textPrimary else colors.textPrimary.copy(alpha = 0.85f),
                                    fontWeight = if (isActive) FontWeight.SemiBold else FontWeight.Normal,
                                    fontSize = 14.sp,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.weight(1f)
                                )
                                IconButton(
                                    onClick = { onDeleteSession(session) }
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Delete,
                                        contentDescription = "Удалить чат",
                                        tint = colors.textSecondary.copy(alpha = 0.7f),
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        } else {
            var localInstruction by remember(currentInstruction) { mutableStateOf(currentInstruction) }

            Column(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
            ) {
                Text(
                    text = "Тема оформления",
                    color = colors.textPrimary,
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp
                )
                Spacer(modifier = Modifier.height(10.dp))

                ThemeOptionsList.forEach { option ->
                    val isThemeSelected = currentTheme == option.key
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 10.dp)
                            .frostedGlass(
                                shape = RoundedCornerShape(18.dp),
                                colors = colors,
                                baseColor = if (isThemeSelected) colors.activePill else colors.glassBg,
                                borderWidth = if (isThemeSelected) 1.5.dp else 1.dp,
                                accentBorderTint = if (isThemeSelected) colors.primary else null
                            )
                            .clickable { onSelectTheme(option.key) }
                            .padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        // Mini frosted glass theme preview swatch
                        Box(
                            modifier = Modifier
                                .size(width = 46.dp, height = 46.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .background(option.colors.background)
                                .border(1.dp, option.colors.glassRimTop, RoundedCornerShape(14.dp)),
                            contentAlignment = Alignment.Center
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(28.dp)
                                    .clip(CircleShape)
                                    .background(
                                        Brush.linearGradient(
                                            colors = listOf(option.colors.orbA, option.colors.orbB)
                                        )
                                    )
                            )
                            Box(
                                modifier = Modifier
                                    .size(22.dp)
                                    .frostedGlass(
                                        shape = RoundedCornerShape(7.dp),
                                        colors = option.colors,
                                        baseColor = option.colors.glassBg,
                                        borderWidth = 0.8.dp
                                    )
                            )
                        }

                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = option.name,
                                color = if (isThemeSelected) colors.primary else colors.textPrimary,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = option.description,
                                color = colors.textSecondary,
                                fontSize = 11.5.sp,
                                lineHeight = 15.sp
                            )
                        }

                        if (isThemeSelected) {
                            Icon(
                                imageVector = Icons.Default.Done,
                                contentDescription = "Выбрано",
                                tint = colors.primary,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                Text(
                    text = "Системный промпт (роль ИИ)",
                    color = colors.textPrimary,
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp
                )
                Spacer(modifier = Modifier.height(8.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    val presets = listOf(
                        "Обычный" to "Ты ИИ-ассистент Qito Ai, умный и отзывчивый собеседник. Отвечай подробно, понятно и по делу на русском языке.",
                        "Кодер" to "Ты опытный программист. Пиши качественный, понятный код с короткими структурированными комментариями.",
                        "Учитель" to "Ты терпеливый преподаватель. Объясняй решения задач и темы пошагово и простыми словами."
                    )
                    presets.forEach { (name, prompt) ->
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier
                                .weight(1f)
                                .minimumInteractiveComponentSize()
                                .frostedGlass(
                                    shape = RoundedCornerShape(12.dp),
                                    colors = colors,
                                    baseColor = colors.inputFill,
                                    borderWidth = 0.8.dp
                                )
                                .clickable { localInstruction = prompt }
                                .padding(horizontal = 6.dp, vertical = 10.dp)
                        ) {
                            Text(
                                text = name,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Medium,
                                color = colors.textPrimary,
                                maxLines = 1
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                OutlinedTextField(
                    value = localInstruction,
                    onValueChange = { localInstruction = it },
                    textStyle = TextStyle(color = colors.textPrimary, fontSize = 13.sp, lineHeight = 18.sp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(116.dp),
                    shape = RoundedCornerShape(16.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = colors.inputFill,
                        unfocusedContainerColor = colors.inputFill,
                        focusedBorderColor = colors.primary,
                        unfocusedBorderColor = colors.glassRimBottom,
                        cursorColor = colors.primary
                    )
                )

                Spacer(modifier = Modifier.height(14.dp))

                Button(
                    onClick = {
                        onSaveSettings(localInstruction, currentModel)
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = colors.primary,
                        contentColor = colors.onPrimary
                    ),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Done,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "Применить промпт",
                        fontWeight = FontWeight.Bold
                    )
                }

                Spacer(modifier = Modifier.height(20.dp))

                var localGeminiKey by remember(currentGeminiKey) { mutableStateOf(currentGeminiKey) }
                var localGroqKey by remember(currentGroqKey) { mutableStateOf(currentGroqKey) }
                var showGeminiKey by remember { mutableStateOf(false) }
                var showGroqKey by remember { mutableStateOf(false) }
                var apiKeysSavedFeedback by remember { mutableStateOf(false) }

                val hasBuildGemini = BuildConfig.GEMINI_API_KEY.isNotBlank() &&
                    BuildConfig.GEMINI_API_KEY != "MY_GEMINI_API_KEY"
                val hasBuildGroq = BuildConfig.GROQ_API_KEY.isNotBlank() &&
                    BuildConfig.GROQ_API_KEY != "MY_GROQ_API_KEY"

                LaunchedEffect(apiKeysSavedFeedback) {
                    if (apiKeysSavedFeedback) {
                        kotlinx.coroutines.delay(2000)
                        apiKeysSavedFeedback = false
                    }
                }

                Text(
                    text = "API-ключи (локально)",
                    color = colors.textPrimary,
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "Хранятся только на вашем устройстве. Не вшиваются в APK.",
                    color = colors.textSecondary,
                    fontSize = 11.5.sp,
                    lineHeight = 15.sp
                )

                Spacer(modifier = Modifier.height(10.dp))

                val geminiStatus = when {
                    currentGeminiKey.isNotBlank() -> "Свой ключ"
                    hasBuildGemini -> "Из сборки"
                    else -> "Не указан"
                }
                val groqStatus = when {
                    currentGroqKey.isNotBlank() -> "Свой ключ"
                    hasBuildGroq -> "Из сборки"
                    else -> "Не указан"
                }

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .frostedGlass(
                            shape = RoundedCornerShape(18.dp),
                            colors = colors,
                            baseColor = colors.glassBg,
                            borderWidth = 1.dp
                        )
                        .padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Gemini API Key",
                            color = colors.textPrimary,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 13.sp
                        )
                        Text(
                            text = geminiStatus,
                            color = if (geminiStatus == "Не указан") colors.textSecondary else colors.primary,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 11.sp
                        )
                    }
                    OutlinedTextField(
                        value = localGeminiKey,
                        onValueChange = { localGeminiKey = it },
                        placeholder = {
                            Text(
                                text = "Вставьте AIza...",
                                color = colors.textSecondary.copy(alpha = 0.6f),
                                fontSize = 13.sp
                            )
                        },
                        singleLine = true,
                        visualTransformation = if (showGeminiKey) VisualTransformation.None else PasswordVisualTransformation(),
                        trailingIcon = {
                            IconButton(
                                onClick = { showGeminiKey = !showGeminiKey },
                                modifier = Modifier.testTag("toggle_gemini_key_visibility")
                            ) {
                                Icon(
                                    imageVector = if (showGeminiKey) Icons.Default.VisibilityOff else Icons.Default.Visibility,
                                    contentDescription = if (showGeminiKey) "Скрыть ключ Gemini" else "Показать ключ Gemini",
                                    tint = colors.textSecondary,
                                    modifier = Modifier.size(19.dp)
                                )
                            }
                        },
                        textStyle = TextStyle(color = colors.textPrimary, fontSize = 13.sp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("input_gemini_api_key"),
                        shape = RoundedCornerShape(14.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedContainerColor = colors.inputFill,
                            unfocusedContainerColor = colors.inputFill,
                            focusedBorderColor = colors.primary,
                            unfocusedBorderColor = colors.glassRimBottom,
                            cursorColor = colors.primary
                        )
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Groq API Key (опционально)",
                            color = colors.textPrimary,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 13.sp
                        )
                        Text(
                            text = groqStatus,
                            color = if (groqStatus == "Не указан") colors.textSecondary else colors.primary,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 11.sp
                        )
                    }
                    OutlinedTextField(
                        value = localGroqKey,
                        onValueChange = { localGroqKey = it },
                        placeholder = {
                            Text(
                                text = "Вставьте gsk_...",
                                color = colors.textSecondary.copy(alpha = 0.6f),
                                fontSize = 13.sp
                            )
                        },
                        singleLine = true,
                        visualTransformation = if (showGroqKey) VisualTransformation.None else PasswordVisualTransformation(),
                        trailingIcon = {
                            IconButton(
                                onClick = { showGroqKey = !showGroqKey },
                                modifier = Modifier.testTag("toggle_groq_key_visibility")
                            ) {
                                Icon(
                                    imageVector = if (showGroqKey) Icons.Default.VisibilityOff else Icons.Default.Visibility,
                                    contentDescription = if (showGroqKey) "Скрыть ключ Groq" else "Показать ключ Groq",
                                    tint = colors.textSecondary,
                                    modifier = Modifier.size(19.dp)
                                )
                            }
                        },
                        textStyle = TextStyle(color = colors.textPrimary, fontSize = 13.sp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("input_groq_api_key"),
                        shape = RoundedCornerShape(14.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedContainerColor = colors.inputFill,
                            unfocusedContainerColor = colors.inputFill,
                            focusedBorderColor = colors.primary,
                            unfocusedBorderColor = colors.glassRimBottom,
                            cursorColor = colors.primary
                        )
                    )

                    Button(
                        onClick = {
                            onSaveApiKeys(localGeminiKey, localGroqKey)
                            apiKeysSavedFeedback = true
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("btn_save_api_keys"),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = colors.primary,
                            contentColor = colors.onPrimary
                        ),
                        shape = RoundedCornerShape(14.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Done,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = if (apiKeysSavedFeedback) "Ключи сохранены" else "Сохранить ключи",
                            fontWeight = FontWeight.Bold
                        )
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))
            }
        }
    }
}
