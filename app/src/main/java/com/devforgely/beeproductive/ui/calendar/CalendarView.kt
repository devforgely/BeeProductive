package com.devforgely.beeproductive.ui.calendar

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.SizeTransform
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.EaseInOutSine
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import com.devforgely.beeproductive.R
import com.devforgely.beeproductive.core.theme.HiveInk
import com.devforgely.beeproductive.core.theme.RubikFontFamily
import com.devforgely.beeproductive.domain.model.HoneyRules
import com.devforgely.beeproductive.ui.HiveViewModel
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.YearMonth
import java.time.format.DateTimeFormatter
import java.time.format.TextStyle
import java.util.Locale

private val SkyTop = Color(0xFFE89820)
private val SkyMid = Color(0xFFE07A16)
private val SkyDeep = Color(0xFFC86210)
private val OnOrange = Color(0xFFFFF8EE)
private val OnOrangeMuted = Color(0xFFFFF1DC)
private val Pill = Color(0xFFFFE7A8)
private val MendCardFill = Color(0xFFD06A12)
private val CardShape = RoundedCornerShape(22.dp)
private val PopEasing = CubicBezierEasing(0.175f, 0.885f, 0.32f, 1.275f)

@Composable
fun CalendarView(
    onBack: () -> Unit,
    viewModel: HiveViewModel = hiltViewModel(),
) {
    val snapshot by viewModel.snapshot.collectAsState()
    CalendarScreen(
        beeName = snapshot.bee?.name ?: "your bee",
        today = snapshot.today,
        streak = snapshot.streak,
        longest = snapshot.longestStreak,
        markedDays = snapshot.logs.filter { it.completed }.map { it.day }.toSet() + snapshot.repairedDays,
        repairedDays = snapshot.repairedDays,
        mendCost = snapshot.repairPlan?.honey ?: HoneyRules.REPAIR_HONEY,
        canMend = snapshot.repairPlan != null,
        mendUsed = snapshot.cycle?.let { it.stage in snapshot.repairedStages } == true,
        onBack = onBack,
        onMend = { viewModel.repair { } },
    )
}

@Composable
private fun CalendarScreen(
    beeName: String,
    today: LocalDate,
    streak: Int,
    longest: Int,
    markedDays: Set<LocalDate>,
    repairedDays: Set<LocalDate>,
    mendCost: Int,
    canMend: Boolean,
    mendUsed: Boolean,
    onBack: () -> Unit,
    onMend: () -> Unit,
) {
    var month by remember(today) { mutableStateOf(YearMonth.from(today)) }
    val entrance = remember { Animatable(0f) }
    LaunchedEffect(Unit) {
        entrance.animateTo(1f, tween(durationMillis = 420, easing = PopEasing))
    }
    val shown = entrance.value
    Box(
        Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(SkyTop, SkyMid, SkyDeep))),
    ) {
        Column(
            Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(horizontal = 20.dp)
                .padding(top = 8.dp, bottom = 16.dp),
        ) {
            CalendarTopBar(onBack = onBack, appear = shown)
            Spacer(Modifier.height(12.dp))
            StreakHero(
                streak = streak,
                appear = shown,
            )
            Spacer(Modifier.height(10.dp))
            Text(
                text = "Meet your daily goal and visit $beeName every day to keep your streak.",
                color = OnOrange,
                fontFamily = RubikFontFamily,
                fontWeight = FontWeight.SemiBold,
                fontSize = 16.sp,
                lineHeight = 22.sp,
                textAlign = TextAlign.Center,
                maxLines = 2,
                modifier = Modifier
                    .fillMaxWidth()
                    .graphicsLayer {
                        alpha = ((shown - 0.12f) / 0.55f).coerceIn(0f, 1f)
                    },
            )
            Text(
                text = "Longest: $longest ${if (longest == 1) "day" else "days"}",
                color = OnOrangeMuted.copy(alpha = 0.9f),
                fontFamily = RubikFontFamily,
                fontWeight = FontWeight.Medium,
                fontSize = 14.sp,
                textAlign = TextAlign.Center,
                maxLines = 1,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 6.dp)
                    .graphicsLayer {
                        alpha = ((shown - 0.18f) / 0.5f).coerceIn(0f, 1f)
                    },
            )
            Spacer(Modifier.height(12.dp))
            MendCard(
                cost = mendCost,
                canMend = canMend,
                used = mendUsed,
                appear = shown,
                onMend = onMend,
            )
            Spacer(Modifier.weight(1f))
            StreakMonth(
                month = month,
                today = today,
                markedDays = markedDays,
                repairedDays = repairedDays,
                appear = shown,
                onBackMonth = { month = month.minusMonths(1) },
                onForwardMonth = { month = month.plusMonths(1) },
            )
        }
    }
}

