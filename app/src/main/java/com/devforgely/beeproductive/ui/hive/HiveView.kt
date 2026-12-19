package com.devforgely.beeproductive.ui.hive

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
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
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.util.lerp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import com.airbnb.lottie.compose.LottieAnimation
import com.airbnb.lottie.compose.LottieConstants
import com.airbnb.lottie.compose.animateLottieCompositionAsState
import com.devforgely.beeproductive.R
import com.devforgely.beeproductive.core.components.SoftCard
import com.devforgely.beeproductive.core.theme.Ink
import com.devforgely.beeproductive.core.theme.InkSoft
import com.devforgely.beeproductive.core.theme.WaxShadow
import com.devforgely.beeproductive.domain.model.HiveSnapshot
import com.devforgely.beeproductive.domain.model.LifeArea
import com.devforgely.beeproductive.ui.HiveViewModel
import com.devforgely.beeproductive.ui.common.HoneyBalanceChip
import com.devforgely.beeproductive.ui.common.PaperPage
import com.devforgely.beeproductive.ui.common.areaHiveCellRes
import com.devforgely.beeproductive.ui.common.areaVisual
import com.devforgely.beeproductive.ui.onboarding.BeeIdleAnimationId
import com.devforgely.beeproductive.ui.onboarding.rememberBeeTraitsComposition
import kotlinx.coroutines.flow.first
import java.time.LocalDate
import java.time.format.TextStyle
import java.util.Locale
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin

private enum class HiveSpan(val label: String, val caption: String) {
    Week("Week", "Each cell is a finished goal. Color is its life area. This view shows this week."),
    Month("Month", "Each cell is a finished goal. Color is its life area. This view shows this month."),
    AllTime("All time", "Each cell is a finished goal. Color is its life area. This view shows every cell."),
}

private data class Axial(val q: Int, val r: Int)

private fun ghostDisk(radius: Int): List<Axial> = buildList {
    for (q in -radius..radius) {
        for (r in -radius..radius) {
            val s = -q - r
            if (maxOf(abs(q), abs(r), abs(s)) <= radius) add(Axial(q, r))
        }
    }
}

private fun diskRadiusFor(cellCount: Int): Int {
    var radius = 4
    while (ghostDisk(radius).size < cellCount + 8) radius += 1
    return radius
}

@Composable
fun HiveView(viewModel: HiveViewModel = hiltViewModel()) {
    val snapshot by viewModel.snapshot.collectAsState()
    val prefs by viewModel.prefs.collectAsState()
    var span by remember { mutableStateOf(HiveSpan.Month) }
    val start = spanStart(snapshot, span)
    val cells = remember(snapshot, span) { snapshot.hiveCellsSince(start) }
    val weekStart = snapshot.weekMonday()
    val weekCells = snapshot.hiveCellsSince(weekStart).size
    val counts = snapshot.areaCellCounts(start)
    val leading = leadingArea(counts)
    val hiveTitle = prefs.userName.trim().ifBlank { "Your" }.let { name ->
        if (name == "Your") "Your hive" else "$name's hive"
    }
    val week = (0..6).map { weekStart.plusDays(it.toLong()) }
    val weekGoals = week.map { snapshot.goalsDoneOn(it) }
    val ink = MaterialTheme.colorScheme.onBackground
    val soft = MaterialTheme.colorScheme.onSurfaceVariant
    val gain = Color(0xFF2C9A55)

    PaperPage {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(
                Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(2.dp),
            ) {
                Text(
                    hiveTitle,
                    style = MaterialTheme.typography.headlineMedium,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    collectionSubtitle(cells.size, leading),
                    color = soft,
                    style = MaterialTheme.typography.bodyLarge,
                )
            }
            HoneyBalanceChip(snapshot.balance)
        }
        HiveSpanTabs(selected = span, onSelect = { span = it })
        Text(
            text = span.caption,
            color = soft,
            style = MaterialTheme.typography.bodyMedium,
        )
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            HiveScene(areas = cells.map { it.area }, span = span)
            HiveStats(
                filled = cells.size,
                weekCells = weekCells,
                leading = leading,
                ink = ink,
                soft = soft,
                gain = gain,
            )
            AreaLegend(soft = soft)
        }
        WeekCellsCard(days = week, goals = weekGoals)
        AreaCollectionCard(counts = counts, spanLabel = span.label)
    }
}

