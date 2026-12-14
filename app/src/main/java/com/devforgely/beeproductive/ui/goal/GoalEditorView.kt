package com.devforgely.beeproductive.ui.goal

import android.Manifest
import android.app.DatePickerDialog
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.provider.Settings
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import com.devforgely.beeproductive.R
import com.devforgely.beeproductive.core.components.SolidButton
import com.devforgely.beeproductive.core.theme.HiveFloor
import com.devforgely.beeproductive.core.theme.HiveFloorDeep
import com.devforgely.beeproductive.core.theme.HiveFloorLight
import com.devforgely.beeproductive.core.theme.HiveInk
import com.devforgely.beeproductive.core.theme.Ink
import com.devforgely.beeproductive.core.theme.InkSoft
import com.devforgely.beeproductive.core.theme.LineGray
import com.devforgely.beeproductive.core.theme.SageDeep
import com.devforgely.beeproductive.core.theme.Stone
import com.devforgely.beeproductive.core.theme.TileGray
import com.devforgely.beeproductive.domain.model.GoalDraft
import com.devforgely.beeproductive.domain.model.HabitRepeat
import com.devforgely.beeproductive.domain.model.HabitTimeSlot
import com.devforgely.beeproductive.domain.model.LifeArea
import com.devforgely.beeproductive.domain.model.LifeAreaIcons
import com.devforgely.beeproductive.ui.HiveViewModel
import com.devforgely.beeproductive.ui.common.habitVisual
import java.time.LocalDate
import java.time.format.DateTimeFormatter

private val CardShape = RoundedCornerShape(28.dp)
private val SheetTopShape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp)
private val SheetGray = Color(0xFFFAFAFB)
private val SheetFloor = Color(0xFFF5F5F7)
private val SheetLine = Color(0xFFECECEE)
private val DetailCardShape = RoundedCornerShape(22.dp)
private const val TimesMin = 1
private const val TimesMax = 10

private enum class GoalMenu { AREA, TIME, REPEAT }

