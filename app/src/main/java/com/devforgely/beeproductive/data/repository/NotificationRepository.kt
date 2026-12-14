package com.devforgely.beeproductive.data.repository

import android.content.Context
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.ExistingWorkPolicy
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.workDataOf
import com.devforgely.beeproductive.data.local.dao.HiveDao
import com.devforgely.beeproductive.domain.model.HabitRepeat
import com.devforgely.beeproductive.domain.model.HabitTimeSlot
import com.devforgely.beeproductive.domain.model.nextReminderAt
import com.devforgely.beeproductive.ui.notification.GoalReminderWorker
import com.devforgely.beeproductive.ui.notification.HiveNotificationWorker
import dagger.hilt.android.qualifiers.ApplicationContext
import java.time.Duration
import java.time.LocalDate
import java.time.ZonedDateTime
import java.util.concurrent.TimeUnit
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.flow.first

@Singleton
class NotificationRepository @Inject constructor(
    @param:ApplicationContext private val context: Context,
    private val preferences: UserPreferencesRepository,
    private val dao: HiveDao,
) {
    suspend fun applySchedule() {
        val prefs = preferences.prefs.first()
        val work = WorkManager.getInstance(context)
        if (prefs.morningNotes) {
            enqueueDaily(MORNING_WORK, HiveNotificationWorker.KIND_MORNING, hour = 8)
        } else {
            work.cancelUniqueWork(MORNING_WORK)
        }
        if (prefs.eveningNotes) {
            enqueueDaily(EVENING_WORK, HiveNotificationWorker.KIND_EVENING, hour = 20)
        } else {
            work.cancelUniqueWork(EVENING_WORK)
        }
        work.cancelUniqueWork(TRIAL_WORK)
        dao.notifyHabits().forEach { habit -> syncGoalReminder(habit.id) }
    }

    suspend fun syncGoalReminder(habitId: Long) {
        val work = WorkManager.getInstance(context)
        val name = goalWorkName(habitId)
        val habit = dao.habit(habitId)
        if (habit == null || !habit.active || !habit.notify) {
            work.cancelUniqueWork(name)
            return
        }
        val repeat = runCatching { HabitRepeat.valueOf(habit.repeat) }.getOrDefault(HabitRepeat.DAILY)
        val timeSlot = runCatching { HabitTimeSlot.valueOf(habit.timeSlot) }.getOrDefault(HabitTimeSlot.ANYTIME)
        val date = habit.scheduledDate?.let { runCatching { LocalDate.parse(it) }.getOrNull() }
            ?: LocalDate.now()
        val next = nextReminderAt(
            scheduledDate = date,
            timeSlot = timeSlot,
            repeat = repeat,
            keepUntilComplete = habit.keepUntilComplete,
            now = ZonedDateTime.now(),
        )
        if (next == null) {
            work.cancelUniqueWork(name)
            return
        }
        val delay = Duration.between(ZonedDateTime.now(), next).toMillis().coerceAtLeast(0L)
        val request = OneTimeWorkRequestBuilder<GoalReminderWorker>()
            .setInitialDelay(delay, TimeUnit.MILLISECONDS)
            .setInputData(workDataOf(GoalReminderWorker.HABIT_ID to habitId))
            .build()
        work.enqueueUniqueWork(name, ExistingWorkPolicy.REPLACE, request)
    }

    private fun enqueueDaily(name: String, kind: String, hour: Int) {
        val request = PeriodicWorkRequestBuilder<HiveNotificationWorker>(24, TimeUnit.HOURS)
            .setInitialDelay(delayUntil(hour), TimeUnit.MILLISECONDS)
            .setInputData(workDataOf(HiveNotificationWorker.KIND to kind))
            .build()
        WorkManager.getInstance(context).enqueueUniquePeriodicWork(
            name,
            ExistingPeriodicWorkPolicy.UPDATE,
            request,
        )
    }

    private fun delayUntil(hour: Int): Long {
        val now = ZonedDateTime.now()
        var next = now.withHour(hour).withMinute(0).withSecond(0).withNano(0)
        if (!next.isAfter(now)) next = next.plusDays(1)
        return Duration.between(now, next).toMillis()
    }

    private fun goalWorkName(habitId: Long) = "hive-goal-$habitId"

    companion object {
        private const val MORNING_WORK = "hive-morning"
        private const val EVENING_WORK = "hive-evening"
        private const val TRIAL_WORK = "hive-trial"
    }
}
