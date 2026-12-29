package com.example

import android.app.Activity
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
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
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DrawerValue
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
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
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
import com.example.data.DEFAULT_OPENAI_BASE_URL
import com.example.data.PROVIDER_GEMINI
import com.example.data.PROVIDER_OPENAI_COMPATIBLE
import com.example.ui.components.BottomInputPanel
import com.example.ui.components.ChangeNameDialog
import com.example.ui.components.ChatEmptyState
import com.example.ui.components.ChatMessageItem
import com.example.ui.components.LiquidGlassBackdrop
import com.example.ui.components.OnboardingNameDialog
import com.example.ui.components.TypingIndicator
import com.example.ui.components.frostedGlass
import com.example.ui.components.lensShimmerSweep
import com.example.ui.components.springClickable
import com.example.ui.theme.LocalAppThemeColors
import com.example.ui.theme.MyApplicationTheme
import com.example.ui.theme.ThemeOptionsList
import kotlinx.coroutines.delay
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

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainContentScreen(viewModel: ChatViewModel) {
    val colors = LocalAppThemeColors.current
    val sessions by viewModel.sessions.collectAsState()
    val activeSessionId by viewModel.activeSessionId.collectAsState()
    val messages by viewModel.activeMessages.collectAsState()
    val isGenerating by viewModel.isGenerating.collectAsState()
    val systemInstruction by viewModel.systemInstruction.collectAsState()
    val customProvider by viewModel.customProvider.collectAsState()
    val customModelId by viewModel.customModelId.collectAsState()
    val customBaseUrl by viewModel.customBaseUrl.collectAsState()
    val activeTheme by viewModel.activeTheme.collectAsState()
    val userName by viewModel.userName.collectAsState()
    val geminiApiKey by viewModel.geminiApiKey.collectAsState()
    val openAiApiKey by viewModel.openAiApiKey.collectAsState()
    val webSearchEnabled by viewModel.webSearchEnabled.collectAsState()
    val coroutineScope = rememberCoroutineScope()
    val isWebSearchSupported = customProvider == PROVIDER_GEMINI

    var showNameDialog by remember { mutableStateOf(false) }

    val drawerState = rememberDrawerState(initialValue = DrawerValue.Closed)
    val keyboardController = LocalSoftwareKeyboardController.current
    val focusManager = LocalFocusManager.current

    // Continuous luminous optical backdrop behind the whole screen
    Box(modifier = Modifier.fillMaxSize()) {
        LiquidGlassBackdrop()

        ModalNavigationDrawer(
            drawerState = drawerState,
            scrimColor = colors.background.copy(alpha = 0.42f),
            drawerContent = {
                val drawerShape = RoundedCornerShape(topEnd = 30.dp, bottomEnd = 30.dp)
                ModalDrawerSheet(
                    modifier = Modifier
                        .width(330.dp)
                        .fillMaxHeight()
                        .frostedGlass(
                            shape = drawerShape,
                            colors = colors,
                            baseColor = colors.background.copy(alpha = if (colors.isDark) 0.56f else 0.64f),
                            borderWidth = 1.4.dp,
                            elevation = 24.dp,
                            sheenAlphaMultiplier = 1.2f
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
                        currentInstruction = systemInstruction,
                        onSaveInstruction = { instruction ->
                            viewModel.saveSystemInstruction(instruction)
                        },
                        currentTheme = activeTheme,
                        onSelectTheme = { key ->
                            viewModel.saveTheme(key)
                        },
                        currentProvider = customProvider,
                        currentModelId = customModelId,
                        currentBaseUrl = customBaseUrl,
                        currentGeminiKey = geminiApiKey,
                        currentOpenAiKey = openAiApiKey,
                        onSaveCustomModel = { provider, modelId, baseUrl, geminiKey, openAiKey ->
                            viewModel.saveCustomModelConfig(provider, modelId, baseUrl, geminiKey, openAiKey)
                        }
                    )
                }
            }
        ) {
            Scaffold(
                topBar = {
                    TopAppBar(
                        title = {
                            // Static crystal-lens pill showing "Qito Ai • Пользовательская модель" (no dropdown)
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                modifier = Modifier
                                    .frostedGlass(
                                        shape = RoundedCornerShape(22.dp),
                                        colors = colors,
                                        baseColor = colors.glassBg,
                                        borderWidth = 1.2.dp,
                                        elevation = 12.dp,
                                        sheenAlphaMultiplier = 1.2f
                                    )
                                    .lensShimmerSweep(colors = colors, durationMillis = 4800)
                                    .padding(horizontal = 14.dp, vertical = 9.dp)
                                    .testTag("top_bar_custom_model_pill")
                            ) {
                                Text(
                                    text = "Qito Ai",
                                    color = colors.textPrimary,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 14.5.sp,
                                    maxLines = 1
                                )
                                Text(
                                    text = "•",
                                    color = colors.textSecondary,
                                    fontSize = 13.sp
                                )
                                Text(
                                    text = "Пользовательская модель",
                                    color = colors.primary,
                                    fontSize = 12.5.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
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
                                        contentDescription = "Настройки и модель",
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
                                    .springClickable(pressedScale = 0.91f) { showNameDialog = true },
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
                    AnimatedContent(
                        targetState = messages.isEmpty(),
                        transitionSpec = {
                            (fadeIn(tween(260)) + scaleIn(initialScale = 0.97f)) togetherWith
                                (fadeOut(tween(180)) + scaleOut(targetScale = 0.97f))
                        },
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth(),
                        label = "chat_empty_transition"
                    ) { isEmpty ->
                        if (isEmpty) {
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
                                    ChatMessageItem(
                                        message = message,
                                        modifier = Modifier.animateItem(
                                            fadeInSpec = spring(stiffness = Spring.StiffnessMediumLow),
                                            placementSpec = spring(
                                                dampingRatio = Spring.DampingRatioLowBouncy,
                                                stiffness = Spring.StiffnessMediumLow
                                            )
                                        )
                                    )
                                }
                                if (isGenerating) {
                                    item(key = "typing_indicator_row") {
                                        TypingIndicator(
                                            isSearchingWeb = webSearchEnabled && isWebSearchSupported
                                        )
                                    }
                                }
                            }
                        }
                    }

                    AnimatedVisibility(
                        visible = isGenerating,
                        enter = fadeIn(tween(180)),
                        exit = fadeOut(tween(220))
                    ) {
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
                        isGenerating = isGenerating,
                        webSearchEnabled = webSearchEnabled,
                        isWebSearchSupported = isWebSearchSupported,
                        onToggleWebSearch = { viewModel.toggleWebSearch() }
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
    currentInstruction: String,
    onSaveInstruction: (String) -> Unit,
    currentTheme: String,
    onSelectTheme: (String) -> Unit,
    currentProvider: String,
    currentModelId: String,
    currentBaseUrl: String,
    currentGeminiKey: String,
    currentOpenAiKey: String,
    onSaveCustomModel: (provider: String, modelId: String, baseUrl: String, geminiKey: String, openAiKey: String) -> Unit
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
                    .size(42.dp)
                    .frostedGlass(
                        shape = CircleShape,
                        colors = colors,
                        baseColor = colors.glassBg,
                        borderWidth = 1.1.dp,
                        accentBorderTint = colors.primary.copy(alpha = 0.45f)
                    )
                    .padding(2.dp)
                    .clip(CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Image(
                    painter = painterResource(id = R.drawable.qito_ai_logo),
                    contentDescription = "Логотип Qito Ai",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .fillMaxSize()
                        .clip(CircleShape)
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
                    text = "Пользовательская модель",
                    fontSize = 11.5.sp,
                    color = colors.textSecondary
                )
            }
        }

        // Crystal-lens segmented tabs with sliding spring active pill
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxWidth()
                .frostedGlass(
                    shape = RoundedCornerShape(16.dp),
                    colors = colors,
                    baseColor = colors.inputFill,
                    borderWidth = 1.dp
                )
                .padding(4.dp)
        ) {
            val tabWidth = maxWidth / 2f
            val indicatorOffset by animateDpAsState(
                targetValue = if (isSettingsTabSelected) tabWidth else 0.dp,
                animationSpec = spring(
                    dampingRatio = Spring.DampingRatioLowBouncy,
                    stiffness = Spring.StiffnessMediumLow
                ),
                label = "drawer_tab_indicator"
            )
            Box(
                modifier = Modifier
                    .padding(start = indicatorOffset)
                    .width(tabWidth)
                    .height(42.dp)
                    .frostedGlass(
                        shape = RoundedCornerShape(12.dp),
                        colors = colors,
                        baseColor = colors.activePill,
                        borderWidth = 1.dp,
                        accentBorderTint = colors.primary.copy(alpha = 0.55f)
                    )
            )
            Row(modifier = Modifier.fillMaxWidth()) {
                listOf(false to "Чаты", true to "Настройки").forEach { (isSettings, label) ->
                    val selected = isSettingsTabSelected == isSettings
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .springClickable(pressedScale = 0.95f) {
                                isSettingsTabSelected = isSettings
                            }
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
        }

        Spacer(modifier = Modifier.height(14.dp))

        AnimatedContent(
            targetState = isSettingsTabSelected,
            transitionSpec = {
                if (targetState) {
                    (slideInHorizontally(spring(stiffness = Spring.StiffnessMediumLow)) { it / 3 } + fadeIn(tween(180))) togetherWith
                        (slideOutHorizontally(spring(stiffness = Spring.StiffnessMediumLow)) { -it / 3 } + fadeOut(tween(140)))
                } else {
                    (slideInHorizontally(spring(stiffness = Spring.StiffnessMediumLow)) { -it / 3 } + fadeIn(tween(180))) togetherWith
                        (slideOutHorizontally(spring(stiffness = Spring.StiffnessMediumLow)) { it / 3 } + fadeOut(tween(140)))
                }
            },
            modifier = Modifier.weight(1f),
            label = "drawer_tab_content"
        ) { showSettings ->
            if (!showSettings) {
                Column(modifier = Modifier.fillMaxSize()) {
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
                                        .animateItem(
                                            placementSpec = spring(
                                                dampingRatio = Spring.DampingRatioLowBouncy,
                                                stiffness = Spring.StiffnessMediumLow
                                            )
                                        )
                                        .springClickable(pressedScale = 0.97f) { onSelectSession(session.id) }
                                        .frostedGlass(
                                            shape = RoundedCornerShape(16.dp),
                                            colors = colors,
                                            baseColor = if (isActive) colors.activePill else colors.glassBg.copy(alpha = 0.55f),
                                            borderWidth = if (isActive) 1.2.dp else 0.8.dp,
                                            accentBorderTint = if (isActive) colors.primary.copy(alpha = 0.55f) else null
                                        )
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
                                    IconButton(onClick = { onDeleteSession(session) }) {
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
                var localProvider by remember(currentProvider) { mutableStateOf(currentProvider) }
                var localModelId by remember(currentModelId) { mutableStateOf(currentModelId) }
                var localBaseUrl by remember(currentBaseUrl) { mutableStateOf(currentBaseUrl) }
                var localGeminiKey by remember(currentGeminiKey) { mutableStateOf(currentGeminiKey) }
                var localOpenAiKey by remember(currentOpenAiKey) { mutableStateOf(currentOpenAiKey) }
                var showKey by remember { mutableStateOf(false) }
                var modelSavedFeedback by remember { mutableStateOf(false) }
                var modelValidationError by remember { mutableStateOf<String?>(null) }

                var localInstruction by remember(currentInstruction) { mutableStateOf(currentInstruction) }
                var promptSavedFeedback by remember { mutableStateOf(false) }

                val isOpenAi = localProvider == PROVIDER_OPENAI_COMPATIBLE
                val hasBuildGemini = BuildConfig.GEMINI_API_KEY.isNotBlank() &&
                    BuildConfig.GEMINI_API_KEY != "MY_GEMINI_API_KEY"
                val hasBuildGroq = BuildConfig.GROQ_API_KEY.isNotBlank() &&
                    BuildConfig.GROQ_API_KEY != "MY_GROQ_API_KEY"

                LaunchedEffect(modelSavedFeedback) {
                    if (modelSavedFeedback) {
                        delay(2000)
                        modelSavedFeedback = false
                    }
                }
                LaunchedEffect(promptSavedFeedback) {
                    if (promptSavedFeedback) {
                        delay(1800)
                        promptSavedFeedback = false
                    }
                }

                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState())
                ) {
                    // ===== UNIFIED CUSTOM MODEL CARD =====
                    Text(
                        text = "Пользовательская модель",
                        color = colors.textPrimary,
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Подключите свой API и любой ID модели. Ключи хранятся только на вашем устройстве.",
                        color = colors.textSecondary,
                        fontSize = 11.5.sp,
                        lineHeight = 15.sp
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .frostedGlass(
                                shape = RoundedCornerShape(20.dp),
                                colors = colors,
                                baseColor = colors.glassBg,
                                borderWidth = 1.1.dp,
                                accentBorderTint = colors.primary.copy(alpha = 0.35f)
                            )
                            .padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        // Sliding spring provider selector: Gemini | OpenAI-совм.
                        BoxWithConstraints(
                            modifier = Modifier
                                .fillMaxWidth()
                                .frostedGlass(
                                    shape = RoundedCornerShape(14.dp),
                                    colors = colors,
                                    baseColor = colors.inputFill,
                                    borderWidth = 0.9.dp
                                )
                                .padding(3.dp)
                        ) {
                            val halfWidth = maxWidth / 2f
                            val pillOffset by animateDpAsState(
                                targetValue = if (isOpenAi) halfWidth else 0.dp,
                                animationSpec = spring(
                                    dampingRatio = Spring.DampingRatioLowBouncy,
                                    stiffness = Spring.StiffnessMediumLow
                                ),
                                label = "provider_pill_offset"
                            )
                            Box(
                                modifier = Modifier
                                    .padding(start = pillOffset)
                                    .width(halfWidth)
                                    .height(40.dp)
                                    .frostedGlass(
                                        shape = RoundedCornerShape(11.dp),
                                        colors = colors,
                                        baseColor = colors.activePill,
                                        borderWidth = 1.dp,
                                        accentBorderTint = colors.primary.copy(alpha = 0.55f)
                                    )
                            )
                            Row(modifier = Modifier.fillMaxWidth()) {
                                listOf(
                                    PROVIDER_GEMINI to "Gemini",
                                    PROVIDER_OPENAI_COMPATIBLE to "OpenAI-совм."
                                ).forEach { (key, title) ->
                                    val selected = localProvider == key
                                    Box(
                                        contentAlignment = Alignment.Center,
                                        modifier = Modifier
                                            .weight(1f)
                                            .height(48.dp)
                                            .springClickable(pressedScale = 0.94f) {
                                                localProvider = key
                                                modelValidationError = null
                                            }
                                            .testTag("provider_tab_${key.lowercase()}")
                                    ) {
                                        Text(
                                            text = title,
                                            color = if (selected) colors.primary else colors.textSecondary,
                                            fontWeight = FontWeight.SemiBold,
                                            fontSize = 12.5.sp,
                                            maxLines = 1
                                        )
                                    }
                                }
                            }
                        }

                        // Model ID input
                        Text(
                            text = "ID модели",
                            color = colors.textPrimary,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 12.5.sp
                        )
                        OutlinedTextField(
                            value = localModelId,
                            onValueChange = {
                                localModelId = it
                                modelValidationError = null
                            },
                            placeholder = {
                                Text(
                                    text = if (isOpenAi) "Например: llama-3.3-70b-versatile" else "Например: gemini-2.5-flash",
                                    color = colors.textSecondary.copy(alpha = 0.6f),
                                    fontSize = 12.5.sp
                                )
                            },
                            singleLine = true,
                            textStyle = TextStyle(color = colors.textPrimary, fontSize = 13.sp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("input_custom_model_id"),
                            shape = RoundedCornerShape(14.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedContainerColor = colors.inputFill,
                                unfocusedContainerColor = colors.inputFill,
                                focusedBorderColor = colors.primary,
                                unfocusedBorderColor = colors.glassRimBottom,
                                cursorColor = colors.primary
                            )
                        )

                        // Base URL (animated for OpenAI-compatible providers)
                        AnimatedVisibility(
                            visible = isOpenAi,
                            enter = expandVertically(spring(dampingRatio = Spring.DampingRatioLowBouncy)) + fadeIn(),
                            exit = shrinkVertically() + fadeOut()
                        ) {
                            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                Text(
                                    text = "Base URL (Groq / OpenRouter / DeepSeek)",
                                    color = colors.textPrimary,
                                    fontWeight = FontWeight.SemiBold,
                                    fontSize = 12.sp
                                )
                                OutlinedTextField(
                                    value = localBaseUrl,
                                    onValueChange = {
                                        localBaseUrl = it
                                        modelValidationError = null
                                    },
                                    placeholder = {
                                        Text(
                                            text = DEFAULT_OPENAI_BASE_URL,
                                            color = colors.textSecondary.copy(alpha = 0.6f),
                                            fontSize = 12.sp
                                        )
                                    },
                                    singleLine = true,
                                    textStyle = TextStyle(color = colors.textPrimary, fontSize = 12.5.sp),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("input_custom_base_url"),
                                    shape = RoundedCornerShape(14.dp),
                                    colors = OutlinedTextFieldDefaults.colors(
                                        focusedContainerColor = colors.inputFill,
                                        unfocusedContainerColor = colors.inputFill,
                                        focusedBorderColor = colors.primary,
                                        unfocusedBorderColor = colors.glassRimBottom,
                                        cursorColor = colors.primary
                                    )
                                )
                            }
                        }

                        // API key input for active provider
                        val keyStatus = if (isOpenAi) {
                            when {
                                localOpenAiKey.isNotBlank() -> "Свой ключ"
                                hasBuildGroq -> "Из сборки"
                                else -> "Не указан"
                            }
                        } else {
                            when {
                                localGeminiKey.isNotBlank() -> "Свой ключ"
                                hasBuildGemini -> "Из сборки"
                                else -> "Не указан"
                            }
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = if (isOpenAi) "API-ключ (Bearer)" else "Gemini API-ключ",
                                color = colors.textPrimary,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 12.5.sp
                            )
                            Text(
                                text = keyStatus,
                                color = if (keyStatus == "Не указан") colors.textSecondary else colors.primary,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 11.sp
                            )
                        }
                        OutlinedTextField(
                            value = if (isOpenAi) localOpenAiKey else localGeminiKey,
                            onValueChange = { value ->
                                if (isOpenAi) localOpenAiKey = value else localGeminiKey = value
                            },
                            placeholder = {
                                Text(
                                    text = if (isOpenAi) "Вставьте sk-... / gsk_..." else "Вставьте AIza...",
                                    color = colors.textSecondary.copy(alpha = 0.6f),
                                    fontSize = 12.5.sp
                                )
                            },
                            singleLine = true,
                            visualTransformation = if (showKey) VisualTransformation.None else PasswordVisualTransformation(),
                            trailingIcon = {
                                IconButton(
                                    onClick = { showKey = !showKey },
                                    modifier = Modifier.testTag("toggle_custom_key_visibility")
                                ) {
                                    Icon(
                                        imageVector = if (showKey) Icons.Default.VisibilityOff else Icons.Default.Visibility,
                                        contentDescription = if (showKey) "Скрыть ключ" else "Показать ключ",
                                        tint = colors.textSecondary,
                                        modifier = Modifier.size(19.dp)
                                    )
                                }
                            },
                            textStyle = TextStyle(color = colors.textPrimary, fontSize = 13.sp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("input_custom_api_key"),
                            shape = RoundedCornerShape(14.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedContainerColor = colors.inputFill,
                                unfocusedContainerColor = colors.inputFill,
                                focusedBorderColor = colors.primary,
                                unfocusedBorderColor = colors.glassRimBottom,
                                cursorColor = colors.primary
                            )
                        )

                        AnimatedVisibility(visible = modelValidationError != null) {
                            Text(
                                text = modelValidationError.orEmpty(),
                                color = colors.errorBorder,
                                fontSize = 11.5.sp,
                                fontWeight = FontWeight.Medium
                            )
                        }

                        Button(
                            onClick = {
                                val urlToCheck = localBaseUrl.trim().ifBlank { DEFAULT_OPENAI_BASE_URL }
                                if (isOpenAi) {
                                    val lower = urlToCheck.lowercase()
                                    if (!lower.startsWith("https://") && !lower.startsWith("http://")) {
                                        modelValidationError = "Base URL должен начинаться с https:// или http://"
                                        return@Button
                                    }
                                }
                                modelValidationError = null
                                onSaveCustomModel(
                                    localProvider,
                                    localModelId,
                                    urlToCheck,
                                    localGeminiKey,
                                    localOpenAiKey
                                )
                                modelSavedFeedback = true
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .testTag("btn_save_custom_model"),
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
                                text = if (modelSavedFeedback) "Модель сохранена" else "Сохранить модель",
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(18.dp))

                    // ===== THEME OPTIONS =====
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
                                .springClickable(pressedScale = 0.96f) { onSelectTheme(option.key) }
                                .frostedGlass(
                                    shape = RoundedCornerShape(18.dp),
                                    colors = colors,
                                    baseColor = if (isThemeSelected) colors.activePill else colors.glassBg,
                                    borderWidth = if (isThemeSelected) 1.5.dp else 1.dp,
                                    accentBorderTint = if (isThemeSelected) colors.primary else null
                                )
                                .padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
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

                    // ===== SYSTEM PROMPT =====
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
                                    .springClickable(pressedScale = 0.94f) { localInstruction = prompt }
                                    .frostedGlass(
                                        shape = RoundedCornerShape(12.dp),
                                        colors = colors,
                                        baseColor = colors.inputFill,
                                        borderWidth = 0.8.dp
                                    )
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
                            .height(110.dp),
                        shape = RoundedCornerShape(16.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedContainerColor = colors.inputFill,
                            unfocusedContainerColor = colors.inputFill,
                            focusedBorderColor = colors.primary,
                            unfocusedBorderColor = colors.glassRimBottom,
                            cursorColor = colors.primary
                        )
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    Button(
                        onClick = {
                            onSaveInstruction(localInstruction)
                            promptSavedFeedback = true
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("btn_save_system_prompt"),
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
                            text = if (promptSavedFeedback) "Промпт применён" else "Применить промпт",
                            fontWeight = FontWeight.Bold
                        )
                    }

                    Spacer(modifier = Modifier.height(16.dp))
                }
            }
        }
    }
}
