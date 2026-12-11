package com.devforgely.beeproductive.ui.focus

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.EaseInOutSine
import androidx.compose.animation.core.FastOutLinearInEasing
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.Text
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.BlurredEdgeTreatment
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.dropShadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathFillType
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.compositeOver
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.DpOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import com.devforgely.beeproductive.R
import com.devforgely.beeproductive.core.theme.HiveInk
import com.devforgely.beeproductive.core.theme.RubikFontFamily
import com.devforgely.beeproductive.domain.model.HoneyRules
import com.devforgely.beeproductive.domain.model.LifeArea
import com.devforgely.beeproductive.ui.HiveViewModel
import com.devforgely.beeproductive.ui.common.areaVisual
import kotlinx.coroutines.delay
import kotlin.math.PI
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.min
import kotlin.math.sin
import kotlin.time.Duration.Companion.seconds
import androidx.compose.ui.graphics.shadow.Shadow as DropShadow

private const val JarFillDrops = 100

private val JarInk = Color(0xFF4A3218)
private val BeeYellow = Color(0xFFFFD34A)
private val HoneyLight = Color(0xFFFFE08A)
private val Honey = Color(0xFFF6B423)
private val HoneyDeep = Color(0xFFE89412)
private val Grass = Color(0xFFB7DC62)
private val GrassDeep = Color(0xFF8FCB45)
private val Stem = Color(0xFF6EAF3A)
private val Leaf = Color(0xFF8BC34A)
private val PetalPink = Color(0xFFF7A8C8)
private val PetalLavender = Color(0xFFC5B4F0)
private val PetalCream = Color(0xFFFFF4C8)
private val WarmShadow = Color(0xFF8A4E10)
private val SceneCream = Color(0xFFFFFBF3)
private val SceneCreamWarm = Color(0xFFFFF1D4)

private data class FocusColors(
    val top: Color,
    val bottom: Color,
    val comb: Color,
    val title: Color,
    val subtitle: Color,
    val timer: Color,
    val footer: Color,
    val chip: Color,
    val chipInk: Color,
    val button: Color,
    val buttonInk: Color,
)

private val FocusPalette = FocusColors(
    top = Color(0xFFFFB133),
    bottom = Color(0xFFF39C14),
    comb = Color.White.copy(alpha = 0.20f),
    title = Color.White,
    subtitle = Color.White,
    timer = Color.White,
    footer = Color.White.copy(alpha = 0.94f),
    chip = Color.White,
    chipInk = HiveInk,
    button = Color(0xFFFFF8EE),
    buttonInk = Color(0xFFE09416),
)

@Composable
fun FocusView(
    onBack: () -> Unit,
    viewModel: HiveViewModel = hiltViewModel(),
) {
    val snapshot by viewModel.snapshot.collectAsState()
    var selected by remember {
        mutableStateOf(snapshot.questAreas.firstOrNull() ?: LifeArea.MIND_FOCUS)
    }
    var running by remember { mutableStateOf(false) }
    var elapsed by remember { mutableIntStateOf(0) }
    val beeName = snapshot.bee?.name?.takeIf { it.isNotBlank() } ?: "Bumble"
    val fill by animateFloatAsState(
        targetValue = ((elapsed / (HoneyRules.FOCUS_BLOCK_MINUTES * 60)) / JarFillDrops.toFloat())
            .coerceAtMost(1f),
        animationSpec = tween(durationMillis = 700, easing = FastOutSlowInEasing),
        label = "honey-level",
    )

    LaunchedEffect(running) {
        val block = HoneyRules.FOCUS_BLOCK_MINUTES * 60
        while (running) {
            delay(1.seconds)
            elapsed += 1
            if (elapsed % block == 0) {
                viewModel.grantFocusBlock()
            }
        }
    }

    FocusScreen(
        beeName = beeName,
        area = selected,
        elapsed = elapsed,
        running = running,
        fill = fill,
        onBack = onBack,
        onSelect = { selected = it },
        onToggle = { running = !running },
    )
}