@Composable
private fun CalendarTopBar(onBack: () -> Unit, appear: Float) {
    Box(
        Modifier
            .fillMaxWidth()
            .graphicsLayer { alpha = appear },
    ) {
        val interaction = remember { MutableInteractionSource() }
        val pressed by interaction.collectIsPressedAsState()
        val press by animateFloatAsState(
            targetValue = if (pressed) 0.92f else 1f,
            animationSpec = tween(120, easing = FastOutSlowInEasing),
            label = "close-press",
        )
        Box(
            Modifier
                .size(36.dp)
                .graphicsLayer { scaleX = press; scaleY = press }
                .clip(CircleShape)
                .background(Color.White.copy(alpha = 0.5f))
                .clickable(
                    interactionSource = interaction,
                    indication = null,
                    role = Role.Button,
                    onClick = onBack,
                ),
            contentAlignment = Alignment.Center,
        ) {
            Image(
                painter = painterResource(R.drawable.ic_x),
                contentDescription = "Close",
                colorFilter = ColorFilter.tint(Color.White),
                modifier = Modifier.size(22.dp),
            )
        }
    }
}

@Composable
private fun StreakHero(streak: Int, appear: Float) {
    val motion = rememberInfiniteTransition(label = "streak-flame")
    val pulse by motion.animateFloat(
        initialValue = 0.96f,
        targetValue = 1.08f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1400, easing = EaseInOutSine),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "flame-pulse",
    )
    val pop = ((appear - 0.05f) / 0.55f).coerceIn(0f, 1f)
    val scale = 0.86f + 0.14f * pop
    Row(
        Modifier
            .fillMaxWidth()
            .graphicsLayer {
                alpha = pop.coerceIn(0f, 1f)
                scaleX = scale
                scaleY = scale
                translationY = (1f - pop) * 16.dp.toPx()
            }
            .semantics { contentDescription = "$streak day streak" },
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center,
    ) {
        Image(
            painter = painterResource(R.drawable.ic_streak),
            contentDescription = null,
            contentScale = ContentScale.Fit,
            modifier = Modifier
                .size(96.dp)
                .graphicsLayer {
                    scaleX = pulse
                    scaleY = pulse
                    transformOrigin = TransformOrigin(0.5f, 1f)
                },
        )
        Spacer(Modifier.width(8.dp))
        Column {
            Text(
                text = streak.toString(),
                color = OnOrange,
                fontFamily = RubikFontFamily,
                fontWeight = FontWeight.ExtraBold,
                fontSize = 56.sp,
                lineHeight = 52.sp,
            )
            Text(
                text = "day streak",
                color = OnOrange,
                fontFamily = RubikFontFamily,
                fontWeight = FontWeight.ExtraBold,
                fontSize = 22.sp,
                lineHeight = 24.sp,
                modifier = Modifier.offset(y = (-4).dp),
            )
        }
    }
}

