package com.saksham.salon.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface AppointmentDao {
    @Query("SELECT * FROM submitted_appointments ORDER BY createdAtMillis DESC")
    fun observeAll(): Flow<List<AppointmentEntity>>

    @Query("SELECT * FROM submitted_appointments WHERE localId = :id LIMIT 1")
    suspend fun getById(id: Long): AppointmentEntity?

    @Query("SELECT * FROM submitted_appointments WHERE syncStatus = 'QUEUED' OR syncStatus = 'FAILED' ORDER BY createdAtMillis ASC")
    suspend fun getPending(): List<AppointmentEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(entity: AppointmentEntity): Long

    @Update
    suspend fun update(entity: AppointmentEntity)

    @Query("DELETE FROM submitted_appointments WHERE localId = :id")
    suspend fun deleteById(id: Long)
}

@Dao
interface ContactMessageDao {
    @Query("SELECT * FROM submitted_messages ORDER BY createdAtMillis DESC")
    fun observeAll(): Flow<List<ContactMessageEntity>>

    @Query("SELECT * FROM submitted_messages WHERE localId = :id LIMIT 1")
    suspend fun getById(id: Long): ContactMessageEntity?

    @Query("SELECT * FROM submitted_messages WHERE syncStatus = 'QUEUED' OR syncStatus = 'FAILED' ORDER BY createdAtMillis ASC")
    suspend fun getPending(): List<ContactMessageEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(entity: ContactMessageEntity): Long

    @Update
    suspend fun update(entity: ContactMessageEntity)

    @Query("DELETE FROM submitted_messages WHERE localId = :id")
    suspend fun deleteById(id: Long)
}