@Composable
private fun FocusScreen(
    beeName: String,
    area: LifeArea,
    elapsed: Int,
    running: Boolean,
    fill: Float,
    onBack: () -> Unit,
    onSelect: (LifeArea) -> Unit,
    onToggle: () -> Unit,
) {
    val colors = FocusPalette
    val headingShadow = Shadow(
        color = WarmShadow.copy(alpha = 0.55f),
        offset = Offset(0f, 2f),
        blurRadius = 12f,
    )
    val motion = rememberInfiniteTransition(label = "focus-motion")
    val fly by motion.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 7800, easing = LinearEasing),
            repeatMode = RepeatMode.Restart,
        ),
        label = "fly",
    )
    val flap by motion.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 320, easing = EaseInOutSine),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "flap",
    )
    val drift by motion.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 9000, easing = EaseInOutSine),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "drift",
    )
    val blockSeconds = HoneyRules.FOCUS_BLOCK_MINUTES * 60
    val ringProgress = remember { Animatable(1f) }
    val dropFall = remember { Animatable(1f) }
    val completedDrops = elapsed / blockSeconds
    LaunchedEffect(completedDrops) {
        if (completedDrops <= 0) return@LaunchedEffect
        dropFall.snapTo(0f)
        dropFall.animateTo(
            1f,
            tween(durationMillis = 920, easing = FastOutLinearInEasing),
        )
    }
    LaunchedEffect(elapsed, running) {
        val notStarted = elapsed == 0 && !running
        val lap = elapsed % blockSeconds
        val target = if (notStarted) {
            1f
        } else {
            ((lap + if (running) 1 else 0) / blockSeconds.toFloat()).coerceAtMost(1f)
        }
        if (target < ringProgress.value - 0.5f) {
            ringProgress.snapTo(0f)
        }
        ringProgress.animateTo(
            targetValue = target,
            animationSpec = tween(
                durationMillis = if (running) 1000 else 280,
                easing = LinearEasing,
            ),
        )
    }

    Box(
        Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    0f to Color.White.copy(alpha = 0.16f).compositeOver(colors.top),
                    0.42f to lerp(colors.top, colors.bottom, 0.42f),
                    1f to colors.bottom,
                ),
            )
            .drawBehind {
                val shift = (drift - 0.5f) * 18.dp.toPx()
                drawHoneycomb(
                    radius = 34.dp.toPx(),
                    color = colors.comb,
                    stroke = 1.6.dp.toPx(),
                    offset = Offset(shift, shift * 0.45f),
                )
            },
    ) {
        Column(
            Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(horizontal = 24.dp)
                .padding(top = 6.dp, bottom = 16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Row(
                Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                BackChevron(onBack = onBack, shadow = headingShadow)
                Text(
                    text = "Start collecting honey!",
                    modifier = Modifier.weight(1f),
                    color = colors.title,
                    fontFamily = RubikFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 24.sp,
                    textAlign = TextAlign.Center,
                    lineHeight = 28.sp,
                    style = TextStyle(shadow = headingShadow),
                )
                Spacer(Modifier.size(40.dp))
            }
            Text(
                text = "Stay focused and $beeName fills the jar",
                modifier = Modifier.padding(top = 4.dp, start = 12.dp, end = 12.dp),
                color = colors.subtitle,
                fontFamily = RubikFontFamily,
                fontWeight = FontWeight.Medium,
                fontSize = 15.sp,
                lineHeight = 20.sp,
                textAlign = TextAlign.Center,
                style = TextStyle(shadow = headingShadow),
            )
            BoxWithConstraints(
                Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .padding(vertical = 8.dp),
            ) {
                val side = minOf(maxWidth, maxHeight, 400.dp)
                CollectingBadge(
                    fill = fill,
                    fly = fly,
                    flap = flap,
                    flying = running,
                    dropT = dropFall.value,
                    progress = ringProgress.value,
                    beeName = beeName,
                    modifier = Modifier
                        .size(side)
                        .align(Alignment.Center),
                )
            }
            AreaChip(
                area = area,
                colors = colors,
                onSelect = onSelect,
            )
            Text(
                text = "%02d:%02d".format(elapsed / 60, elapsed % 60),
                modifier = Modifier
                    .padding(top = 6.dp, bottom = 4.dp)
                    .semantics {
                        contentDescription = "%d minutes and %d seconds focused".format(
                            elapsed / 60,
                            elapsed % 60,
                        )
                    },
                color = colors.timer,
                fontFamily = RubikFontFamily,
                fontWeight = FontWeight.ExtraBold,
                fontSize = 76.sp,
                lineHeight = 80.sp,
                letterSpacing = (-1.5).sp,
                style = TextStyle(shadow = headingShadow),
            )
            CollectButton(
                running = running,
                elapsed = elapsed,
                colors = colors,
                onClick = onToggle,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
            )
            HoneyPace(
                colors = colors,
                shadow = headingShadow,
                modifier = Modifier.padding(top = 14.dp),
            )
        }
    }
}

@Composable
private fun CollectingBadge(
    fill: Float,
    fly: Float,
    flap: Float,
    flying: Boolean,
    dropT: Float,
    progress: Float,
    beeName: String,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier.semantics { contentDescription = "$beeName filling a honey jar" },
        contentAlignment = Alignment.Center,
    ) {
        Box(
            Modifier
                .fillMaxSize(0.91f)
                .dropShadow(
                    shape = CircleShape,
                    shadow = DropShadow(
                        radius = 10.dp,
                        color = WarmShadow,
                        spread = 0.dp,
                        offset = DpOffset(0.dp, 4.dp),
                        alpha = 0.22f,
                    ),
                ),
        )
        Canvas(Modifier.fillMaxSize()) {
            drawCollectingScene(fill, fly, flap, flying, dropT, progress)
        }
    }
}

