package com.devforgely.beeproductive.ui.shop

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutLinearInEasing
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.Orientation
import androidx.compose.foundation.gestures.draggable
import androidx.compose.foundation.gestures.rememberDraggableState
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.itemsIndexed
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.requiredSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.input.nestedscroll.NestedScrollConnection
import androidx.compose.ui.input.nestedscroll.NestedScrollSource
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.lerp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.zIndex
import androidx.core.view.WindowCompat
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import coil3.ImageLoader
import coil3.compose.AsyncImage
import coil3.request.ImageRequest
import coil3.svg.SvgDecoder
import com.airbnb.lottie.LottieComposition
import com.airbnb.lottie.compose.LottieAnimation
import com.airbnb.lottie.compose.LottieCompositionResult
import com.airbnb.lottie.compose.LottieCompositionSpec
import com.airbnb.lottie.compose.LottieConstants
import com.airbnb.lottie.compose.animateLottieCompositionAsState
import com.airbnb.lottie.compose.rememberLottieComposition
import com.devforgely.beeproductive.R
import com.devforgely.beeproductive.core.theme.Blush
import com.devforgely.beeproductive.core.theme.HoneyGold
import com.devforgely.beeproductive.core.theme.RubikFontFamily
import com.devforgely.beeproductive.core.theme.SageDeep
import com.devforgely.beeproductive.core.theme.Sky
import com.devforgely.beeproductive.domain.model.Cosmetic
import com.devforgely.beeproductive.domain.model.CosmeticCatalog
import com.devforgely.beeproductive.domain.model.CosmeticKind
import com.devforgely.beeproductive.domain.model.HoneyRules
import com.devforgely.beeproductive.domain.model.ShopOutcome
import com.devforgely.beeproductive.ui.HiveViewModel
import com.devforgely.beeproductive.ui.common.HoneyBalanceChip
import com.devforgely.beeproductive.ui.onboarding.readDotLottieAnimation
import com.devforgely.beeproductive.ui.onboarding.rememberBeeTraitsComposition
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.first
import java.time.LocalDateTime
import kotlin.math.PI
import kotlin.math.sin
import kotlin.time.Duration.Companion.seconds

private val ShopSky = Color(0xFF4EC6F5)
private val PlusCard = Color(0xFF8090F6)
private val PlusBorder = Color(0xFFD2F1FC)
private val PlusInk = Color(0xFF3D4458)
private val BrambleName = Color(0xFFDC3A32)
private val BrambleLine = Color(0xFF4A4A4A)
private val Wood = Color(0xFFB57532)
private val WoodSelected = Color(0xFFDCA15A)
private val Ceiling = Color(0xFF3C2618)
private val CeilingLip = Color(0xFF2A1A10)
private val PostFace = Color(0xFFA86B32)
private val PostEdge = Color(0xFF7C4E22)
private val FreePill = Color(0xFFFFE7A0)
private val FreeInk = Color(0xFFC47A1A)
private val RefreshBlue = Color(0xFF3DB7EA)
private val ShelfShape = RoundedCornerShape(topStart = 14.dp, topEnd = 14.dp)
private val CardShape = RoundedCornerShape(22.dp)

// Body midpoint of the bear artwork. The lower half of the body continues behind the shelf.
private const val BearAboveShelf = 0.78f

private data class Swatch(val face: Color, val lip: Color)

private val swatches = listOf(
    Swatch(Color(0xFF7EDAF5), Color(0xFF3EAFD4)),
    Swatch(Color(0xFFC9A4F2), Color(0xFF9A6AD4)),
    Swatch(Color(0xFFF6B0CC), Color(0xFFE07AA4)),
)

private enum class BearClip {
    Welcome,
    Idle,
    Happy,
}

private enum class ShopMode(val label: String, val icon: Int) {
    Catalog("Catalog", R.drawable.catalog),
    Owned("Owned", R.drawable.owned),
}

private enum class ShopShelf(val label: String, val kind: CosmeticKind, val icon: Int) {
    Furniture("Furniture", CosmeticKind.FURNITURE, R.drawable.furniture),
    Wallpaper("Wallpaper", CosmeticKind.WALLPAPER, R.drawable.wallpaper),
    Flooring("Flooring", CosmeticKind.FLOORING, R.drawable.flooring),
    Travel("Travel", CosmeticKind.TRAVEL, R.drawable.travel),
}

private val brambleLines = listOf(
    "I love honey. I would wear it, if it would stay put.",
    "Sticky paws, happy heart. That is shop policy.",
    "I tried the ribbon. For quality. It passed.",
    "One spoon of honey and the day behaves.",
    "Those crumbs are sentimental. Leave them.",
    "The bee brings the honey. I bring the appetite.",
)

