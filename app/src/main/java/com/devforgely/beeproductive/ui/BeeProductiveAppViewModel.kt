package com.devforgely.beeproductive.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.devforgely.beeproductive.core.navigation.Routes
import com.devforgely.beeproductive.data.repository.HiveRepository
import com.devforgely.beeproductive.data.repository.NotificationRepository
import com.devforgely.beeproductive.data.repository.UserPreferencesRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class BeeProductiveAppViewModel @Inject constructor(
    hiveRepository: HiveRepository,
    preferences: UserPreferencesRepository,
    notifications: NotificationRepository,
) : ViewModel() {
    init {
        viewModelScope.launch { notifications.applySchedule() }
    }

    val startRoute = combine(hiveRepository.observe(), preferences.prefs) { snapshot, prefs ->
        when {
            snapshot.bee == null || !prefs.onboardingComplete -> Routes.ONBOARDING
            else -> Routes.HOME
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), null)
}
