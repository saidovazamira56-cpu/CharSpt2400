package com.example.ui.components

import android.graphics.Bitmap
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutLinearInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.LinearOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.StartOffset
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.keyframes
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.BrokenImage
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.PhotoLibrary
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.State
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.data.MessageEntity
import com.example.ui.theme.LocalAppThemeColors
import com.example.util.ImageAttachmentHelper
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun ChatEmptyState(
    userName: String,
    onPromptClicked: (String) -> Unit
) {
    val colors = LocalAppThemeColors.current
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 24.dp, vertical = 16.dp)
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Frosted liquid glass Spt emblem
        Box(
            modifier = Modifier
                .size(92.dp)
                .frostedGlass(
                    shape = CircleShape,
                    colors = colors,
                    baseColor = colors.glassBg,
                    borderWidth = 1.4.dp,
                    elevation = 16.dp,
                    sheenAlphaMultiplier = 1.25f,
                    accentBorderTint = colors.primary.copy(alpha = 0.45f)
                ),
            contentAlignment = Alignment.Center
        ) {
            Box(
                modifier = Modifier
                    .matchParentSize()
                    .background(
                        Brush.radialGradient(
                            colors = listOf(
                                colors.primary.copy(alpha = 0.22f),
                                colors.secondary.copy(alpha = 0.08f),
                                Color.Transparent
                            )
                        )
                    )
            )
            Text(
                text = "Spt",
                color = colors.textPrimary,
                fontWeight = FontWeight.Black,
                fontSize = 30.sp,
                fontFamily = FontFamily.SansSerif,
                letterSpacing = (-0.8).sp
            )
        }

        Spacer(modifier = Modifier.height(26.dp))

        val displayName = userName.trim()
        val greetingText = if (displayName.isNotEmpty()) "Привет, $displayName!" else "Привет!"

        Text(
            text = greetingText,
            color = colors.textPrimary,
            fontWeight = FontWeight.Bold,
            fontSize = 27.sp,
            textAlign = TextAlign.Center,
            letterSpacing = (-0.4).sp
        )

        Spacer(modifier = Modifier.height(6.dp))

        Text(
            text = "Задай вопрос или прикрепи фото",
            color = colors.textSecondary,
            fontWeight = FontWeight.Medium,
            fontSize = 15.sp,
            textAlign = TextAlign.Center
        )

        Spacer(modifier = Modifier.height(30.dp))

        val promptSuggestions = listOf(
            "📐" to "Помоги решить математику",
            "📚" to "Помоги с дзшкой",
            "💻" to "Помоги создать скрипт/код",
            "💡" to "Объясни сложную тему простыми словами"
        )

        Column(
            verticalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 520.dp)
        ) {
            promptSuggestions.forEach { (emoji, promptText) ->
                val shape = RoundedCornerShape(20.dp)
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .frostedGlass(
                            shape = shape,
                            colors = colors,
                            baseColor = colors.glassBg,
                            borderWidth = 1.dp,
                            elevation = 8.dp
                        )
                        .clickable { onPromptClicked(promptText) }
                        .padding(horizontal = 16.dp, vertical = 14.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(38.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(colors.primary.copy(alpha = 0.14f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(text = emoji, fontSize = 18.sp)
                    }
                    Text(
                        text = promptText,
                        color = colors.textPrimary,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Medium,
                        modifier = Modifier.weight(1f)
                    )
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                        contentDescription = null,
                        tint = colors.primary,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
        }
    }
}

@Composable
fun ChatMessageItem(message: MessageEntity) {
    val colors = LocalAppThemeColors.current
    val isUser = message.sender == "user"
    val isError = message.sender == "error"
    var showFullImage by remember(message.imagePath) { mutableStateOf(false) }

    val loadedBitmap by produceState<Bitmap?>(initialValue = null, message.imagePath) {
        value = if (!message.imagePath.isNullOrBlank()) {
            withContext(Dispatchers.IO) {
                ImageAttachmentHelper.loadBitmap(message.imagePath, maxDimension = 900)
            }
        } else {
            null
        }
    }

    val alignment = if (isUser) Alignment.End else Alignment.Start
    val bubbleShape = RoundedCornerShape(
        topStart = 20.dp,
        topEnd = 20.dp,
        bottomStart = if (isUser) 20.dp else 6.dp,
        bottomEnd = if (isUser) 6.dp else 20.dp
    )

    val bubbleBase = when {
        isUser -> colors.userBubbleBg
        isError -> colors.errorBg
        else -> colors.glassBg
    }
    val accentBorder = when {
        isUser -> colors.userBubbleBorder
        isError -> colors.errorBorder
        else -> null
    }

    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = alignment
    ) {
        Text(
            text = when {
                isUser -> "Вы"
                isError -> "ChatSptAi • Ошибка"
                else -> "ChatSptAi"
            },
            color = when {
                isUser -> colors.secondary
                isError -> colors.errorBorder
                else -> colors.primary
            },
            fontWeight = FontWeight.SemiBold,
            fontSize = 12.sp,
            modifier = Modifier.padding(bottom = 4.dp, start = 10.dp, end = 10.dp)
        )

        Box(
            modifier = Modifier
                .widthIn(max = 310.dp)
                .frostedGlass(
                    shape = bubbleShape,
                    colors = colors,
                    baseColor = bubbleBase,
                    borderWidth = 1.dp,
                    elevation = if (isError) 2.dp else 8.dp,
                    accentBorderTint = accentBorder
                )
                .padding(12.dp)
        ) {
            Column {
                if (!message.imagePath.isNullOrBlank()) {
                    val imgShape = RoundedCornerShape(14.dp)
                    val bitmap = loadedBitmap
                    if (bitmap != null) {
                        Image(
                            bitmap = bitmap.asImageBitmap(),
                            contentDescription = "Прикреплённое фото",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 120.dp, max = 230.dp)
                                .clip(imgShape)
                                .border(1.dp, colors.glassRimTop, imgShape)
                                .clickable { showFullImage = true }
                                .testTag("message_image_thumbnail")
                        )
                    } else {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(imgShape)
                                .background(colors.inputFill)
                                .padding(horizontal = 12.dp, vertical = 14.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.BrokenImage,
                                contentDescription = null,
                                tint = colors.textSecondary,
                                modifier = Modifier.size(18.dp)
                            )
                            Text(
                                text = "Фото загружается или недоступно",
                                color = colors.textSecondary,
                                fontSize = 12.sp
                            )
                        }
                    }

                    if (message.text.isNotBlank()) {
                        Spacer(modifier = Modifier.height(8.dp))
                    }
                }

                if (message.text.isNotBlank()) {
                    val textParts = message.text.split("```")
                    textParts.forEachIndexed { index, part ->
                        val isCodeBlock = index % 2 != 0
                        if (isCodeBlock) {
                            val codeShape = RoundedCornerShape(12.dp)
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 4.dp)
                                    .clip(codeShape)
                                    .background(colors.background.copy(alpha = if (colors.isDark) 0.78f else 0.9f))
                                    .border(
                                        0.75.dp,
                                        colors.textSecondary.copy(alpha = 0.2f),
                                        codeShape
                                    )
                                    .padding(10.dp)
                            ) {
                                Text(
                                    text = part.trim(),
                                    color = colors.primary,
                                    fontFamily = FontFamily.Monospace,
                                    fontSize = 12.sp,
                                    lineHeight = 17.sp
                                )
                            }
                        } else if (part.isNotEmpty()) {
                            Text(
                                text = part,
                                color = colors.textPrimary,
                                fontSize = 14.5.sp,
                                lineHeight = 21.sp
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(5.dp))

                Text(
                    text = SimpleDateFormat("HH:mm", Locale.getDefault()).format(Date(message.timestamp)),
                    color = colors.textSecondary.copy(alpha = 0.65f),
                    fontSize = 10.sp,
                    modifier = Modifier.align(Alignment.End)
                )
            }
        }
    }

    if (showFullImage && !message.imagePath.isNullOrBlank()) {
        FullscreenImageDialog(
            imagePath = message.imagePath,
            onDismiss = { showFullImage = false }
        )
    }
}

