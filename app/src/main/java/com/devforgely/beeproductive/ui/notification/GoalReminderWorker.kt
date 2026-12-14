package com.devforgely.beeproductive.ui.notification

import android.content.Context
import androidx.hilt.work.HiltWorker
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.devforgely.beeproductive.data.local.dao.HiveDao
import com.devforgely.beeproductive.data.repository.NotificationRepository
import com.devforgely.beeproductive.domain.model.HabitRepeat
import com.devforgely.beeproductive.domain.model.dueOn
import dagger.assisted.Assisted
import dagger.assisted.AssistedInject
import java.time.LocalDate

@HiltWorker
class GoalReminderWorker @AssistedInject constructor(
    @Assisted context: Context,
    @Assisted params: WorkerParameters,
    private val notifier: HiveNotifier,
    private val dao: HiveDao,
    private val notifications: NotificationRepository,
) : CoroutineWorker(context, params) {
    override suspend fun doWork(): Result {
        val habitId = inputData.getLong(HABIT_ID, 0L)
        if (habitId <= 0L) return Result.success()
        val habit = dao.habit(habitId)
        if (habit != null && habit.active && habit.notify) {
            val today = LocalDate.now()
            val repeat = runCatching { HabitRepeat.valueOf(habit.repeat) }.getOrDefault(HabitRepeat.DAILY)
            val date = habit.scheduledDate?.let { runCatching { LocalDate.parse(it) }.getOrNull() }
            val due = dueOn(repeat, date, habit.keepUntilComplete, today)
            val log = dao.logFor(habitId, today.toString())
            val alreadyDone = log?.completed == true || log?.skipped == true
            if (due && !alreadyDone) {
                val name = dao.bee()?.name ?: "Your bee"
                notifier.goal(habitId, habit.title, name)
            }
        }
        notifications.syncGoalReminder(habitId)
        return Result.success()
    }

    companion object {
        const val HABIT_ID = "habitId"
    }
}