@Composable
fun GoalEditorView(
    habitId: Long,
    initialSlot: HabitTimeSlot,
    onClose: () -> Unit,
    viewModel: HiveViewModel = hiltViewModel(),
) {
    val snapshot by viewModel.snapshot.collectAsState()
    var draft by remember { mutableStateOf<GoalDraft?>(null) }
    var detailed by remember { mutableStateOf(false) }
    var menu by remember { mutableStateOf<GoalMenu?>(null) }
    val context = LocalContext.current
    var notifyPrompt by remember { mutableStateOf(false) }
    var notifyBlocked by remember { mutableStateOf(false) }
    var awaitingSettings by remember { mutableStateOf(false) }
    val notifyPermission = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission(),
    ) { granted ->
        if (granted || notificationsAllowed(context)) {
            draft = draft?.copy(notify = true)
            notifyBlocked = false
        } else {
            notifyBlocked = true
        }
    }
    val lifecycleOwner = androidx.lifecycle.compose.LocalLifecycleOwner.current
    DisposableEffect(lifecycleOwner, awaitingSettings) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME && awaitingSettings && notificationsAllowed(context)) {
                draft = draft?.copy(notify = true)
                awaitingSettings = false
                notifyBlocked = false
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }
    fun setNotify(enabled: Boolean) {
        if (!enabled) {
            draft = draft?.copy(notify = false)
            return
        }
        if (notificationsAllowed(context)) {
            draft = draft?.copy(notify = true)
        } else {
            notifyPrompt = true
        }
    }
    LaunchedEffect(habitId, snapshot.habits, snapshot.cycle) {
        if (draft != null) return@LaunchedEffect
        val today = snapshot.today
        if (habitId > 0) {
            val existing = snapshot.habits.firstOrNull { it.id == habitId } ?: return@LaunchedEffect
            draft = GoalDraft(
                title = existing.title,
                description = existing.description,
                area = existing.area,
                timeSlot = existing.timeSlot,
                scheduledDate = existing.scheduledDate ?: today,
                repeat = existing.repeat,
                notify = existing.notify,
                keepUntilComplete = existing.keepUntilComplete,
                timesPerDay = existing.timesPerDay,
                iconKey = existing.iconKey,
            )
        } else if (snapshot.cycle != null) {
            val area = snapshot.cycle?.lifeArea ?: LifeArea.MIND_FOCUS
            draft = GoalDraft(
                title = "",
                description = "",
                area = area,
                timeSlot = initialSlot,
                scheduledDate = today,
                repeat = HabitRepeat.NONE,
                notify = false,
                keepUntilComplete = false,
                timesPerDay = 1,
                iconKey = LifeAreaIcons.random(area),
            )
        }
    }
    val current = draft
    Box(
        Modifier
            .fillMaxSize()
            .background(HiveFloor),
    ) {
        if (current != null) {
            Column(
                Modifier
                    .fillMaxSize()
                    .imePadding(),
            ) {
                if (detailed) {
                    Spacer(Modifier.height(20.dp))
                    Column(
                        Modifier
                            .weight(1f)
                            .fillMaxWidth()
                            .clip(SheetTopShape)
                            .background(SheetFloor),
                    ) {
                        Row(
                            Modifier
                                .fillMaxWidth()
                                .padding(top = 12.dp, end = 16.dp),
                            horizontalArrangement = Arrangement.End,
                        ) {
                            CloseCircle(onClose, color = Color(0xFFD4D4DA).copy(alpha = 0.4f))
                        }
                        Column(
                            Modifier
                                .weight(1f)
                                .verticalScroll(rememberScrollState())
                                .padding(horizontal = 20.dp),
                        ) {
                            DetailedGoal(
                                draft = current,
                                today = snapshot.today,
                                onChange = { draft = it },
                                onIcon = {
                                    draft = current.copy(
                                        iconKey = LifeAreaIcons.random(current.area, current.iconKey),
                                    )
                                },
                                onArea = { menu = GoalMenu.AREA },
                                onDate = {
                                    pickDate(context, current.scheduledDate) { next ->
                                        draft = current.copy(scheduledDate = next)
                                    }
                                },
                                onTime = { menu = GoalMenu.TIME },
                                onRepeat = { menu = GoalMenu.REPEAT },
                                onNotify = { setNotify(it) },
                            )
                            Spacer(Modifier.height(16.dp))
                        }
                        EditorFooter(
                            detailed = true,
                            subtleLine = true,
                            saveEnabled = current.title.trim().isNotEmpty(),
                            onToggleDetail = { detailed = false },
                            onSave = {
                                viewModel.saveGoal(habitId, current.copy(title = current.title.trim())) { saved ->
                                    if (saved) onClose()
                                }
                            },
                            modifier = Modifier.navigationBarsPadding(),
                        )
                    }
                } else {
                    Column(
                        Modifier
                            .fillMaxSize()
                            .statusBarsPadding()
                            .navigationBarsPadding()
                            .padding(horizontal = 20.dp),
                    ) {
                        Row(
                            Modifier
                                .fillMaxWidth()
                                .padding(end = 8.dp),
                            horizontalArrangement = Arrangement.End,
                        ) {
                            CloseCircle(onClose, color = Color.White.copy(alpha = 0.4f))
                        }
                        Spacer(Modifier.height(20.dp))
                        Column(
                            Modifier
                                .weight(1f)
                                .verticalScroll(rememberScrollState()),
                        ) {
                            SimpleGoal(
                                draft = current,
                                today = snapshot.today,
                                onChange = { draft = it },
                                onIcon = {
                                    draft = current.copy(
                                        iconKey = LifeAreaIcons.random(current.area, current.iconKey),
                                    )
                                },
                                onArea = { menu = GoalMenu.AREA },
                                onWhen = { menu = GoalMenu.TIME },
                                onRepeat = { menu = GoalMenu.REPEAT },
                                onToggleDetail = { detailed = true },
                                onSave = {
                                    viewModel.saveGoal(habitId, current.copy(title = current.title.trim())) { saved ->
                                        if (saved) onClose()
                                    }
                                },
                            )
                        }
                    }
                }
            }
        }
    }
    val shown = draft
    val openMenu = menu
    if (shown != null && openMenu != null) {
        when (openMenu) {
            GoalMenu.AREA -> ChoiceDialog(
                title = "Add to an area",
                options = LifeArea.entries.map { it.label },
                onPick = { index ->
                    val next = LifeArea.entries[index]
                    draft = shown.copy(
                        area = next,
                        iconKey = if (next == shown.area) {
                            shown.iconKey
                        } else {
                            LifeAreaIcons.random(next)
                        },
                    )
                    menu = null
                },
                onDismiss = { menu = null },
            )
            GoalMenu.TIME -> ChoiceDialog(
                title = "Time",
                options = HabitTimeSlot.entries.map { it.label },
                onPick = { index ->
                    draft = shown.copy(timeSlot = HabitTimeSlot.entries[index])
                    menu = null
                },
                onDismiss = { menu = null },
                extra = "Choose date" to {
                    menu = null
                    pickDate(context, shown.scheduledDate) { next ->
                        draft = shown.copy(scheduledDate = next)
                    }
                },
            )
            GoalMenu.REPEAT -> ChoiceDialog(
                title = "Repeat",
                options = HabitRepeat.entries.map { it.label },
                onPick = { index ->
                    draft = shown.copy(repeat = HabitRepeat.entries[index])
                    menu = null
                },
                onDismiss = { menu = null },
            )
        }
    }
    if (notifyPrompt) {
        AlertDialog(
            onDismissRequest = { notifyPrompt = false },
            title = { Text("Notify you about this goal?", fontWeight = FontWeight.Bold) },
            text = {
                Text("Bee Productive can nudge you at the date and time you picked.")
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        notifyPrompt = false
                        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                            notifyPermission.launch(Manifest.permission.POST_NOTIFICATIONS)
                        } else if (notificationsAllowed(context)) {
                            draft = draft?.copy(notify = true)
                        } else {
                            notifyBlocked = true
                        }
                    },
                ) { Text("Allow") }
            },
            dismissButton = {
                TextButton(onClick = { notifyPrompt = false }) { Text("Not now") }
            },
        )
    }
    if (notifyBlocked) {
        AlertDialog(
            onDismissRequest = { notifyBlocked = false },
            title = { Text("Notifications are off", fontWeight = FontWeight.Bold) },
            text = {
                Text("Turn them on in system settings so this goal can nudge you at the chosen time.")
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        awaitingSettings = true
                        openAppNotificationSettings(context)
                    },
                ) { Text("Open settings") }
            },
            dismissButton = {
                TextButton(onClick = { notifyBlocked = false }) { Text("Not now") }
            },
        )
    }
}