@Composable
private fun FullscreenImageDialog(
    imagePath: String,
    onDismiss: () -> Unit
) {
    val colors = LocalAppThemeColors.current
    val fullBitmap by produceState<Bitmap?>(initialValue = null, imagePath) {
        value = withContext(Dispatchers.IO) {
            ImageAttachmentHelper.loadBitmap(imagePath, maxDimension = 1600)
        }
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(colors.background.copy(alpha = 0.92f))
                .clickable(onClick = onDismiss)
        ) {
            val bitmap = fullBitmap
            if (bitmap != null) {
                Image(
                    bitmap = bitmap.asImageBitmap(),
                    contentDescription = "Просмотр фото",
                    contentScale = ContentScale.Fit,
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(16.dp)
                )
            } else {
                CircularProgressIndicator(
                    color = colors.primary,
                    modifier = Modifier.align(Alignment.Center)
                )
            }

            Box(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(top = 40.dp, end = 16.dp)
                    .frostedGlass(
                        shape = CircleShape,
                        colors = colors,
                        baseColor = colors.glassBg,
                        elevation = 10.dp
                    )
            ) {
                IconButton(onClick = onDismiss) {
                    Icon(
                        imageVector = Icons.Default.Close,
                        contentDescription = "Закрыть просмотр",
                        tint = colors.textPrimary
                    )
                }
            }
        }
    }
}