@Composable
private fun MendCard(
    cost: Int,
    canMend: Boolean,
    used: Boolean,
    appear: Float,
    onMend: () -> Unit,
) {
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val press by animateFloatAsState(
        targetValue = if (pressed && canMend) 0.97f else 1f,
        animationSpec = tween(120, easing = FastOutSlowInEasing),
        label = "mend-press",
    )
    val slide = ((appear - 0.18f) / 0.5f).coerceIn(0f, 1f)
    val status = when {
        used -> "Used this stage"
        canMend -> "Tap to mend"
        else -> "Ready when you miss a day"
    }
    Row(
        Modifier
            .fillMaxWidth()
            .graphicsLayer {
                alpha = slide
                translationY = (1f - slide) * 18.dp.toPx()
                scaleX = press
                scaleY = press
            }
            .clip(CardShape)
            .background(MendCardFill)
            .then(
                if (canMend) {
                    Modifier
                        .clickable(
                            interactionSource = interaction,
                            indication = null,
                            role = Role.Button,
                            onClick = onMend,
                        )
                        .semantics { contentDescription = "Mend streak for $cost honey" }
                } else {
                    Modifier.semantics { contentDescription = "Streak repair costs $cost honey. $status" }
                },
            )
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(Modifier.weight(1f)) {
            Text(
                text = "Streak Repair",
                color = Color.White,
                fontFamily = RubikFontFamily,
                fontWeight = FontWeight.ExtraBold,
                fontSize = 18.sp,
            )
            Text(
                text = "Protects your streak when you skip a day.",
                color = Color.White.copy(alpha = 0.86f),
                fontFamily = RubikFontFamily,
                fontWeight = FontWeight.Medium,
                fontSize = 13.sp,
                lineHeight = 18.sp,
                modifier = Modifier.padding(top = 2.dp),
            )
        }
        Spacer(Modifier.width(10.dp))
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Image(
                painter = painterResource(R.drawable.hammer),
                contentDescription = null,
                modifier = Modifier
                    .size(52.dp)
                    .graphicsLayer { alpha = if (used) 0.45f else 1f },
            )
            Row(verticalAlignment = Alignment.CenterVertically) {
                Image(
                    painter = painterResource(R.drawable.honey),
                    contentDescription = null,
                    modifier = Modifier.size(18.dp),
                )
                Text(
                    text = "$cost honey",
                    color = Color.White,
                    fontFamily = RubikFontFamily,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 13.sp,
                    modifier = Modifier.padding(start = 2.dp),
                )
            }
            Text(
                text = if (used) "USED THIS STAGE" else "MEND COST",
                color = Color.White.copy(alpha = 0.8f),
                fontFamily = RubikFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 10.sp,
                letterSpacing = 0.6.sp,
                modifier = Modifier.padding(top = 2.dp),
            )
        }
    }
}

@Composable
private fun StreakMonth(
    month: YearMonth,
    today: LocalDate,
    markedDays: Set<LocalDate>,
    repairedDays: Set<LocalDate>,
    appear: Float,
    onBackMonth: () -> Unit,
    onForwardMonth: () -> Unit,
) {
    val show = ((appear - 0.34f) / 0.5f).coerceIn(0f, 1f)
    val title = remember(month) { month.format(DateTimeFormatter.ofPattern("MMM yyyy")) }
    val daysThisMonth = remember(month, markedDays) {
        markedDays.count { YearMonth.from(it) == month }
    }
    Column(
        Modifier
            .fillMaxWidth()
            .graphicsLayer {
                alpha = show
                translationY = (1f - show) * 20.dp.toPx()
            },
    ) {
        Row(
            Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            MonthChevron(forward = false, onClick = onBackMonth)
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = title,
                    color = OnOrange,
                    fontFamily = RubikFontFamily,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 22.sp,
                )
                Text(
                    text = if (daysThisMonth == 1) "1 streak day" else "$daysThisMonth streak days",
                    color = OnOrangeMuted,
                    fontFamily = RubikFontFamily,
                    fontWeight = FontWeight.Medium,
                    fontSize = 12.sp,
                )
            }
            MonthChevron(forward = true, onClick = onForwardMonth)
        }
        Spacer(Modifier.height(10.dp))
        Row(Modifier.fillMaxWidth()) {
            DayOfWeek.entries.forEach { day ->
                Text(
                    text = day.getDisplayName(TextStyle.NARROW, Locale.getDefault()),
                    color = OnOrangeMuted.copy(alpha = 0.85f),
                    fontFamily = RubikFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 13.sp,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.weight(1f),
                )
            }
        }
        Spacer(Modifier.height(6.dp))
        AnimatedContent(
            targetState = month,
            transitionSpec = {
                val forward = targetState > initialState
                (slideInHorizontally(tween(280, easing = FastOutSlowInEasing)) {
                    if (forward) it / 3 else -it / 3
                } + fadeIn(tween(220)))
                    .togetherWith(
                        slideOutHorizontally(tween(220, easing = FastOutSlowInEasing)) {
                            if (forward) -it / 3 else it / 3
                        } + fadeOut(tween(180)),
                    )
                    .using(SizeTransform(clip = false))
            },
            label = "month",
        ) { shownMonth ->
            val cells = streakMonthDays(shownMonth, today, markedDays, repairedDays)
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                cells.chunked(7).forEach { week ->
                    StreakWeekRow(week)
                }
            }
        }
    }
}

