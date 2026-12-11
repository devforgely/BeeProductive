package com.devforgely.beeproductive.ui.notification

import android.content.Context
import androidx.hilt.work.HiltWorker
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.devforgely.beeproductive.data.local.dao.HiveDao
import com.devforgely.beeproductive.data.repository.UserPreferencesRepository
import com.devforgely.beeproductive.domain.model.HabitRepeat
import com.devforgely.beeproductive.domain.model.dueOn
import dagger.assisted.Assisted
import dagger.assisted.AssistedInject
import kotlinx.coroutines.flow.first
import java.time.LocalDate

@HiltWorker
class HiveNotificationWorker @AssistedInject constructor(
    @Assisted context: Context,
    @Assisted params: WorkerParameters,
    private val notifier: HiveNotifier,
    private val dao: HiveDao,
    private val preferences: UserPreferencesRepository,
) : CoroutineWorker(context, params) {
    override suspend fun doWork(): Result {
        val prefs = preferences.prefs.first()
        val name = dao.bee()?.name ?: "Your bee"
        val today = LocalDate.now()
        val goals = dao.notifyHabits().filter { habit ->
            val repeat = runCatching { HabitRepeat.valueOf(habit.repeat) }.getOrDefault(HabitRepeat.DAILY)
            val date = habit.scheduledDate?.let { runCatching { LocalDate.parse(it) }.getOrNull() }
            dueOn(
                repeat = repeat,
                scheduledDate = date,
                keepUntilComplete = habit.keepUntilComplete,
                today = today,
            )
        }.map { it.title }
        when (inputData.getString(KIND)) {
            KIND_MORNING -> if (prefs.morningNotes) notifier.morning(name, goals)
            KIND_EVENING -> if (prefs.eveningNotes) notifier.evening(name, goals)
        }
        return Result.success()
    }

    companion object {
        const val KIND = "kind"
        const val KIND_MORNING = "morning"
        const val KIND_EVENING = "evening"
    }
}