private fun DrawScope.drawCollectingScene(
    fill: Float,
    fly: Float,
    flap: Float,
    flying: Boolean,
    dropT: Float,
    progress: Float,
) {
    val scene = size.minDimension
    val center = Offset(size.width / 2f, size.height / 2f)
    val badgeRadius = scene * 0.04f
    val ringThickness = 16.dp.toPx()
    val outerRadius = scene * 0.5f - (badgeRadius - ringThickness / 2f)
    val radius = outerRadius - ringThickness

    val sceneClip = Path().apply { addOval(Rect(center, radius)) }
    drawPath(sceneClip, sceneSkyBrush(center, radius))
    clipPath(sceneClip) {
        drawOval(
            GrassDeep,
            topLeft = Offset(center.x - radius * 0.82f, center.y + radius * 0.38f),
            size = Size(radius * 1.64f, radius * 0.44f),
        )
        drawOval(
            Grass,
            topLeft = Offset(center.x - radius * 0.74f, center.y + radius * 0.36f),
            size = Size(radius * 1.48f, radius * 0.36f),
        )
    }

    val meadow = center.y + radius * 0.62f
    flower(Offset(center.x - radius * 0.70f, meadow - radius * 0.02f), PetalPink, 5, scene * 0.11f, false)
    flower(Offset(center.x + radius * 0.68f, meadow), Color.White, 6, scene * 0.10f, true)
    flower(Offset(center.x - radius * 0.42f, meadow + radius * 0.02f), PetalLavender, 5, scene * 0.09f, false)

    val jarW = scene * 0.18f
    val jarH = scene * 0.165f
    val jarLeft = center.x - jarW / 2f
    val jarTop = center.y + radius * 0.10f
    drawJar(jarLeft, jarTop, jarW, jarH, fill)

    flower(Offset(center.x - radius * 0.58f, meadow + radius * 0.06f), PetalCream, 6, scene * 0.08f, false)
    flower(Offset(center.x - radius * 0.22f, meadow + radius * 0.08f), Color.White, 5, scene * 0.075f, true)
    flower(Offset(center.x + radius * 0.22f, meadow + radius * 0.07f), PetalPink, 5, scene * 0.085f, false)
    flower(Offset(center.x + radius * 0.48f, meadow + radius * 0.05f), PetalLavender, 6, scene * 0.09f, false)
    flower(Offset(center.x + radius * 0.08f, meadow + radius * 0.09f), BeeYellow, 6, scene * 0.07f, false)

    val beeSize = scene * 0.18f
    val rest = Offset(center.x + radius * 0.05f, jarTop - beeSize * 0.38f)
    val (beeCenter, bank) = if (flying) {
        val orbit = fly * 2f * PI.toFloat()
        val pos = Offset(
            center.x + sin(orbit) * radius * 0.40f,
            center.y - radius * 0.10f + sin(orbit * 2f) * radius * 0.22f,
        )
        val lookAhead = orbit + 0.12f
        val ahead = Offset(
            center.x + sin(lookAhead) * radius * 0.40f,
            center.y - radius * 0.10f + sin(lookAhead * 2f) * radius * 0.22f,
        )
        val tilt = (atan2(ahead.y - pos.y, ahead.x - pos.x) * 180f / PI.toFloat())
            .coerceIn(-20f, 20f)
        pos to tilt
    } else {
        rest to 0f
    }
    drawBee(beeCenter, beeSize, if (flying) flap else 0.5f, bank)
    val lidTop = jarTop - jarH * 0.13f * 0.72f
    drawFallingDrop(
        from = Offset(beeCenter.x, beeCenter.y + beeSize * 0.22f),
        to = Offset(center.x, lidTop),
        t = dropT,
        radius = scene * 0.018f,
    )
    drawFocusRing(center, outerRadius, radius, progress, badgeRadius)
}