@Composable
private fun HiveSpanTabs(
    selected: HiveSpan,
    onSelect: (HiveSpan) -> Unit,
) {
    val options = HiveSpan.entries
    val shape = RoundedCornerShape(24.dp)
    val pill = RoundedCornerShape(20.dp)
    BoxWithConstraints(
        Modifier
            .fillMaxWidth()
            .height(48.dp)
            .clip(shape)
            .background(Color.White.copy(alpha = 0.55f))
            .padding(4.dp),
    ) {
        val index by animateFloatAsState(
            targetValue = selected.ordinal.toFloat(),
            animationSpec = spring(dampingRatio = 0.72f, stiffness = Spring.StiffnessMediumLow),
            label = "hive-span",
        )
        val tabWidth = maxWidth / options.size
        Box(
            Modifier
                .offset(x = tabWidth * index)
                .width(tabWidth)
                .fillMaxHeight()
                .shadow(
                    elevation = 6.dp,
                    shape = pill,
                    ambientColor = WaxShadow.copy(alpha = 0.12f),
                    spotColor = WaxShadow.copy(alpha = 0.18f),
                )
                .clip(pill)
                .background(Color.White),
        )
        Row(Modifier.fillMaxSize()) {
            options.forEach { span ->
                val on = span == selected
                val color by animateColorAsState(
                    targetValue = if (on) {
                        MaterialTheme.colorScheme.onSurface
                    } else {
                        MaterialTheme.colorScheme.onSurfaceVariant
                    },
                    animationSpec = tween(durationMillis = 180, easing = FastOutSlowInEasing),
                    label = "hive-span-ink",
                )
                Box(
                    Modifier
                        .weight(1f)
                        .fillMaxHeight()
                        .selectable(
                            selected = on,
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null,
                            role = Role.Tab,
                            onClick = { onSelect(span) },
                        ),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        span.label,
                        color = color,
                        fontWeight = if (on) FontWeight.Bold else FontWeight.Medium,
                        style = MaterialTheme.typography.bodyLarge,
                    )
                }
            }
        }
    }
}

@Composable
private fun HiveScene(areas: List<LifeArea>, span: HiveSpan) {
    val appear = remember { Animatable(0f) }
    val fade = remember { Animatable(1f) }
    val beeIn = remember { Animatable(0f) }
    val fadeGate = remember { booleanArrayOf(true) }
    val latestAreas by rememberUpdatedState(areas)
    LaunchedEffect(Unit) {
        snapshotFlow { latestAreas.isNotEmpty() }.first { it }
        appear.snapTo(0f)
        appear.animateTo(1f, tween(durationMillis = 480, easing = FastOutSlowInEasing))
    }
    LaunchedEffect(span) {
        if (fadeGate[0]) {
            fadeGate[0] = false
            return@LaunchedEffect
        }
        fade.snapTo(0.22f)
        fade.animateTo(1f, tween(durationMillis = 280, easing = FastOutSlowInEasing))
    }
    LaunchedEffect(Unit) {
        beeIn.animateTo(1f, tween(durationMillis = 340, delayMillis = 90, easing = FastOutSlowInEasing))
    }
    val drift = rememberInfiniteTransition(label = "hive-drift")
    val hover by drift.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 2800, easing = LinearEasing),
            repeatMode = RepeatMode.Restart,
        ),
        label = "bee-hover",
    )
    val appeared = appear.value
    val faded = fade.value
    val arrived = beeIn.value
    val density = LocalDensity.current
    BoxWithConstraints(
        Modifier
            .fillMaxWidth()
            .height(300.dp)
            .semantics {
                contentDescription = "${areas.size} honeycomb cells"
            },
    ) {
        val widthPx = constraints.maxWidth.toFloat()
        val heightPx = constraints.maxHeight.toFloat()
        val radius = minOf(widthPx * 0.064f, heightPx * 0.072f)
        val origin = Offset(widthPx / 2f, heightPx * 0.52f)
        val placed = ghostDisk(diskRadiusFor(areas.size)).map { it to axialPoint(origin, it, radius) }
        val anchor = origin + Offset(0f, radius * 1.15f)
        val chosen = placed.sortedBy { (_, center) ->
            val dx = center.x - anchor.x
            val dy = center.y - anchor.y
            dx * dx + dy * dy
        }.take(areas.size).sortedByDescending { it.second.y }
        val used = chosen.map { it.first }.toSet()
        Canvas(Modifier.fillMaxSize()) {
            drawGhosts(placed.filter { it.first !in used })
        }
        val cellSize = with(density) { (radius * 2.15f).toDp() }
        chosen.forEachIndexed { index, (_, center) ->
            val area = areas.getOrElse(index) { return@forEachIndexed }
            val start = index / chosen.size.coerceAtLeast(1).toFloat() * 0.42f
            val local = ((appeared - start) / 0.58f).coerceIn(0f, 1f) * faded
            Image(
                painter = painterResource(areaHiveCellRes(area)),
                contentDescription = area.label,
                modifier = Modifier
                    .offset {
                        IntOffset(
                            (center.x - radius * 1.075f).roundToInt(),
                            (center.y - radius * 1.075f).roundToInt(),
                        )
                    }
                    .size(cellSize)
                    .graphicsLayer { alpha = local },
            )
        }
        HiveBee(
            hover = hover,
            arrived = arrived,
            modifier = Modifier
                .align(Alignment.Center)
                .offset(x = (-112).dp, y = (-104).dp)
                .size(92.dp),
        )
    }
}

