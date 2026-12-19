package com.devforgely.beeproductive.ui.quest

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import androidx.compose.foundation.Canvas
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
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.dropShadow
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.ColorMatrix
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.shadow.Shadow
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Fill
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.DpOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.view.WindowCompat
import com.airbnb.lottie.compose.LottieAnimation
import com.airbnb.lottie.compose.LottieConstants
import com.airbnb.lottie.compose.animateLottieCompositionAsState
import com.devforgely.beeproductive.R
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import com.devforgely.beeproductive.core.components.SoftCard
import com.devforgely.beeproductive.core.theme.CombLine
import com.devforgely.beeproductive.core.theme.Cream
import com.devforgely.beeproductive.core.theme.HoneyGold
import com.devforgely.beeproductive.core.theme.Ink
import com.devforgely.beeproductive.core.theme.InkSoft
import com.devforgely.beeproductive.core.theme.SageDeep
import com.devforgely.beeproductive.core.theme.Wax
import com.devforgely.beeproductive.core.theme.WaxShadow
import com.devforgely.beeproductive.domain.model.HabitItem
import com.devforgely.beeproductive.domain.model.HabitRepeat
import com.devforgely.beeproductive.domain.model.HiveSnapshot
import com.devforgely.beeproductive.domain.model.WEEKLY_MILESTONE_DAYS
import com.devforgely.beeproductive.domain.model.HoneyRules
import com.devforgely.beeproductive.domain.model.LifeArea
import com.devforgely.beeproductive.domain.model.dueOn
import com.devforgely.beeproductive.ui.HiveViewModel
import com.devforgely.beeproductive.ui.common.HiveBackButton
import com.devforgely.beeproductive.ui.common.PaperPage
import com.devforgely.beeproductive.ui.common.areaVisual
import com.devforgely.beeproductive.ui.common.habitVisual
import com.devforgely.beeproductive.ui.onboarding.BeeIdleAnimationId
import com.devforgely.beeproductive.ui.onboarding.rememberBeeTraitsComposition
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.time.temporal.TemporalAdjusters
import kotlin.math.cos
import kotlin.math.sin

private val DayFormat = DateTimeFormatter.ofPattern("MMM d")

private val milestoneDays = WEEKLY_MILESTONE_DAYS

@Composable
fun QuestListView(
    onArea: (LifeArea) -> Unit,
    viewModel: HiveViewModel = hiltViewModel(),
) {
    val snapshot by viewModel.snapshot.collectAsState()
    PaperPage {
        if (snapshot.questAreas.isEmpty()) {
            SoftCard {
                Text("Goals from onboarding will gather here.", color = InkSoft)
            }
        }
        snapshot.questAreas.forEach { area ->
            QuestCard(snapshot, area, onClick = { onArea(area) })
        }
    }
}

@Composable
private fun QuestCard(snapshot: HiveSnapshot, area: LifeArea, onClick: () -> Unit) {
    val goals = snapshot.habitsIn(area).filter { it.dueOn(snapshot.today) }
    val done = goals.count { it.doneToday }
    val visual = areaVisual(area)
    val shape = RoundedCornerShape(20.dp)
    Row(
        Modifier
            .fillMaxWidth()
            .shadow(
                elevation = 5.dp,
                shape = shape,
                ambientColor = WaxShadow.copy(alpha = 0.12f),
                spotColor = WaxShadow.copy(alpha = 0.16f),
            )
            .clip(shape)
            .background(Color.White)
            .border(1.dp, CombLine.copy(alpha = 0.28f), shape)
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            Modifier
                .size(52.dp)
                .clip(RoundedCornerShape(16.dp))
                .background(visual.color),
            contentAlignment = Alignment.Center,
        ) {
            Image(
                painter = painterResource(visual.icon),
                contentDescription = null,
                modifier = Modifier.size(40.dp),
            )
        }
        Spacer(Modifier.width(12.dp))
        Column(Modifier.weight(1f)) {
            Text(
                area.label,
                fontWeight = FontWeight.Bold,
                style = MaterialTheme.typography.titleMedium,
            )
            Text(
                text = when {
                    goals.isEmpty() -> "No goals today"
                    done == goals.size -> "$done of ${goals.size} goals · Full comb!"
                    else -> "$done of ${goals.size} goals today"
                },
                color = if (done == goals.size && goals.isNotEmpty()) SageDeep else InkSoft,
                style = MaterialTheme.typography.bodyMedium,
            )
            Text(
                text = "${snapshot.areaWeekDays(area)} of 7 days this week",
                color = InkSoft,
                style = MaterialTheme.typography.bodySmall,
            )
            Spacer(Modifier.height(4.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                goals.forEach { goal ->
                    GoalHex(filled = goal.doneToday, color = visual.color, modifier = Modifier.size(14.dp))
                }
            }
        }
        Image(
            painter = painterResource(R.drawable.ic_chevron_down),
            contentDescription = null,
            colorFilter = ColorFilter.tint(InkSoft),
            modifier = Modifier
                .size(32.dp)
                .graphicsLayer { rotationZ = -90f },
        )
    }
}