@Composable
private fun StreakWeekRow(week: List<StreakMonthDay>) {
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        week.forEach { day ->
            Box(
                Modifier
                    .weight(1f)
                    .height(48.dp),
                contentAlignment = Alignment.Center,
            ) {
                if (day.marked) {
                    Box(
                        Modifier
                            .fillMaxWidth()
                            .height(40.dp)
                            .padding(
                                start = if (day.joinLeft) 0.dp else 4.dp,
                                end = if (day.joinRight) 0.dp else 4.dp,
                            )
                            .clip(
                                RoundedCornerShape(
                                    topStart = if (day.joinLeft) 0.dp else 20.dp,
                                    bottomStart = if (day.joinLeft) 0.dp else 20.dp,
                                    topEnd = if (day.joinRight) 0.dp else 20.dp,
                                    bottomEnd = if (day.joinRight) 0.dp else 20.dp,
                                ),
                            )
                            .background(Pill),
                    )
                }
                val date = day.date
                when {
                    date == null -> Unit
                    day.repaired -> Image(
                        painter = painterResource(R.drawable.hammer),
                        contentDescription = "${date.dayOfMonth}, streak mended",
                        modifier = Modifier.size(28.dp),
                    )
                    else -> Text(
                        text = date.dayOfMonth.toString(),
                        color = if (day.marked) HiveInk else OnOrange,
                        fontFamily = RubikFontFamily,
                        fontWeight = if (day.isToday) FontWeight.ExtraBold else FontWeight.Bold,
                        fontSize = 16.sp,
                        modifier = if (day.isToday) {
                            Modifier.semantics { contentDescription = "Today, ${date.dayOfMonth}" }
                        } else {
                            Modifier
                        },
                    )
                }
            }
        }
    }
}

@Composable
private fun MonthChevron(forward: Boolean, onClick: () -> Unit) {
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val press by animateFloatAsState(
        targetValue = if (pressed) 0.92f else 1f,
        animationSpec = tween(120, easing = FastOutSlowInEasing),
        label = "chevron-press",
    )
    Box(
        Modifier
            .size(36.dp)
            .graphicsLayer { scaleX = press; scaleY = press }
            .clip(CircleShape)
            .background(Color.White.copy(alpha = 0.5f))
            .clickable(
                interactionSource = interaction,
                indication = null,
                role = Role.Button,
                onClick = onClick,
            ),
        contentAlignment = Alignment.Center,
    ) {
        Image(
            painter = painterResource(R.drawable.ic_chevron_down),
            contentDescription = if (forward) "Next month" else "Previous month",
            colorFilter = ColorFilter.tint(Color.White),
            modifier = Modifier
                .size(22.dp)
                .graphicsLayer { rotationZ = if (forward) -90f else 90f },
        )
    }
}

internal data class StreakMonthDay(
    val date: LocalDate?,
    val marked: Boolean,
    val repaired: Boolean,
    val isToday: Boolean,
    val joinLeft: Boolean,
    val joinRight: Boolean,
)

internal fun streakMonthDays(
    month: YearMonth,
    today: LocalDate,
    markedDays: Set<LocalDate>,
    repairedDays: Set<LocalDate>,
): List<StreakMonthDay> {
    val first = month.atDay(1)
    val pad = first.dayOfWeek.value - 1
    val dates = buildList {
        repeat(pad) { add(null) }
        for (day in 1..month.lengthOfMonth()) add(month.atDay(day))
        while (size % 7 != 0) add(null)
    }
    return dates.mapIndexed { index, date ->
        val marked = date != null && date in markedDays
        val previous = dates.getOrNull(index - 1)
        val next = dates.getOrNull(index + 1)
        val left = index % 7 != 0 && previous != null && previous in markedDays
        val right = index % 7 != 6 && next != null && next in markedDays
        StreakMonthDay(
            date = date,
            marked = marked,
            repaired = date != null && date in repairedDays,
            isToday = date == today,
            joinLeft = marked && left,
            joinRight = marked && right,
        )
    }
}

@Preview(showBackground = true, showSystemUi = true)
@Composable
private fun CalendarPreview() {
    val today = LocalDate.of(2026, 6, 13)
    CalendarScreen(
        beeName = "Buzz",
        today = today,
        streak = 1,
        longest = 212,
        markedDays = (1..11).map { LocalDate.of(2026, 6, it) }.toSet(),
        repairedDays = setOf(LocalDate.of(2026, 6, 3)),
        mendCost = HoneyRules.REPAIR_HONEY,
        canMend = true,
        mendUsed = false,
        onBack = {},
        onMend = {},
    )
}