@Composable
fun TypingIndicator() {
    val colors = LocalAppThemeColors.current
    val infiniteTransition = rememberInfiniteTransition(label = "typing_dots")

    @Composable
    fun animateDotOffset(delayMillis: Int): State<Float> {
        return infiniteTransition.animateFloat(
            initialValue = 0f,
            targetValue = -6f,
            animationSpec = infiniteRepeatable(
                animation = keyframes {
                    durationMillis = 650
                    0f at 0 using LinearOutSlowInEasing
                    -6f at 210 using FastOutLinearInEasing
                    0f at 420 using LinearEasing
                    0f at 650
                },
                repeatMode = RepeatMode.Restart,
                initialStartOffset = StartOffset(delayMillis)
            ),
            label = "dot_bounce"
        )
    }

    val dot1 by animateDotOffset(0)
    val dot2 by animateDotOffset(150)
    val dot3 by animateDotOffset(300)

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("typing_indicator")
    ) {
        Text(
            text = "ChatSptAi печатает...",
            color = colors.primary.copy(alpha = 0.8f),
            fontWeight = FontWeight.SemiBold,
            fontSize = 11.5.sp,
            modifier = Modifier.padding(bottom = 4.dp, start = 10.dp)
        )

        Box(
            modifier = Modifier
                .width(78.dp)
                .frostedGlass(
                    shape = RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp, bottomStart = 6.dp, bottomEnd = 20.dp),
                    colors = colors,
                    baseColor = colors.glassBg,
                    elevation = 8.dp
                )
                .padding(horizontal = 16.dp, vertical = 14.dp),
            contentAlignment = Alignment.Center
        ) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(7.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                listOf(dot1, dot2, dot3).forEach { offsetY ->
                    Box(
                        modifier = Modifier
                            .offset(y = offsetY.dp)
                            .size(7.dp)
                            .clip(CircleShape)
                            .background(colors.primary)
                    )
                }
            }
        }
    }
}

@Composable
private fun AudioRecordingWaveform() {
    val colors = LocalAppThemeColors.current
    val infiniteTransition = rememberInfiniteTransition(label = "audio_wave")

    @Composable
    fun animateBarHeight(delayMs: Int, durationMs: Int): State<Float> {
        return infiniteTransition.animateFloat(
            initialValue = 6f,
            targetValue = 26f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMs, delayMs, easing = LinearEasing),
                repeatMode = RepeatMode.Reverse
            ),
            label = "bar_pulse"
        )
    }

    val heights = listOf(
        animateBarHeight(0, 320).value,
        animateBarHeight(90, 380).value,
        animateBarHeight(45, 340).value,
        animateBarHeight(140, 420).value,
        animateBarHeight(180, 360).value
    )

    Row(
        horizontalArrangement = Arrangement.spacedBy(4.dp),
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier.padding(horizontal = 8.dp)
    ) {
        heights.forEach { barHeight ->
            Box(
                modifier = Modifier
                    .size(width = 3.dp, height = barHeight.dp)
                    .clip(RoundedCornerShape(3.dp))
                    .background(colors.primary)
            )
        }
    }
}

