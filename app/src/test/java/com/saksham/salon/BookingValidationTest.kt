package com.saksham.salon

import com.saksham.salon.core.util.BookingValidation
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.util.Calendar

class BookingValidationTest {

    @Test
    fun `availableTimeSlots filters out past slots when date is today`() {
        val cal = Calendar.getInstance().apply {
            set(2026, Calendar.DECEMBER, 21, 14, 15, 0)
            set(Calendar.MILLISECOND, 0)
        }
        val todayIso = BookingValidation.todayDateIso(cal.timeInMillis)
        val available = BookingValidation.availableTimeSlots(todayIso, cal.timeInMillis)

        assertFalse(available.any { it.value24h == "14:00" })
        assertTrue(available.any { it.value24h == "14:30" })
        assertTrue(available.any { it.value24h == "20:00" })
    }

    @Test
    fun `availableTimeSlots returns all slots for future dates`() {
        val cal = Calendar.getInstance().apply {
            set(2026, Calendar.DECEMBER, 21, 19, 45, 0)
        }
        val tomorrowIso = "2026-12-22"
        val available = BookingValidation.availableTimeSlots(tomorrowIso, cal.timeInMillis)
        assertEquals(23, available.size)
        assertEquals("09:00", available.first().value24h)
    }

    @Test
    fun `validateAppointment accepts valid future request`() {
        val cal = Calendar.getInstance().apply {
            set(2026, Calendar.DECEMBER, 21, 10, 0, 0)
        }
        val errors = BookingValidation.validateAppointment(
            name = "Priya Mehta",
            email = "priya@example.com",
            phone = "+91 98765 43210",
            service = "Signature Hair Design",
            preferredDate = "2026-12-25",
            preferredTimeLabel = "11:30 AM",
            preferredTime24h = "11:30",
            notes = "Soft layers please",
            nowMillis = cal.timeInMillis
        )
        assertTrue(errors.isEmpty())
    }

    @Test
    fun `validateAppointment rejects past dates and invalid fields`() {
        val cal = Calendar.getInstance().apply {
            set(2026, Calendar.DECEMBER, 21, 10, 0, 0)
        }
        val errors = BookingValidation.validateAppointment(
            name = "A",
            email = "not-an-email",
            phone = "123",
            service = "",
            preferredDate = "2026-12-20",
            preferredTimeLabel = "",
            preferredTime24h = "",
            notes = "",
            nowMillis = cal.timeInMillis
        )
        assertTrue(errors.containsKey("name"))
        assertTrue(errors.containsKey("email"))
        assertTrue(errors.containsKey("phone"))
        assertTrue(errors.containsKey("service"))
        assertTrue(errors.containsKey("preferredDate"))
        assertTrue(errors.containsKey("preferredTime"))
    }

    @Test
    fun `validateContact enforces server minimum lengths`() {
        val invalid = BookingValidation.validateContact("A", "bad", "Hi", "Short")
        assertEquals(4, invalid.size)

        val valid = BookingValidation.validateContact(
            name = "Nadia Roy",
            email = "nadia@example.com",
            subject = "Bridal trial question",
            message = "I would love to schedule a bridal hair trial next month."
        )
        assertTrue(valid.isEmpty())
    }
}
