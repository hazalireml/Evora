package com.example.evora.data

import android.content.Context
import androidx.room.Database
import androidx.room.RoomDatabase

@Database(
    entities = [
        HouseEntity::class,
        TutanakEntity::class,
        ReminderEntity::class
    ],
    version = 5,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {

    abstract fun houseDao(): HouseDao

    abstract fun tutanakDao(): TutanakDao

    abstract fun reminderDao(): ReminderDao

    companion object {
        fun getDatabase(context: Context): AppDatabase {
            return DatabaseProvider.getDatabase(context)
        }
    }
}