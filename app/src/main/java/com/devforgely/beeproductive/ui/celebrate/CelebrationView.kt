package com.devforgely.beeproductive.ui.celebrate

import android.provider.Settings
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.dropShadow
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.shadow.Shadow
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.tooling.preview.Devices
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.DpOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import com.devforgely.beeproductive.R
import com.airbnb.lottie.compose.LottieAnimation
import com.airbnb.lottie.compose.LottieConstants
import com.airbnb.lottie.compose.animateLottieCompositionAsState
import com.devforgely.beeproductive.core.theme.BeeProductiveTheme
import com.devforgely.beeproductive.core.theme.RubikFontFamily
import com.devforgely.beeproductive.domain.model.BeePersonality
import com.devforgely.beeproductive.domain.model.BeeProfile
import com.devforgely.beeproductive.domain.model.CycleStage
import com.devforgely.beeproductive.domain.model.CycleView
import com.devforgely.beeproductive.domain.model.HabitItem
import com.devforgely.beeproductive.domain.model.HiveSnapshot
import com.devforgely.beeproductive.domain.model.HoneyLedgerItem
import com.devforgely.beeproductive.domain.model.LifeArea
import com.devforgely.beeproductive.domain.model.LogItem
import com.devforgely.beeproductive.ui.HiveViewModel
import com.devforgely.beeproductive.ui.common.areaHiveCellRes
import com.devforgely.beeproductive.ui.onboarding.BeeCelebrateAnimationId
import com.devforgely.beeproductive.ui.onboarding.rememberBeeTraitsComposition
import java.time.LocalDate

private val SkyPink = Color(0xFFFFD0E4)
private val MidPink = Color(0xFFFFD6E6)
private val Peach = Color(0xFFFFE4D4)
private val FloorCream = Color(0xFFFFF2E8)
private val BadgePink = Color(0xFFE94B84)
private val ButtonPink = Color(0xFFFF4D8A)
private val TitleBrown = Color(0xFF4A3028)
private val SubtitleBrown = Color(0xFF8D7468)
private val CardShadow = Color(0xFFE7A0B8)

private val PopEasing = { t: Float -> easeOutBack(t) }

@Composable
fun CelebrationView(
    honey: Int,
    cells: Int,
    onDone: () -> Unit,
    viewModel: HiveViewModel = hiltViewModel(),
) {
    val snapshot by viewModel.snapshot.collectAsState()
    CelebrationView(
        honey = honey,
        cells = cells,
        onDone = onDone,
        snapshot = snapshot,
    )
}

