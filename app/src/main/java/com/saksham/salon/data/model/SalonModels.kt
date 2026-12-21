package com.saksham.salon.data.model

import androidx.annotation.DrawableRes

data class ServiceItem(
    val id: String,
    val title: String,
    val price: String,
    val duration: String,
    val description: String,
    val imageUrl: String,
    @DrawableRes val fallbackRes: Int,
    val category: String
)

data class Stylist(
    val name: String,
    val role: String,
    val specialty: String
)

data class Testimonial(
    val quote: String,
    val author: String,
    val rating: Int = 5
)

data class GalleryItem(
    val id: String,
    val title: String,
    val caption: String,
    val imageUrl: String,
    @DrawableRes val fallbackRes: Int,
    val isTall: Boolean = false
)

data class TimeSlot(
    val value24h: String,
    val label12h: String
)

data class AtelierPillar(
    val indexLabel: String,
    val title: String,
    val description: String
)

enum class SyncStatus {
    SYNCED,
    QUEUED,
    FAILED
}

data class SubmittedAppointment(
    val localId: Long,
    val serverId: String?,
    val name: String,
    val email: String,
    val phone: String,
    val service: String,
    val preferredDate: String,
    val preferredTime: String,
    val notes: String,
    val inspirationPhotoUri: String?,
    val syncStatus: SyncStatus,
    val storageType: String?,
    val statusMessage: String,
    val createdAtMillis: Long
)

data class SubmittedMessage(
    val localId: Long,
    val serverId: String?,
    val name: String,
    val email: String,
    val subject: String,
    val message: String,
    val syncStatus: SyncStatus,
    val storageType: String?,
    val statusMessage: String,
    val createdAtMillis: Long
)

sealed interface BackendHealthState {
    data object Unknown : BackendHealthState
    data object Checking : BackendHealthState
    data class Online(val service: String, val checkedAtMillis: Long) : BackendHealthState
    data class Offline(val reason: String, val checkedAtMillis: Long) : BackendHealthState
}

sealed interface SubmissionResult<out T> {
    data class Synced<T>(val data: T, val message: String) : SubmissionResult<T>
    data class Queued<T>(val data: T, val message: String) : SubmissionResult<T>
    data class ValidationError(val message: String, val fieldErrors: Map<String, String> = emptyMap()) :
        SubmissionResult<Nothing>
    data class Failure(val message: String) : SubmissionResult<Nothing>
}