private fun DrawScope.drawJar(
    left: Float,
    top: Float,
    width: Float,
    height: Float,
    fill: Float, // 0f..1f
    layers: Int = 5,
) {
    val neckInset = width * 0.14f
    val neckHeight = height * 0.10f
    val shoulderY = top + neckHeight + height * 0.12f
    val bottom = top + height
    val right = left + width
    val corner = width * 0.20f

    // 1. Soft ground shadow
    drawOval(
        color = Color(0x1F000000),
        topLeft = Offset(left + width * 0.06f, bottom - height * 0.05f),
        size = Size(width * 0.88f, height * 0.13f),
    )

    // 2. Classic jar silhouette (neck -> rounded shoulders -> tapered base)
    val body = Path().apply {
        moveTo(left + neckInset, top)
        lineTo(right - neckInset, top)
        lineTo(right - neckInset, top + neckHeight)
        // Right shoulder
        cubicTo(
            right - neckInset, shoulderY * 0.5f + (top + neckHeight) * 0.5f,
            right, top + neckHeight,
            right, shoulderY,
        )
        // Right wall & bottom-right curve
        lineTo(right, bottom - corner)
        cubicTo(right, bottom, right - corner * 0.35f, bottom, right - corner, bottom)
        // Bottom & bottom-left curve
        lineTo(left + corner, bottom)
        cubicTo(left + corner * 0.35f, bottom, left, bottom, left, bottom - corner)
        // Left wall & left shoulder
        lineTo(left, shoulderY)
        cubicTo(
            left, top + neckHeight,
            left + neckInset, shoulderY * 0.5f + (top + neckHeight) * 0.5f,
            left + neckInset, top + neckHeight,
        )
        close()
    }

    // 3. Glass base fill (subtle warm tint)
    drawPath(
        path = body,
        brush = Brush.horizontalGradient(
            colors = listOf(Color(0xFFFFFDF9), Color(0xFFFDF5E8), Color(0xFFF5E9D6)),
            startX = left,
            endX = right,
        ),
    )

    // 4. Layer-by-layer honey fill
    val clampedFill = fill.coerceIn(0f, 1f)
    val fillableTop = top + neckHeight + height * 0.04f
    val fillableHeight = bottom - fillableTop
    val layerHeight = fillableHeight / layers
    val totalFillHeight = fillableHeight * clampedFill

    val layerColors = listOf(
        HoneyDeep,
        Color(0xFFD9821E),
        Honey,
        Color(0xFFF4B63D),
        HoneyLight,
    )

    if (clampedFill > 0f) {
        clipPath(body) {
            for (i in 0 until layers) {
                val layerBottom = bottom - i * layerHeight
                val filledInThisLayer = (totalFillHeight - i * layerHeight).coerceIn(0f, layerHeight)

                if (filledInThisLayer <= 0f) break

                val currentTop = layerBottom - filledInThisLayer
                val baseColor = layerColors[i % layerColors.size]

                // Main honey band
                drawRect(
                    color = baseColor,
                    topLeft = Offset(left, currentTop),
                    size = Size(width, filledInThisLayer + 1f), // +1f avoids hairline gaps
                )

                // Subtle divider line between completed layers
                if (i > 0) {
                    drawLine(
                        color = JarInk.copy(alpha = 0.14f),
                        start = Offset(left, layerBottom),
                        end = Offset(right, layerBottom),
                        strokeWidth = width * 0.012f,
                    )
                }

                // Top surface highlight (meniscus) on the active top layer
                val isTopLayer = (i == layers - 1) || (totalFillHeight <= (i + 1) * layerHeight)
                if (isTopLayer) {
                    drawRect(
                        color = Color.White.copy(alpha = 0.28f),
                        topLeft = Offset(left, currentTop),
                        size = Size(width, height * 0.022f),
                    )
                }
            }

            // Soft inner right-side shading for 3D roundness
            drawRect(
                brush = Brush.horizontalGradient(
                    colors = listOf(Color.Transparent, Color(0x18000000)),
                    startX = left + width * 0.72f,
                    endX = right,
                ),
                topLeft = Offset(left + width * 0.72f, top),
                size = Size(width * 0.28f, height),
            )
        }
    }

    // 5. Glass highlights (drawn outside fill check so empty jar still looks like glass)
    val highlightLeft = left + width * 0.11f
    drawRoundRect(
        color = Color.White.copy(alpha = 0.55f),
        topLeft = Offset(highlightLeft, shoulderY + height * 0.03f),
        size = Size(width * 0.065f, height * 0.34f),
        cornerRadius = CornerRadius(width * 0.04f, width * 0.04f),
    )
    drawRoundRect(
        color = Color.White.copy(alpha = 0.55f),
        topLeft = Offset(highlightLeft, shoulderY + height * 0.42f),
        size = Size(width * 0.065f, height * 0.07f),
        cornerRadius = CornerRadius(width * 0.04f, width * 0.04f),
    )

    // 6. Jar outline
    drawPath(
        path = body,
        color = JarInk,
        style = Stroke(width = width * 0.036f, join = StrokeJoin.Round),
    )

    // 7. Illustrated lid (collar + ribbed cap)
    val lidWidth = width - neckInset * 1.4f
    val lidLeft = left + (width - lidWidth) / 2f
    val lidHeight = height * 0.13f
    val lidTop = top - lidHeight * 0.72f
    val lidRadius = CornerRadius(lidHeight * 0.35f, lidHeight * 0.35f)

    drawRoundRect(
        brush = Brush.verticalGradient(
            colors = listOf(Color(0xFFF2BC60), Color(0xFFC9802B), Color(0xFF94561E)),
            startY = lidTop,
            endY = lidTop + lidHeight,
        ),
        topLeft = Offset(lidLeft, lidTop),
        size = Size(lidWidth, lidHeight),
        cornerRadius = lidRadius,
    )

    // Lid top specular strip
    drawRoundRect(
        color = Color.White.copy(alpha = 0.30f),
        topLeft = Offset(lidLeft + lidWidth * 0.08f, lidTop + lidHeight * 0.16f),
        size = Size(lidWidth * 0.84f, lidHeight * 0.20f),
        cornerRadius = CornerRadius(lidHeight * 0.15f, lidHeight * 0.15f),
    )

    // Subtle vertical lid ribs
    val ribCount = 5
    val ribSpacing = lidWidth / (ribCount + 1)
    for (r in 1..ribCount) {
        val x = lidLeft + ribSpacing * r
        drawLine(
            color = JarInk.copy(alpha = 0.25f),
            start = Offset(x, lidTop + lidHeight * 0.25f),
            end = Offset(x, lidTop + lidHeight * 0.85f),
            strokeWidth = width * 0.015f,
            cap = StrokeCap.Round,
        )
    }

    // Lid outline
    drawRoundRect(
        color = JarInk,
        topLeft = Offset(lidLeft, lidTop),
        size = Size(lidWidth, lidHeight),
        cornerRadius = lidRadius,
        style = Stroke(width = width * 0.032f, join = StrokeJoin.Round),
    )
}

