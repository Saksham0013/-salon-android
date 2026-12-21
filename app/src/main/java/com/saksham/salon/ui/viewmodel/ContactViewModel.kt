package com.saksham.salon.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.saksham.salon.core.util.BookingValidation
import com.saksham.salon.data.model.SubmissionResult
import com.saksham.salon.data.model.SubmittedMessage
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

data class ContactFormState(
    val name: String = "",
    val email: String = "",
    val subject: String = "",
    val message: String = "",
    val fieldErrors: Map<String, String> = emptyMap(),
    val status: FormStatus = FormStatus.Idle
)

@HiltViewModel
class ContactViewModel @Inject constructor(
    private val repository: SalonRepository
) : ViewModel() {

    private val _formState = MutableStateFlow(ContactFormState())
    val formState: StateFlow<ContactFormState> = _formState.asStateFlow()

    private val _retryingIds = MutableStateFlow<Set<Long>>(emptySet())
    val retryingIds: StateFlow<Set<Long>> = _retryingIds.asStateFlow()

    val sentMessages: StateFlow<List<SubmittedMessage>> = repository.submittedMessages.stateIn(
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
                    email = current.email.ifBlank { prefs.savedEmail }
                )
            }
        }
    }

    fun updateName(value: String) = _formState.update {
        it.copy(name = value, fieldErrors = it.fieldErrors - "name", status = clearError(it.status))
    }

    fun updateEmail(value: String) = _formState.update {
        it.copy(email = value, fieldErrors = it.fieldErrors - "email", status = clearError(it.status))
    }

    fun updateSubject(value: String) = _formState.update {
        it.copy(subject = value, fieldErrors = it.fieldErrors - "subject", status = clearError(it.status))
    }

    fun updateMessage(value: String) = _formState.update {
        it.copy(message = value, fieldErrors = it.fieldErrors - "message", status = clearError(it.status))
    }

    fun submit() {
        val state = _formState.value
        if (state.status is FormStatus.Loading) return

        val errors = BookingValidation.validateContact(
            name = state.name,
            email = state.email,
            subject = state.subject,
            message = state.message
        )
        if (errors.isNotEmpty()) {
            _formState.update {
                it.copy(fieldErrors = errors, status = FormStatus.Error(errors.values.first()))
            }
            return
        }

        viewModelScope.launch {
            _formState.update {
                it.copy(fieldErrors = emptyMap(), status = FormStatus.Loading("Sending your message..."))
            }
            when (val result = repository.submitContactMessage(
                name = state.name,
                email = state.email,
                subject = state.subject,
                message = state.message
            )) {
                is SubmissionResult.Synced -> {
                    _formState.update {
                        ContactFormState(
                            name = state.name.trim(),
                            email = state.email.trim(),
                            status = FormStatus.Success(result.message, result.data.serverId)
                        )
                    }
                }
                is SubmissionResult.Queued -> {
                    _formState.update {
                        it.copy(
                            subject = "",
                            message = "",
                            status = FormStatus.Queued(result.message)
                        )
                    }
                }
                is SubmissionResult.ValidationError -> {
                    _formState.update {
                        it.copy(fieldErrors = result.fieldErrors, status = FormStatus.Error(result.message))
                    }
                }
                is SubmissionResult.Failure -> {
                    _formState.update { it.copy(status = FormStatus.Error(result.message)) }
                }
            }
        }
    }

    fun retryMessage(localId: Long) {
        if (localId in _retryingIds.value) return
        viewModelScope.launch {
            _retryingIds.update { it + localId }
            val result = repository.retryMessage(localId)
            _retryingIds.update { it - localId }
            when (result) {
                is SubmissionResult.Synced -> _formState.update {
                    it.copy(status = FormStatus.Success("Message delivered to Luxe Salon.", result.data.serverId))
                }
                is SubmissionResult.Failure -> _formState.update {
                    it.copy(status = FormStatus.Error(result.message))
                }
                else -> Unit
            }
        }
    }

    fun deleteMessage(localId: Long) {
        viewModelScope.launch { repository.deleteLocalMessage(localId) }
    }

    private fun clearError(status: FormStatus): FormStatus =
        if (status is FormStatus.Error) FormStatus.Idle else status
}