@Composable
private fun SimpleGoal(
    draft: GoalDraft,
    today: LocalDate,
    onChange: (GoalDraft) -> Unit,
    onIcon: () -> Unit,
    onArea: () -> Unit,
    onWhen: () -> Unit,
    onRepeat: () -> Unit,
    onToggleDetail: () -> Unit,
    onSave: () -> Unit,
) {
    Column(
        Modifier
            .fillMaxWidth()
            .clip(CardShape),
    ) {
        Column(
            Modifier
                .fillMaxWidth()
                .background(Color.White)
                .padding(20.dp),
        ) {
            AreaIcon(draft.area, draft.iconKey, onIcon)
            Spacer(Modifier.height(6.dp))
            TitleField(draft.title) { onChange(draft.copy(title = it)) }
            Spacer(Modifier.height(16.dp))
            DescriptionRow(draft.description) { onChange(draft.copy(description = it)) }
            Spacer(Modifier.height(18.dp))
            SettingRow(R.drawable.ic_plus, draft.area.label, onArea)
            Spacer(Modifier.height(14.dp))
            SettingRow(
                R.drawable.ic_calendar,
                "${shortDate(draft.scheduledDate, today)} · ${draft.timeSlot.label}",
                onWhen,
            )
            Spacer(Modifier.height(14.dp))
            SettingRow(R.drawable.ic_refresh, draft.repeat.label, onRepeat)
        }
        EditorFooter(
            detailed = false,
            saveEnabled = draft.title.trim().isNotEmpty(),
            onToggleDetail = onToggleDetail,
            onSave = onSave,
        )
    }
}

@Composable
private fun EditorFooter(
    detailed: Boolean,
    saveEnabled: Boolean,
    onToggleDetail: () -> Unit,
    onSave: () -> Unit,
    modifier: Modifier = Modifier,
    subtleLine: Boolean = false,
) {
    Column(
        modifier
            .fillMaxWidth()
            .background(SheetGray),
    ) {
        Box(
            Modifier
                .fillMaxWidth()
                .height(1.dp)
                .background(if (subtleLine) SheetLine else LineGray),
        )
        Row(
            Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = if (detailed) "Less options" else "More options",
                color = InkSoft,
                fontWeight = FontWeight.Bold,
                style = MaterialTheme.typography.bodyLarge,
                modifier = Modifier.clickable(onClick = onToggleDetail),
            )
            Spacer(Modifier.weight(1f))
            SolidButton(
                text = "Save",
                enabled = saveEnabled,
                onClick = onSave,
                modifier = Modifier.width(132.dp),
                containerColor = HiveFloor,
                shadowColor = HiveFloorDeep,
                contentColor = HiveInk,
                shape = RoundedCornerShape(18.dp),
            )
        }
    }
}