@Composable
fun QuestDetailView(
    areaName: String,
    onBack: () -> Unit,
    viewModel: HiveViewModel = hiltViewModel(),
) {
    val area = runCatching { LifeArea.valueOf(areaName) }.getOrNull()
    val snapshot by viewModel.snapshot.collectAsState()
    val navigationBottom = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()
    val areaColor = area?.let { areaVisual(it).color }
    val pageColor = areaColor ?: Cream
    val sheetColor = areaColor?.let { lerp(Color.White, it, 0.22f) } ?: Cream
    AreaStatusBar(lightIcons = areaColor != null)
    Column(
        Modifier
            .fillMaxSize()
            .background(pageColor),
    ) {
        Column(
            Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .padding(top = 16.dp, bottom = 12.dp),
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                HiveBackButton(onBack)
                if (area != null) {
                    Text(
                        text = area.label,
                        modifier = Modifier.padding(start = 12.dp),
                        color = Color.White,
                        fontWeight = FontWeight.Bold,
                        style = MaterialTheme.typography.headlineSmall,
                    )
                }
            }
            if (area != null) {
                Spacer(Modifier.height(12.dp))
                AreaCoach(snapshot, area)
            }
        }
        val sheet = RoundedCornerShape(topStart = 36.dp, topEnd = 36.dp)
        Column(
            Modifier
                .fillMaxWidth()
                .weight(1f)
                .shadow(
                    elevation = 16.dp,
                    shape = sheet,
                    ambientColor = WaxShadow.copy(alpha = 0.12f),
                    spotColor = WaxShadow.copy(alpha = 0.18f),
                )
                .clip(sheet)
                .background(sheetColor)
                .padding(top = 22.dp)
                .verticalScroll(rememberScrollState())
                .padding(start = 18.dp, end = 18.dp, bottom = 22.dp + navigationBottom),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            if (area == null) {
                Text("That life area has flown off.", color = InkSoft)
            } else {
                TodayGoals(snapshot, area)
                WeekChart(snapshot, area)
                Milestones(snapshot.areaWeekDays(area))
            }
        }
    }
}

@Composable
private fun AreaStatusBar(lightIcons: Boolean) {
    val view = LocalView.current
    if (view.isInEditMode) return
    SideEffect {
        val window = view.context.findActivity()?.window ?: return@SideEffect
        WindowCompat.getInsetsController(window, view).isAppearanceLightStatusBars = !lightIcons
    }
    DisposableEffect(lightIcons) {
        onDispose {
            val window = view.context.findActivity()?.window ?: return@onDispose
            WindowCompat.getInsetsController(window, view).isAppearanceLightStatusBars = true
        }
    }
}

private tailrec fun Context.findActivity(): Activity? = when (this) {
    is Activity -> this
    is ContextWrapper -> baseContext.findActivity()
    else -> null
}