@Composable
fun ShopView(
    onClose: () -> Unit = {},
    onSupport: () -> Unit = {},
    viewModel: HiveViewModel = hiltViewModel(),
) {
    val snapshot by viewModel.snapshot.collectAsState()
    val prefs by viewModel.prefs.collectAsState()
    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = view.context.findActivity()?.window ?: return@SideEffect
            WindowCompat.getInsetsController(window, view).isAppearanceLightStatusBars = false
        }
        DisposableEffect(Unit) {
            onDispose {
                val window = view.context.findActivity()?.window ?: return@onDispose
                WindowCompat.getInsetsController(window, view).isAppearanceLightStatusBars = true
            }
        }
    }
    val bottomInset = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()
    val bee = snapshot.bee
    val wearing = bee?.shownCosmeticIds().orEmpty()
    var mode by remember { mutableStateOf(ShopMode.Catalog) }
    var shelf by remember { mutableStateOf(ShopShelf.Furniture) }
    var shift by remember { mutableIntStateOf(0) }
    var note by remember { mutableStateOf<String?>(null) }
    var pendingSale by remember { mutableStateOf<Cosmetic?>(null) }
    var pendingBuy by remember { mutableStateOf<Cosmetic?>(null) }
    var lineIndex by remember { mutableIntStateOf(0) }
    var bearReaction by remember { mutableIntStateOf(0) }
    var now by remember { mutableStateOf(LocalDateTime.now()) }
    val entrance = remember { Animatable(0f) }
    val spin = remember { Animatable(0f) }

    LaunchedEffect(Unit) {
        entrance.animateTo(1f, tween(durationMillis = 420, easing = FastOutSlowInEasing))
    }
    LaunchedEffect(Unit) {
        while (true) {
            delay(1.seconds)
            now = LocalDateTime.now()
        }
    }
    LaunchedEffect(note) {
        if (note != null) {
            delay(3.2.seconds)
            note = null
        }
    }
    LaunchedEffect(Unit) {
        while (true) {
            delay(5.4.seconds)
            if (note == null) lineIndex = (lineIndex + 1) % brambleLines.size
        }
    }
    LaunchedEffect(shift) {
        if (shift == 0) return@LaunchedEffect
        spin.animateTo(shift * 180f, tween(durationMillis = 280, easing = FastOutSlowInEasing))
    }

    val pool = remember(shelf, mode, snapshot.ownedIds, now.toLocalDate(), shift) {
        val ofKind = CosmeticCatalog.all.filter { it.kind == shelf.kind }
        val starters = CosmeticCatalog.starters.filter { it.kind == shelf.kind }
        if (mode == ShopMode.Owned) {
            starters + ofKind.filter { it.id in snapshot.ownedIds }
        } else {
            featured(ofKind, shift, now.dayOfYear)
        }
    }
    val emptyText = when {
        shelf == ShopShelf.Travel -> "New places are still on the wing."
        mode == ShopMode.Owned -> "Nothing kept here yet."
        else -> "Nothing on this shelf yet."
    }
    val appear = entrance.value

    Box(
        Modifier
            .fillMaxSize()
            .background(ShopSky),
    ) {
        Column(Modifier.fillMaxSize()) {
            ShopTopBar(
                balance = snapshot.balance,
                mode = mode,
                onClose = onClose,
                onMode = { mode = it },
            )
            BoxWithConstraints(
                Modifier
                    .weight(1f)
                    .fillMaxWidth(),
            ) {
                val peek = shelfPeekHeight(bottomInset)
                Column(Modifier.fillMaxSize()) {
                    ShopBannerHang(
                        supporter = prefs.supporter,
                        appear = appear,
                        onSupport = onSupport,
                    )
                    ShopMascot(
                        line = note ?: brambleLines[lineIndex],
                        appear = appear,
                        reaction = bearReaction,
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth(),
                    )
                    Spacer(Modifier.height(peek))
                }
                ItemShelf(
                    items = pool,
                    emptyText = emptyText,
                    owned = snapshot.ownedIds,
                    wearing = wearing,
                    shelf = shelf,
                    refreshLabel = refreshLabel(now),
                    spin = spin.value,
                    appear = appear,
                    maxHeight = maxHeight,
                    collapsedHeight = peek,
                    bottomInset = bottomInset,
                    onRefresh = { shift += 1 },
                    onShelf = {
                        shelf = it
                        note = null
                    },
                    modifier = Modifier.align(Alignment.BottomCenter),
                    onBuy = { item ->
                        val already = item.starter || item.id in snapshot.ownedIds
                        when {
                            already -> viewModel.buy(item.id) { outcome ->
                                note = shopLine(item, ownedAlready = true, outcome)
                            }
                            snapshot.balance < item.honeyCost ->
                                note = "A little more honey and it is yours. I can wait. I have snacks."
                            else -> pendingBuy = item
                        }
                    },
                    onSell = { pendingSale = it },
                )
            }
        }
        pendingSale?.let { item ->
            SellConfirmDialog(
                item = item,
                inUse = item.id in wearing,
                onKeep = { pendingSale = null },
                onSell = {
                    pendingSale = null
                    viewModel.sell(item.id) { outcome ->
                        note = when (outcome) {
                            is ShopOutcome.Sold ->
                                "Sold ${item.name} for ${outcome.honey} honey. I kept the crumbs."
                            ShopOutcome.Missing,
                            ShopOutcome.Purchased,
                            ShopOutcome.TooExpensive ->
                                "That one flew off. I only turned around for a snack."
                        }
                        if (outcome is ShopOutcome.Sold) bearReaction += 1
                    }
                },
            )
        }
        pendingBuy?.let { item ->
            BuyConfirmDialog(
                item = item,
                onWait = { pendingBuy = null },
                onBuy = {
                    pendingBuy = null
                    viewModel.buy(item.id) { outcome ->
                        note = shopLine(item, ownedAlready = false, outcome)
                        if (outcome == ShopOutcome.Purchased) bearReaction += 1
                    }
                },
            )
        }
    }
}