@Composable
private fun DetailedGoal(
    draft: GoalDraft,
    today: LocalDate,
    onChange: (GoalDraft) -> Unit,
    onIcon: () -> Unit,
    onArea: () -> Unit,
    onDate: () -> Unit,
    onTime: () -> Unit,
    onRepeat: () -> Unit,
    onNotify: (Boolean) -> Unit,
) {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        AreaIcon(draft.area, draft.iconKey, onIcon)
        Column(
            Modifier
                .fillMaxWidth()
                .clip(CardShape)
                .border(1.5.dp, SheetLine, CardShape)
                .background(Color.White)
                .padding(20.dp),
        ) {
            TitleField(draft.title) { onChange(draft.copy(title = it)) }
            Spacer(Modifier.height(16.dp))
            DescriptionRow(draft.description) { onChange(draft.copy(description = it)) }
        }
        DetailCard {
            SettingRow(R.drawable.ic_plus, draft.area.label, onArea, showChevron = true)
        }
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            DetailCard(Modifier.weight(1.2f), horizontalPadding = 12.dp) {
                CaptionValue(
                    icon = R.drawable.ic_calendar,
                    caption = "Date",
                    value = longDate(draft.scheduledDate, today),
                    onClick = onDate,
                    compact = true,
                )
            }
            DetailCard(Modifier.weight(0.95f), horizontalPadding = 12.dp) {
                CaptionValue(
                    icon = R.drawable.ic_calendar,
                    caption = "Time",
                    value = draft.timeSlot.compactLabel,
                    onClick = onTime,
                    compact = true,
                )
            }
        }
        DetailCard {
            SwitchRow(R.drawable.ic_notifications, "Notify me", draft.notify, onNotify)
        }
        DetailCard {
            CaptionValue(R.drawable.ic_refresh, "Repeat", draft.repeat.label, onRepeat, showChevron = true)
        }
        DetailCard {
            SwitchRow(R.drawable.ic_pin, "Keep this goal until complete", draft.keepUntilComplete) {
                onChange(draft.copy(keepUntilComplete = it))
            }
        }
        DetailCard {
            TimesRow(draft.timesPerDay) { onChange(draft.copy(timesPerDay = it)) }
        }
    }
}

@Composable
private fun DetailCard(
    modifier: Modifier = Modifier,
    horizontalPadding: Dp = 16.dp,
    content: @Composable () -> Unit,
) {
    Column(
        modifier
            .fillMaxWidth()
            .clip(DetailCardShape)
            .border(1.5.dp, SheetLine, DetailCardShape)
            .background(Color.White)
            .padding(horizontal = horizontalPadding, vertical = 14.dp),
    ) { content() }
}

@Composable
private fun AreaIcon(area: LifeArea, iconKey: String?, onClick: () -> Unit) {
    val visual = habitVisual(area, iconKey)
    Box(
        Modifier
            .size(64.dp)
            .clip(CircleShape)
            .background(TileGray)
            .clickable(role = Role.Button, onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Image(
            painter = painterResource(visual.icon),
            contentDescription = "Change icon",
            modifier = Modifier.size(52.dp),
        )
    }
}

@Composable
private fun TitleField(value: String, onChange: (String) -> Unit) {
    BasicTextField(
        value = value,
        onValueChange = { next -> onChange(next.limitLines(3)) },
        textStyle = TextStyle(
            color = Ink,
            fontWeight = FontWeight.Bold,
            fontSize = MaterialTheme.typography.titleLarge.fontSize,
            lineHeight = MaterialTheme.typography.titleLarge.lineHeight,
        ),
        cursorBrush = SolidColor(SageDeep),
        maxLines = 3,
        onTextLayout = { layout ->
            if (layout.lineCount > 3) {
                val end = layout.getLineEnd(2, visibleEnd = true)
                val trimmed = value.take(end).trimEnd()
                if (trimmed != value) onChange(trimmed)
            }
        },
        decorationBox = { inner ->
            if (value.isEmpty()) {
                Text(
                    "Goal title",
                    color = InkSoft,
                    fontWeight = FontWeight.Bold,
                    style = MaterialTheme.typography.titleLarge,
                )
            }
            inner()
        },
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 4.dp, bottom = 18.dp),
    )
}

