package com.devforgely.beeproductive.ui.home

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.FastOutLinearInEasing
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshots.SnapshotStateList
import androidx.compose.runtime.toMutableStateList
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.layout
import androidx.compose.ui.layout.onSizeChanged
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
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.compose.ui.zIndex
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import com.devforgely.beeproductive.R
import com.devforgely.beeproductive.core.components.SolidButton
import com.devforgely.beeproductive.core.theme.Amber
import com.devforgely.beeproductive.core.theme.CombLine
import com.devforgely.beeproductive.core.theme.HiveFloorDeep
import com.devforgely.beeproductive.core.theme.HiveFloorLight
import com.devforgely.beeproductive.core.theme.HiveInk
import com.devforgely.beeproductive.core.theme.HoneyGold
import com.devforgely.beeproductive.core.theme.Ink
import com.devforgely.beeproductive.core.theme.InkSoft
import com.devforgely.beeproductive.core.theme.RubikFontFamily
import com.devforgely.beeproductive.core.theme.TileGray
import com.devforgely.beeproductive.core.theme.WaxShadow
import com.devforgely.beeproductive.domain.model.GoalCompletion
import com.devforgely.beeproductive.domain.model.HabitItem
import com.devforgely.beeproductive.domain.model.HabitTimeSlot
import com.devforgely.beeproductive.domain.model.HoneyRules
import com.devforgely.beeproductive.domain.model.dueOn
import com.devforgely.beeproductive.ui.HiveViewModel
import com.devforgely.beeproductive.ui.common.HoneyPillButton
import com.devforgely.beeproductive.ui.common.habitVisual
import kotlinx.coroutines.delay
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import kotlin.math.roundToInt
import kotlin.time.Duration.Companion.milliseconds
import kotlin.time.Duration.Companion.seconds

private val GoalShape = RoundedCornerShape(18.dp)
private val PaperShadow = WaxShadow.copy(alpha = 0.16f)
private val GoalRowHeight = 80.dp
private val GoalRowGap = 12.dp
private val EnergyCardShape = RoundedCornerShape(22.dp)
private val EnergyBarShape = RoundedCornerShape(50)
private val GoalCheckGray = Color(0xFFEEEEF2)
private val GoalCheckGrayShadow = Color(0xFFD0D0D6)
private val GoalCheckTick = Color(0xFF22C55E)
private val GoalUndoBar = Color.Black.copy(alpha = 0.70f)
private const val GoalUndoMillis = 10_000L

private sealed interface HomeUndo {
    val habitId: Long
    val title: String
    val message: String

    data class Complete(
        override val habitId: Long,
        override val title: String,
        val ledgerId: Long,
    ) : HomeUndo {
        override val message: String get() = "$title completed"
    }

    data class Skip(override val habitId: Long, override val title: String) : HomeUndo {
        override val message: String get() = "$title skipped"
    }

    data class Delete(override val habitId: Long, override val title: String) : HomeUndo {
        override val message: String get() = "$title removed"
    }

    data class Snooze(
        override val habitId: Long,
        override val title: String,
        val previousUntil: Long?,
    ) : HomeUndo {
        override val message: String get() = "$title snoozed"
    }
}

private val SheetShape = RoundedCornerShape(28.dp)
private val SheetScrim = Color.Black.copy(alpha = 0.5f)
private val SheetToolGray = Color(0xFF6A6A72)