@Composable
private fun BrambleSpeech(line: String, modifier: Modifier = Modifier) {
    val bubble = RoundedCornerShape(22.dp)
    val nameChip = RoundedCornerShape(8.dp)
    Box(modifier.widthIn(max = 260.dp)) {
        Canvas(
            Modifier
                .align(Alignment.BottomStart)
                .padding(start = 20.dp)
                .size(17.dp, 22.dp),
        ) {
            val tail = Path().apply {
                moveTo(size.width * 0.04f, 0f)
                lineTo(size.width * 0.96f, 0f)
                quadraticTo(
                    size.width * 0.62f,
                    size.height * 0.38f,
                    size.width * 0.36f,
                    size.height * 0.82f
                )
                quadraticTo(
                    size.width * 0.24f,
                    size.height,
                    size.width * 0.14f,
                    size.height * 0.68f
                )
                quadraticTo(
                    size.width * 0.04f,
                    size.height * 0.28f,
                    size.width * 0.04f,
                    0f
                )
                close()
            }
            drawPath(tail, Color.White)
        }
        Column(
            Modifier
                .padding(top = 12.dp, bottom = 15.dp)
                .shadow(8.dp, bubble, ambientColor = Color(0x14000000), spotColor = Color(0x1A000000))
                .clip(bubble)
                .background(Color.White)
                .padding(start = 14.dp, top = 28.dp, end = 14.dp, bottom = 18.dp),
        ) {
            AnimatedContent(
                targetState = line,
                transitionSpec = {
                    (fadeIn(tween(200, easing = FastOutSlowInEasing)) +
                        scaleIn(initialScale = 0.96f, animationSpec = tween(200, easing = FastOutSlowInEasing)))
                        .togetherWith(fadeOut(tween(120, easing = FastOutLinearInEasing)))
                },
                label = "bramble-line",
            ) { spoken ->
                Text(
                    text = spoken,
                    color = BrambleLine,
                    fontFamily = RubikFontFamily,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 14.sp,
                    lineHeight = 18.sp,
                )
            }
        }
        Text(
            text = "Mr.Bramble",
            color = Color.White,
            fontFamily = RubikFontFamily,
            fontWeight = FontWeight.ExtraBold,
            fontSize = 14.sp,
            modifier = Modifier
                .padding(start = 12.dp)
                .shadow(3.dp, nameChip, ambientColor = Color(0x26000000), spotColor = Color(0x33000000))
                .clip(nameChip)
                .background(BrambleName)
                .padding(horizontal = 10.dp, vertical = 5.dp),
        )
    }
}

@Composable
private fun ShopTopBar(
    balance: Int,
    mode: ShopMode,
    onClose: () -> Unit,
    onMode: (ShopMode) -> Unit,
) {
    Column(
        Modifier
            .zIndex(3f)
            .fillMaxWidth()
            .shadow(10.dp)
            .background(Ceiling)
            .statusBarsPadding(),
    ) {
        Row(
            Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 8.dp)
                .height(42.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            val closeInteraction = remember { MutableInteractionSource() }
            val closeScale = pressScale(closeInteraction)
            Box(
                Modifier
                    .size(36.dp)
                    .graphicsLayer {
                        scaleX = closeScale
                        scaleY = closeScale
                    }
                    .clip(CircleShape)
                    .background(Color.White)
                    .clickable(
                        interactionSource = closeInteraction,
                        indication = null,
                        role = Role.Button,
                        onClick = onClose,
                    )
                    .semantics { contentDescription = "Close shop" },
                contentAlignment = Alignment.Center,
            ) {
                Image(
                    painter = painterResource(R.drawable.ic_x),
                    contentDescription = null,
                    modifier = Modifier.size(22.dp),
                    colorFilter = ColorFilter.tint(Color(0xFF2A2A2A)),
                )
            }
            Spacer(Modifier.width(14.dp))
            HoneyBalanceChip(balance)
            Spacer(Modifier.weight(1f))
            ShopMode.entries.forEach { entry ->
                ShopModeButton(
                    mode = entry,
                    selected = mode == entry,
                    onClick = { onMode(entry) },
                )
                if (entry != ShopMode.Owned) Spacer(Modifier.width(10.dp))
            }
        }
        Box(
            Modifier
                .fillMaxWidth()
                .height(5.dp)
                .background(CeilingLip),
        )
    }
}

@Composable
private fun ShopModeButton(
    mode: ShopMode,
    selected: Boolean,
    onClick: () -> Unit,
) {
    Row(
        Modifier
            .height(42.dp)
            .clickable(role = Role.Tab, onClick = onClick)
            .semantics {
                this.selected = selected
                contentDescription = mode.label
            },
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Image(
            painter = painterResource(mode.icon),
            contentDescription = null,
            modifier = Modifier.size(36.dp),
        )
        Spacer(Modifier.width(6.dp))
        Column(Modifier.width(IntrinsicSize.Max)) {
            Text(
                text = mode.label,
                color = Color.White,
                fontFamily = RubikFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 15.sp,
            )
            Box(
                Modifier
                    .padding(top = 2.dp)
                    .fillMaxWidth()
                    .height(3.dp)
                    .clip(RoundedCornerShape(2.dp))
                    .background(if (selected) Color(0xFFF08A2A) else Color.Transparent),
            )
        }
    }
}

