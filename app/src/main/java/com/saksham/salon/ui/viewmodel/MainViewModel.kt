package com.saksham.salon.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.saksham.salon.data.local.GuestPreferences
import com.saksham.salon.data.model.BackendHealthState
import com.saksham.salon.data.model.SubmittedAppointment
import com.saksham.salon.data.model.SyncStatus
import com.saksham.salon.data.repository.SalonRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class MainViewModel @Inject constructor(
    private val repository: SalonRepository
) : ViewModel() {

    val isOnline: StateFlow<Boolean> = repository.isOnline.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = true
    )

    val preferences: StateFlow<GuestPreferences> = repository.guestPreferences.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = GuestPreferences()
    )

    val pendingAppointmentsCount: StateFlow<Int> = repository.submittedAppointments
        .map { list -> list.count { it.syncStatus != SyncStatus.SYNCED } }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = 0
        )

    private val _healthState = MutableStateFlow<BackendHealthState>(BackendHealthState.Unknown)
    val healthState: StateFlow<BackendHealthState> = _healthState.asStateFlow()

    init {
        refreshBackendHealth()
    }

    fun refreshBackendHealth() {
        viewModelScope.launch {
            _healthState.value = BackendHealthState.Checking
            _healthState.value = repository.checkBackendHealth()
        }
    }

    fun setNotificationsEnabled(enabled: Boolean) {
        viewModelScope.launch {
            repository.setNotificationsEnabled(enabled)
        }
    }
}