@Composable
fun HomeView(
    onSettings: () -> Unit,
    onFocus: () -> Unit,
    onCalendar: () -> Unit,
    onCelebrate: (honey: Int, cells: Int) -> Unit,
    onEditGoal: (Long) -> Unit,
    onCreateGoal: (HabitTimeSlot) -> Unit,
    viewModel: HiveViewModel = hiltViewModel(),
) {
    val snapshot by viewModel.snapshot.collectAsState()
    val allGoals = snapshot.activeHabits
    var pendingDoneIds by remember { mutableStateOf(setOf<Long>()) }
    var pendingSkipIds by remember { mutableStateOf(setOf<Long>()) }
    var pendingDeleteIds by remember { mutableStateOf(setOf<Long>()) }
    var pendingSnoozeIds by remember { mutableStateOf(setOf<Long>()) }
    var nowMillis by remember { mutableLongStateOf(System.currentTimeMillis()) }
    var actionHabitId by remember { mutableStateOf<Long?>(null) }
    val actionHabit = allGoals.firstOrNull { it.id == actionHabitId }
    val nextSnoozeAt = allGoals.mapNotNull { it.snoozeUntil }
        .filter { until -> until > nowMillis && snoozeFallsOn(until, snapshot.today) }
        .minOrNull()
    LaunchedEffect(nextSnoozeAt) {
        val wake = nextSnoozeAt ?: return@LaunchedEffect
        val wait = wake - System.currentTimeMillis()
        if (wait > 0) delay(wait.milliseconds)
        nowMillis = System.currentTimeMillis()
    }
    LaunchedEffect(snapshot.forageClaimedToday) {
        if (!snapshot.forageClaimedToday) return@LaunchedEffect
        while (true) {
            nowMillis = System.currentTimeMillis()
            delay(1.seconds)
        }
    }
    val listed = allGoals.filter { it.dueOn(snapshot.today) && it.id !in pendingDeleteIds }
    val goals = listed.filter { habit ->
        !habit.doneToday &&
            habit.id !in pendingDoneIds &&
            !habit.skippedToday &&
            habit.id !in pendingSkipIds &&
            habit.id !in pendingSnoozeIds &&
            !habit.hiddenBySnooze(nowMillis, snapshot.today)
    }
    val stillOpen = listed.any { habit ->
        !habit.doneToday && habit.id !in pendingDoneIds
    }
    val dayComplete = listed.isNotEmpty() && !stillOpen
    var expandedSlots by remember { mutableStateOf(HabitTimeSlot.entries.toSet()) }
    val orderedBySlot = remember {
        HabitTimeSlot.entries.associateWith { emptyList<HabitItem>().toMutableStateList() }
    }
    var draggingId by remember { mutableStateOf<Long?>(null) }
    var undoToast by remember { mutableStateOf<HomeUndo?>(null) }
    var shownUndoToast by remember { mutableStateOf<HomeUndo?>(null) }
    var pendingCelebrate by remember { mutableStateOf<GoalCompletion?>(null) }
    var energyCelebrateLocked by remember { mutableStateOf(false) }
    var homeResumed by remember { mutableStateOf(true) }
    val lifecycleOwner = androidx.lifecycle.compose.LocalLifecycleOwner.current
    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { source, _ ->
            homeResumed = source.lifecycle.currentState.isAtLeast(Lifecycle.State.RESUMED)
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }
    fun celebrateFilledEnergy() {
        if (energyCelebrateLocked) return
        if (snapshot.energyShown < HoneyRules.ENERGY_CAP) return
        energyCelebrateLocked = true
        pendingCelebrate = null
        onCelebrate(HoneyRules.ENERGY_CAP, HoneyRules.cellsForHoney(HoneyRules.ENERGY_CAP))
        viewModel.claimForage()
    }
    LaunchedEffect(snapshot.energyShown) {
        if (snapshot.energyShown < HoneyRules.ENERGY_CAP) energyCelebrateLocked = false
    }
    LaunchedEffect(undoToast) {
        val toast = undoToast
        if (toast != null) shownUndoToast = toast
        if (toast == null) return@LaunchedEffect
        delay(GoalUndoMillis.milliseconds)
        if (!toast.matches(undoToast)) return@LaunchedEffect
        undoToast = null
        if (toast is HomeUndo.Complete) {
            pendingCelebrate?.let { result ->
                if (result.celebrate && snapshot.energyShown < HoneyRules.ENERGY_CAP) {
                    onCelebrate(result.honey, result.cells)
                }
            }
            pendingCelebrate = null
        }
    }
    LaunchedEffect(allGoals) {
        val confirmedDone = allGoals.filter { it.doneToday }.map { it.id }.toSet()
        if (pendingDoneIds.any { it in confirmedDone }) {
            pendingDoneIds = pendingDoneIds - confirmedDone
        }
        val confirmedSkip = allGoals.filter { it.skippedToday }.map { it.id }.toSet()
        if (pendingSkipIds.any { it in confirmedSkip }) {
            pendingSkipIds = pendingSkipIds - confirmedSkip
        }
        val stillActive = allGoals.map { it.id }.toSet()
        if (pendingDeleteIds.any { it !in stillActive }) {
            pendingDeleteIds = pendingDeleteIds.intersect(stillActive)
        }
        val confirmedSnooze = allGoals
            .filter { it.hiddenBySnooze(System.currentTimeMillis(), snapshot.today) }
            .map { it.id }
            .toSet()
        if (pendingSnoozeIds.any { it in confirmedSnooze }) {
            pendingSnoozeIds = pendingSnoozeIds - confirmedSnooze
        }
    }
    fun releaseCelebration() {
        val result = pendingCelebrate ?: return
        pendingCelebrate = null
        if (result.celebrate) onCelebrate(result.honey, result.cells)
    }
    fun completeGoal(habit: HabitItem) {
        val finishes = habit.completionsToday + 1 >= habit.timesPerDay.coerceAtLeast(1)
        if (finishes) {
            pendingDoneIds = pendingDoneIds + habit.id
            if (draggingId == habit.id) draggingId = null
        }
        viewModel.completeHabit(habit.id) { result ->
            if (!result.saved) {
                pendingDoneIds = pendingDoneIds - habit.id
                if (undoToast is HomeUndo.Complete && undoToast?.habitId == habit.id) undoToast = null
            } else if (result.finished) {
                undoToast = HomeUndo.Complete(habit.id, habit.title, result.ledgerId)
                pendingCelebrate = result.takeIf { it.celebrate }
            }
        }
    }
    LaunchedEffect(goals) {
        val grouped = goals.filter { !it.goalOfDay }
        HabitTimeSlot.entries.forEach { slot ->
            syncGoalOrder(orderedBySlot.getValue(slot), grouped.filter { it.timeSlot == slot })
        }
    }
    Box(Modifier.fillMaxSize()) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(start = 20.dp, end = 20.dp, bottom = 24.dp),
            userScrollEnabled = draggingId == null,
        ) {
            item(key = "home-scene") {
                val bee = snapshot.bee
                HiveHomeScene(
                    modifier = Modifier.bleed(20.dp),
                    wallpaperAsset = bee?.wallpaperId,
                    flooringAsset = bee?.flooringId,
                    windowAsset = bee?.windowId,
                    doorAsset = bee?.doorId,
                    bedAsset = bee?.bedId,
                    lightAsset = bee?.lightId,
                )
            }
            item(key = "scene-space") { Spacer(Modifier.height(8.dp)) }
            item(key = "energy") {
                EnergyCard(
                    current = snapshot.energyShown,
                    forageNumber = snapshot.forages.size + 1,
                    forageClaimedToday = snapshot.forageClaimedToday,
                    unlockAtMillis = nextForageUnlockMillis(snapshot.today),
                    nowMillis = nowMillis,
                    fillReady = homeResumed && undoToast == null,
                    onFilled = { celebrateFilledEnergy() },
                )
            }
            item(key = "collect-space") { Spacer(Modifier.height(22.dp)) }
            item(key = "collect") {
                HoneyPillButton(text = "Start Focus", onClick = onFocus)
            }
            item(key = "goals-header-space") { Spacer(Modifier.height(18.dp)) }
            item(key = "goals-header") {
                if (!dayComplete && goals.isNotEmpty()) {
                    GoalsHeader(
                        remaining = goals.size,
                        onCalendar = onCalendar,
                    )
                }
            }
            item(key = "goals-list") {
                Column(Modifier.padding(top = 8.dp)) {
                    if (dayComplete || goals.isEmpty()) {
                        GoalsComplete(onAdd = { onCreateGoal(HabitTimeSlot.ANYTIME) })
                    } else {
                        val pinned = goals.firstOrNull { it.goalOfDay }
                        if (pinned != null) {
                            GoalRow(
                                modifier = Modifier.padding(top = 8.dp, bottom = GoalRowGap),
                                habit = pinned,
                                dragging = false,
                                reorderable = false,
                                onDragStart = {},
                                onDrag = {},
                                onDragEnd = {},
                                onOpen = { actionHabitId = pinned.id },
                                onComplete = { completeGoal(pinned) },
                            )
                        }
                        HabitTimeSlot.entries.forEach { slot ->
                            val ordered = orderedBySlot.getValue(slot)
                            val visible = ordered.filter { !it.goalOfDay }
                            if (visible.isEmpty()) return@forEach
                            val expanded = slot in expandedSlots
                            GoalGroupHeader(
                                title = slot.label,
                                expanded = expanded,
                                onToggle = {
                                    expandedSlots = if (expanded) {
                                        expandedSlots - slot
                                    } else {
                                        expandedSlots + slot
                                    }
                                    draggingId = null
                                },
                                onAdd = { onCreateGoal(slot) },
                            )
                            AnimatedVisibility(
                                visible = expanded,
                                enter = expandVertically(
                                    animationSpec = tween(durationMillis = 280, easing = FastOutSlowInEasing),
                                ) + fadeIn(animationSpec = tween(durationMillis = 180, easing = FastOutSlowInEasing)),
                                exit = shrinkVertically(
                                    animationSpec = tween(durationMillis = 200, easing = FastOutLinearInEasing),
                                ) + fadeOut(animationSpec = tween(durationMillis = 140, easing = FastOutLinearInEasing)),
                            ) {
                                Column(Modifier.padding(top = 8.dp, bottom = 8.dp)) {
                                    visible.forEach { habit ->
                                        GoalRow(
                                            modifier = Modifier.padding(bottom = GoalRowGap),
                                            habit = habit,
                                            dragging = draggingId == habit.id,
                                            onDragStart = { draggingId = habit.id },
                                            onDrag = { delta -> moveGoal(ordered, habit.id, delta) },
                                            onDragEnd = {
                                                draggingId = null
                                                viewModel.reorderHabits(
                                                    mergeHabitOrder(allGoals.map { it.id }, ordered.map { it.id }),
                                                )
                                            },
                                            onOpen = { actionHabitId = habit.id },
                                            onComplete = { completeGoal(habit) },
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
        Image(
            painter = painterResource(R.drawable.menu),
            contentDescription = "Settings",
            modifier = Modifier
                .statusBarsPadding()
                .padding(start = 16.dp, top = 8.dp)
                .size(42.dp)
                .align(Alignment.TopStart)
                .clickable(onClick = onSettings),
        )
        AnimatedVisibility(
            visible = undoToast != null,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .zIndex(2f),
            enter = slideInVertically(
                animationSpec = tween(durationMillis = 280, easing = FastOutSlowInEasing),
                initialOffsetY = { it / 2 },
            ) + fadeIn(animationSpec = tween(durationMillis = 220, easing = FastOutSlowInEasing)),
            exit = slideOutVertically(
                animationSpec = tween(durationMillis = 180, easing = FastOutLinearInEasing),
                targetOffsetY = { it / 2 },
            ) + fadeOut(animationSpec = tween(durationMillis = 140, easing = FastOutLinearInEasing)),
        ) {
            shownUndoToast?.let { toast ->
                GoalUndoBar(
                    message = toast.message,
                    onUndo = {
                        when (toast) {
                            is HomeUndo.Complete -> {
                                undoToast = null
                                pendingCelebrate = null
                                pendingDoneIds = pendingDoneIds - toast.habitId
                                viewModel.undoCompleteHabit(toast.habitId, toast.ledgerId)
                            }
                            is HomeUndo.Skip -> {
                                undoToast = null
                                pendingSkipIds = pendingSkipIds - toast.habitId
                                viewModel.undoSkipHabit(toast.habitId)
                            }
                            is HomeUndo.Delete -> {
                                undoToast = null
                                pendingDeleteIds = pendingDeleteIds - toast.habitId
                                viewModel.restoreHabit(toast.habitId)
                            }
                            is HomeUndo.Snooze -> {
                                undoToast = null
                                pendingSnoozeIds = pendingSnoozeIds - toast.habitId
                                viewModel.undoSnoozeHabit(toast.habitId, toast.previousUntil)
                            }
                        }
                    },
                )
            }
        }
    }
    actionHabit?.let { habit ->
        Dialog(
            onDismissRequest = { actionHabitId = null },
            properties = DialogProperties(
                usePlatformDefaultWidth = false,
                decorFitsSystemWindows = false,
                dismissOnClickOutside = false,
            ),
        ) {
            GoalActionSheet(
                habit = habit,
                onDismiss = { actionHabitId = null },
                onGoalOfDay = { viewModel.setGoalOfDay(habit.id) },
                onEdit = {
                    actionHabitId = null
                    onEditGoal(habit.id)
                },
                onDelete = {
                    actionHabitId = null
                    pendingDeleteIds = pendingDeleteIds + habit.id
                    if (draggingId == habit.id) draggingId = null
                    viewModel.deleteHabit(habit.id) { saved ->
                        if (!saved) {
                            pendingDeleteIds = pendingDeleteIds - habit.id
                        } else {
                            releaseCelebration()
                            undoToast = HomeUndo.Delete(habit.id, habit.title)
                        }
                    }
                },
                onSkip = {
                    actionHabitId = null
                    pendingSkipIds = pendingSkipIds + habit.id
                    viewModel.skipHabit(habit.id) { saved ->
                        if (!saved) {
                            pendingSkipIds = pendingSkipIds - habit.id
                        } else {
                            releaseCelebration()
                            undoToast = HomeUndo.Skip(habit.id, habit.title)
                        }
                    }
                },
                onComplete = {
                    actionHabitId = null
                    completeGoal(habit)
                },
                onSnooze = {
                    actionHabitId = null
                    pendingSnoozeIds = pendingSnoozeIds + habit.id
                    viewModel.snoozeHabit(habit.id) { previousUntil ->
                        releaseCelebration()
                        undoToast = HomeUndo.Snooze(habit.id, habit.title, previousUntil)
                    }
                },
            )
        }
    }
}

private fun syncGoalOrder(ordered: SnapshotStateList<HabitItem>, next: List<HabitItem>) {
    val fresh = next.associateBy { it.id }
    val sameMembers = ordered.map { it.id }.toSet() == fresh.keys
    if (!sameMembers) {
        ordered.clear()
        ordered.addAll(next)
    } else {
        ordered.forEachIndexed { index, item ->
            fresh[item.id]?.let { if (it != item) ordered[index] = it }
        }
    }
}

private fun mergeHabitOrder(allIds: List<Long>, visibleIds: List<Long>): List<Long> {
    val visible = visibleIds.toSet()
    val next = ArrayDeque(visibleIds)
    return allIds.map { id -> if (id in visible) next.removeFirst() else id }
}

private fun moveGoal(goals: SnapshotStateList<HabitItem>, id: Long, deltaRows: Int) {
    if (deltaRows == 0) return
    val from = goals.indexOfFirst { it.id == id }
    if (from < 0) return
    val to = (from + deltaRows).coerceIn(0, goals.lastIndex)
    if (to == from) return
    val item = goals.removeAt(from)
    goals.add(to, item)
}

@Composable
private fun GoalsComplete(onAdd: () -> Unit) {
    Column(
        Modifier
            .fillMaxWidth()
            .padding(top = 28.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Image(
            painter = painterResource(R.drawable.ic_trait_relief),
            contentDescription = null,
            modifier = Modifier.size(120.dp),
        )
        Spacer(Modifier.height(16.dp))
        Text(
            text = "Woohoo! Goals are completed for the today!",
            color = HiveInk,
            fontWeight = FontWeight.Bold,
            style = MaterialTheme.typography.titleMedium,
            textAlign = TextAlign.Center,
        )
        Spacer(Modifier.height(18.dp))
        Row(
            Modifier
                .shadow(
                    elevation = 6.dp,
                    shape = RoundedCornerShape(50),
                    ambientColor = WaxShadow.copy(alpha = 0.18f),
                    spotColor = WaxShadow.copy(alpha = 0.18f),
                )
                .clip(RoundedCornerShape(50))
                .background(Color.White.copy(alpha = 0.7f))
                .clickable(role = Role.Button, onClick = onAdd)
                .padding(horizontal = 18.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Image(
                painter = painterResource(R.drawable.ic_add_circle),
                contentDescription = null,
                colorFilter = ColorFilter.tint(HiveInk),
                modifier = Modifier.size(22.dp),
            )
            Spacer(Modifier.width(8.dp))
            Text(
                text = "Add a goal",
                color = HiveInk,
                fontWeight = FontWeight.SemiBold,
                style = MaterialTheme.typography.bodyLarge,
            )
        }
    }
}

@Composable
private fun GoalsHeader(
    remaining: Int,
    onCalendar: () -> Unit,
) {
    val remainingLabel = when (remaining) {
        1 -> "Last goal of the day!"
        else -> "$remaining goals left for today!"
    }
    val onFloor = HiveInk
    Row(
        Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Image(
            painter = painterResource(R.drawable.ic_calendar),
            contentDescription = "Calendar",
            colorFilter = ColorFilter.tint(onFloor),
            modifier = Modifier
                .size(28.dp)
                .clickable(role = Role.Button, onClick = onCalendar),
        )
        Spacer(Modifier.width(10.dp))
        Text(
            text = remainingLabel,
            color = onFloor,
            fontWeight = FontWeight.Bold,
            style = MaterialTheme.typography.titleLarge,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f),
        )
        Image(
            painter = painterResource(R.drawable.ic_filter),
            contentDescription = "Filter goals",
            colorFilter = ColorFilter.tint(onFloor),
            modifier = Modifier.size(26.dp),
        )
        Spacer(Modifier.width(14.dp))
        Image(
            painter = painterResource(R.drawable.ic_grid_plus),
            contentDescription = "Add from grid",
            colorFilter = ColorFilter.tint(onFloor),
            modifier = Modifier.size(26.dp),
        )
    }
}

@Composable
private fun GoalGroupHeader(
    title: String,
    expanded: Boolean,
    onToggle: () -> Unit,
    onAdd: () -> Unit,
) {
    val onFloor = HiveInk
    val chevronTurn by animateFloatAsState(
        targetValue = if (expanded) 0f else -90f,
        animationSpec = tween(durationMillis = 200, easing = FastOutSlowInEasing),
        label = "goal-group-chevron",
    )
    Row(
        Modifier
            .fillMaxWidth()
            .padding(top = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Row(
            modifier = Modifier.clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = onToggle,
            ),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = title,
                color = onFloor,
                fontWeight = FontWeight.SemiBold,
                style = MaterialTheme.typography.titleMedium,
            )
            Spacer(Modifier.width(6.dp))
            Image(
                painter = painterResource(R.drawable.ic_chevron_down),
                contentDescription = if (expanded) "Collapse $title" else "Expand $title",
                colorFilter = ColorFilter.tint(onFloor),
                modifier = Modifier
                    .size(20.dp)
                    .graphicsLayer { rotationZ = chevronTurn },
            )
        }
        Spacer(Modifier.width(8.dp))
        Box(
            Modifier
                .weight(1f)
                .height(1.dp)
                .background(onFloor.copy(alpha = 0.45f)),
        )
        Spacer(Modifier.width(8.dp))
        Image(
            painter = painterResource(R.drawable.ic_add_circle),
            contentDescription = "Add goal to $title",
            colorFilter = ColorFilter.tint(onFloor),
            modifier = Modifier
                .size(26.dp)
                .clickable(onClick = onAdd),
        )
    }
}

@Composable
private fun EnergyCard(
    current: Int,
    forageNumber: Int,
    forageClaimedToday: Boolean,
    unlockAtMillis: Long,
    nowMillis: Long,
    fillReady: Boolean,
    onFilled: () -> Unit,
) {
    val cap = HoneyRules.ENERGY_CAP
    val remaining = (unlockAtMillis - nowMillis).coerceAtLeast(0L)
    val showTimer = forageClaimedToday && remaining > 0L
    val target = (current.toFloat() / cap).coerceIn(0f, 1f)
    val latestOnFilled by rememberUpdatedState(onFilled)
    val fraction by animateFloatAsState(
        targetValue = if (showTimer) 0f else target,
        animationSpec = tween(durationMillis = 420, easing = FastOutSlowInEasing),
        label = "energy-fill",
    )
    LaunchedEffect(current, cap, fraction, fillReady, showTimer) {
        if (showTimer || !fillReady) return@LaunchedEffect
        if (cap !in 1..current || fraction < 0.995f) return@LaunchedEffect
        delay(220.milliseconds)
        latestOnFilled()
    }
    Row(
        Modifier
            .fillMaxWidth()
            .clip(EnergyCardShape)
            .background(HiveFloorLight)
            .padding(start = 10.dp, end = 16.dp, top = 12.dp, bottom = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Image(
            painter = painterResource(R.drawable.energy),
            contentDescription = null,
            modifier = Modifier.size(56.dp),
        )
        Spacer(Modifier.width(8.dp))
        Column(Modifier.weight(1f)) {
            Text(
                text = "${ordinal(forageNumber)} forage",
                color = HiveInk,
                fontWeight = FontWeight.Bold,
                style = MaterialTheme.typography.titleMedium,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Spacer(Modifier.height(8.dp))
            Crossfade(
                targetState = showTimer,
                animationSpec = tween(durationMillis = 220, easing = FastOutSlowInEasing),
                label = "energy-meter",
            ) { timer ->
                if (timer) {
                    ForageUnlockTimer(remainingMillis = remaining)
                } else {
                    EnergyBar(fraction = fraction, current = current)
                }
            }
        }
    }
}

@Composable
private fun EnergyBar(fraction: Float, current: Int) {
    Box(
        Modifier
            .fillMaxWidth()
            .height(26.dp)
            .clip(EnergyBarShape)
            .background(Color.White)
            .padding(3.dp),
    ) {
        Box(
            Modifier
                .fillMaxWidth(fraction)
                .fillMaxHeight()
                .clip(EnergyBarShape)
                .background(HiveFloorDeep),
        ) {
            Box(
                Modifier
                    .align(Alignment.TopCenter)
                    .fillMaxWidth()
                    .padding(start = 8.dp, end = 8.dp, top = 4.dp)
                    .height(3.5.dp)
                    .clip(EnergyBarShape)
                    .background(Color.White.copy(alpha = 0.3f)),
            )
        }
        Text(
            text = "$current / ${HoneyRules.ENERGY_CAP}",
            color = HiveInk,
            fontWeight = FontWeight.Bold,
            style = MaterialTheme.typography.labelLarge,
            modifier = Modifier
                .align(Alignment.CenterEnd)
                .padding(end = 10.dp),
        )
    }
}

@Composable
private fun ForageUnlockTimer(remainingMillis: Long) {
    val clock = formatUnlockCountdown(remainingMillis)
    Box(
        Modifier
            .fillMaxWidth()
            .height(26.dp)
            .clip(EnergyBarShape)
            .background(Color.White)
            .semantics { contentDescription = "Next forage unlocks in $clock" }
            .padding(horizontal = 12.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = clock,
            color = HiveInk,
            fontWeight = FontWeight.Bold,
            style = MaterialTheme.typography.labelLarge,
            textAlign = TextAlign.Center,
            fontFamily = RubikFontFamily,
        )
    }
}

private fun nextForageUnlockMillis(today: LocalDate, zone: ZoneId = ZoneId.systemDefault()): Long {
    return today.plusDays(1).atStartOfDay(zone).toInstant().toEpochMilli()
}

private fun formatUnlockCountdown(remainingMillis: Long): String {
    val total = (remainingMillis / 1000L).coerceAtLeast(0L)
    val hours = total / 3600
    val minutes = (total % 3600) / 60
    val seconds = total % 60
    return "%02d:%02d:%02d".format(hours, minutes, seconds)
}

private fun ordinal(n: Int): String {
    val suffix = when {
        n % 100 in 11..13 -> "th"
        n % 10 == 1 -> "st"
        n % 10 == 2 -> "nd"
        n % 10 == 3 -> "rd"
        else -> "th"
    }
    return "$n$suffix"
}

private fun Modifier.bleed(horizontal: Dp) = layout { measurable, constraints ->
    val extra = horizontal.roundToPx()
    val full = constraints.maxWidth + extra * 2
    val placeable = measurable.measure(constraints.copy(minWidth = full, maxWidth = full))
    layout(constraints.maxWidth, placeable.height) {
        placeable.placeRelative(-extra, 0)
    }
}

@Composable
private fun GoalRow(
    modifier: Modifier = Modifier,
    habit: HabitItem,
    dragging: Boolean,
    onDragStart: () -> Unit,
    onDrag: (deltaRows: Int) -> Unit,
    onDragEnd: () -> Unit,
    onOpen: () -> Unit,
    onComplete: () -> Unit,
    reorderable: Boolean = true,
) {
    val visual = habitVisual(habit.area, habit.iconKey)
    var accumulated by remember(habit.id) { mutableFloatStateOf(0f) }
    val measuredRowHeightPx = remember(habit.id) { mutableFloatStateOf(0f) }
    Row(
        modifier
            .fillMaxWidth()
            .onSizeChanged { measuredRowHeightPx.floatValue = it.height.toFloat() }
            .heightIn(min = GoalRowHeight)
            .zIndex(if (dragging) 1f else 0f)
            .offset { IntOffset(0, if (dragging) accumulated.roundToInt() else 0) }
            .shadow(
                elevation = if (dragging) 10.dp else 5.dp,
                shape = GoalShape,
                ambientColor = PaperShadow,
                spotColor = PaperShadow,
            )
            .clip(GoalShape)
            .background(Color.White)
            .border(1.dp, CombLine.copy(alpha = 0.28f), GoalShape)
            .padding(start = 4.dp, end = 12.dp, top = 12.dp, bottom = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (reorderable) {
            Image(
                painter = painterResource(R.drawable.drag),
                contentDescription = "Reorder goal",
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .width(12.dp)
                    .height(22.dp)
                    .pointerInput(habit.id) {
                        detectDragGestures(
                            onDragStart = {
                                accumulated = 0f
                                onDragStart()
                            },
                            onDragEnd = {
                                accumulated = 0f
                                onDragEnd()
                            },
                            onDragCancel = {
                                accumulated = 0f
                                onDragEnd()
                            },
                            onDrag = { change, dragAmount ->
                                change.consume()
                                accumulated += dragAmount.y
                                val rowHeight = measuredRowHeightPx.floatValue.let { height ->
                                    (if (height > 0f) height else GoalRowHeight.toPx()) + GoalRowGap.toPx()
                                }
                                val steps = (accumulated / rowHeight).toInt()
                                if (steps != 0) {
                                    onDrag(steps)
                                    accumulated -= steps * rowHeight
                                }
                            },
                        )
                    },
            )
        } else {
            Spacer(Modifier.width(12.dp))
        }
        Spacer(Modifier.width(4.dp))
        if (habit.goalOfDay) {
            Image(
                painter = painterResource(R.drawable.ic_star),
                contentDescription = "Goal of the day",
                colorFilter = ColorFilter.tint(HoneyGold),
                modifier = Modifier.size(56.dp),
            )
        } else {
            Box(
                Modifier
                    .size(56.dp)
                    .clip(RoundedCornerShape(22.dp))
                    .background(TileGray),
                contentAlignment = Alignment.Center,
            ) {
                Image(
                    painter = painterResource(visual.icon),
                    contentDescription = null,
                    modifier = Modifier.size(48.dp),
                )
            }
        }
        Spacer(Modifier.width(10.dp))
        Column(
            Modifier
                .weight(1f)
                .clickable(onClick = onOpen),
        ) {
            Text(
                text = habit.title,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = Ink,
                maxLines = 3,
                overflow = TextOverflow.Ellipsis,
            )
            TimesTodayLabel(habit)
            if (habit.description.isNotBlank()) {
                Text(
                    text = habit.description,
                    color = InkSoft,
                    style = MaterialTheme.typography.bodySmall,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
        Text(
            text = "+${HoneyRules.HABIT_HONEY}",
            color = Amber,
            fontWeight = FontWeight.Bold,
            style = MaterialTheme.typography.titleMedium,
        )
        Spacer(Modifier.width(4.dp))
        Image(
            painter = painterResource(R.drawable.energy),
            contentDescription = null,
            modifier = Modifier.size(18.dp),
        )
        Spacer(Modifier.width(8.dp))
        GoalCheck(onComplete = onComplete)
    }
}

@Composable
private fun TimesTodayLabel(habit: HabitItem, compact: Boolean = true) {
    val times = habit.timesPerDay.coerceAtLeast(1)
    if (times <= 1) return
    val done = habit.completionsToday.coerceIn(0, times)
    val label = if (compact) "$done/$times" else "$done of $times"
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier.padding(top = if (compact) 2.dp else 8.dp),
    ) {
        Image(
            painter = painterResource(R.drawable.ic_times),
            contentDescription = null,
            colorFilter = ColorFilter.tint(HiveFloorDeep),
            modifier = Modifier.size(if (compact) 14.dp else 16.dp),
        )
        Spacer(Modifier.width(4.dp))
        Text(
            text = label,
            color = HiveFloorDeep,
            fontWeight = FontWeight.SemiBold,
            style = if (compact) {
                MaterialTheme.typography.bodySmall
            } else {
                MaterialTheme.typography.bodyMedium
            },
        )
    }
}

@Composable
private fun GoalUndoBar(message: String, onUndo: () -> Unit, modifier: Modifier = Modifier) {
    Row(
        modifier
            .fillMaxWidth()
            .padding(start = 16.dp, end = 16.dp, bottom = 10.dp)
            .clip(GoalShape)
            .background(GoalUndoBar)
            .padding(horizontal = 20.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Text(
            text = message,
            color = Color.White,
            fontFamily = RubikFontFamily,
            fontWeight = FontWeight.SemiBold,
            style = MaterialTheme.typography.bodyLarge,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier
                .weight(1f)
                .padding(end = 12.dp),
        )
        Text(
            text = "Undo",
            color = HoneyGold,
            fontFamily = RubikFontFamily,
            fontWeight = FontWeight.Bold,
            style = MaterialTheme.typography.bodyLarge,
            modifier = Modifier.clickable(role = Role.Button, onClick = onUndo),
        )
    }
}

@Composable
private fun GoalCheck(onComplete: () -> Unit) {
    SolidButton(
        enabled = true,
        onClick = onComplete,
        modifier = Modifier.width(48.dp),
        containerColor = GoalCheckGray,
        shadowColor = GoalCheckGrayShadow,
        contentColor = GoalCheckTick,
        height = 40.dp,
        shape = RoundedCornerShape(12.dp),
        contentPadding = PaddingValues(0.dp),
    ) {
        Image(
            painter = painterResource(R.drawable.ic_tick),
            contentDescription = "Mark complete",
            colorFilter = ColorFilter.tint(GoalCheckTick),
            modifier = Modifier.size(30.dp),
        )
    }
}

@Composable
private fun GoalActionSheet(
    habit: HabitItem,
    onDismiss: () -> Unit,
    onGoalOfDay: () -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit,
    onSkip: () -> Unit,
    onComplete: () -> Unit,
    onSnooze: () -> Unit,
) {
    Box(Modifier.fillMaxSize()) {
        Box(
            Modifier
                .fillMaxSize()
                .background(SheetScrim)
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    onClick = onDismiss,
                ),
        )
        Column(
            Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(horizontal = 22.dp)
                .padding(bottom = 20.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Spacer(Modifier.weight(1f))
            GoalSheetToolbar(
                goalOfDay = habit.goalOfDay,
                onGoalOfDay = onGoalOfDay,
                onEdit = onEdit,
                onDelete = onDelete,
            )
            Spacer(Modifier.height(10.dp))
            GoalActionCard(habit = habit)
            Spacer(Modifier.height(22.dp))
            Row(
                Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.Bottom,
            ) {
                SheetSideAction(icon = R.drawable.skip, label = "Skip", onClick = onSkip)
                SheetCompleteAction(onClick = onComplete)
                SheetSideAction(icon = R.drawable.snooze, label = "Snooze", onClick = onSnooze)
            }
            Spacer(Modifier.height(16.dp))
            SheetCircleButton(
                icon = R.drawable.ic_x,
                description = "Close",
                onClick = onDismiss,
                size = 34.dp,
            )
        }
    }
}

@Composable
private fun GoalSheetToolbar(
    goalOfDay: Boolean,
    onGoalOfDay: () -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit,
) {
    val starTint = if (goalOfDay) HoneyGold else SheetToolGray
    Row(
        Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Row(
            Modifier
                .weight(1f)
                .clickable(role = Role.Button, onClick = onGoalOfDay),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Image(
                painter = painterResource(R.drawable.ic_star),
                contentDescription = if (goalOfDay) "Clear goal of the day" else "Set as goal of the day",
                colorFilter = ColorFilter.tint(starTint.copy(alpha = 0.9f)),
                modifier = Modifier.size(29.dp),
            )
            Spacer(Modifier.width(6.dp))
            Text(
                text = "Set as goal of the day",
                color = Color.White,
                fontWeight = FontWeight.Medium,
                style = MaterialTheme.typography.bodyMedium,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
        }
        Spacer(Modifier.width(8.dp))
        SheetCircleButton(icon = R.drawable.ic_pencil, description = "Edit goal", onClick = onEdit)
        Spacer(Modifier.width(8.dp))
        SheetCircleButton(icon = R.drawable.ic_trash, description = "Delete goal", onClick = onDelete)
    }
}

@Composable
private fun GoalActionCard(
    habit: HabitItem,
    modifier: Modifier = Modifier,
) {
    val visual = habitVisual(habit.area, habit.iconKey)
    Column(
        modifier
            .fillMaxWidth()
            .shadow(elevation = 16.dp, shape = SheetShape, ambientColor = PaperShadow, spotColor = PaperShadow)
            .clip(SheetShape)
            .background(Color.White)
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = {},
            )
            .padding(start = 16.dp, end = 16.dp, top = 18.dp, bottom = 22.dp),
    ) {
        Box(Modifier.fillMaxWidth()) {
            Column(
                Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 36.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Box(
                    Modifier
                        .size(76.dp)
                        .clip(CircleShape)
                        .background(visual.color.copy(alpha = 0.2f)),
                    contentAlignment = Alignment.Center,
                ) {
                    Image(
                        painter = painterResource(visual.icon),
                        contentDescription = null,
                        modifier = Modifier.size(62.dp),
                    )
                }
                Spacer(Modifier.height(12.dp))
                Text(
                    text = habit.title,
                    color = Ink,
                    fontWeight = FontWeight.Bold,
                    style = MaterialTheme.typography.titleLarge,
                    textAlign = TextAlign.Center,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
                Spacer(Modifier.height(6.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = habit.timeSlot.label,
                        color = InkSoft,
                        style = MaterialTheme.typography.bodyMedium,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Spacer(Modifier.width(8.dp))
                    Image(
                        painter = painterResource(R.drawable.ic_refresh),
                        contentDescription = null,
                        colorFilter = ColorFilter.tint(InkSoft),
                        modifier = Modifier.size(14.dp),
                    )
                    Spacer(Modifier.width(4.dp))
                    Text(
                        text = habit.repeat.homeLabel,
                        color = InkSoft,
                        style = MaterialTheme.typography.bodyMedium,
                    )
                }
                TimesTodayLabel(habit, compact = false)
            }
            Row(
                Modifier.align(Alignment.TopEnd),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = "${HoneyRules.HABIT_HONEY}",
                    color = InkSoft,
                    fontWeight = FontWeight.Bold,
                    style = MaterialTheme.typography.titleMedium,
                )
                Spacer(Modifier.width(2.dp))
                Image(
                    painter = painterResource(R.drawable.energy),
                    contentDescription = null,
                    modifier = Modifier.size(18.dp),
                )
            }
        }
    }
}

@Composable
private fun SheetCircleButton(
    icon: Int,
    description: String,
    onClick: () -> Unit,
    size: Dp = 29.dp,
) {
    Box(
        Modifier
            .size(size)
            .clip(CircleShape)
            .background(SheetToolGray.copy(alpha = 0.8f))
            .clickable(role = Role.Button, onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Image(
            painter = painterResource(icon),
            contentDescription = description,
            colorFilter = ColorFilter.tint(Color.White),
            modifier = Modifier.size(size * 0.69f),
        )
    }
}

@Composable
private fun SheetSideAction(icon: Int, label: String, onClick: () -> Unit) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier.clickable(role = Role.Button, onClick = onClick),
    ) {
        Image(
            painter = painterResource(icon),
            contentDescription = label,
            modifier = Modifier.size(64.dp),
        )
        Spacer(Modifier.height(6.dp))
        Text(
            text = label,
            color = Color.White,
            fontWeight = FontWeight.SemiBold,
            style = MaterialTheme.typography.bodyLarge,
        )
    }
}

@Composable
private fun SheetCompleteAction(onClick: () -> Unit) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        SolidButton(
            enabled = true,
            onClick = onClick,
            modifier = Modifier.width(90.dp),
            containerColor = Color.White,
            shadowColor = Color(0xFFD5D5DC),
            contentColor = GoalCheckTick,
            height = 75.dp,
            shape = RoundedCornerShape(26.dp),
            contentPadding = PaddingValues(0.dp),
        ) {
            Image(
                painter = painterResource(R.drawable.ic_tick),
                contentDescription = "Complete",
                colorFilter = ColorFilter.tint(GoalCheckTick),
                modifier = Modifier.size(56.dp),
            )
        }
        Spacer(Modifier.height(8.dp))
        Text(
            text = "Complete",
            color = Color.White,
            fontWeight = FontWeight.SemiBold,
            style = MaterialTheme.typography.bodyLarge,
        )
    }
}

private fun snoozeFallsOn(until: Long, today: LocalDate): Boolean {
    return Instant.ofEpochMilli(until).atZone(ZoneId.systemDefault()).toLocalDate() == today
}

private fun HabitItem.hiddenBySnooze(now: Long, today: LocalDate): Boolean {
    val until = snoozeUntil ?: return false
    return until > now && snoozeFallsOn(until, today)
}

private fun HomeUndo.matches(other: HomeUndo?): Boolean {
    if (other == null || other.habitId != habitId || other::class != this::class) return false
    return this !is HomeUndo.Complete || (other is HomeUndo.Complete && other.ledgerId == ledgerId)
}