@Composable
private fun AreaCoach(snapshot: HiveSnapshot, area: LifeArea) {
    Row(
        Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        CoachBee(Modifier.size(92.dp))
        Spacer(Modifier.width(10.dp))
        Text(
            text = areaCoachSpeech(snapshot, area),
            modifier = Modifier
                .weight(1f)
                .clip(RoundedCornerShape(18.dp))
                .background(Color.White.copy(alpha = 0.88f))
                .padding(horizontal = 12.dp, vertical = 10.dp),
            color = Ink,
            fontWeight = FontWeight.Medium,
            style = MaterialTheme.typography.bodyMedium,
        )
    }
}

@Composable
private fun CoachBee(modifier: Modifier = Modifier) {
    val idle by rememberBeeTraitsComposition(BeeIdleAnimationId)
    val progress by animateLottieCompositionAsState(
        composition = idle,
        iterations = LottieConstants.IterateForever,
    )
    Box(modifier, contentAlignment = Alignment.Center) {
        if (idle == null) {
            Image(
                painter = painterResource(R.drawable.bee_avatar),
                contentDescription = "Bee",
                modifier = Modifier.fillMaxSize(),
            )
        } else {
            LottieAnimation(
                composition = idle,
                progress = { progress },
                modifier = Modifier.fillMaxSize(),
            )
        }
    }
}

private fun areaCoachSpeech(snapshot: HiveSnapshot, area: LifeArea): String {
    val days = snapshot.areaWeekDays(area)
    val dueToday = snapshot.habitsIn(area).filter { it.dueOn(snapshot.today) }
    val remainingToday = dueToday.count { !it.doneToday }
    val name = snapshot.bee?.name ?: "Your bee"
    return when {
        days >= HoneyRules.ROYAL_JELLY_WEEK_DAYS ->
            "$name is buzzing. A full ${area.label} week earned Royal Jelly."
        days == HoneyRules.ROYAL_JELLY_WEEK_DAYS - 1 && remainingToday > 0 ->
            "Finish today's ${area.label} goals to fill the week and earn Royal Jelly."
        dueToday.isEmpty() && snapshot.habitsIn(area).isEmpty() ->
            "Add a ${area.label} goal to start filling this week."
        dueToday.isEmpty() && days == 0 ->
            "The ${area.label} goals below are waiting for their day."
        dueToday.isEmpty() ->
            "The ${area.label} goals below can add another day this week."
        remainingToday > 0 ->
            "$remainingToday ${area.label} ${if (remainingToday == 1) "goal" else "goals"} still open today."
        days == 0 ->
            "Today's ${area.label} comb is full. That starts this week's first day."
        else ->
            "Today's ${area.label} comb is full. Nice work keeping the week going."
    }
}