private fun DrawScope.honeyDrip(center: Offset, radius: Float) {
    val topY = center.y - radius * 1.2f
    val bottomY = center.y + radius

    val path = Path().apply {
        moveTo(center.x, topY)
        // Right side: tapers from top, rounds out smoothly at bottom
        cubicTo(
            center.x + radius * 0.35f, center.y - radius * 0.4f,
            center.x + radius * 1.15f, bottomY,
            center.x, bottomY
        )
        // Left side: mirrors the right
        cubicTo(
            center.x - radius * 1.15f, bottomY,
            center.x - radius * 0.35f, center.y - radius * 0.4f,
            center.x, topY
        )
        close()
    }

    drawPath(path, Honey)
    drawPath(
        path = path,
        color = JarInk,
        style = Stroke(width = radius * 0.32f, join = StrokeJoin.Round)
    )
}

private fun DrawScope.drawFallingDrop(
    from: Offset,
    to: Offset,
    t: Float,
    radius: Float,
) {
    if (t <= 0f || t >= 1f) return
    val fall = t * t
    val control = Offset((from.x + to.x) / 2f + radius * 1.6f, min(from.y, to.y) - radius * 3.4f)
    val pos = Offset(
        (1f - fall) * (1f - fall) * from.x + 2f * (1f - fall) * fall * control.x + fall * fall * to.x,
        (1f - fall) * (1f - fall) * from.y + 2f * (1f - fall) * fall * control.y + fall * fall * to.y,
    )
    val dropRadius = radius * (1.12f - t * 0.2f)
    if (pos.y + dropRadius >= to.y) return
    honeyDrip(pos, dropRadius)
}

private fun DrawScope.drawBee(
    center: Offset,
    sizePx: Float,
    flap: Float, // 0f..1f
    tilt: Float,
) {
    val unit = sizePx / 72f
    val ink = Color(0xFF1A1A1A)
    val stroke = Stroke(width = 2.6f, cap = StrokeCap.Round, join = StrokeJoin.Round)

    fun wingPath(dir: Float, length: Float, halfWidth: Float) = Path().apply {
        moveTo(0f, 0f)
        cubicTo(
            dir * length * 0.35f, -halfWidth * 1.15f,
            dir * length * 1.05f, -halfWidth * 0.85f,
            dir * length, 0f,
        )
        cubicTo(
            dir * length * 1.05f, halfWidth * 0.85f,
            dir * length * 0.35f, halfWidth * 1.15f,
            0f, 0f,
        )
        close()
    }

    withTransform({
        translate(left = center.x, top = center.y)
        rotate(degrees = tilt, pivot = Offset.Zero)
        scale(scaleX = unit, scaleY = unit, pivot = Offset.Zero)
    }) {
        // 1. Antennae (behind head)
        for (dir in listOf(-1f, 1f)) {
            val antenna = Path().apply {
                moveTo(dir * 4f, -21f)
                cubicTo(
                    dir * 6f, -31f,
                    dir * 12f, -35f,
                    dir * 16f, -32f,
                )
            }
            drawPath(antenna, ink, style = Stroke(width = 2.3f, cap = StrokeCap.Round))
            rotate(degrees = dir * 25f, pivot = Offset(dir * 16.5f, -31.5f)) {
                drawOval(
                    color = ink,
                    topLeft = Offset(dir * 16.5f - 2.6f, -31.5f - 3.6f),
                    size = Size(5.2f, 7.2f),
                )
            }
        }

        // 2. Stinger (bottom tip)
        val stinger = Path().apply {
            moveTo(-3.5f, 18f)
            lineTo(0f, 27f)
            lineTo(3.5f, 18f)
            close()
        }
        drawPath(stinger, ink)

        // 3. Body & curved stripes
        val bodyRect = Rect(Offset(-15f, -23f), Size(30f, 43f))
        val bodyPath = Path().apply { addOval(bodyRect) }
        drawPath(bodyPath, BeeYellow)

        clipPath(bodyPath) {
            // Solid black head cap
            drawRect(ink, Offset(-16f, -24f), Size(32f, 12.5f))

            // Slightly curved black stripes for a rounded 3D feel
            val stripeYs = listOf(-4.5f, 8.5f)
            for (y in stripeYs) {
                val stripe = Path().apply {
                    moveTo(-16f, y)
                    quadraticTo(0f, y - 3f, 16f, y)
                    lineTo(16f, y + 6.5f)
                    quadraticTo(0f, y + 3.5f, -16f, y + 6.5f)
                    close()
                }
                drawPath(stripe, ink)
            }
        }
        drawPath(bodyPath, ink, style = stroke)

        // 4. Double wings (drawn over body edges like the reference)
        val flapAngle = (flap - 0.5f) * 16f
        for (dir in listOf(-1f, 1f)) {
            val pivot = Offset(dir * 5f, -3f)
            withTransform({
                translate(left = pivot.x, top = pivot.y)
                rotate(degrees = dir * flapAngle, pivot = Offset.Zero)
            }) {
                // Smaller hind wing (drawn behind forewing)
                rotate(degrees = dir * 24f, pivot = Offset.Zero) {
                    val lowerWing = wingPath(dir, length = 22f, halfWidth = 8.5f)
                    drawPath(lowerWing, Color.White)
                    drawPath(lowerWing, ink, style = stroke)
                }
                // Larger forewing
                rotate(degrees = dir * -12f, pivot = Offset.Zero) {
                    val upperWing = wingPath(dir, length = 28f, halfWidth = 11.5f)
                    drawPath(upperWing, Color.White)
                    drawPath(upperWing, ink, style = stroke)
                }
            }
        }
    }
}