@Composable
private fun ShopBannerHang(
    supporter: Boolean,
    appear: Float,
    onSupport: () -> Unit,
) {
    Box(
        Modifier
            .zIndex(1f)
            .fillMaxWidth()
            .graphicsLayer {
                val shown = reveal(appear, 0.05f)
                alpha = shown
                translationY = (1f - shown) * 18.dp.toPx()
            },
    ) {
        ShopPost(
            modifier = Modifier
                .align(Alignment.TopStart)
                .padding(start = 46.dp)
                .offset(y = (-8).dp)
                .width(22.dp)
                .height(80.dp),
        )
        ShopPost(
            modifier = Modifier
                .align(Alignment.TopEnd)
                .padding(end = 46.dp)
                .offset(y = (-8).dp)
                .width(22.dp)
                .height(80.dp),
        )
        PlusBanner(
            supporter = supporter,
            onSupport = onSupport,
            modifier = Modifier
                .zIndex(1f)
                .padding(start = 16.dp, end = 16.dp, top = 48.dp, bottom = 6.dp),
        )
    }
}

@Composable
private fun ShopPost(modifier: Modifier = Modifier) {
    Canvas(modifier) {
        val radius = CornerRadius(size.width * 0.3f, size.width * 0.3f)
        drawRoundRect(color = PostEdge, cornerRadius = radius)
        drawRoundRect(
            color = PostFace,
            topLeft = Offset(size.width * 0.22f, 0f),
            size = Size(size.width * 0.56f, size.height),
            cornerRadius = CornerRadius(size.width * 0.16f, size.width * 0.16f),
        )
    }
}

@Composable
private fun PlusBanner(
    supporter: Boolean,
    onSupport: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val shape = RoundedCornerShape(22.dp)
    val hover = rememberInfiniteTransition(label = "plus-hover")
    val phase by hover.animateFloat(
        initialValue = 0f,
        targetValue = (PI * 2).toFloat(),
        animationSpec = infiniteRepeatable(tween(durationMillis = 1800, easing = LinearEasing)),
        label = "plus-phase",
    )
    val interaction = remember { MutableInteractionSource() }
    val scale = pressScale(interaction)
    Row(
        modifier
            .shadow(10.dp, shape, ambientColor = Color(0x33000000), spotColor = Color(0x40000000))
            .border(3.dp, PlusBorder, shape)
            .clip(shape)
            .background(PlusCard)
            .padding(14.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(Modifier.weight(1f)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = "Bee",
                    color = Color.White,
                    fontFamily = RubikFontFamily,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 26.sp,
                )
                Spacer(Modifier.width(8.dp))
                Box(
                    Modifier
                        .height(20.dp)
                        .clip(RoundedCornerShape(5.dp))
                        .background(Color.White)
                        .padding(horizontal = 6.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = "PLUS",
                        color = PlusCard,
                        fontFamily = RubikFontFamily,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 10.sp,
                        letterSpacing = 0.4.sp,
                    )
                }
            }
            Spacer(Modifier.height(6.dp))
            Text(
                text = if (supporter) {
                    "Thank you. Another gift is welcome, and every feature stays free."
                } else {
                    "A gift for the developer who built this app. Every feature stays free."
                },
                color = Color.White,
                fontFamily = RubikFontFamily,
                fontWeight = FontWeight.SemiBold,
                fontSize = 14.sp,
                lineHeight = 18.sp,
            )
            Spacer(Modifier.height(10.dp))
            Box(
                Modifier
                    .fillMaxWidth()
                    .height(42.dp)
                    .graphicsLayer {
                        scaleX = scale
                        scaleY = scale
                    }
                    .clip(RoundedCornerShape(14.dp))
                    .background(Color.White)
                    .clickable(
                        interactionSource = interaction,
                        indication = null,
                        role = Role.Button,
                        onClick = onSupport,
                    ),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = if (supporter) "Send another gift" else "Send a gift",
                    color = PlusInk,
                    fontFamily = RubikFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.sp,
                )
            }
        }
        Spacer(Modifier.width(8.dp))
        PlusBee(
            phase = phase,
            modifier = Modifier.size(104.dp),
        )
    }
}

@Composable
private fun PlusBee(phase: Float, modifier: Modifier = Modifier) {
    val idle by rememberBeeTraitsComposition("bee_idle")
    val progress by animateLottieCompositionAsState(
        composition = idle,
        iterations = LottieConstants.IterateForever,
    )
    Box(modifier.semantics { contentDescription = "Bee" }) {
        Canvas(Modifier.fillMaxSize()) { drawSparkles(phase) }
        LottieAnimation(
            composition = idle,
            progress = { progress },
            modifier = Modifier
                .align(Alignment.Center)
                .size(92.dp)
                .graphicsLayer {
                    translationY = 3.dp.toPx() * sin(phase)
                },
        )
    }
}