@Composable
private fun CelebrationView(
    honey: Int,
    cells: Int,
    onDone: () -> Unit,
    snapshot: HiveSnapshot,
) {
    val beeName = snapshot.bee?.name ?: "Your bee"
    val goalCount = completedGoalCount(snapshot)
    val filled = snapshot.hiveCells().size
    val majority = snapshot.celebrationMajorityArea()
    val roundCells = snapshot.celebrationRoundCells().coerceAtLeast(cells)
    val reduceMotion = rememberReduceMotion()
    val clock = remember { Animatable(if (reduceMotion) 1f else 0f) }
    LaunchedEffect(reduceMotion) {
        if (!reduceMotion) {
            clock.animateTo(1f, tween(durationMillis = 520, easing = LinearEasing))
        }
    }
    val lift = with(LocalDensity.current) { 16.dp.toPx() }

    BoxWithConstraints(
        Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    0f to SkyPink,
                    0.62f to MidPink,
                    0.84f to Peach,
                    1f to FloorCream,
                ),
            ),
    ) {
        val tight = maxHeight < 640.dp
        val compact = maxHeight < 720.dp
        val titleSize = if (tight) 30.sp else 36.sp
        val titleLine = if (tight) 36.sp else 42.sp
        val topGap = if (tight) 8.dp else if (compact) 12.dp else 18.dp
        val cardGap = if (tight) 8.dp else 14.dp
        val buttonGap = if (tight) 10.dp else 18.dp
        Column(
            Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(horizontal = 22.dp)
                .padding(top = if (tight) 8.dp else 12.dp, bottom = if (tight) 8.dp else 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Reveal(
                clock = clock.value,
                start = 0f,
                span = 0.42f,
                easing = PopEasing,
                lift = lift * 0.4f,
            ) {
                Text(
                    text = celebrationBadge(goalCount),
                    modifier = Modifier
                        .clip(RoundedCornerShape(50))
                        .background(Color.White)
                        .padding(horizontal = 14.dp, vertical = 7.dp),
                    color = BadgePink,
                    fontFamily = RubikFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 12.sp,
                    letterSpacing = 0.6.sp,
                    maxLines = 1,
                )
            }
            Spacer(Modifier.height(topGap))
            Reveal(clock.value, start = 0.08f, span = 0.4f, lift = lift) {
                Text(
                    text = "Sweet Success!",
                    color = TitleBrown,
                    fontFamily = RubikFontFamily,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = titleSize,
                    lineHeight = titleLine,
                    textAlign = TextAlign.Center,
                    maxLines = 1,
                )
            }
            Spacer(Modifier.height(if (tight) 4.dp else 6.dp))
            Reveal(clock.value, start = 0.16f, span = 0.36f, lift = lift * 0.6f) {
                Text(
                    text = "$beeName is so proud of you.",
                    color = SubtitleBrown,
                    fontFamily = RubikFontFamily,
                    fontWeight = FontWeight.Medium,
                    fontSize = 16.sp,
                    lineHeight = 22.sp,
                    textAlign = TextAlign.Center,
                    maxLines = 2,
                )
            }
            Box(
                Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .heightIn(min = 0.dp),
                contentAlignment = Alignment.Center,
            ) {
                val beeShown = reveal(clock.value, start = 0.02f, span = 0.5f, easing = ::easeOutCubic)
                CelebrateBee(
                    Modifier
                        .fillMaxSize()
                        .graphicsLayer {
                            alpha = beeShown.coerceIn(0f, 1f)
                            val scale = 0.9f + 0.1f * beeShown
                            scaleX = scale
                            scaleY = scale
                        },
                )
            }
            Reveal(clock.value, start = 0.28f, span = 0.42f, lift = lift) {
                RewardCard(honey = honey, cells = roundCells, area = majority)
            }
            Spacer(Modifier.height(cardGap))
            Reveal(clock.value, start = 0.4f, span = 0.36f, lift = lift * 0.45f) {
                Text(
                    text = hiveGrewLine(filled, majority),
                    color = SubtitleBrown,
                    fontFamily = RubikFontFamily,
                    fontWeight = FontWeight.Medium,
                    fontSize = 14.sp,
                    lineHeight = 20.sp,
                    textAlign = TextAlign.Center,
                    maxLines = 2,
                )
            }
            Spacer(Modifier.height(buttonGap))
            Reveal(clock.value, start = 0.48f, span = 0.4f, easing = PopEasing, lift = lift * 0.7f) {
                DoneButton(onClick = onDone)
            }
        }
    }
}

@Composable
private fun Reveal(
    clock: Float,
    start: Float,
    span: Float,
    lift: Float,
    easing: (Float) -> Float = ::easeOutCubic,
    content: @Composable () -> Unit,
) {
    val shown = reveal(clock, start, span, easing)
    Box(
        Modifier.graphicsLayer {
            alpha = shown.coerceIn(0f, 1f)
            translationY = (1f - shown.coerceIn(0f, 1f)) * lift
            val scale = 0.96f + 0.04f * shown.coerceIn(0f, 1.06f)
            scaleX = scale
            scaleY = scale
        },
    ) {
        content()
    }
}

@Composable
private fun RewardCard(honey: Int, cells: Int, area: LifeArea?) {
    val shape = RoundedCornerShape(32.dp)
    Row(
        Modifier
            .fillMaxWidth()
            .shadow(
                elevation = 12.dp,
                shape = shape,
                ambientColor = CardShadow.copy(alpha = 0.22f),
                spotColor = CardShadow.copy(alpha = 0.28f),
            )
            .clip(shape)
            .background(Color.White)
            .padding(horizontal = 12.dp, vertical = 20.dp),
        horizontalArrangement = Arrangement.SpaceEvenly,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Reward(
            value = "+$honey",
            label = "Honey",
            icon = R.drawable.ic_reward_honey,
        )
        if (area != null && cells > 0) {
            Reward(
                value = "+$cells",
                label = "${area.shortLabel()} cell",
                icon = areaHiveCellRes(area),
            )
        }
    }
}

@Composable
private fun Reward(
    value: String,
    label: String,
    icon: Int,
) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Image(
            painter = painterResource(icon),
            contentDescription = null,
            modifier = Modifier.size(36.dp),
        )
        Spacer(Modifier.height(8.dp))
        Text(
            text = value,
            color = TitleBrown,
            fontFamily = RubikFontFamily,
            fontWeight = FontWeight.ExtraBold,
            fontSize = 22.sp,
            lineHeight = 26.sp,
        )
        Text(
            text = label,
            color = SubtitleBrown,
            fontFamily = RubikFontFamily,
            fontWeight = FontWeight.Medium,
            fontSize = 14.sp,
        )
    }
}