@Composable
private fun DescriptionRow(value: String, onChange: (String) -> Unit) {
    Row(
        Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        IconBadge(R.drawable.ic_description)
        Spacer(Modifier.width(12.dp))
        BasicTextField(
            value = value,
            onValueChange = onChange,
            textStyle = TextStyle(
                color = Ink,
                fontWeight = FontWeight.Bold,
                fontSize = MaterialTheme.typography.bodyLarge.fontSize,
                lineHeight = MaterialTheme.typography.bodyLarge.lineHeight,
            ),
            cursorBrush = SolidColor(SageDeep),
            maxLines = 4,
            decorationBox = { inner ->
                if (value.isEmpty()) {
                    Text(
                        "Add a description",
                        color = InkSoft,
                        fontWeight = FontWeight.Bold,
                        style = MaterialTheme.typography.bodyLarge,
                    )
                }
                inner()
            },
            modifier = Modifier.weight(1f),
        )
    }
}

@Composable
private fun SettingRow(
    icon: Int,
    label: String,
    onClick: () -> Unit,
    showChevron: Boolean = false,
) {
    Row(
        Modifier
            .fillMaxWidth()
            .clickable(role = Role.Button, onClick = onClick),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        IconBadge(icon)
        Spacer(Modifier.width(12.dp))
        Text(
            text = label,
            color = Ink,
            fontWeight = FontWeight.Bold,
            style = MaterialTheme.typography.bodyLarge,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f),
        )
        if (showChevron) {
            ChevronRight()
        }
    }
}

@Composable
private fun CaptionValue(
    icon: Int,
    caption: String,
    value: String,
    onClick: () -> Unit,
    showChevron: Boolean = false,
    compact: Boolean = false,
) {
    Row(
        Modifier
            .fillMaxWidth()
            .clickable(role = Role.Button, onClick = onClick),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        IconBadge(icon, size = if (compact) 28.dp else 36.dp)
        Spacer(Modifier.width(if (compact) 8.dp else 12.dp))
        Column(Modifier.weight(1f)) {
            Text(
                text = caption.uppercase(),
                color = InkSoft,
                style = MaterialTheme.typography.labelSmall,
            )
            Text(
                text = value,
                color = Ink,
                fontWeight = FontWeight.Bold,
                style = MaterialTheme.typography.bodyLarge,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                softWrap = false,
            )
        }
        if (showChevron) {
            ChevronRight()
        }
    }
}

@Composable
private fun ChevronRight() {
    Image(
        painter = painterResource(R.drawable.ic_chevron_down),
        contentDescription = null,
        colorFilter = ColorFilter.tint(InkSoft),
        modifier = Modifier
            .size(20.dp)
            .rotate(-90f),
    )
}

@Composable
private fun SwitchRow(icon: Int, label: String, checked: Boolean, onChange: (Boolean) -> Unit) {
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        IconBadge(icon)
        Spacer(Modifier.width(12.dp))
        Text(
            text = label,
            color = Ink,
            fontWeight = FontWeight.Bold,
            style = MaterialTheme.typography.bodyLarge,
            modifier = Modifier.weight(1f),
        )
        Switch(
            checked = checked,
            onCheckedChange = onChange,
            colors = SwitchDefaults.colors(
                checkedThumbColor = Color.White,
                checkedTrackColor = HiveFloorDeep,
                checkedBorderColor = Color.Transparent,
                uncheckedThumbColor = Color.White,
                uncheckedTrackColor = Stone,
                uncheckedBorderColor = Color.Transparent,
            ),
        )
    }
}

@Composable
private fun TimesRow(count: Int, onChange: (Int) -> Unit) {
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        IconBadge(R.drawable.ic_times)
        Spacer(Modifier.width(12.dp))
        Text(
            text = "Times per day",
            color = Ink,
            fontWeight = FontWeight.Bold,
            style = MaterialTheme.typography.bodyLarge,
            modifier = Modifier.weight(1f),
        )
        Stepper(count, onChange)
    }
}