@Composable
private fun ShopMascot(
    line: String,
    appear: Float,
    reaction: Int,
    modifier: Modifier = Modifier,
) {
    var clip by remember { mutableStateOf(BearClip.Welcome) }
    var clipToken by remember { mutableIntStateOf(0) }
    val welcome by rememberBearComposition(BearWelcomeAnimationId)
    val idle by rememberBearComposition(BearIdleAnimationId)
    val happy by rememberBearComposition(BearHappyAnimationId)
    LaunchedEffect(reaction) {
        if (reaction == 0) return@LaunchedEffect
        clipToken += 1
        clip = BearClip.Happy
    }
    val composition = when (clip) {
        BearClip.Welcome -> welcome
        BearClip.Idle -> idle
        BearClip.Happy -> happy
    }
    val playKey = when (clip) {
        BearClip.Welcome -> "welcome"
        BearClip.Idle -> "idle"
        BearClip.Happy -> "happy-$reaction"
    }
    BoxWithConstraints(modifier) {
        val gap = maxHeight
        val artworkRatio = 2274f / 1856f
        var bearWidth = minOf(maxWidth * 0.68f, 300.dp)
        var imageHeight = bearWidth * artworkRatio
        val headroom = (gap - 12.dp).coerceAtLeast(0.dp)
        val tallest = if (headroom > 0.dp) headroom / BearAboveShelf else imageHeight
        if (imageHeight > tallest) {
            imageHeight = tallest
            bearWidth = imageHeight / artworkRatio
        }
        val shown = imageHeight * BearAboveShelf
        val visualTop = (gap - shown).coerceAtLeast(0.dp)
        val bearStart = (-30).dp
        BrambleSpeech(
            line = line,
            modifier = Modifier
                .align(Alignment.TopStart)
                .zIndex(2f)
                .padding(
                    start = (bearWidth * 0.58f + bearStart).coerceAtMost((maxWidth - 156.dp).coerceAtLeast(0.dp)),
                    top = visualTop,
                    end = 12.dp,
                )
                .offset(x = 16.dp, y = (-10).dp)
                .widthIn(max = 252.dp)
                .graphicsLayer { alpha = reveal(appear, 0.08f) },
        )
        Box(
            Modifier
                .align(Alignment.BottomStart)
                .offset(x = bearStart)
                .requiredSize(bearWidth, imageHeight)
                .semantics { contentDescription = "Mr.Bramble" }
                .graphicsLayer {
                    translationY = imageHeight.toPx() * (1f - BearAboveShelf)
                    val shownAmount = reveal(appear, 0.12f)
                    alpha = shownAmount
                    val settle = 0.88f + 0.12f * shownAmount
                    scaleX = settle
                    scaleY = settle
                    transformOrigin = TransformOrigin(0.5f, 0.62f)
                },
        ) {
            key(playKey) {
                val token = clipToken
                BearClipPlayback(
                    composition = composition,
                    looping = clip == BearClip.Idle,
                    onFinished = {
                        if (clipToken == token) {
                            clipToken += 1
                            clip = BearClip.Idle
                        }
                    },
                    modifier = Modifier.requiredSize(bearWidth, imageHeight),
                )
            }
        }
    }
}

@Composable
private fun BearClipPlayback(
    composition: LottieComposition?,
    looping: Boolean,
    onFinished: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val animation = animateLottieCompositionAsState(
        composition = composition,
        iterations = if (looping) LottieConstants.IterateForever else 1,
        restartOnPlay = true,
    )
    val finished by rememberUpdatedState(onFinished)
    if (!looping) {
        LaunchedEffect(composition) {
            if (composition == null) return@LaunchedEffect
            snapshotFlow { animation.isAtEnd to animation.progress }
                .first { (atEnd, frame) -> atEnd && frame > 0f }
            finished()
        }
    }
    LottieAnimation(
        composition = composition,
        progress = { animation.progress },
        modifier = modifier,
        contentScale = ContentScale.FillBounds,
    )
}

@Composable
private fun rememberBearComposition(animationId: String): LottieCompositionResult {
    val context = LocalContext.current
    val spec = remember(animationId) {
        LottieCompositionSpec.JsonString(
            readDotLottieAnimation(context, BearLottieAsset, animationId),
        )
    }
    return rememberLottieComposition(spec)
}

