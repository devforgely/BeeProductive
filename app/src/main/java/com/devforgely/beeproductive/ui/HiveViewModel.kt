package com.devforgely.beeproductive.ui

import android.app.Activity
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.devforgely.beeproductive.data.repository.BillingRepository
import com.devforgely.beeproductive.data.repository.HiveRepository
import com.devforgely.beeproductive.data.repository.NotificationRepository
import com.devforgely.beeproductive.data.repository.UserPreferencesRepository
import com.devforgely.beeproductive.domain.model.GoalCompletion
import com.devforgely.beeproductive.domain.model.GoalDraft
import com.devforgely.beeproductive.domain.model.HiveSnapshot
import com.devforgely.beeproductive.domain.model.OfferLoad
import com.devforgely.beeproductive.domain.model.RepairOutcome
import com.devforgely.beeproductive.domain.model.ShopOutcome
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class HiveViewModel @Inject constructor(
    private val repository: HiveRepository,
    private val preferences: UserPreferencesRepository,
    private val billing: BillingRepository,
    private val notifications: NotificationRepository,
) : ViewModel() {
    val snapshot: StateFlow<HiveSnapshot> = repository.observe().stateIn(
        viewModelScope,
        SharingStarted.WhileSubscribed(5_000),
        HiveSnapshot(),
    )
    val prefs = preferences.prefs.stateIn(
        viewModelScope,
        SharingStarted.WhileSubscribed(5_000),
        com.devforgely.beeproductive.data.repository.HivePrefs(),
    )
    val offers: StateFlow<OfferLoad> = billing.offers
    val billingEvents = billing.events

    fun completeHabit(id: Long, onDone: (GoalCompletion) -> Unit = {}) = launch {
        onDone(repository.completeHabit(id))
    }

    fun undoCompleteHabit(id: Long, ledgerId: Long = 0, onDone: (Boolean) -> Unit = {}) = launch {
        onDone(repository.undoCompleteHabit(id, ledgerId))
    }

    fun setGoalOfDay(id: Long) = launch { repository.setGoalOfDay(id) }

    fun skipHabit(id: Long, onDone: (Boolean) -> Unit = {}) = launch {
        onDone(repository.skipHabit(id))
    }

    fun undoSkipHabit(id: Long) = launch { repository.undoSkipHabit(id) }

    fun snoozeHabit(id: Long, onDone: (Long?) -> Unit = {}) = launch {
        onDone(repository.snoozeHabit(id))
    }

    fun undoSnoozeHabit(id: Long, previousUntil: Long?) = launch {
        repository.undoSnoozeHabit(id, previousUntil)
    }

    fun deleteHabit(id: Long, onDone: (Boolean) -> Unit = {}) = launch {
        onDone(repository.deleteHabit(id))
    }

    fun restoreHabit(id: Long) = launch { repository.restoreHabit(id) }

    fun saveGoal(id: Long, draft: GoalDraft, onDone: (Boolean) -> Unit = {}) = launch {
        onDone(repository.saveGoal(id, draft))
    }

    fun reorderHabits(orderedIds: List<Long>) = launch { repository.reorderHabits(orderedIds) }

    fun grantFocusBlock(onGranted: (Boolean) -> Unit = {}) = launch {
        onGranted(repository.grantFocusBlock())
    }

    fun claimForage() = launch { repository.claimForage() }

    fun repair(onResult: (RepairOutcome) -> Unit) = launch { onResult(repository.repairStreak()) }

    fun buy(id: String, onResult: (ShopOutcome) -> Unit) = launch { onResult(repository.buy(id)) }

    fun sell(id: String, onResult: (ShopOutcome) -> Unit) = launch { onResult(repository.sell(id)) }

    fun setMorning(enabled: Boolean) = launch {
        preferences.setMorningNotes(enabled)
        notifications.applySchedule()
    }

    fun setEvening(enabled: Boolean) = launch {
        preferences.setEveningNotes(enabled)
        notifications.applySchedule()
    }

    fun retryOffers() = launch { billing.refresh() }

    fun launchPurchase(activity: Activity, productId: String): Boolean = billing.launch(activity, productId)

    private fun launch(block: suspend () -> Unit) {
        viewModelScope.launch { block() }
    }
}