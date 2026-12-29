package com.example.ui.components

import android.graphics.Bitmap
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutLinearInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.LinearOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.StartOffset
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.keyframes
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.OpenInNew
import androidx.compose.material.icons.filled.PhotoLibrary
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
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
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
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
import com.example.R
import com.example.data.MessageEntity
import com.example.data.WebSourceSerializer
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

    // Gentle living float on the Qito crystal lens emblem
    val infiniteTransition = rememberInfiniteTransition(label = "emblem_float")
    val floatY by infiniteTransition.animateFloat(
        initialValue = -5f,
        targetValue = 5f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 3200, easing = LinearOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "emblem_bob"
    )
    val emblemBreath by infiniteTransition.animateFloat(
        initialValue = 0.985f,
        targetValue = 1.025f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 2800, easing = LinearOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "emblem_scale"
    )

    var revealed by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) {
        revealed = true
    }

    val headerAlpha by animateFloatAsState(
        targetValue = if (revealed) 1f else 0f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioNoBouncy, stiffness = Spring.StiffnessLow),
        label = "empty_header_alpha"
    )
    val headerOffsetY by animateFloatAsState(
        targetValue = if (revealed) 0f else 28f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioLowBouncy, stiffness = Spring.StiffnessLow),
        label = "empty_header_offset"
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 24.dp, vertical = 16.dp)
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Transparent magnifying-lens emblem displaying the user's rounded Q Ai logo
        Box(
            modifier = Modifier
                .graphicsLayer {
                    translationY = floatY + headerOffsetY
                    scaleX = emblemBreath * (0.85f + 0.15f * headerAlpha)
                    scaleY = emblemBreath * (0.85f + 0.15f * headerAlpha)
                    alpha = headerAlpha
                }
                .size(104.dp)
                .frostedGlass(
                    shape = CircleShape,
                    colors = colors,
                    baseColor = colors.glassBg,
                    borderWidth = 1.6.dp,
                    elevation = 18.dp,
                    sheenAlphaMultiplier = 1.35f,
                    accentBorderTint = colors.primary.copy(alpha = 0.55f)
                )
                .padding(4.dp)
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

        Spacer(modifier = Modifier.height(26.dp))

        val displayName = userName.trim()
        val greetingText = if (displayName.isNotEmpty()) "Дарова $displayName" else "Дарова"

        Text(
            text = greetingText,
            color = colors.textPrimary,
            fontWeight = FontWeight.Bold,
            fontSize = 27.sp,
            textAlign = TextAlign.Center,
            letterSpacing = (-0.4).sp,
            modifier = Modifier.graphicsLayer {
                alpha = headerAlpha
                translationY = headerOffsetY * 0.7f
            }
        )

        Spacer(modifier = Modifier.height(6.dp))

        Text(
            text = "Пиши че хочешь Твоя Апи́шка ответит",
            color = colors.textSecondary,
            fontWeight = FontWeight.Medium,
            fontSize = 14.5.sp,
            textAlign = TextAlign.Center,
            modifier = Modifier.graphicsLayer {
                alpha = headerAlpha
                translationY = headerOffsetY * 0.9f
            }
        )

        Spacer(modifier = Modifier.height(30.dp))

        val promptSuggestions = remember {
            listOf(
                "🌐" to "Какие свежие новости технологий сегодня?",
                "📐" to "Помоги решить математику",
                "💻" to "Помоги создать скрипт/код",
                "💡" to "Объясни сложную тему простыми словами"
            )
        }

        Column(
            verticalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 520.dp)
        ) {
            promptSuggestions.forEachIndexed { index, (emoji, promptText) ->
                var cardVisible by remember { mutableStateOf(false) }
                LaunchedEffect(Unit) {
                    delay(90L + index * 70L)
                    cardVisible = true
                }

                AnimatedVisibility(
                    visible = cardVisible,
                    enter = fadeIn(tween(260)) + slideInVertically(
                        animationSpec = spring(
                            dampingRatio = Spring.DampingRatioLowBouncy,
                            stiffness = Spring.StiffnessMediumLow
                        ),
                        initialOffsetY = { it / 2 }
                    )
                ) {
                    val shape = RoundedCornerShape(20.dp)
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .springClickable(pressedScale = 0.96f) { onPromptClicked(promptText) }
                            .frostedGlass(
                                shape = shape,
                                colors = colors,
                                baseColor = colors.glassBg,
                                borderWidth = 1.1.dp,
                                elevation = 10.dp
                            )
                            .padding(horizontal = 16.dp, vertical = 14.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(38.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(colors.primary.copy(alpha = 0.16f)),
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
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ChatMessageItem(
    message: MessageEntity,
    modifier: Modifier = Modifier
) {
    val colors = LocalAppThemeColors.current
    val uriHandler = LocalUriHandler.current
    val isUser = message.sender == "user"
    val isError = message.sender == "error"
    var showFullImage by remember(message.imagePath) { mutableStateOf(false) }

    val sources = remember(message.sourcesJson) {
        WebSourceSerializer.fromJson(message.sourcesJson)
    }

    // Smooth liquid-spring entrance animation when a message enters the viewport
    val entranceProgress = remember(message.id) { Animatable(0f) }
    LaunchedEffect(message.id) {
        entranceProgress.animateTo(
            targetValue = 1f,
            animationSpec = spring(
                dampingRatio = Spring.DampingRatioLowBouncy,
                stiffness = Spring.StiffnessMediumLow
            )
        )
    }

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
        topStart = 22.dp,
        topEnd = 22.dp,
        bottomStart = if (isUser) 22.dp else 7.dp,
        bottomEnd = if (isUser) 7.dp else 22.dp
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
        modifier = modifier
            .fillMaxWidth()
            .graphicsLayer {
                val p = entranceProgress.value.coerceIn(0f, 1f)
                alpha = p
                translationY = (1f - p) * 16f
            },
        horizontalAlignment = alignment
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(5.dp),
            modifier = Modifier.padding(bottom = 4.dp, start = 10.dp, end = 10.dp)
        ) {
            Text(
                text = when {
                    isUser -> "Вы"
                    isError -> "Qito Ai • Ошибка"
                    else -> "Qito Ai"
                },
                color = when {
                    isUser -> colors.secondary
                    isError -> colors.errorBorder
                    else -> colors.primary
                },
                fontWeight = FontWeight.SemiBold,
                fontSize = 12.sp
            )
            if (!isUser && !isError && sources.isNotEmpty()) {
                Icon(
                    imageVector = Icons.Default.Language,
                    contentDescription = "Ответ с веб-поиском",
                    tint = colors.primary.copy(alpha = 0.85f),
                    modifier = Modifier.size(13.dp)
                )
            }
        }

        Box(
            modifier = Modifier
                .widthIn(max = 316.dp)
                .frostedGlass(
                    shape = bubbleShape,
                    colors = colors,
                    baseColor = bubbleBase,
                    borderWidth = 1.15.dp,
                    elevation = if (isError) 2.dp else 10.dp,
                    accentBorderTint = accentBorder
                )
                .padding(13.dp)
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
                                .springClickable(pressedScale = 0.97f) { showFullImage = true }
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
                                    .background(colors.background.copy(alpha = if (colors.isDark) 0.72f else 0.85f))
                                    .border(
                                        0.85.dp,
                                        colors.glassInnerRim,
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

                if (sources.isNotEmpty()) {
                    Spacer(modifier = Modifier.height(10.dp))
                    Text(
                        text = "Источники из интернета",
                        color = colors.textSecondary,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.padding(bottom = 6.dp)
                    )
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                        modifier = Modifier.testTag("message_web_sources_row")
                    ) {
                        sources.forEach { source ->
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp),
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .springClickable(pressedScale = 0.94f) {
                                        runCatching { uriHandler.openUri(source.uri) }
                                    }
                                    .frostedGlass(
                                        shape = RoundedCornerShape(12.dp),
                                        colors = colors,
                                        baseColor = colors.inputFill,
                                        borderWidth = 0.85.dp,
                                        accentBorderTint = colors.primary.copy(alpha = 0.4f)
                                    )
                                    .padding(horizontal = 9.dp, vertical = 6.dp)
                                    .testTag("web_source_chip")
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Language,
                                    contentDescription = null,
                                    tint = colors.primary,
                                    modifier = Modifier.size(12.dp)
                                )
                                Text(
                                    text = source.title,
                                    color = colors.textPrimary,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Medium,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.widthIn(max = 170.dp)
                                )
                                Icon(
                                    imageVector = Icons.Default.OpenInNew,
                                    contentDescription = "Открыть источник",
                                    tint = colors.textSecondary,
                                    modifier = Modifier.size(11.dp)
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(5.dp))

                Text(
                    text = SimpleDateFormat("HH:mm", Locale.getDefault()).format(Date(message.timestamp)),
                    color = colors.textSecondary.copy(alpha = 0.72f),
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
    val openAnim = remember { Animatable(0f) }
    LaunchedEffect(Unit) {
        openAnim.animateTo(
            targetValue = 1f,
            animationSpec = spring(
                dampingRatio = Spring.DampingRatioLowBouncy,
                stiffness = Spring.StiffnessMedium
            )
        )
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(colors.background.copy(alpha = 0.88f * openAnim.value))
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
                        .graphicsLayer {
                            val s = 0.88f + 0.12f * openAnim.value
                            scaleX = s
                            scaleY = s
                            alpha = openAnim.value
                        }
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
fun TypingIndicator(isSearchingWeb: Boolean = false) {
    val colors = LocalAppThemeColors.current
    val entrance = remember { Animatable(0f) }
    LaunchedEffect(Unit) {
        entrance.animateTo(
            targetValue = 1f,
            animationSpec = tween(durationMillis = 240, easing = androidx.compose.animation.core.FastOutSlowInEasing)
        )
    }

    val infiniteTransition = rememberInfiniteTransition(label = "typing_wave")

    @Composable
    fun animateDotAlpha(delayMillis: Int): State<Float> {
        return infiniteTransition.animateFloat(
            initialValue = 0.28f,
            targetValue = 1f,
            animationSpec = infiniteRepeatable(
                animation = tween(
                    durationMillis = 680,
                    easing = androidx.compose.animation.core.FastOutSlowInEasing
                ),
                repeatMode = RepeatMode.Reverse,
                initialStartOffset = StartOffset(delayMillis)
            ),
            label = "dot_alpha"
        )
    }

    @Composable
    fun animateDotLift(delayMillis: Int): State<Float> {
        return infiniteTransition.animateFloat(
            initialValue = 1.5f,
            targetValue = -1.5f,
            animationSpec = infiniteRepeatable(
                animation = tween(
                    durationMillis = 680,
                    easing = androidx.compose.animation.core.FastOutSlowInEasing
                ),
                repeatMode = RepeatMode.Reverse,
                initialStartOffset = StartOffset(delayMillis)
            ),
            label = "dot_lift"
        )
    }

    val alpha1 by animateDotAlpha(0)
    val alpha2 by animateDotAlpha(180)
    val alpha3 by animateDotAlpha(360)
    val lift1 by animateDotLift(0)
    val lift2 by animateDotLift(180)
    val lift3 by animateDotLift(360)

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .graphicsLayer {
                alpha = entrance.value.coerceIn(0f, 1f)
                translationY = (1f - entrance.value) * 10f
            }
            .testTag("typing_indicator")
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(5.dp),
            modifier = Modifier.padding(bottom = 4.dp, start = 10.dp)
        ) {
            if (isSearchingWeb) {
                Icon(
                    imageVector = Icons.Default.Language,
                    contentDescription = null,
                    tint = colors.primary.copy(alpha = 0.85f),
                    modifier = Modifier.size(13.dp)
                )
            }
            Text(
                text = if (isSearchingWeb) "Qito Ai ищет в интернете..." else "Qito Ai печатает...",
                color = colors.primary.copy(alpha = 0.85f),
                fontWeight = FontWeight.SemiBold,
                fontSize = 11.5.sp
            )
        }

        Box(
            modifier = Modifier
                .frostedGlass(
                    shape = RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp, bottomStart = 6.dp, bottomEnd = 20.dp),
                    colors = colors,
                    baseColor = colors.glassBg,
                    borderWidth = 1.dp,
                    elevation = 4.dp
                )
                .padding(horizontal = 18.dp, vertical = 14.dp),
            contentAlignment = Alignment.Center
        ) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(7.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                listOf(alpha1 to lift1, alpha2 to lift2, alpha3 to lift3).forEach { (dotAlpha, dotLift) ->
                    Box(
                        modifier = Modifier
                            .size(7.dp)
                            .graphicsLayer {
                                alpha = dotAlpha
                                translationY = dotLift.dp.toPx()
                            }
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
    isGenerating: Boolean,
    webSearchEnabled: Boolean,
    isWebSearchSupported: Boolean,
    onToggleWebSearch: () -> Unit
) {
    val colors = LocalAppThemeColors.current
    val coroutineScope = rememberCoroutineScope()
    var query by remember { mutableStateOf("") }
    var showAttachmentUi by remember { mutableStateOf(false) }
    var pendingImagePath by remember { mutableStateOf<String?>(null) }
    var isImportingPhoto by remember { mutableStateOf(false) }
    var photoError by remember { mutableStateOf<String?>(null) }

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

    val sendScale by animateFloatAsState(
        targetValue = if (canSubmit) 1f else 0.9f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMedium
        ),
        label = "send_btn_scale"
    )
    val sendBg by animateColorAsState(
        targetValue = if (canSubmit) colors.primary else colors.glassBg,
        animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
        label = "send_btn_bg"
    )
    val globeScale by animateFloatAsState(
        targetValue = if (webSearchEnabled) 1.08f else 1f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMedium
        ),
        label = "globe_toggle_scale"
    )
    val globeTint by animateColorAsState(
        targetValue = if (webSearchEnabled) colors.primary else colors.textSecondary,
        animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
        label = "globe_tint"
    )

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
            .padding(horizontal = 12.dp, vertical = 10.dp)
    ) {
        // Spring-animated photo attachment chooser (zero-permission Photo Picker)
        AnimatedVisibility(
            visible = showAttachmentUi,
            enter = expandVertically(spring(dampingRatio = Spring.DampingRatioLowBouncy, stiffness = Spring.StiffnessMediumLow)) +
                fadeIn(tween(180)) + scaleIn(initialScale = 0.95f),
            exit = shrinkVertically(spring(stiffness = Spring.StiffnessMedium)) +
                fadeOut(tween(150)) + scaleOut(targetScale = 0.95f)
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
                        borderWidth = 1.2.dp,
                        elevation = 16.dp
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
                        .springClickable(pressedScale = 0.97f) {
                            photoPickerLauncher.launch(
                                PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                            )
                        }
                        .frostedGlass(
                            shape = RoundedCornerShape(16.dp),
                            colors = colors,
                            baseColor = colors.inputFill,
                            borderWidth = 1.dp,
                            accentBorderTint = colors.primary.copy(alpha = 0.45f)
                        )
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
        AnimatedVisibility(
            visible = photoError != null,
            enter = expandVertically(spring(dampingRatio = Spring.DampingRatioLowBouncy)) + fadeIn(),
            exit = shrinkVertically() + fadeOut()
        ) {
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
                    text = photoError.orEmpty(),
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

        // Active photo thumbnail preview bar
        AnimatedVisibility(
            visible = isImportingPhoto || pendingImagePath != null,
            enter = expandVertically(spring(dampingRatio = Spring.DampingRatioLowBouncy)) + fadeIn(),
            exit = shrinkVertically() + fadeOut()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 8.dp)
                    .frostedGlass(
                        shape = RoundedCornerShape(18.dp),
                        colors = colors,
                        baseColor = colors.glassBg,
                        borderWidth = 1.1.dp,
                        elevation = 10.dp,
                        accentBorderTint = colors.primary.copy(alpha = 0.4f)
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

        // Animated web search active status pill
        AnimatedVisibility(
            visible = webSearchEnabled,
            enter = expandVertically(spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessMediumLow)) +
                fadeIn(tween(180)) + slideInVertically(initialOffsetY = { it / 2 }),
            exit = shrinkVertically(spring(stiffness = Spring.StiffnessMedium)) + fadeOut(tween(140))
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier
                    .padding(bottom = 8.dp, start = 4.dp)
                    .minimumInteractiveComponentSize()
                    .springClickable(pressedScale = 0.95f) { onToggleWebSearch() }
                    .frostedGlass(
                        shape = RoundedCornerShape(16.dp),
                        colors = colors,
                        baseColor = if (!isWebSearchSupported) colors.errorBg else colors.activePill,
                        borderWidth = 1.dp,
                        accentBorderTint = if (!isWebSearchSupported) colors.errorBorder else colors.primary.copy(alpha = 0.6f)
                    )
                    .padding(horizontal = 12.dp, vertical = 6.dp)
                    .testTag("web_search_status_pill")
            ) {
                Icon(
                    imageVector = Icons.Default.Language,
                    contentDescription = null,
                    tint = if (!isWebSearchSupported) colors.errorBorder else colors.primary,
                    modifier = Modifier.size(15.dp)
                )
                Text(
                    text = if (!isWebSearchSupported) {
                        "Веб-поиск работает с провайдером Gemini"
                    } else {
                        "Доступ к интернету включён"
                    },
                    color = colors.textPrimary,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Icon(
                    imageVector = Icons.Default.Close,
                    contentDescription = "Выключить веб-поиск",
                    tint = colors.textSecondary,
                    modifier = Modifier.size(14.dp)
                )
            }
        }

        // Transparent magnifying-lens liquid glass capsule composer
        val capsuleShape = RoundedCornerShape(30.dp)
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .frostedGlass(
                    shape = capsuleShape,
                    colors = colors,
                    baseColor = colors.inputFill,
                    borderWidth = 1.3.dp,
                    elevation = 18.dp,
                    sheenAlphaMultiplier = 1.25f,
                    accentBorderTint = if (webSearchEnabled) colors.primary.copy(alpha = 0.52f) else colors.primary.copy(alpha = 0.28f)
                )
                .padding(horizontal = 4.dp, vertical = 4.dp)
        ) {
            AnimatedContent(
                targetState = isRecordingVoice,
                transitionSpec = {
                    (fadeIn(tween(180)) + scaleIn(initialScale = 0.96f)) togetherWith
                        (fadeOut(tween(140)) + scaleOut(targetScale = 0.96f))
                },
                label = "composer_mode_switch"
            ) { recording ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (recording) {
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
                            val plusRotation by animateFloatAsState(
                                targetValue = if (showAttachmentUi) 45f else 0f,
                                animationSpec = spring(
                                    dampingRatio = Spring.DampingRatioMediumBouncy,
                                    stiffness = Spring.StiffnessMedium
                                ),
                                label = "plus_rotation"
                            )
                            Box(
                                modifier = Modifier
                                    .size(34.dp)
                                    .clip(CircleShape)
                                    .background(colors.primary.copy(alpha = 0.16f))
                                    .border(0.9.dp, colors.glassRimTop.copy(alpha = 0.6f), CircleShape),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Add,
                                    contentDescription = "Прикрепить фото",
                                    tint = colors.primary,
                                    modifier = Modifier
                                        .size(20.dp)
                                        .graphicsLayer { rotationZ = plusRotation }
                                )
                            }
                        }

                        BasicTextField(
                            value = query,
                            onValueChange = { query = it },
                            modifier = Modifier
                                .weight(1f)
                                .padding(vertical = 12.dp, horizontal = 2.dp)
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
                                            text = when {
                                                pendingImagePath != null -> "Вопрос к фото..."
                                                webSearchEnabled && isWebSearchSupported -> "Поиск в интернете..."
                                                else -> "Введите текст..."
                                            },
                                            color = colors.textSecondary.copy(alpha = 0.78f),
                                            fontSize = 14.5.sp,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                    innerTextField()
                                }
                            }
                        )

                        // Web browser / Internet search toggle button (placed right before microphone, full 48dp target)
                        IconButton(
                            onClick = onToggleWebSearch,
                            modifier = Modifier.testTag("btn_web_search_toggle")
                        ) {
                            Box(
                                modifier = Modifier
                                    .graphicsLayer {
                                        scaleX = globeScale
                                        scaleY = globeScale
                                    }
                                    .size(34.dp)
                                    .clip(CircleShape)
                                    .background(
                                        if (webSearchEnabled) colors.activePill else colors.glassBg.copy(alpha = 0.35f)
                                    )
                                    .border(
                                        width = if (webSearchEnabled) 1.3.dp else 0.85.dp,
                                        color = if (webSearchEnabled) colors.primary else colors.glassRimTop.copy(alpha = 0.45f),
                                        shape = CircleShape
                                    ),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Language,
                                    contentDescription = if (webSearchEnabled) {
                                        "Выключить поиск в интернете"
                                    } else {
                                        "Включить поиск в интернете"
                                    },
                                    tint = globeTint,
                                    modifier = Modifier.size(19.dp)
                                )
                            }
                        }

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

                        // Send button (full 48dp touch target, spring scale + color transition)
                        IconButton(
                            onClick = { dispatchSend() },
                            enabled = canSubmit,
                            modifier = Modifier.testTag("send_msg_button")
                        ) {
                            Box(
                                modifier = Modifier
                                    .graphicsLayer {
                                        scaleX = sendScale
                                        scaleY = sendScale
                                    }
                                    .size(38.dp)
                                    .clip(CircleShape)
                                    .background(sendBg)
                                    .border(
                                        width = 1.dp,
                                        color = if (canSubmit) colors.primary else colors.glassRimTop.copy(alpha = 0.5f),
                                        shape = CircleShape
                                    ),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Filled.Send,
                                    contentDescription = "Отправить",
                                    tint = if (canSubmit) colors.onPrimary else colors.textSecondary.copy(alpha = 0.5f),
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