@Composable
private fun ItemShelf(
    items: List<Cosmetic>,
    emptyText: String,
    owned: Set<String>,
    wearing: Set<String>,
    shelf: ShopShelf,
    refreshLabel: String,
    spin: Float,
    appear: Float,
    maxHeight: Dp,
    collapsedHeight: Dp,
    bottomInset: Dp,
    onRefresh: () -> Unit,
    onShelf: (ShopShelf) -> Unit,
    onBuy: (Cosmetic) -> Unit,
    onSell: (Cosmetic) -> Unit,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    val density = LocalDensity.current
    val imageLoader = remember(context) {
        ImageLoader.Builder(context.applicationContext)
            .components { add(SvgDecoder.Factory()) }
            .build()
    }
    val wood = Wood
    val selected = WoodSelected
    val gridState = rememberLazyGridState()
    val expansion = remember { mutableFloatStateOf(0f) }
    val canExpand = items.size > ShelfSlots
    val peekHeight = collapsedHeight.coerceAtMost(maxHeight)
    val shelfHeight = lerp(peekHeight, maxHeight, expansion.floatValue)
    val rangePx = with(density) { (maxHeight - peekHeight).toPx().coerceAtLeast(1f) }
    val nestedScroll = remember(rangePx, canExpand, gridState) {
        object : NestedScrollConnection {
            override fun onPreScroll(available: Offset, source: NestedScrollSource): Offset {
                if (!canExpand) return Offset.Zero
                val delta = available.y
                if (delta < 0f && expansion.floatValue < 1f) {
                    val old = expansion.floatValue
                    val next = (old - delta / rangePx).coerceIn(0f, 1f)
                    expansion.floatValue = next
                    return Offset(0f, -(next - old) * rangePx)
                }
                val atTop = gridState.firstVisibleItemIndex == 0 &&
                    gridState.firstVisibleItemScrollOffset == 0
                if (delta > 0f && expansion.floatValue > 0f && atTop) {
                    val old = expansion.floatValue
                    val next = (old - delta / rangePx).coerceIn(0f, 1f)
                    expansion.floatValue = next
                    return Offset(0f, (old - next) * rangePx)
                }
                return Offset.Zero
            }
        }
    }
    val headerDrag = rememberDraggableState { delta ->
        if (!canExpand) return@rememberDraggableState
        val next = (expansion.floatValue - delta / rangePx).coerceIn(0f, 1f)
        expansion.floatValue = next
    }
    LaunchedEffect(shelf, items.size <= ShelfSlots) {
        expansion.floatValue = 0f
        gridState.scrollToItem(0)
    }
    Column(
        modifier
            .fillMaxWidth()
            .height(shelfHeight)
            .zIndex(2f)
            .graphicsLayer {
                val reveal = reveal(appear, 0.2f)
                alpha = reveal
                translationY = (1f - reveal) * 28.dp.toPx()
            }
            .nestedScroll(nestedScroll)
            .shadow(12.dp, ShelfShape, clip = false)
            .clip(ShelfShape)
            .background(wood)
            .padding(bottom = bottomInset),
    ) {
        Row(
            Modifier
                .fillMaxWidth()
                .draggable(
                    state = headerDrag,
                    orientation = Orientation.Vertical,
                    enabled = canExpand,
                )
                .padding(start = 16.dp, end = 16.dp, top = 14.dp)
                .semantics { contentDescription = "Drag to expand the shelf" },
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = "Items refresh: $refreshLabel",
                color = Color.White,
                fontFamily = RubikFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 18.sp,
                modifier = Modifier.weight(1f),
            )
            FreeRefresh(spin = spin, onClick = onRefresh)
        }
        AnimatedContent(
            targetState = items to emptyText,
            contentKey = { (row, text) -> row.joinToString { it.id } + text },
            transitionSpec = {
                (fadeIn(tween(200, easing = FastOutSlowInEasing)) +
                    slideInHorizontally(tween(240, easing = FastOutSlowInEasing)) { it / 6 })
                    .togetherWith(
                        fadeOut(tween(140, easing = FastOutLinearInEasing)) +
                            slideOutHorizontally(tween(180, easing = FastOutLinearInEasing)) { -it / 6 },
                    )
            },
            label = "shelf-items",
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .padding(horizontal = 12.dp),
        ) { (row, message) ->
            if (row.isEmpty()) {
                Box(
                    Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = message,
                        color = Color.White,
                        fontFamily = RubikFontFamily,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 15.sp,
                        textAlign = TextAlign.Center,
                    )
                }
            } else {
                LazyVerticalGrid(
                    columns = GridCells.Fixed(ShelfSlots),
                    state = gridState,
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(vertical = 10.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    userScrollEnabled = canExpand,
                ) {
                    itemsIndexed(row, key = { _, item -> item.id }) { index, item ->
                        ShelfCard(
                            item = item,
                            swatch = swatches[index % swatches.size],
                            owned = item.starter || item.id in owned,
                            wearing = item.id in wearing,
                            imageLoader = imageLoader,
                            onBuy = { onBuy(item) },
                            onSell = { onSell(item) },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(ShelfCardHeight),
                        )
                    }
                }
            }
        }
        Row(
            Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp)
                .padding(bottom = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            ShopShelf.entries.forEach { entry ->
                ShelfTab(
                    shelf = entry,
                    selected = shelf == entry,
                    chip = selected,
                    onClick = { onShelf(entry) },
                )
            }
        }
    }
}

@Composable
private fun FreeRefresh(spin: Float, onClick: () -> Unit) {
    val interaction = remember { MutableInteractionSource() }
    val scale = pressScale(interaction)
    Row(
        Modifier
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .clip(RoundedCornerShape(20.dp))
            .background(FreePill)
            .clickable(
                interactionSource = interaction,
                indication = null,
                role = Role.Button,
                onClick = onClick,
            )
            .padding(horizontal = 12.dp, vertical = 7.dp)
            .semantics { contentDescription = "Refresh items for free" },
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = "FREE",
            color = FreeInk,
            fontFamily = RubikFontFamily,
            fontWeight = FontWeight.ExtraBold,
            fontSize = 14.sp,
        )
        Spacer(Modifier.width(6.dp))
        Image(
            painter = painterResource(R.drawable.ic_refresh),
            contentDescription = null,
            modifier = Modifier
                .size(20.dp)
                .graphicsLayer { rotationZ = spin },
            colorFilter = ColorFilter.tint(RefreshBlue),
        )
    }
}