private fun DrawScope.flower(
    stemBase: Offset,
    petal: Color,
    petals: Int,
    height: Float,
    outlined: Boolean,
) {
    val bloom = stemBase + Offset(0f, -height)
    drawLine(Stem, stemBase, bloom, strokeWidth = height * 0.08f, cap = StrokeCap.Round)
    val leafCenter = stemBase + Offset(height * 0.02f, -height * 0.38f)
    rotate(degrees = -52f, pivot = leafCenter) {
        drawOval(
            Leaf,
            topLeft = leafCenter,
            size = Size(height * 0.34f, height * 0.16f),
        )
    }
    val petalLength = height * 0.46f
    val petalWidth = height * 0.24f
    repeat(petals) { index ->
        val angle = -90f + index * (360f / petals)
        rotate(degrees = angle, pivot = bloom) {
            val topLeft = Offset(bloom.x - petalWidth / 2f, bloom.y - petalLength)
            val petalSize = Size(petalWidth, petalLength * 0.62f)
            drawOval(petal, topLeft, petalSize)
            if (outlined) {
                drawOval(
                    Color(0xFFE4D0AE),
                    topLeft,
                    petalSize,
                    style = Stroke(width = 1.1.dp.toPx()),
                )
            }
        }
    }
    drawCircle(BeeYellow, height * 0.16f, bloom)
    drawCircle(Color.White.copy(alpha = 0.8f), height * 0.05f, bloom + Offset(-height * 0.04f, -height * 0.04f))
}

private fun DrawScope.drawFocusRing(
    center: Offset,
    outerRadius: Float,
    innerRadius: Float,
    progress: Float,
    badgeRadius: Float,
) {
    val track = ringPath(center, outerRadius, innerRadius)
    val sky = sceneSkyBrush(center, innerRadius)
    drawPath(track, Color.White.copy(alpha = 0.50f))
    val sweep = progress.coerceIn(0f, 1f) * 360f
    val mid = (outerRadius + innerRadius) / 2f
    val capRadius = (outerRadius - innerRadius) / 2f
    if (sweep >= 359.5f) {
        drawPath(track, sky)
    } else if (sweep > 0f) {
        drawPath(
            annularSector(center, outerRadius, innerRadius, -90f, sweep),
            sky,
        )
        val start = pointOnRing(center, mid, -90.0)
        val end = pointOnRing(center, mid, -90.0 + sweep)
        drawCircle(sceneSkyAt(center, innerRadius, start.y), capRadius, start)
        drawCircle(sceneSkyAt(center, innerRadius, end.y), capRadius, end)
    }
    drawHexBadge(pointOnRing(center, mid, -90.0 + sweep), badgeRadius)
}

private fun sceneSkyBrush(center: Offset, radius: Float): Brush =
    Brush.verticalGradient(
        listOf(SceneCream, SceneCreamWarm),
        startY = center.y - radius,
        endY = center.y + radius,
    )

private fun sceneSkyAt(center: Offset, radius: Float, y: Float): Color {
    val t = ((y - (center.y - radius)) / (radius * 2f)).coerceIn(0f, 1f)
    return lerp(SceneCream, SceneCreamWarm, t)
}

private fun pointOnRing(center: Offset, radius: Float, angleDeg: Double): Offset {
    val angle = Math.toRadians(angleDeg)
    return Offset(
        center.x + cos(angle).toFloat() * radius,
        center.y + sin(angle).toFloat() * radius,
    )
}

private fun ringPath(center: Offset, outerRadius: Float, innerRadius: Float): Path =
    Path().apply {
        fillType = PathFillType.EvenOdd
        addOval(Rect(center, outerRadius))
        addOval(Rect(center, innerRadius))
    }