@Composable
private fun TodayGoals(snapshot: HiveSnapshot, area: LifeArea) {
    val areaGoals = snapshot.habitsIn(area)
    val dueToday = areaGoals.filter { it.dueOn(snapshot.today) }
    val later = areaGoals.filterNot { it.dueOn(snapshot.today) }
    val visual = areaVisual(area)
    DetailCard {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                "Today",
                modifier = Modifier.weight(1f),
                fontWeight = FontWeight.Bold,
                style = MaterialTheme.typography.titleMedium,
            )
            Text(
                text = if (dueToday.isEmpty()) "None due" else "${dueToday.count { it.doneToday }} of ${dueToday.size}",
                color = InkSoft,
                style = MaterialTheme.typography.bodyMedium,
            )
        }
        Spacer(Modifier.height(12.dp))
        when {
            dueToday.isEmpty() && later.isEmpty() -> {
                Text("No goals in this area.", color = InkSoft, style = MaterialTheme.typography.bodyMedium)
            }
            else -> {
                dueToday.forEachIndexed { index, goal ->
                    if (index > 0) Spacer(Modifier.height(10.dp))
                    GoalRow(
                        goal = goal,
                        visualColor = visual.color,
                        filled = goal.doneToday,
                        subtitle = null,
                    )
                }
                if (later.isNotEmpty()) {
                    if (dueToday.isNotEmpty()) {
                        Spacer(Modifier.height(14.dp))
                        Text(
                            "Other goals",
                            fontWeight = FontWeight.SemiBold,
                            style = MaterialTheme.typography.titleSmall,
                        )
                        Spacer(Modifier.height(10.dp))
                    }
                    later.forEachIndexed { index, goal ->
                        if (index > 0) Spacer(Modifier.height(10.dp))
                        GoalRow(
                            goal = goal,
                            visualColor = visual.color,
                            filled = false,
                            subtitle = goalScheduleLabel(goal, snapshot.today),
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun GoalRow(
    goal: HabitItem,
    visualColor: Color,
    filled: Boolean,
    subtitle: String?,
) {
    val icon = habitVisual(goal.area, goal.iconKey)
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(
            Modifier
                .size(40.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(visualColor.copy(alpha = 0.18f)),
            contentAlignment = Alignment.Center,
        ) {
            Image(
                painter = painterResource(icon.icon),
                contentDescription = null,
                modifier = Modifier.size(28.dp),
            )
        }
        Spacer(Modifier.width(10.dp))
        Column(Modifier.weight(1f)) {
            Text(
                text = goal.title,
                color = if (filled) InkSoft else Ink,
                fontWeight = FontWeight.Medium,
                style = MaterialTheme.typography.bodyLarge,
            )
            if (subtitle != null) {
                Text(
                    text = subtitle,
                    color = InkSoft,
                    style = MaterialTheme.typography.bodySmall,
                )
            }
        }
        GoalHex(filled = filled, color = visualColor, modifier = Modifier.size(18.dp))
    }
}

private fun goalScheduleLabel(goal: HabitItem, today: LocalDate): String {
    val next = nextDueDate(goal, today)
    val date = goal.scheduledDate
    return when {
        next != null && next.isAfter(today) ->
            "Next ${next.format(DayFormat)} · ${goal.repeat.homeLabel}"
        goal.repeat == HabitRepeat.NONE && date != null && date.isBefore(today) ->
            "Was due ${date.format(DayFormat)}"
        goal.keepUntilComplete -> "Until complete"
        else -> goal.repeat.label
    }
}

private fun nextDueDate(goal: HabitItem, today: LocalDate): LocalDate? {
    if (goal.dueOn(today)) return today
    if (goal.keepUntilComplete) return today
    val start = goal.scheduledDate ?: today
    if (goal.repeat == HabitRepeat.NONE) {
        return start.takeUnless { it.isBefore(today) }
    }
    var day = if (start.isAfter(today)) start else today.plusDays(1)
    repeat(370) {
        if (dueOn(goal.repeat, goal.scheduledDate, goal.keepUntilComplete, day)) return day
        day = day.plusDays(1)
    }
    return null
}

@Composable
private fun WeekChart(snapshot: HiveSnapshot, area: LifeArea) {
    val monday = snapshot.today.with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY))
    val days = (0..6).map { monday.plusDays(it.toLong()) }
    val counts = days.map { snapshot.completionsOn(area, it) }
    val peak = counts.maxOrNull()?.coerceAtLeast(1) ?: 1
    val visual = areaVisual(area)
    val softBar = lerp(Color.White, visual.color, 0.42f)
    DetailCard {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                "This Week",
                modifier = Modifier.weight(1f),
                fontWeight = FontWeight.Bold,
                style = MaterialTheme.typography.titleMedium,
            )
            Text(
                text = buildAnnotatedString {
                    withStyle(SpanStyle(color = Ink, fontWeight = FontWeight.Bold)) {
                        append(counts.sum().toString())
                    }
                    withStyle(SpanStyle(color = InkSoft)) {
                        append(" goals done")
                    }
                },
                style = MaterialTheme.typography.bodyMedium,
            )
        }
        Spacer(Modifier.height(14.dp))
        Row(
            Modifier
                .fillMaxWidth()
                .height(132.dp),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.Bottom,
        ) {
            days.forEachIndexed { index, day ->
                val today = day == snapshot.today
                val upcoming = day.isAfter(snapshot.today)
                val fraction = counts[index].toFloat() / peak
                Column(
                    Modifier.weight(1f),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Bottom,
                ) {
                    Text(
                        text = if (upcoming) " " else counts[index].toString(),
                        color = if (today) visual.color else Ink,
                        fontWeight = FontWeight.Bold,
                        style = MaterialTheme.typography.labelLarge,
                    )
                    Spacer(Modifier.height(4.dp))
                    Box(
                        Modifier
                            .width(32.dp)
                            .height((if (upcoming) 8f else 12f + 58f * fraction).dp)
                            .clip(RoundedCornerShape(topStart = 10.dp, topEnd = 10.dp))
                            .background(
                                when {
                                    upcoming -> Color(0xFFE6E0D6)
                                    today -> visual.color
                                    else -> softBar
                                },
                            ),
                    )
                    Spacer(Modifier.height(10.dp))
                    Box(
                        Modifier.size(32.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        if (today) {
                            Box(
                                Modifier
                                    .matchParentSize()
                                    .clip(CircleShape)
                                    .background(visual.color),
                            )
                        }
                        Text(
                            text = day.dayOfWeek.name.take(1),
                            color = when {
                                today -> Color.White
                                upcoming -> InkSoft.copy(alpha = 0.55f)
                                else -> InkSoft
                            },
                            fontWeight = if (today) FontWeight.ExtraBold else FontWeight.Bold,
                            style = MaterialTheme.typography.labelLarge,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun Milestones(weekDays: Int) {
    val reached = milestoneDays.lastOrNull { weekDays >= it }
    val cellWidth = 60.dp
    DetailCard {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                "Weekly Milestones",
                modifier = Modifier.weight(1f),
                fontWeight = FontWeight.Bold,
                style = MaterialTheme.typography.titleMedium,
            )
            if (reached != null) {
                ReachedBadge()
            }
        }
        Spacer(Modifier.height(18.dp))
        Box(Modifier.fillMaxWidth()) {
            Canvas(
                Modifier
                    .align(Alignment.Center)
                    .fillMaxWidth()
                    .padding(horizontal = cellWidth / 2)
                    .height(51.dp),
            ) {
                val y = size.height / 2f
                val reachedIndex = milestoneDays.indexOfLast { weekDays >= it }
                val fraction = if (reachedIndex <= 0) 0f else reachedIndex.toFloat() / milestoneDays.lastIndex
                drawLine(
                    color = Color(0xFFE4DDD4),
                    start = Offset(0f, y),
                    end = Offset(size.width, y),
                    strokeWidth = 4.dp.toPx(),
                    cap = StrokeCap.Round,
                )
                if (fraction > 0f) {
                    drawLine(
                        color = HoneyGold,
                        start = Offset(0f, y),
                        end = Offset(size.width * fraction, y),
                        strokeWidth = 4.dp.toPx(),
                        cap = StrokeCap.Round,
                    )
                }
            }
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                milestoneDays.forEach { day ->
                    Box(Modifier.width(cellWidth), contentAlignment = Alignment.Center) {
                        MilestoneMark(reached = weekDays >= day)
                    }
                }
            }
        }
        Spacer(Modifier.height(8.dp))
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            milestoneDays.forEach { day ->
                Text(
                    text = if (day == 1) "1 day" else "$day days",
                    modifier = Modifier.width(cellWidth),
                    color = Ink,
                    fontWeight = FontWeight.SemiBold,
                    textAlign = TextAlign.Center,
                    style = MaterialTheme.typography.bodyMedium,
                )
            }
        }
        Spacer(Modifier.height(12.dp))
        Text(
            text = if (weekDays >= HoneyRules.ROYAL_JELLY_WEEK_DAYS) {
                "This week's comb is full."
            } else {
                val next = milestoneDays.first { weekDays < it }
                val left = next - weekDays
                if (left == 1) {
                    "One more day reaches the $next-day mark."
                } else {
                    "$left more days reach the $next-day mark."
                }
            },
            color = InkSoft,
            style = MaterialTheme.typography.bodyMedium,
        )
        Spacer(Modifier.height(12.dp))
        Row(
            Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(16.dp))
                .background(HoneyGold.copy(alpha = 0.28f))
                .padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Image(
                painter = painterResource(R.drawable.honey),
                contentDescription = null,
                modifier = Modifier.size(34.dp),
            )
            Spacer(Modifier.width(10.dp))
            Text(
                text = buildAnnotatedString {
                    val body = SpanStyle(fontWeight = FontWeight.Bold, color = Ink)
                    val stronger = SpanStyle(fontWeight = FontWeight.ExtraBold, color = Ink)
                    val royal = SpanStyle(fontWeight = FontWeight.ExtraBold, color = Color(0xFFC98115))
                    if (weekDays >= milestoneDays.last()) {
                        withStyle(body) { append("A ") }
                        withStyle(royal) { append("Royal Jelly") }
                        withStyle(body) { append(" cell is yours (+${HoneyRules.ROYAL_JELLY_HONEY} honey)") }
                    } else {
                        withStyle(body) { append("Reach ") }
                        withStyle(stronger) { append("7 days") }
                        withStyle(body) { append(" this week to unlock a ") }
                        withStyle(royal) { append("Royal Jelly") }
                        withStyle(body) { append(" cell (+${HoneyRules.ROYAL_JELLY_HONEY} honey)") }
                    }
                },
                style = MaterialTheme.typography.bodyMedium,
            )
        }
    }
}

private val ReachedGreen = Color(0xFF7BC67E)

@Composable
private fun DetailCard(content: @Composable () -> Unit) {
    Column(
        Modifier
            .fillMaxWidth()
            .dropShadow(
                shape = RoundedCornerShape(24.dp),
                shadow = Shadow(
                    radius = 14.dp,
                    color = Ink,
                    spread = 1.dp,
                    offset = DpOffset.Zero,
                    alpha = 0.18f,
                ),
            )
            .clip(RoundedCornerShape(24.dp))
            .background(Color.White)
            .padding(16.dp),
    ) {
        content()
    }
}

@Composable
private fun ReachedBadge() {
    Row(
        Modifier
            .clip(CircleShape)
            .background(ReachedGreen)
            .padding(start = 6.dp, top = 6.dp, end = 12.dp, bottom = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            Modifier
                .size(22.dp)
                .clip(CircleShape)
                .background(Color.White),
            contentAlignment = Alignment.Center,
        ) {
            Canvas(Modifier.size(12.dp)) {
                val stroke = Stroke(
                    width = size.minDimension * 0.18f,
                    cap = StrokeCap.Round,
                    join = StrokeJoin.Round,
                )
                val path = Path().apply {
                    moveTo(size.width * 0.22f, size.height * 0.52f)
                    lineTo(size.width * 0.42f, size.height * 0.72f)
                    lineTo(size.width * 0.78f, size.height * 0.32f)
                }
                drawPath(path, ReachedGreen, style = stroke)
            }
        }
        Spacer(Modifier.width(6.dp))
        Text(
            text = "Milestone Reached!",
            color = Color.White,
            fontWeight = FontWeight.Bold,
            style = MaterialTheme.typography.labelLarge.copy(fontSize = 12.sp),
        )
    }
}

@Composable
private fun MilestoneMark(reached: Boolean) {
    Image(
        painter = painterResource(R.drawable.star_badge),
        contentDescription = null,
        colorFilter = if (reached) {
            null
        } else {
            ColorFilter.colorMatrix(ColorMatrix().apply { setToSaturation(0f) })
        },
        modifier = Modifier.size(width = 44.dp, height = 51.dp),
    )
}

@Composable
internal fun GoalHex(
    filled: Boolean,
    color: Color,
    modifier: Modifier = Modifier,
) {
    Canvas(modifier.size(18.dp)) {
        val path = hexPath(Offset(size.width / 2f, size.height / 2f), size.minDimension / 2f)
        drawPath(
            path = path,
            color = if (filled) color else Wax,
            style = Fill,
        )
    }
}

private fun hexPath(center: Offset, radius: Float): Path {
    val path = Path()
    for (i in 0 until 6) {
        val angle = Math.toRadians(60.0 * i - 30.0)
        val x = center.x + (cos(angle) * radius).toFloat()
        val y = center.y + (sin(angle) * radius).toFloat()
        if (i == 0) path.moveTo(x, y) else path.lineTo(x, y)
    }
    path.close()
    return path
}

