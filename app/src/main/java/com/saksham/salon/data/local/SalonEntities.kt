package com.saksham.salon.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.saksham.salon.data.model.SubmittedAppointment
import com.saksham.salon.data.model.SubmittedMessage
import com.saksham.salon.data.model.SyncStatus

@Entity(tableName = "submitted_appointments")
data class AppointmentEntity(
    @PrimaryKey(autoGenerate = true) val localId: Long = 0,
    val serverId: String? = null,
    val name: String,
    val email: String,
    val phone: String,
    val service: String,
    val preferredDate: String,
    val preferredTime: String,
    val notes: String = "",
    val inspirationPhotoUri: String? = null,
    val syncStatus: String = SyncStatus.QUEUED.name,
    val storageType: String? = null,
    val statusMessage: String = "",
    val createdAtMillis: Long = System.currentTimeMillis()
) {
    fun toDomain(): SubmittedAppointment = SubmittedAppointment(
        localId = localId,
        serverId = serverId,
        name = name,
        email = email,
        phone = phone,
        service = service,
        preferredDate = preferredDate,
        preferredTime = preferredTime,
        notes = notes,
        inspirationPhotoUri = inspirationPhotoUri,
        syncStatus = runCatching { SyncStatus.valueOf(syncStatus) }.getOrDefault(SyncStatus.QUEUED),
        storageType = storageType,
        statusMessage = statusMessage,
        createdAtMillis = createdAtMillis
    )
}

@Entity(tableName = "submitted_messages")
data class ContactMessageEntity(
    @PrimaryKey(autoGenerate = true) val localId: Long = 0,
    val serverId: String? = null,
    val name: String,
    val email: String,
    val subject: String,
    val message: String,
    val syncStatus: String = SyncStatus.QUEUED.name,
    val storageType: String? = null,
    val statusMessage: String = "",
    val createdAtMillis: Long = System.currentTimeMillis()
) {
    fun toDomain(): SubmittedMessage = SubmittedMessage(
        localId = localId,
        serverId = serverId,
        name = name,
        email = email,
        subject = subject,
        message = message,
        syncStatus = runCatching { SyncStatus.valueOf(syncStatus) }.getOrDefault(SyncStatus.QUEUED),
        storageType = storageType,
        statusMessage = statusMessage,
        createdAtMillis = createdAtMillis
    )
}
