package com.shubh.nikonaistudio.data.db

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [PhotoSessionEntity::class],
    version = 1,
    exportSchema = false,
)
abstract class StudioDatabase : RoomDatabase() {
    abstract fun photoSessionDao(): PhotoSessionDao

    companion object {
        fun create(context: Context): StudioDatabase =
            Room.databaseBuilder(
                context.applicationContext,
                StudioDatabase::class.java,
                "nikon_ai_studio.db",
            ).build()
    }
}
