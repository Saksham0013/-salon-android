package com.saksham.salon.data.local

import androidx.room.Database
import androidx.room.RoomDatabase

@Database(
    entities = [AppointmentEntity::class, ContactMessageEntity::class],
    version = 1,
    exportSchema = false
)
abstract class SalonDatabase : RoomDatabase() {
    abstract fun appointmentDao(): AppointmentDao
    abstract fun contactMessageDao(): ContactMessageDao
}
