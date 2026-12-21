package com.saksham.salon.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.saksham.salon.core.util.BookingValidation
import com.saksham.salon.data.model.SalonCatalog
import com.saksham.salon.data.model.SubmissionResult
import com.saksham.salon.data.model.SubmittedAppointment
import com.saksham.salon.data.model.TimeSlot
import com.saksham.salon.data.repository.SalonRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

sealed interface FormStatus {
    data object Idle : FormStatus
    data class Loading(val message: String) : FormStatus
    data class Success(val message: String, val referenceId: String? = null) : FormStatus
    data class Queued(val message: String) : FormStatus
    data class Error(val message: String) : FormStatus
}

data class BookingFormState(
    val name: String = "",
    val email: String = "",
    val phone: String = "",
    val service: String = SalonCatalog.services.first().title,
    val preferredDate: String = BookingValidation.todayDateIso(),
    val preferredTime24h: String = "",
    val preferredTimeLabel: String = "",
    val notes: String = "",
    val inspirationPhotoUri: String? = null,
    val availableSlots: List<TimeSlot> = BookingValidation.availableTimeSlots(BookingValidation.todayDateIso()),
    val fieldErrors: Map<String, String> = emptyMap(),
    val status: FormStatus = FormStatus.Idle
)

@HiltViewModel
class BookingViewModel @Inject constructor(
    private val repository: SalonRepository
) : ViewModel() {

    private val _formState = MutableStateFlow(BookingFormState())
    val formState: StateFlow<BookingFormState> = _formState.asStateFlow()

    private val _retryingIds = MutableStateFlow<Set<Long>>(emptySet())
    val retryingIds: StateFlow<Set<Long>> = _retryingIds.asStateFlow()

    val history: StateFlow<List<SubmittedAppointment>> = repository.submittedAppointments.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = emptyList()
    )

    init {
        viewModelScope.launch {
            val prefs = repository.guestPreferences.first()
            _formState.update { current ->
                current.copy(
                    name = current.name.ifBlank { prefs.savedName },
                    email = current.email.ifBlank { prefs.savedEmail },
                    phone = current.phone.ifBlank { prefs.savedPhone }
                )
            }
        }
    }

    fun applyPreselectedService(serviceTitle: String?) {
        if (serviceTitle.isNullOrBlank()) return
        val match = SalonCatalog.services.firstOrNull {
            it.title.equals(serviceTitle, ignoreCase = true) ||
                it.id.equals(serviceTitle, ignoreCase = true)
        }?.title ?: return
        _formState.update { it.copy(service = match) }
    }

    fun updateName(value: String) = _formState.update {
        it.copy(name = value, fieldErrors = it.fieldErrors - "name", status = resetIdleIfError(it.status))
    }

    fun updateEmail(value: String) = _formState.update {
        it.copy(email = value, fieldErrors = it.fieldErrors - "email", status = resetIdleIfError(it.status))
    }

    fun updatePhone(value: String) = _formState.update {
        it.copy(phone = value, fieldErrors = it.fieldErrors - "phone", status = resetIdleIfError(it.status))
    }

    fun updateService(value: String) = _formState.update {
        it.copy(service = value, fieldErrors = it.fieldErrors - "service")
    }

    fun updateDate(isoDate: String) {
        val slots = BookingValidation.availableTimeSlots(isoDate)
        _formState.update { current ->
            val timeStillValid = slots.any { it.value24h == current.preferredTime24h }
            current.copy(
                preferredDate = isoDate,
                availableSlots = slots,
                preferredTime24h = if (timeStillValid) current.preferredTime24h else "",
                preferredTimeLabel = if (timeStillValid) current.preferredTimeLabel else "",
                fieldErrors = current.fieldErrors - "preferredDate" - "preferredTime",
                status = resetIdleIfError(current.status)
            )
        }
    }

    fun updateTimeSlot(slot: TimeSlot) = _formState.update {
        it.copy(
            preferredTime24h = slot.value24h,
            preferredTimeLabel = slot.label12h,
            fieldErrors = it.fieldErrors - "preferredTime",
            status = resetIdleIfError(it.status)
        )
    }

    fun updateNotes(value: String) = _formState.update {
        it.copy(notes = value, fieldErrors = it.fieldErrors - "notes")
    }

    fun updateInspirationPhoto(uriString: String?) = _formState.update {
        it.copy(inspirationPhotoUri = uriString)
    }

    fun refreshSlots() {
        val current = _formState.value
        val slots = BookingValidation.availableTimeSlots(current.preferredDate)
        _formState.update { it.copy(availableSlots = slots) }
    }

    fun dismissStatus() = _formState.update { it.copy(status = FormStatus.Idle) }

    fun submit() {
        val state = _formState.value
        if (state.status is FormStatus.Loading) return

        val errors = BookingValidation.validateAppointment(
            name = state.name,
            email = state.email,
            phone = state.phone,
            service = state.service,
            preferredDate = state.preferredDate,
            preferredTimeLabel = state.preferredTimeLabel,
            preferredTime24h = state.preferredTime24h,
            notes = state.notes
        )
        if (errors.isNotEmpty()) {
            val firstMsg = errors.values.first()
            _formState.update {
                it.copy(fieldErrors = errors, status = FormStatus.Error(firstMsg))
            }
            return
        }

        viewModelScope.launch {
            _formState.update {
                it.copy(
                    fieldErrors = emptyMap(),
                    status = FormStatus.Loading("Sending your appointment request...")
                )
            }

            when (val result = repository.submitAppointment(
                name = state.name,
                email = state.email,
                phone = state.phone,
                service = state.service,
                preferredDate = state.preferredDate,
                preferredTimeLabel = state.preferredTimeLabel,
                notes = state.notes,
                inspirationPhotoUri = state.inspirationPhotoUri
            )) {
                is SubmissionResult.Synced -> {
                    val today = BookingValidation.todayDateIso()
                    _formState.update {
                        BookingFormState(
                            name = state.name.trim(),
                            email = state.email.trim(),
                            phone = state.phone.trim(),
                            service = SalonCatalog.services.first().title,
                            preferredDate = today,
                            availableSlots = BookingValidation.availableTimeSlots(today),
                            status = FormStatus.Success(
                                message = result.message,
                                referenceId = result.data.serverId
                            )
                        )
                    }
                }

                is SubmissionResult.Queued -> {
                    _formState.update {
                        it.copy(
                            notes = "",
                            inspirationPhotoUri = null,
                            preferredTime24h = "",
                            preferredTimeLabel = "",
                            status = FormStatus.Queued(result.message)
                        )
                    }
                }

                is SubmissionResult.ValidationError -> {
                    _formState.update {
                        it.copy(
                            fieldErrors = result.fieldErrors,
                            status = FormStatus.Error(result.message)
                        )
                    }
                }

                is SubmissionResult.Failure -> {
                    _formState.update {
                        it.copy(status = FormStatus.Error(result.message))
                    }
                }
            }
        }
    }

    fun retryAppointment(localId: Long) {
        if (localId in _retryingIds.value) return
        viewModelScope.launch {
            _retryingIds.update { it + localId }
            val result = repository.retryAppointment(localId)
            _retryingIds.update { it - localId }
            when (result) {
                is SubmissionResult.Synced -> _formState.update {
                    it.copy(
                        status = FormStatus.Success(
                            message = "Queued appointment sent to Luxe Salon.",
                            referenceId = result.data.serverId
                        )
                    )
                }
                is SubmissionResult.Failure -> _formState.update {
                    it.copy(status = FormStatus.Error(result.message))
                }
                else -> Unit
            }
        }
    }

    fun deleteLocalRecord(localId: Long) {
        viewModelScope.launch {
            repository.deleteLocalAppointment(localId)
        }
    }

    private fun resetIdleIfError(status: FormStatus): FormStatus =
        if (status is FormStatus.Error) FormStatus.Idle else status
}
