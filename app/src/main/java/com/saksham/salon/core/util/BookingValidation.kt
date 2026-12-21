package com.saksham.salon.core.util

import com.saksham.salon.data.model.SalonCatalog
import com.saksham.salon.data.model.TimeSlot
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

object BookingValidation {

    private val EMAIL_REGEX = Regex("^[A-Za-z0-9._%+\\-]+@[A-Za-z0-9.\\-]+\\.[A-Za-z]{2,}$")
    private val TIME_REGEX = Regex("^([01]?\\d|2[0-3]):[0-5]\\d(:[0-5]\\d)?(\\s?[APap][Mm])?$")

    fun todayDateIso(nowMillis: Long = System.currentTimeMillis()): String {
        val formatter = SimpleDateFormat("yyyy-MM-dd", Locale.US)
        return formatter.format(Date(nowMillis))
    }

    fun currentTime24h(nowMillis: Long = System.currentTimeMillis()): String {
        val formatter = SimpleDateFormat("HH:mm", Locale.US)
        return formatter.format(Date(nowMillis))
    }

    fun formatDisplayDate(isoDate: String): String {
        return runCatching {
            val parser = SimpleDateFormat("yyyy-MM-dd", Locale.US)
            val display = SimpleDateFormat("EEE, MMM d, yyyy", Locale.getDefault())
            val parsed = parser.parse(isoDate) ?: return isoDate
            display.format(parsed)
        }.getOrDefault(isoDate)
    }

    fun epochDayMillisToIso(epochMillis: Long): String {
        val cal = Calendar.getInstance(java.util.TimeZone.getTimeZone("UTC"))
        cal.timeInMillis = epochMillis
        val year = cal.get(Calendar.YEAR)
        val month = cal.get(Calendar.MONTH) + 1
        val day = cal.get(Calendar.DAY_OF_MONTH)
        return String.format(Locale.US, "%04d-%02d-%02d", year, month, day)
    }

    /**
     * Mirrors AppointmentForm.jsx: if today is selected, return only future time slots.
     */
    fun availableTimeSlots(
        selectedDateIso: String,
        nowMillis: Long = System.currentTimeMillis(),
        allSlots: List<TimeSlot> = SalonCatalog.timeSlots
    ): List<TimeSlot> {
        val today = todayDateIso(nowMillis)
        if (selectedDateIso != today) return allSlots
        val current24h = currentTime24h(nowMillis)
        return allSlots.filter { it.value24h > current24h }
    }

    fun validateAppointment(
        name: String,
        email: String,
        phone: String,
        service: String,
        preferredDate: String,
        preferredTimeLabel: String,
        preferredTime24h: String,
        notes: String,
        nowMillis: Long = System.currentTimeMillis()
    ): Map<String, String> {
        val errors = mutableMapOf<String, String>()
        val trimmedName = name.trim()
        val trimmedEmail = email.trim()
        val trimmedPhone = phone.trim()
        val trimmedService = service.trim()
        val trimmedNotes = notes.trim()
        val today = todayDateIso(nowMillis)
        val current24h = currentTime24h(nowMillis)

        if (trimmedName.length < 2 || trimmedName.length > 120) {
            errors["name"] = "Enter your full name (at least 2 characters)."
        }
        if (!EMAIL_REGEX.matches(trimmedEmail)) {
            errors["email"] = "Enter a valid email address."
        }
        if (trimmedPhone.length < 7 || trimmedPhone.length > 40) {
            errors["phone"] = "Enter a valid phone number."
        }
        if (trimmedService.length < 2 || trimmedService.length > 120) {
            errors["service"] = "Please select a service."
        }
        if (preferredDate.isBlank()) {
            errors["preferredDate"] = "Please select a preferred date."
        } else if (preferredDate < today) {
            errors["preferredDate"] = "Please select today or a future date."
        }
        if (preferredTimeLabel.isBlank() || !TIME_REGEX.matches(preferredTimeLabel)) {
            errors["preferredTime"] = "Please select a preferred time slot."
        } else if (preferredDate == today && preferredTime24h.isNotBlank() && preferredTime24h <= current24h) {
            errors["preferredTime"] = "Please select a future time slot for today."
        }
        if (trimmedNotes.length > 1200) {
            errors["notes"] = "Notes must be under 1,200 characters."
        }
        return errors
    }

    fun validateContact(
        name: String,
        email: String,
        subject: String,
        message: String
    ): Map<String, String> {
        val errors = mutableMapOf<String, String>()
        if (name.trim().length < 2 || name.trim().length > 120) {
            errors["name"] = "Enter your full name (at least 2 characters)."
        }
        if (!EMAIL_REGEX.matches(email.trim())) {
            errors["email"] = "Enter a valid email address."
        }
        if (subject.trim().length < 3 || subject.trim().length > 180) {
            errors["subject"] = "Enter a subject (at least 3 characters)."
        }
        if (message.trim().length < 10 || message.trim().length > 2500) {
            errors["message"] = "Please write at least 10 characters."
        }
        return errors
    }
}
