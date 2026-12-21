package com.saksham.salon

import android.app.Application
import com.saksham.salon.core.notifications.BookingNotifier
import dagger.hilt.android.HiltAndroidApp
import javax.inject.Inject

@HiltAndroidApp
class SalonApplication : Application() {

    @Inject
    lateinit var bookingNotifier: BookingNotifier

    override fun onCreate() {
        super.onCreate()
        bookingNotifier.ensureChannel()
    }
}