private fun annularSector(
    center: Offset,
    outerRadius: Float,
    innerRadius: Float,
    startAngle: Float,
    sweepAngle: Float,
): Path {
    val startRad = Math.toRadians(startAngle.toDouble())
    val endAngle = startAngle + sweepAngle
    val endRad = Math.toRadians(endAngle.toDouble())
    return Path().apply {
        moveTo(
            center.x + cos(startRad).toFloat() * outerRadius,
            center.y + sin(startRad).toFloat() * outerRadius,
        )
        arcTo(Rect(center, outerRadius), startAngle, sweepAngle, forceMoveTo = false)
        lineTo(
            center.x + cos(endRad).toFloat() * innerRadius,
            center.y + sin(endRad).toFloat() * innerRadius,
        )
        arcTo(Rect(center, innerRadius), endAngle, -sweepAngle, forceMoveTo = false)
        close()
    }
}

private fun DrawScope.drawHexBadge(center: Offset, radius: Float) {
    drawCircle(Color.White, radius, center)
    drawPath(hexagon(center, radius * 0.62f), Honey)
}

private fun DrawScope.drawHoneycomb(
    radius: Float,
    color: Color,
    stroke: Float,
    offset: Offset = Offset.Zero,
    fill: Color? = null,
) {
    val width = 1.7320508f * radius
    val rowHeight = 1.5f * radius
    var row = 0
    var y = -radius + offset.y
    val join = Stroke(width = stroke, join = StrokeJoin.Round)
    while (y < size.height + radius) {
        val rowShift = if (row % 2 == 0) 0f else width / 2f
        var x = -radius + rowShift + offset.x
        while (x < size.width + radius) {
            val cell = hexagon(Offset(x, y), radius)
            if (fill != null) drawPath(cell, fill)
            drawPath(cell, color, style = join)
            x += width
        }
        y += rowHeight
        row += 1
    }
}

private fun hexagon(center: Offset, radius: Float): Path {
    val path = Path()
    for (i in 0 until 6) {
        val angle = Math.toRadians((60 * i - 90).toDouble())
        val x = center.x + cos(angle).toFloat() * radius
        val y = center.y + sin(angle).toFloat() * radius
        if (i == 0) path.moveTo(x, y) else path.lineTo(x, y)
    }
    path.close()
    return path
}

@Composable
private fun AreaChip(
    area: LifeArea,
    colors: FocusColors,
    onSelect: (LifeArea) -> Unit,
) {
    var expanded by remember { mutableStateOf(false) }
    val turn by animateFloatAsState(
        targetValue = if (expanded) 180f else 0f,
        animationSpec = tween(durationMillis = 180, easing = FastOutSlowInEasing),
        label = "chevron",
    )
    val menuShape = RoundedCornerShape(22.dp)
    val menuMinWidth = 228.dp
    val density = LocalDensity.current
    var chipWidthPx by remember { mutableIntStateOf(0) }
    var menuWidthPx by remember { mutableIntStateOf(0) }
    val menuOffsetX = with(density) {
        val menuWidth = if (menuWidthPx == 0) menuMinWidth.roundToPx() else menuWidthPx
        ((chipWidthPx - menuWidth) / 2f).toDp()
    }
    Box(Modifier.onSizeChanged { chipWidthPx = it.width }) {
        Row(
            Modifier
                .dropShadow(
                    shape = CircleShape,
                    shadow = DropShadow(
                        radius = 8.dp,
                        color = WarmShadow,
                        spread = 0.dp,
                        offset = DpOffset(0.dp, 2.dp),
                        alpha = 0.22f,
                    ),
                )
                .clip(CircleShape)
                .background(colors.chip)
                .clickable(
                    role = Role.Button,
                    onClick = { expanded = true },
                )
                .semantics { contentDescription = "Focus area, ${area.label}" }
                .padding(start = 8.dp, end = 12.dp, top = 8.dp, bottom = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            AreaSwatch(area)
            Text(
                text = area.label,
                modifier = Modifier.padding(start = 8.dp, end = 4.dp),
                color = colors.chipInk,
                fontFamily = RubikFontFamily,
                fontWeight = FontWeight.SemiBold,
                fontSize = 16.sp,
            )
            Image(
                painter = painterResource(R.drawable.ic_chevron_down),
                contentDescription = null,
                modifier = Modifier
                    .size(18.dp)
                    .graphicsLayer { rotationZ = turn },
                colorFilter = ColorFilter.tint(colors.chipInk),
            )
        }
        DropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false },
            modifier = Modifier
                .widthIn(min = menuMinWidth)
                .onSizeChanged { menuWidthPx = it.width },
            offset = DpOffset(menuOffsetX, 10.dp),
            shape = menuShape,
            containerColor = colors.chip,
            tonalElevation = 0.dp,
            shadowElevation = 0.dp,
        ) {
            Spacer(Modifier.height(6.dp))
            LifeArea.entries.forEach { choice ->
                val chosen = choice == area
                Row(
                    Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 8.dp, vertical = 3.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .background(
                            if (chosen) areaVisual(choice).color.copy(alpha = 0.18f)
                            else Color.Transparent,
                        )
                        .clickable(
                            role = Role.Button,
                            onClick = {
                                onSelect(choice)
                                expanded = false
                            },
                        )
                        .padding(horizontal = 10.dp, vertical = 10.dp)
                        .semantics {
                            contentDescription = if (chosen) {
                                "${choice.label}, selected"
                            } else {
                                choice.label
                            }
                        },
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    AreaSwatch(choice)
                    Text(
                        text = choice.label,
                        modifier = Modifier.padding(start = 10.dp),
                        color = colors.chipInk,
                        fontFamily = RubikFontFamily,
                        fontWeight = if (chosen) FontWeight.Bold else FontWeight.Medium,
                        fontSize = 15.sp,
                    )
                }
            }
            Spacer(Modifier.height(6.dp))
        }
    }
}

