package com.saksham.salon.data.repository

import com.saksham.salon.core.network.ConnectivityObserver
import com.saksham.salon.core.notifications.BookingNotifier
import com.saksham.salon.data.local.AppointmentDao
import com.saksham.salon.data.local.AppointmentEntity
import com.saksham.salon.data.local.ContactMessageDao
import com.saksham.salon.data.local.ContactMessageEntity
import com.saksham.salon.data.local.GuestPreferences
import com.saksham.salon.data.local.UserPreferencesDataStore
import com.saksham.salon.data.model.BackendHealthState
import com.saksham.salon.data.model.SubmissionResult
import com.saksham.salon.data.model.SubmittedAppointment
import com.saksham.salon.data.model.SubmittedMessage
import com.saksham.salon.data.model.SyncStatus
import com.saksham.salon.data.remote.ApiErrorDto
import com.saksham.salon.data.remote.AppointmentRequestDto
import com.saksham.salon.data.remote.ContactRequestDto
import com.saksham.salon.data.remote.SalonApiService
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.serialization.json.Json
import retrofit2.HttpException
import java.io.IOException
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class SalonRepository @Inject constructor(
    private val apiService: SalonApiService,
    private val appointmentDao: AppointmentDao,
    private val contactMessageDao: ContactMessageDao,
    private val preferencesDataStore: UserPreferencesDataStore,
    private val connectivityObserver: ConnectivityObserver,
    private val bookingNotifier: BookingNotifier,
    private val json: Json
) {
    val isOnline: Flow<Boolean> = connectivityObserver.isOnline

    val guestPreferences: Flow<GuestPreferences> = preferencesDataStore.preferences

    val submittedAppointments: Flow<List<SubmittedAppointment>> =
        appointmentDao.observeAll().map { entities -> entities.map { it.toDomain() } }

    val submittedMessages: Flow<List<SubmittedMessage>> =
        contactMessageDao.observeAll().map { entities -> entities.map { it.toDomain() } }

    suspend fun checkBackendHealth(): BackendHealthState {
        val now = System.currentTimeMillis()
        if (!connectivityObserver.isCurrentlyOnline()) {
            return BackendHealthState.Offline("No internet connection", now)
        }
        return try {
            val response = apiService.checkHealth()
            preferencesDataStore.recordHealthCheck(now)
            if (response.status.equals("ok", ignoreCase = true)) {
                BackendHealthState.Online(response.service.ifBlank { "luxe-salon-api" }, now)
            } else {
                BackendHealthState.Offline("Unexpected API response", now)
            }
        } catch (e: Exception) {
            BackendHealthState.Offline(friendlyNetworkError(e), now)
        }
    }

    suspend fun submitAppointment(
        name: String,
        email: String,
        phone: String,
        service: String,
        preferredDate: String,
        preferredTimeLabel: String,
        notes: String,
        inspirationPhotoUri: String?
    ): SubmissionResult<SubmittedAppointment> {
        val cleanName = name.trim()
        val cleanEmail = email.trim()
        val cleanPhone = phone.trim()
        val cleanService = service.trim()
        val cleanNotes = notes.trim()

        preferencesDataStore.saveGuestProfile(cleanName, cleanEmail, cleanPhone)

        val requestDto = AppointmentRequestDto(
            name = cleanName,
            email = cleanEmail,
            phone = cleanPhone,
            service = cleanService,
            preferredDate = preferredDate,
            preferredTime = preferredTimeLabel,
            notes = cleanNotes.ifBlank { null }
        )

        if (!connectivityObserver.isCurrentlyOnline()) {
            val entity = saveQueuedAppointment(
                cleanName, cleanEmail, cleanPhone, cleanService,
                preferredDate, preferredTimeLabel, cleanNotes, inspirationPhotoUri,
                "Saved offline. Tap Retry when connected to send to Luxe Salon."
            )
            maybeNotify(
                "Appointment Saved Offline",
                "$cleanService on $preferredDate at $preferredTimeLabel will send once you're back online.",
                entity.localId.toInt()
            )
            return SubmissionResult.Queued(
                data = entity.toDomain(),
                message = "Saved offline. We'll hold your request here so you can submit when back online."
            )
        }

        return try {
            val response = apiService.createAppointment(requestDto)
            val entity = AppointmentEntity(
                serverId = response.appointmentId,
                name = cleanName,
                email = cleanEmail,
                phone = cleanPhone,
                service = cleanService,
                preferredDate = preferredDate,
                preferredTime = preferredTimeLabel,
                notes = cleanNotes,
                inspirationPhotoUri = inspirationPhotoUri,
                syncStatus = SyncStatus.SYNCED.name,
                storageType = response.storage,
                statusMessage = response.message.ifBlank {
                    "Your request is in. The atelier will confirm availability shortly."
                }
            )
            val localId = appointmentDao.insert(entity)
            val saved = entity.copy(localId = localId).toDomain()
            maybeNotify(
                "Appointment Request Received",
                "$cleanService on $preferredDate at $preferredTimeLabel. Confirmation ID: ${response.appointmentId ?: "Pending"}.",
                localId.toInt()
            )
            SubmissionResult.Synced(
                data = saved,
                message = "Your request is in. The atelier will confirm availability shortly."
            )
        } catch (e: HttpException) {
            if (e.code() == 422) {
                val parsed = parseApiError(e)
                SubmissionResult.ValidationError(parsed.first, parsed.second)
            } else {
                val msg = parseApiError(e).first
                SubmissionResult.Failure(msg)
            }
        } catch (e: IOException) {
            val entity = saveQueuedAppointment(
                cleanName, cleanEmail, cleanPhone, cleanService,
                preferredDate, preferredTimeLabel, cleanNotes, inspirationPhotoUri,
                "Server unreachable — queued locally for retry."
            )
            SubmissionResult.Queued(
                data = entity.toDomain(),
                message = "The salon server is temporarily unreachable. Your request is saved locally—tap Retry to send it."
            )
        }
    }

    suspend fun retryAppointment(localId: Long): SubmissionResult<SubmittedAppointment> {
        val existing = appointmentDao.getById(localId)
            ?: return SubmissionResult.Failure("Appointment request not found.")
        if (!connectivityObserver.isCurrentlyOnline()) {
            return SubmissionResult.Failure("Still offline. Reconnect to send this request.")
        }

        val requestDto = AppointmentRequestDto(
            name = existing.name,
            email = existing.email,
            phone = existing.phone,
            service = existing.service,
            preferredDate = existing.preferredDate,
            preferredTime = existing.preferredTime,
            notes = existing.notes.ifBlank { null }
        )
        return try {
            val response = apiService.createAppointment(requestDto)
            val updated = existing.copy(
                serverId = response.appointmentId,
                syncStatus = SyncStatus.SYNCED.name,
                storageType = response.storage,
                statusMessage = response.message.ifBlank { "Request submitted to Luxe Salon." }
            )
            appointmentDao.update(updated)
            maybeNotify(
                "Queued Appointment Sent",
                "${existing.service} on ${existing.preferredDate} has been received by the atelier.",
                localId.toInt()
            )
            SubmissionResult.Synced(updated.toDomain(), updated.statusMessage)
        } catch (e: HttpException) {
            val parsed = parseApiError(e)
            val updated = existing.copy(
                syncStatus = SyncStatus.FAILED.name,
                statusMessage = parsed.first
            )
            appointmentDao.update(updated)
            SubmissionResult.Failure(parsed.first)
        } catch (e: IOException) {
            SubmissionResult.Failure(friendlyNetworkError(e))
        }
    }

    suspend fun deleteLocalAppointment(localId: Long) {
        appointmentDao.deleteById(localId)
    }

    suspend fun submitContactMessage(
        name: String,
        email: String,
        subject: String,
        message: String
    ): SubmissionResult<SubmittedMessage> {
        val cleanName = name.trim()
        val cleanEmail = email.trim()
        val cleanSubject = subject.trim()
        val cleanMessage = message.trim()

        preferencesDataStore.saveGuestProfile(cleanName, cleanEmail)

        val requestDto = ContactRequestDto(
            name = cleanName,
            email = cleanEmail,
            subject = cleanSubject,
            message = cleanMessage
        )

        if (!connectivityObserver.isCurrentlyOnline()) {
            val entity = ContactMessageEntity(
                name = cleanName,
                email = cleanEmail,
                subject = cleanSubject,
                message = cleanMessage,
                syncStatus = SyncStatus.QUEUED.name,
                statusMessage = "Saved offline. Tap Retry when connected."
            )
            val localId = contactMessageDao.insert(entity)
            return SubmissionResult.Queued(
                data = entity.copy(localId = localId).toDomain(),
                message = "Saved offline. You can send this note when back online."
            )
        }

        return try {
            val response = apiService.createContactMessage(requestDto)
            val entity = ContactMessageEntity(
                serverId = response.messageId,
                name = cleanName,
                email = cleanEmail,
                subject = cleanSubject,
                message = cleanMessage,
                syncStatus = SyncStatus.SYNCED.name,
                storageType = response.storage,
                statusMessage = response.message.ifBlank { "Message received. We will reply soon." }
            )
            val localId = contactMessageDao.insert(entity)
            SubmissionResult.Synced(
                data = entity.copy(localId = localId).toDomain(),
                message = "Message received. We will reply soon."
            )
        } catch (e: HttpException) {
            val parsed = parseApiError(e)
            if (e.code() == 422) {
                SubmissionResult.ValidationError(parsed.first, parsed.second)
            } else {
                SubmissionResult.Failure(parsed.first)
            }
        } catch (e: IOException) {
            val entity = ContactMessageEntity(
                name = cleanName,
                email = cleanEmail,
                subject = cleanSubject,
                message = cleanMessage,
                syncStatus = SyncStatus.QUEUED.name,
                statusMessage = "Server unreachable — saved locally for retry."
            )
            val localId = contactMessageDao.insert(entity)
            SubmissionResult.Queued(
                data = entity.copy(localId = localId).toDomain(),
                message = "Could not reach the server. Your note is saved locally—tap Retry to send."
            )
        }
    }

    suspend fun retryMessage(localId: Long): SubmissionResult<SubmittedMessage> {
        val existing = contactMessageDao.getById(localId)
            ?: return SubmissionResult.Failure("Message not found.")
        if (!connectivityObserver.isCurrentlyOnline()) {
            return SubmissionResult.Failure("Still offline. Reconnect to send this message.")
        }
        return try {
            val response = apiService.createContactMessage(
                ContactRequestDto(existing.name, existing.email, existing.subject, existing.message)
            )
            val updated = existing.copy(
                serverId = response.messageId,
                syncStatus = SyncStatus.SYNCED.name,
                storageType = response.storage,
                statusMessage = response.message.ifBlank { "Message received. We will reply soon." }
            )
            contactMessageDao.update(updated)
            SubmissionResult.Synced(updated.toDomain(), updated.statusMessage)
        } catch (e: HttpException) {
            val parsed = parseApiError(e)
            contactMessageDao.update(existing.copy(syncStatus = SyncStatus.FAILED.name, statusMessage = parsed.first))
            SubmissionResult.Failure(parsed.first)
        } catch (e: IOException) {
            SubmissionResult.Failure(friendlyNetworkError(e))
        }
    }

    suspend fun deleteLocalMessage(localId: Long) {
        contactMessageDao.deleteById(localId)
    }

    suspend fun setNotificationsEnabled(enabled: Boolean) {
        preferencesDataStore.setNotificationsEnabled(enabled)
    }

    private suspend fun saveQueuedAppointment(
        name: String,
        email: String,
        phone: String,
        service: String,
        preferredDate: String,
        preferredTime: String,
        notes: String,
        inspirationPhotoUri: String?,
        statusMessage: String
    ): AppointmentEntity {
        val entity = AppointmentEntity(
            name = name,
            email = email,
            phone = phone,
            service = service,
            preferredDate = preferredDate,
            preferredTime = preferredTime,
            notes = notes,
            inspirationPhotoUri = inspirationPhotoUri,
            syncStatus = SyncStatus.QUEUED.name,
            statusMessage = statusMessage
        )
        val localId = appointmentDao.insert(entity)
        return entity.copy(localId = localId)
    }

    private suspend fun maybeNotify(title: String, body: String, id: Int) {
        val enabled = preferencesDataStore.preferences.first().notificationsEnabled
        if (enabled) {
            bookingNotifier.notifyBookingUpdate(title, body, id.coerceAtLeast(1))
        }
    }

    private fun parseApiError(exception: HttpException): Pair<String, Map<String, String>> {
        val rawBody = runCatching { exception.response()?.errorBody()?.string() }.getOrNull()
        if (rawBody.isNullOrBlank()) {
            return "We could not send that request (HTTP ${exception.code()}). Please try again." to emptyMap()
        }
        return runCatching {
            val dto = json.decodeFromString<ApiErrorDto>(rawBody)
            val fields = dto.details
                ?.mapNotNull { detail ->
                    val key = detail.path
                    val msg = detail.msg
                    if (!key.isNullOrBlank() && !msg.isNullOrBlank()) key to msg else null
                }
                ?.toMap()
                ?: emptyMap()
            val message = dto.message?.takeIf { it.isNotBlank() }
                ?: "Please check the highlighted fields and try again."
            message to fields
        }.getOrElse {
            "We could not complete that request. Please try again." to emptyMap()
        }
    }

    private fun friendlyNetworkError(throwable: Throwable): String {
        return when (throwable) {
            is java.net.SocketTimeoutException -> "The server is waking up. Please try again in a moment."
            is java.net.UnknownHostException -> "Unable to reach Luxe Salon servers. Check your connection."
            else -> "Connection interrupted. Please try again."
        }
    }
}