@Composable
private fun Stepper(count: Int, onChange: (Int) -> Unit) {
    val value = count.coerceIn(TimesMin, TimesMax)
    val canDecrease = value > TimesMin
    val canIncrease = value < TimesMax
    Row(verticalAlignment = Alignment.CenterVertically) {
        StepperIcon(
            icon = R.drawable.ic_minus_circle,
            description = "Decrease times per day",
            enabled = canDecrease,
            onClick = { onChange(value - 1) },
        )
        Text(
            text = value.toString(),
            color = Ink,
            fontWeight = FontWeight.Bold,
            style = MaterialTheme.typography.titleMedium,
            textAlign = TextAlign.Center,
            modifier = Modifier
                .padding(horizontal = 8.dp)
                .width(32.dp),
        )
        StepperIcon(
            icon = R.drawable.ic_add_circle,
            description = "Increase times per day",
            enabled = canIncrease,
            onClick = { onChange(value + 1) },
        )
    }
}

@Composable
private fun StepperIcon(
    icon: Int,
    description: String,
    enabled: Boolean,
    onClick: () -> Unit,
) {
    Image(
        painter = painterResource(icon),
        contentDescription = description,
        colorFilter = ColorFilter.tint(if (enabled) HiveFloorDeep else Stone),
        modifier = Modifier
            .size(28.dp)
            .clickable(enabled = enabled, role = Role.Button, onClick = onClick),
    )
}

@Composable
private fun IconBadge(icon: Int, size: Dp = 36.dp) {
    Box(
        Modifier
            .size(size)
            .clip(CircleShape)
            .background(HiveFloorLight.copy(alpha = 0.7f)),
        contentAlignment = Alignment.Center,
    ) {
        Image(
            painter = painterResource(icon),
            contentDescription = null,
            colorFilter = ColorFilter.tint(HiveFloorDeep),
            modifier = Modifier.size(if (size <= 28.dp) 16.dp else 20.dp),
        )
    }
}

@Composable
private fun CloseCircle(
    onClick: () -> Unit,
    color: Color = Color.White.copy(alpha = 0.7f),
) {
    Box(
        Modifier
            .size(40.dp)
            .clip(CircleShape)
            .background(color)
            .clickable(role = Role.Button, onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Image(
            painter = painterResource(R.drawable.ic_x),
            contentDescription = "Close",
            colorFilter = ColorFilter.tint(Ink),
            modifier = Modifier.size(22.dp),
        )
    }
}

@Composable
private fun ChoiceDialog(
    title: String,
    options: List<String>,
    onPick: (Int) -> Unit,
    onDismiss: () -> Unit,
    extra: Pair<String, () -> Unit>? = null,
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(title, fontWeight = FontWeight.Bold) },
        text = {
            Column {
                extra?.let { (label, action) ->
                    Text(
                        text = label,
                        color = SageDeep,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable(onClick = action)
                            .padding(vertical = 10.dp),
                    )
                }
                options.forEachIndexed { index, label ->
                    Text(
                        text = label,
                        color = Ink,
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onPick(index) }
                            .padding(vertical = 10.dp),
                    )
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        },
    )
}

private fun notificationsAllowed(context: Context): Boolean {
    if (!NotificationManagerCompat.from(context).areNotificationsEnabled()) return false
    if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU) return true
    return ContextCompat.checkSelfPermission(
        context,
        Manifest.permission.POST_NOTIFICATIONS,
    ) == PackageManager.PERMISSION_GRANTED
}

private fun openAppNotificationSettings(context: Context) {
    context.startActivity(
        Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS).apply {
            putExtra(Settings.EXTRA_APP_PACKAGE, context.packageName)
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        },
    )
}

private fun pickDate(context: Context, current: LocalDate, onPick: (LocalDate) -> Unit) {
    DatePickerDialog(
        context,
        { _, year, month, day -> onPick(LocalDate.of(year, month + 1, day)) },
        current.year,
        current.monthValue - 1,
        current.dayOfMonth,
    ).show()
}

private fun String.limitLines(max: Int): String {
    val lines = split('\n')
    return if (lines.size <= max) this else lines.take(max).joinToString("\n")
}

private val HabitTimeSlot.compactLabel: String
    get() = when (this) {
        HabitTimeSlot.START_OF_DAY -> "Start"
        HabitTimeSlot.END_OF_DAY -> "End"
        else -> label
    }

private val DayFormat = DateTimeFormatter.ofPattern("MMM d")
private val WeekdayDateFormat = DateTimeFormatter.ofPattern("EEE, MMM d")

private fun shortDate(date: LocalDate, today: LocalDate): String {
    return if (date == today) "Today" else date.format(DayFormat)
}

private fun longDate(date: LocalDate, today: LocalDate): String {
    return if (date == today) {
        "Today, ${date.format(DayFormat)}"
    } else {
        date.format(WeekdayDateFormat)
    }
}