@Composable
private fun AreaSwatch(area: LifeArea) {
    Box(
        Modifier
            .size(22.dp)
            .clip(CircleShape)
            .background(areaVisual(area).color.pastel()),
    )
}

@Composable
private fun CollectButton(
    running: Boolean,
    elapsed: Int,
    colors: FocusColors,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed) 0.96f else 1f,
        animationSpec = spring(dampingRatio = 0.62f, stiffness = Spring.StiffnessMedium),
        label = "press",
    )
    val paused = !running && elapsed > 0
    val label = when {
        running -> "Pause"
        paused -> "Resume"
        else -> "Start Collecting"
    }
    val shape = RoundedCornerShape(50)
    Box(
        modifier
            .height(56.dp)
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .dropShadow(
                shape = shape,
                shadow = DropShadow(
                    radius = if (pressed) 4.dp else 8.dp,
                    color = WarmShadow,
                    spread = 0.dp,
                    offset = DpOffset(0.dp, if (pressed) 1.dp else 3.dp),
                    alpha = if (pressed) 0.14f else 0.24f,
                ),
            )
            .clip(shape)
            .background(colors.button)
            .clickable(
                interactionSource = interaction,
                indication = null,
                role = Role.Button,
                onClick = onClick,
            )
            .semantics { contentDescription = label },
        contentAlignment = Alignment.Center,
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Image(
                painter = painterResource(
                    if (running) R.drawable.ic_pause else R.drawable.ic_play,
                ),
                contentDescription = null,
                modifier = Modifier.size(16.dp),
                colorFilter = ColorFilter.tint(colors.buttonInk),
            )
            Spacer(Modifier.size(10.dp))
            Text(
                text = label,
                color = colors.buttonInk,
                fontFamily = RubikFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 18.sp,
            )
        }
    }
}

@Composable
private fun HoneyPace(
    colors: FocusColors,
    shadow: Shadow,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Image(
            painter = painterResource(R.drawable.honey),
            contentDescription = null,
            modifier = Modifier.size(20.dp),
        )
        Text(
            text = "+${HoneyRules.FOCUS_HONEY} honey every ${HoneyRules.FOCUS_BLOCK_MINUTES} minutes focused",
            modifier = Modifier.padding(start = 6.dp),
            color = colors.footer,
            fontFamily = RubikFontFamily,
            fontWeight = FontWeight.Medium,
            fontSize = 13.sp,
            style = TextStyle(shadow = shadow),
        )
    }
}

@Composable
private fun BackChevron(
    onBack: () -> Unit,
    shadow: Shadow,
    modifier: Modifier = Modifier,
) {
    val density = LocalDensity.current
    val iconSize = 28.dp
    Box(
        modifier
            .size(40.dp)
            .clickable(
                role = Role.Button,
                onClick = onBack,
                interactionSource = remember { MutableInteractionSource() },
                indication = ripple(color = Color.White.copy(alpha = 0.35f), bounded = false),
            ),
        contentAlignment = Alignment.Center,
    ) {
        Image(
            painter = painterResource(R.drawable.ic_chevron_down),
            contentDescription = null,
            modifier = Modifier
                .offset(y = with(density) { shadow.offset.y.toDp() })
                .size(iconSize)
                .graphicsLayer { rotationZ = 90f }
                .blur(
                    radius = with(density) { shadow.blurRadius.toDp() },
                    edgeTreatment = BlurredEdgeTreatment.Unbounded,
                ),
            colorFilter = ColorFilter.tint(shadow.color),
        )
        Image(
            painter = painterResource(R.drawable.ic_chevron_down),
            contentDescription = "Back",
            modifier = Modifier
                .size(iconSize)
                .graphicsLayer { rotationZ = 90f },
            colorFilter = ColorFilter.tint(Color.White),
        )
    }
}

private fun Color.pastel(): Color = copy(
    red = red + (1f - red) * 0.28f,
    green = green + (1f - green) * 0.28f,
    blue = blue + (1f - blue) * 0.28f,
)
