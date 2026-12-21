package com.saksham.salon.data.remote

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class HealthResponseDto(
    val status: String = "",
    val service: String = ""
)

@Serializable
data class AppointmentRequestDto(
    val name: String,
    val email: String,
    val phone: String,
    val service: String,
    val preferredDate: String,
    val preferredTime: String,
    val notes: String? = null
)

@Serializable
data class AppointmentResponseDto(
    val success: Boolean = false,
    val message: String = "",
    val appointmentId: String? = null,
    val storage: String? = null
)

@Serializable
data class ContactRequestDto(
    val name: String,
    val email: String,
    val subject: String,
    val message: String
)

@Serializable
data class ContactResponseDto(
    val success: Boolean = false,
    val message: String = "",
    val messageId: String? = null,
    val storage: String? = null
)

@Serializable
data class ApiErrorDto(
    val message: String? = null,
    val details: List<ValidationErrorDetailDto>? = null
)

@Serializable
data class ValidationErrorDetailDto(
    @SerialName("path") val path: String? = null,
    @SerialName("msg") val msg: String? = null
)
