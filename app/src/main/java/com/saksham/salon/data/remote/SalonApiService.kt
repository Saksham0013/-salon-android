package com.saksham.salon.data.remote

import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST

/**
 * Retrofit contract matching the live Luxe Salon MERN backend (Saksham0013/salon).
 * Base URL defaults to https://salon-5xgd.onrender.com/ (configurable via SALON_API_BASE_URL).
 */
interface SalonApiService {

    @GET("api/health")
    suspend fun checkHealth(): HealthResponseDto

    @POST("api/appointments")
    suspend fun createAppointment(
        @Body request: AppointmentRequestDto
    ): AppointmentResponseDto

    @POST("api/contact")
    suspend fun createContactMessage(
        @Body request: ContactRequestDto
    ): ContactResponseDto
}