@Composable
private fun ShelfCard(
    item: Cosmetic,
    swatch: Swatch,
    owned: Boolean,
    wearing: Boolean,
    imageLoader: ImageLoader,
    onBuy: () -> Unit,
    onSell: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val interaction = remember { MutableInteractionSource() }
    val scale = pressScale(interaction)
    val canSell = owned && !item.starter
    val refund = HoneyRules.resaleHoney(item.honeyCost)
    val price = when {
        wearing -> "On"
        owned -> "Use"
        else -> item.honeyCost.toString()
    }
    val description = when {
        wearing -> "${item.name}, in use"
        owned -> "${item.name}, owned, use it"
        else -> "${item.name}, ${item.honeyCost} honey"
    }
    Box(
        modifier
            .fillMaxSize()
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .shadow(4.dp, CardShape)
            .clip(CardShape),
    ) {
        Column(
            Modifier
                .fillMaxSize()
                .clickable(
                    interactionSource = interaction,
                    indication = null,
                    role = Role.Button,
                    onClick = onBuy,
                )
                .semantics { contentDescription = description },
        ) {
            Box(
                Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .background(swatch.face)
                    .padding(10.dp),
                contentAlignment = Alignment.Center,
            ) {
                val assetPath = item.assetPath
                if (!assetPath.isNullOrBlank()) {
                    val context = LocalContext.current
                    AsyncImage(
                        model = ImageRequest.Builder(context)
                            .data("file:///android_asset/$assetPath")
                            .build(),
                        contentDescription = null,
                        imageLoader = imageLoader,
                        modifier = Modifier.fillMaxSize(),
                        contentScale = ContentScale.Fit,
                    )
                }
            }
            Row(
                Modifier
                    .fillMaxWidth()
                    .height(34.dp)
                    .background(swatch.lip)
                    .padding(end = if (canSell) 66.dp else 0.dp),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                if (!owned) {
                    Image(
                        painter = painterResource(R.drawable.honey),
                        contentDescription = null,
                        modifier = Modifier.size(16.dp),
                    )
                    Spacer(Modifier.width(4.dp))
                }
                Text(
                    text = price,
                    color = Color.White,
                    fontFamily = RubikFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp,
                )
            }
        }
        if (canSell) {
            SellChip(
                refund = refund,
                name = item.name,
                onSell = onSell,
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(end = 12.dp, bottom = 4.dp),
            )
        }
        if (wearing) {
            Box(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(6.dp)
                    .size(22.dp)
                    .shadow(3.dp, CircleShape, ambientColor = Color(0x33000000), spotColor = Color(0x40000000)),
                contentAlignment = Alignment.Center,
            ) {
                Box(
                    Modifier
                        .size(16.dp)
                        .background(Color.White, CircleShape),
                )
                Image(
                    painter = painterResource(R.drawable.ic_circle_tick),
                    contentDescription = null,
                    colorFilter = ColorFilter.tint(SageDeep),
                    modifier = Modifier.fillMaxSize(),
                )
            }
        }
    }
}

@Composable
private fun BuyConfirmDialog(
    item: Cosmetic,
    onWait: () -> Unit,
    onBuy: () -> Unit,
) {
    AlertDialog(
        onDismissRequest = onWait,
        shape = RoundedCornerShape(22.dp),
        containerColor = Color.White,
        title = {
            Text(
                text = "Buy ${item.name}?",
                color = Color(0xFF2A2A2A),
                fontFamily = RubikFontFamily,
                fontWeight = FontWeight.ExtraBold,
                fontSize = 20.sp,
            )
        },
        text = {
            Text(
                text = "I can set ${item.name} aside for ${item.honeyCost} honey. Say the word and it is yours.",
                color = BrambleLine,
                fontFamily = RubikFontFamily,
                fontWeight = FontWeight.SemiBold,
                fontSize = 15.sp,
                lineHeight = 20.sp,
            )
        },
        dismissButton = {
            TextButton(onClick = onWait) {
                Text(
                    text = "Wait",
                    color = BrambleLine,
                    fontFamily = RubikFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.sp,
                )
            }
        },
        confirmButton = {
            TextButton(onClick = onBuy) {
                Text(
                    text = "Buy",
                    color = FreeInk,
                    fontFamily = RubikFontFamily,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 15.sp,
                )
            }
        },
    )
}

@Composable
private fun SellConfirmDialog(
    item: Cosmetic,
    inUse: Boolean,
    onKeep: () -> Unit,
    onSell: () -> Unit,
) {
    val refund = HoneyRules.resaleHoney(item.honeyCost)
    val detail = if (inUse) {
        "I can take ${item.name} back for $refund honey. It comes off the room, and I keep the crumbs."
    } else {
        "I can take ${item.name} back for $refund honey. Half the price, and I keep the crumbs."
    }
    AlertDialog(
        onDismissRequest = onKeep,
        shape = RoundedCornerShape(22.dp),
        containerColor = Color.White,
        title = {
            Text(
                text = "Sell ${item.name}?",
                color = Color(0xFF2A2A2A),
                fontFamily = RubikFontFamily,
                fontWeight = FontWeight.ExtraBold,
                fontSize = 20.sp,
            )
        },
        text = {
            Text(
                text = detail,
                color = BrambleLine,
                fontFamily = RubikFontFamily,
                fontWeight = FontWeight.SemiBold,
                fontSize = 15.sp,
                lineHeight = 20.sp,
            )
        },
        dismissButton = {
            TextButton(onClick = onKeep) {
                Text(
                    text = "Keep",
                    color = BrambleLine,
                    fontFamily = RubikFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.sp,
                )
            }
        },
        confirmButton = {
            TextButton(onClick = onSell) {
                Text(
                    text = "Sell",
                    color = FreeInk,
                    fontFamily = RubikFontFamily,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 15.sp,
                )
            }
        },
    )
}