@Composable
private fun HiveBee(hover: Float, arrived: Float, modifier: Modifier = Modifier) {
    val idle by rememberBeeTraitsComposition(BeeIdleAnimationId)
    val progress by animateLottieCompositionAsState(
        composition = idle,
        iterations = LottieConstants.IterateForever,
    )
    Box(
        modifier
            .graphicsLayer {
                alpha = arrived
                translationY = sin(hover * 2.0 * PI).toFloat() * 6.dp.toPx() + (1f - arrived) * 12.dp.toPx()
            }
            .semantics { contentDescription = "Bee" },
    ) {
        if (idle == null) {
            Image(
                painter = painterResource(R.drawable.bee),
                contentDescription = null,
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

@Composable
private fun HiveStats(
    filled: Int,
    weekCells: Int,
    leading: LifeArea?,
    ink: Color,
    soft: Color,
    gain: Color,
) {
    Row(Modifier.fillMaxWidth()) {
        HiveStat("$filled", "cells filled", ink, soft)
        HiveStat("+$weekCells", "this week", gain, soft)
        HiveStat(leading?.shortLabel() ?: "—", "leading area", ink, soft)
    }
}

@Composable
private fun RowScope.HiveStat(value: String, label: String, valueColor: Color, labelColor: Color) {
    Column(
        Modifier.weight(1f),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(
            text = value,
            color = valueColor,
            fontWeight = FontWeight.ExtraBold,
            fontSize = 26.sp,
            textAlign = TextAlign.Center,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
        Text(
            text = label,
            color = labelColor,
            style = MaterialTheme.typography.bodyMedium,
            textAlign = TextAlign.Center,
        )
    }
}

@Composable
private fun AreaLegend(soft: Color) {
    FlowRow(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.Center,
        verticalArrangement = Arrangement.spacedBy(6.dp),
        itemVerticalAlignment = Alignment.CenterVertically,
    ) {
        LifeArea.entries.forEach { area ->
            val visual = areaVisual(area)
            Row(
                Modifier
                    .padding(horizontal = 5.dp)
                    .semantics { contentDescription = area.label },
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Box(
                    Modifier
                        .size(8.dp)
                        .clip(CircleShape)
                        .background(visual.color),
                )
                Spacer(Modifier.width(4.dp))
                Text(
                    text = area.shortLabel(),
                    color = soft,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Medium,
                )
            }
        }
    }
}

@Composable
private fun WeekCellsCard(days: List<LocalDate>, goals: List<Int>) {
    val peak = goals.maxOrNull()?.coerceAtLeast(1) ?: 1
    val bestIndex = goals.indices.maxByOrNull { goals[it] } ?: 0
    val bestName = if (goals.getOrElse(bestIndex) { 0 } <= 0) {
        "—"
    } else {
        days[bestIndex].dayOfWeek.getDisplayName(TextStyle.FULL, Locale.ENGLISH)
    }
    val grown = remember { Animatable(0f) }
    LaunchedEffect(Unit) {
        grown.animateTo(1f, tween(durationMillis = 280, delayMillis = 180, easing = FastOutSlowInEasing))
    }
    SoftCard {
        BoxWithConstraints(Modifier.fillMaxWidth()) {
            val slot = ((maxWidth - 148.dp) / 7).coerceIn(14.dp, 26.dp)
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Image(
                            painter = painterResource(R.drawable.ic_reward_honey),
                            contentDescription = null,
                            modifier = Modifier.size(22.dp),
                        )
                        Spacer(Modifier.width(6.dp))
                        Text(
                            "Cells this week",
                            fontWeight = FontWeight.Bold,
                            style = MaterialTheme.typography.titleMedium,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                    Text(
                        "Best day: $bestName",
                        color = InkSoft,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Medium,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
                Spacer(Modifier.width(8.dp))
                Row(verticalAlignment = Alignment.Bottom) {
                    days.forEachIndexed { index, day ->
                        val amount = goals[index]
                        val local = ((grown.value - index * 0.08f) / 0.55f).coerceIn(0f, 1f)
                        val scale = lerp(0.72f, 1f, easeOutBack(local).coerceIn(0f, 1.1f))
                        val fraction = if (amount <= 0) 0.52f else 0.66f + 0.34f * amount / peak.toFloat()
                        WeekHex(
                            letter = day.dayOfWeek.name.take(1),
                            filled = amount > 0,
                            best = index == bestIndex && amount > 0,
                            size = slot * fraction * scale,
                            slot = slot,
                            alpha = local,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun WeekHex(
    letter: String,
    filled: Boolean,
    best: Boolean,
    size: Dp,
    slot: Dp,
    alpha: Float,
) {
    Column(
        Modifier
            .width(slot)
            .graphicsLayer { this.alpha = alpha },
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Bottom,
    ) {
        if (filled) {
            Image(
                painter = painterResource(R.drawable.ic_reward_honey),
                contentDescription = "$letter filled",
                modifier = Modifier.size(size.coerceAtMost(slot)),
            )
        } else {
            Canvas(
                Modifier
                    .size(size.coerceAtMost(slot))
                    .semantics { contentDescription = "$letter empty" },
            ) {
                val radius = this.size.minDimension / 2f
                val center = Offset(this.size.width / 2f, this.size.height / 2f)
                drawPath(hexPath(center, radius * 0.92f), Color(0xFFF3E4C4))
            }
        }
        Text(
            text = letter,
            color = if (best) Ink else InkSoft,
            fontWeight = if (best) FontWeight.Bold else FontWeight.Medium,
            fontSize = 11.sp,
            modifier = Modifier.padding(top = 3.dp),
        )
    }
}

@Composable
private fun AreaCollectionCard(counts: Map<LifeArea, Int>, spanLabel: String) {
    SoftCard {
        Text(
            "Collection · $spanLabel",
            fontWeight = FontWeight.Bold,
            style = MaterialTheme.typography.titleMedium,
        )
        Spacer(Modifier.height(12.dp))
        LifeArea.entries.forEach { area ->
            val visual = areaVisual(area)
            val count = counts[area] ?: 0
            Row(
                Modifier
                    .fillMaxWidth()
                    .padding(vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Image(
                    painter = painterResource(areaHiveCellRes(area)),
                    contentDescription = null,
                    modifier = Modifier.size(28.dp),
                )
                Spacer(Modifier.width(10.dp))
                Text(
                    area.label,
                    modifier = Modifier.weight(1f),
                    color = Ink,
                    fontWeight = FontWeight.Medium,
                    style = MaterialTheme.typography.bodyLarge,
                )
                Text(
                    if (count == 1) "1 cell" else "$count cells",
                    color = visual.color,
                    fontWeight = FontWeight.Bold,
                    style = MaterialTheme.typography.bodyLarge,
                )
            }
        }
    }
}

private fun DrawScope.drawGhosts(open: List<Pair<Axial, Offset>>) {
    val radius = minOf(size.width * 0.064f, size.height * 0.072f)
    val ghostFill = Color.White.copy(alpha = 0.42f)
    val ghostStroke = Color.White.copy(alpha = 0.9f)
    open.forEach { (_, center) ->
        val path = hexPath(center, radius * 0.86f)
        drawPath(path, ghostFill)
        drawPath(path, ghostStroke, style = Stroke(width = radius * 0.045f))
    }
}

private fun axialPoint(origin: Offset, hex: Axial, radius: Float): Offset {
    val x = radius * 1.7320508f * (hex.q + hex.r / 2f)
    val y = radius * 1.5f * hex.r
    return Offset(origin.x + x, origin.y + y)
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

private fun easeOutBack(t: Float): Float {
    val c1 = 1.70158f
    val c3 = c1 + 1f
    val p = t - 1f
    return 1f + c3 * p * p * p + c1 * p * p
}

private fun spanStart(snapshot: HiveSnapshot, span: HiveSpan): LocalDate? = when (span) {
    HiveSpan.Week -> snapshot.weekMonday()
    HiveSpan.Month -> snapshot.today.withDayOfMonth(1)
    HiveSpan.AllTime -> null
}

private fun leadingArea(counts: Map<LifeArea, Int>): LifeArea? {
    val top = counts.values.maxOrNull() ?: return null
    if (top <= 0) return null
    return LifeArea.entries.firstOrNull { (counts[it] ?: 0) == top }
}

private fun collectionSubtitle(filled: Int, leading: LifeArea?): String {
    val cells = if (filled == 1) "1 cell" else "$filled cells"
    return if (leading == null) cells else "$cells · ${leading.shortLabel()} leads"
}

private fun LifeArea.shortLabel(): String = when (this) {
    LifeArea.HEALTH_ENERGY -> "Health"
    LifeArea.MIND_FOCUS -> "Mind"
    LifeArea.WORK_GOALS -> "Work"
    LifeArea.CREATIVITY -> "Create"
    LifeArea.REST -> "Rest"
}
