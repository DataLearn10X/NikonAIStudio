package com.shubh.nikonaistudio.data.db

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "photo_sessions")
data class PhotoSessionEntity(
    @PrimaryKey val id: String,
    val originalPath: String,
    val displayName: String,
    val importedAt: Long,
    val updatedAt: Long,
    val width: Int,
    val height: Int,
    val fileSizeBytes: Long,
    val historyJson: String,
)
