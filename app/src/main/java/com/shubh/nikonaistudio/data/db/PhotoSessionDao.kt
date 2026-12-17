package com.shubh.nikonaistudio.data.db

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Upsert
import kotlinx.coroutines.flow.Flow

@Dao
interface PhotoSessionDao {
    @Query("SELECT * FROM photo_sessions ORDER BY updatedAt DESC")
    fun observeAll(): Flow<List<PhotoSessionEntity>>

    @Query("SELECT * FROM photo_sessions WHERE id = :id LIMIT 1")
    suspend fun getById(id: String): PhotoSessionEntity?

    @Upsert
    suspend fun upsert(entity: PhotoSessionEntity)

    @Query("DELETE FROM photo_sessions WHERE id = :id")
    suspend fun deleteById(id: String)
}