@Composable
fun BottomInputPanel(
    onSendMessage: (String, String?) -> Unit,
    onImportPhoto: suspend (Uri) -> String?,
    isGenerating: Boolean
) {
    val colors = LocalAppThemeColors.current
    val coroutineScope = rememberCoroutineScope()
    var query by remember { mutableStateOf("") }
    var showAttachmentUi by remember { mutableStateOf(false) }
    var pendingImagePath by remember { mutableStateOf<String?>(null) }
    var isImportingPhoto by remember { mutableStateOf(false) }
    var photoError by remember { mutableStateOf<String?>(null) }

    // Voice recording states (minimal restyle of existing voice control)
    var isRecordingVoice by remember { mutableStateOf(false) }
    var recordingTimer by remember { mutableIntStateOf(0) }

    val russianVoicePrompts = remember {
        listOf(
            "Придумай короткий фантастический рассказ про будущее технологий",
            "Объясни теорию относительности простыми словами",
            "Помоги составить план подготовки к экзамену",
            "Напиши пример функции на Kotlin для сортировки списка"
        )
    }

    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri: Uri? ->
        if (uri != null) {
            showAttachmentUi = false
            isImportingPhoto = true
            photoError = null
            coroutineScope.launch {
                val previousPath = pendingImagePath
                val savedPath = onImportPhoto(uri)
                isImportingPhoto = false
                if (savedPath != null) {
                    if (previousPath != null && previousPath != savedPath) {
                        ImageAttachmentHelper.deleteFileQuietly(previousPath)
                    }
                    pendingImagePath = savedPath
                } else {
                    photoError = "Не удалось загрузить фото. Попробуйте другое изображение."
                }
            }
        }
    }

    val previewBitmap by produceState<Bitmap?>(initialValue = null, pendingImagePath) {
        value = if (!pendingImagePath.isNullOrBlank()) {
            withContext(Dispatchers.IO) {
                ImageAttachmentHelper.loadBitmap(pendingImagePath!!, maxDimension = 256)
            }
        } else {
            null
        }
    }

    LaunchedEffect(isRecordingVoice) {
        if (isRecordingVoice) {
            recordingTimer = 0
            while (isRecordingVoice) {
                delay(1000)
                recordingTimer++
            }
        }
    }

    val canSubmit = (query.trim().isNotEmpty() || !pendingImagePath.isNullOrBlank()) &&
        !isGenerating && !isImportingPhoto

    fun dispatchSend() {
        if (canSubmit) {
            val pathToSend = pendingImagePath
            val textToSend = query
            query = ""
            pendingImagePath = null
            photoError = null
            onSendMessage(textToSend, pathToSend)
        }
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .imePadding()
            .padding(horizontal = 14.dp, vertical = 10.dp)
    ) {
        // Frosted photo attachment chooser (zero-permission Photo Picker only)
        AnimatedVisibility(
            visible = showAttachmentUi,
            enter = slideInVertically(initialOffsetY = { it / 2 }) + fadeIn(),
            exit = slideOutVertically(targetOffsetY = { it / 2 }) + fadeOut()
        ) {
            val panelShape = RoundedCornerShape(22.dp)
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 10.dp)
                    .frostedGlass(
                        shape = panelShape,
                        colors = colors,
                        baseColor = colors.glassBg,
                        borderWidth = 1.dp,
                        elevation = 14.dp
                    )
                    .padding(14.dp)
                    .testTag("attachment_chooser_panel")
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Добавить фото",
                        color = colors.textPrimary,
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp
                    )
                    IconButton(onClick = { showAttachmentUi = false }) {
                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = "Закрыть",
                            tint = colors.textSecondary,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(6.dp))

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .frostedGlass(
                            shape = RoundedCornerShape(16.dp),
                            colors = colors,
                            baseColor = colors.inputFill,
                            borderWidth = 1.dp,
                            accentBorderTint = colors.primary.copy(alpha = 0.35f)
                        )
                        .clickable {
                            photoPickerLauncher.launch(
                                PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                            )
                        }
                        .padding(horizontal = 14.dp, vertical = 14.dp)
                        .testTag("btn_attach_photo")
                ) {
                    Box(
                        modifier = Modifier
                            .size(42.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(colors.primary.copy(alpha = 0.16f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.PhotoLibrary,
                            contentDescription = "Выбрать фото из галереи",
                            tint = colors.primary,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Фото из галереи",
                            color = colors.textPrimary,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 14.sp
                        )
                        Text(
                            text = "Модели смогут увидеть и разобрать изображение",
                            color = colors.textSecondary,
                            fontSize = 12.sp
                        )
                    }
                }
            }
        }

        // Photo import error banner
        if (photoError != null) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 8.dp)
                    .frostedGlass(
                        shape = RoundedCornerShape(14.dp),
                        colors = colors,
                        baseColor = colors.errorBg,
                        accentBorderTint = colors.errorBorder
                    )
                    .padding(horizontal = 12.dp, vertical = 8.dp)
            ) {
                Text(
                    text = photoError!!,
                    color = colors.textPrimary,
                    fontSize = 12.sp,
                    modifier = Modifier.weight(1f)
                )
                IconButton(onClick = { photoError = null }) {
                    Icon(
                        imageVector = Icons.Default.Close,
                        contentDescription = "Скрыть ошибку",
                        tint = colors.textSecondary,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
        }

        // Frosted active photo thumbnail preview bar
        if (isImportingPhoto || pendingImagePath != null) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 10.dp)
                    .frostedGlass(
                        shape = RoundedCornerShape(18.dp),
                        colors = colors,
                        baseColor = colors.glassBg,
                        borderWidth = 1.dp,
                        elevation = 8.dp,
                        accentBorderTint = colors.primary.copy(alpha = 0.35f)
                    )
                    .padding(start = 10.dp, top = 8.dp, bottom = 8.dp, end = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                val thumbShape = RoundedCornerShape(12.dp)
                val bitmap = previewBitmap
                if (isImportingPhoto) {
                    Box(
                        modifier = Modifier
                            .size(52.dp)
                            .clip(thumbShape)
                            .background(colors.inputFill),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator(
                            color = colors.primary,
                            strokeWidth = 2.dp,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                    Text(
                        text = "Обработка фото...",
                        color = colors.textSecondary,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Medium,
                        modifier = Modifier.weight(1f)
                    )
                } else {
                    if (bitmap != null) {
                        Image(
                            bitmap = bitmap.asImageBitmap(),
                            contentDescription = "Превью выбранного фото",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .size(52.dp)
                                .clip(thumbShape)
                                .border(1.dp, colors.glassRimTop, thumbShape)
                        )
                    } else {
                        Box(
                            modifier = Modifier
                                .size(52.dp)
                                .clip(thumbShape)
                                .background(colors.inputFill),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.PhotoLibrary,
                                contentDescription = null,
                                tint = colors.primary,
                                modifier = Modifier.size(22.dp)
                            )
                        }
                    }

                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Фото прикреплено",
                            color = colors.textPrimary,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.SemiBold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = "Добавьте подпись или сразу отправьте",
                            color = colors.textSecondary,
                            fontSize = 11.5.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }

                    IconButton(
                        onClick = {
                            ImageAttachmentHelper.deleteFileQuietly(pendingImagePath)
                            pendingImagePath = null
                        },
                        modifier = Modifier.testTag("remove_photo_button")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = "Удалить фото",
                            tint = colors.textSecondary,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }
        }

        // Frosted liquid glass capsule composer
        val capsuleShape = RoundedCornerShape(30.dp)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .frostedGlass(
                    shape = capsuleShape,
                    colors = colors,
                    baseColor = colors.inputFill,
                    borderWidth = 1.2.dp,
                    elevation = 16.dp,
                    sheenAlphaMultiplier = 1.2f,
                    accentBorderTint = colors.primary.copy(alpha = 0.25f)
                )
                .padding(horizontal = 6.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (isRecordingVoice) {
                Spacer(modifier = Modifier.width(10.dp))
                Box(
                    modifier = Modifier
                        .size(10.dp)
                        .clip(CircleShape)
                        .background(colors.errorBorder)
                )
                Spacer(modifier = Modifier.width(8.dp))

                val minutes = recordingTimer / 60
                val seconds = recordingTimer % 60
                Text(
                    text = String.format(Locale.getDefault(), "%02d:%02d", minutes, seconds),
                    color = colors.textPrimary,
                    fontSize = 14.sp,
                    fontFamily = FontFamily.Monospace,
                    fontWeight = FontWeight.Bold
                )

                Box(modifier = Modifier.weight(1f), contentAlignment = Alignment.Center) {
                    AudioRecordingWaveform()
                }

                TextButton(
                    onClick = { isRecordingVoice = false },
                    colors = ButtonDefaults.textButtonColors(contentColor = colors.textSecondary)
                ) {
                    Text("Отмена", fontSize = 13.sp)
                }

                IconButton(
                    onClick = {
                        isRecordingVoice = false
                        query = russianVoicePrompts.random()
                    }
                ) {
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .clip(CircleShape)
                            .background(colors.primary),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Stop,
                            contentDescription = "Готово",
                            tint = colors.onPrimary,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            } else {
                // Plus attachment button (full 48dp touch target)
                IconButton(
                    onClick = { showAttachmentUi = !showAttachmentUi },
                    modifier = Modifier.testTag("btn_plus_attachment")
                ) {
                    Box(
                        modifier = Modifier
                            .size(34.dp)
                            .clip(CircleShape)
                            .background(colors.primary.copy(alpha = 0.14f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Add,
                            contentDescription = "Прикрепить фото",
                            tint = colors.primary,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }

                BasicTextField(
                    value = query,
                    onValueChange = { query = it },
                    modifier = Modifier
                        .weight(1f)
                        .padding(vertical = 12.dp, horizontal = 4.dp)
                        .testTag("chat_input_text_field"),
                    keyboardOptions = KeyboardOptions(
                        capitalization = KeyboardCapitalization.Sentences,
                        imeAction = ImeAction.Send
                    ),
                    keyboardActions = KeyboardActions(
                        onSend = { dispatchSend() }
                    ),
                    textStyle = TextStyle(
                        color = colors.textPrimary,
                        fontSize = 15.sp,
                        fontFamily = FontFamily.SansSerif
                    ),
                    maxLines = 4,
                    cursorBrush = SolidColor(colors.primary),
                    decorationBox = { innerTextField ->
                        Box(modifier = Modifier.fillMaxWidth()) {
                            if (query.isEmpty()) {
                                Text(
                                    text = if (pendingImagePath != null) "Вопрос к фото..." else "Введите текст...",
                                    color = colors.textSecondary.copy(alpha = 0.72f),
                                    fontSize = 15.sp
                                )
                            }
                            innerTextField()
                        }
                    }
                )

                // Voice button (full 48dp touch target)
                IconButton(
                    onClick = { isRecordingVoice = true },
                    modifier = Modifier.testTag("btn_voice_microphone")
                ) {
                    Icon(
                        imageVector = Icons.Default.Mic,
                        contentDescription = "Голосовой ввод",
                        tint = colors.textSecondary,
                        modifier = Modifier.size(21.dp)
                    )
                }

                // Send button (full 48dp touch target, inner visual 38dp)
                IconButton(
                    onClick = { dispatchSend() },
                    enabled = canSubmit,
                    modifier = Modifier.testTag("send_msg_button")
                ) {
                    Box(
                        modifier = Modifier
                            .size(38.dp)
                            .clip(CircleShape)
                            .background(
                                if (canSubmit) colors.primary else colors.glassBg
                            )
                            .border(
                                width = 1.dp,
                                color = if (canSubmit) colors.primary else colors.glassRimBottom,
                                shape = CircleShape
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.Send,
                            contentDescription = "Отправить",
                            tint = if (canSubmit) colors.onPrimary else colors.textSecondary.copy(alpha = 0.45f),
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }
        }
    }
}