@Composable
private fun DoneButton(onClick: () -> Unit) {
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed) 0.97f else 1f,
        animationSpec = spring(dampingRatio = 0.62f, stiffness = Spring.StiffnessMedium),
        label = "done-press",
    )
    val shape = RoundedCornerShape(50)
    Box(
        Modifier
            .fillMaxWidth()
            .height(56.dp)
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .dropShadow(
                shape = shape,
                shadow = Shadow(
                    radius = if (pressed) 6.dp else 12.dp,
                    color = ButtonPink,
                    spread = 0.dp,
                    offset = DpOffset(0.dp, if (pressed) 2.dp else 6.dp),
                    alpha = if (pressed) 0.20f else 0.38f,
                ),
            )
            .clip(shape)
            .background(Color.White)
            .clickable(
                interactionSource = interaction,
                indication = null,
                role = Role.Button,
                onClick = onClick,
            ),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = "Bee-autiful!",
            color = ButtonPink,
            fontFamily = RubikFontFamily,
            fontWeight = FontWeight.ExtraBold,
            fontSize = 17.sp,
        )
    }
}

@Composable
private fun CelebrateBee(modifier: Modifier = Modifier) {
    val composition by rememberBeeTraitsComposition(BeeCelebrateAnimationId)
    val progress by animateLottieCompositionAsState(
        composition = composition,
        iterations = LottieConstants.IterateForever,
    )
    LottieAnimation(
        composition = composition,
        progress = { progress },
        modifier = modifier.semantics { contentDescription = "Celebrating bee" },
    )
}

@Composable
private fun rememberReduceMotion(): Boolean {
    val context = LocalContext.current
    return remember {
        Settings.Global.getFloat(context.contentResolver, Settings.Global.ANIMATOR_DURATION_SCALE, 1f) == 0f
    }
}

private fun reveal(clock: Float, start: Float, span: Float, easing: (Float) -> Float): Float {
    val t = ((clock - start) / span).coerceIn(0f, 1f)
    return easing(t)
}

private fun easeOutCubic(t: Float): Float {
    val remaining = 1f - t
    return 1f - remaining * remaining * remaining
}

private fun easeOutBack(t: Float): Float {
    val overshoot = 1.35f
    val c3 = overshoot + 1f
    val x = t - 1f
    return 1f + c3 * x * x * x + overshoot * x * x
}

private fun celebrationBadge(count: Int): String = when (count) {
    0 -> "ALL GOALS COMPLETE"
    1 -> "ALL 1 GOAL COMPLETE"
    else -> "$count GOALS COMPLETED"
}

private fun completedGoalCount(snapshot: HiveSnapshot): Int =
    snapshot.habits.count { it.doneToday }

private fun hiveGrewLine(filled: Int, area: LifeArea?) = buildAnnotatedString {
    val cellsLabel = if (filled == 1) "1 cell" else "$filled cells"
    val emphasis = SpanStyle(fontWeight = FontWeight.Bold, color = TitleBrown)
    append("Your hive grew to ")
    withStyle(emphasis) { append(cellsLabel) }
    if (area != null) {
        append(" • ")
        withStyle(emphasis) { append(area.shortLabel()) }
        append(" leads this round")
    }
}

private fun LifeArea.shortLabel(): String = when (this) {
    LifeArea.HEALTH_ENERGY -> "Health"
    LifeArea.MIND_FOCUS -> "Mind"
    LifeArea.WORK_GOALS -> "Work"
    LifeArea.CREATIVITY -> "Create"
    LifeArea.REST -> "Rest"
}

@Preview(
    name = "Celebration",
    showBackground = true,
    showSystemUi = true,
    device = Devices.PIXEL_7,
)
@Composable
private fun CelebrationViewPreview() {
    val today = LocalDate.of(2026, 12, 5)
    BeeProductiveTheme {
        CelebrationView(
            honey = 15,
            cells = 1,
            onDone = {},
            snapshot = HiveSnapshot(
                bee = BeeProfile(
                    name = "Honey",
                    personality = BeePersonality.PLAYFUL,
                    outfitId = null,
                ),
                cycle = CycleView(
                    id = 1L,
                    lifeArea = LifeArea.HEALTH_ENERGY,
                    dayIndex = 3,
                    stage = CycleStage.NECTAR_FLOW,
                ),
                habits = listOf(
                    HabitItem(1L, "Drink water", "", LifeArea.HEALTH_ENERGY, true, true),
                    HabitItem(2L, "Deep work", "", LifeArea.WORK_GOALS, true, true),
                    HabitItem(3L, "Read", "", LifeArea.MIND_FOCUS, true, true),
                ),
                honeyLedger = listOf(
                    HoneyLedgerItem(cycleId = 1L, day = today, amount = 40),
                ),
                logs = listOf(
                    LogItem(1L, today, true, 1L),
                    LogItem(2L, today, true, 2L),
                    LogItem(3L, today, true, 3L),
                ),
                today = today,
            ),
        )
    }
}