@Composable
private fun SellChip(
    refund: Int,
    name: String,
    onSell: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val interaction = remember { MutableInteractionSource() }
    val scale = pressScale(interaction)
    Row(
        modifier
            .height(26.dp)
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .clip(RoundedCornerShape(10.dp))
            .background(FreePill)
            .clickable(
                interactionSource = interaction,
                indication = null,
                role = Role.Button,
                onClick = onSell,
            )
            .padding(horizontal = 6.dp)
            .semantics { contentDescription = "Sell $name for $refund honey" },
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Image(
            painter = painterResource(R.drawable.honey),
            contentDescription = null,
            modifier = Modifier.size(14.dp),
        )
        Spacer(Modifier.width(3.dp))
        Text(
            text = refund.toString(),
            color = FreeInk,
            fontFamily = RubikFontFamily,
            fontWeight = FontWeight.ExtraBold,
            fontSize = 13.sp,
        )
    }
}

@Composable
private fun RowScope.ShelfTab(
    shelf: ShopShelf,
    selected: Boolean,
    chip: Color,
    onClick: () -> Unit,
) {
    Column(
        Modifier
            .weight(1f)
            .clip(RoundedCornerShape(16.dp))
            .background(if (selected) chip else Color.Transparent)
            .clickable(role = Role.Tab, onClick = onClick)
            .semantics {
                this.selected = selected
                contentDescription = shelf.label
            }
            .padding(vertical = 8.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        val labelHeight = with(LocalDensity.current) { 14.sp.toDp() }
        Image(
            painter = painterResource(shelf.icon),
            contentDescription = null,
            modifier = Modifier.size(36.dp),
        )
        Text(
            text = shelf.label,
            modifier = Modifier.height(labelHeight),
            color = Color.White,
            fontFamily = RubikFontFamily,
            fontWeight = FontWeight.Bold,
            fontSize = 11.sp,
            lineHeight = 14.sp,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

@Composable
private fun pressScale(interaction: MutableInteractionSource): Float {
    val pressed by interaction.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed) 0.94f else 1f,
        animationSpec = spring(dampingRatio = 0.55f, stiffness = 500f),
        label = "press",
    )
    return scale
}

private fun reveal(progress: Float, start: Float): Float =
    ((progress - start) / (1f - start)).coerceIn(0f, 1f)

private fun shopLine(item: Cosmetic, ownedAlready: Boolean, outcome: ShopOutcome): String =
    when (outcome) {
        ShopOutcome.Purchased ->
            if (ownedAlready) "Using ${item.name}. Honey of a choice."
            else "${item.name} is yours. I licked the ribbon. Sorry."
        ShopOutcome.TooExpensive ->
            "A little more honey and it is yours. I can wait. I have snacks."
        ShopOutcome.Missing -> "That one flew off. I only turned around for a snack."
        is ShopOutcome.Sold ->
            "Sold ${item.name} for ${outcome.honey} honey. I kept the crumbs."
    }

private fun featured(items: List<Cosmetic>, shift: Int, dayOfYear: Int): List<Cosmetic> {
    if (items.size <= ShelfSlots) return items
    val start = ((dayOfYear + shift) * ShelfSlots).mod(items.size)
    return List(ShelfSlots) { index -> items[(start + index) % items.size] }
}

private const val BearLottieAsset = "lottie/bear.lottie"
private const val BearIdleAnimationId = "bear_idle"
private const val BearWelcomeAnimationId = "bear_wave"
private const val BearHappyAnimationId = "bear_happy"

private const val ShelfSlots = 3
private val ShelfCardHeight = 136.dp

private fun shelfPeekHeight(bottomInset: Dp): Dp =
    14.dp + 48.dp + 20.dp + ShelfCardHeight + 74.dp + bottomInset

private fun refreshLabel(now: LocalDateTime): String {
    val midnight = now.toLocalDate().plusDays(1).atStartOfDay()
    val total = java.time.Duration.between(now, midnight).seconds.coerceAtLeast(0)
    val hours = total / 3600
    val minutes = (total % 3600) / 60
    val seconds = total % 60
    return "%d:%02d:%02d".format(hours, minutes, seconds)
}

private fun DrawScope.drawSparkles(phase: Float) {
    val spots = listOf(
        Offset(size.width * 0.12f, size.height * 0.2f) to HoneyGold,
        Offset(size.width * 0.82f, size.height * 0.16f) to Color.White,
        Offset(size.width * 0.88f, size.height * 0.72f) to Blush,
        Offset(size.width * 0.18f, size.height * 0.78f) to Sky,
    )
    spots.forEachIndexed { index, (at, color) ->
        val twinkle = 0.35f + 0.65f * ((sin(phase + index * 1.3f) + 1f) / 2f)
        drawCircle(color.copy(alpha = twinkle), size.minDimension * 0.045f, at)
    }
}

private tailrec fun Context.findActivity(): Activity? = when (this) {
    is Activity -> this
    is ContextWrapper -> baseContext.findActivity()
    else -> null
}
