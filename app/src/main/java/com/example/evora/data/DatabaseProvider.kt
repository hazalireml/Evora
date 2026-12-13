
package com.example.evora.data

import android.content.Context
import androidx.room.Room
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

object DatabaseProvider {

    private val MIGRATION_1_2 = object : Migration(1, 2) {
        override fun migrate(database: SupportSQLiteDatabase) {
            database.execSQL(
                """
                CREATE TABLE IF NOT EXISTS tutanaklar (
                    id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                    fotografYolu TEXT NOT NULL,
                    aciklama TEXT NOT NULL,
                    kayitTarihi INTEGER NOT NULL
                )
                """.trimIndent()
            )
        }
    }

    private val MIGRATION_2_3 = object : Migration(2, 3) {



        override fun migrate(database: SupportSQLiteDatabase) {

            database.execSQL(
                "ALTER TABLE houses ADD COLUMN landlordName TEXT"
            )

            database.execSQL(
                "ALTER TABLE houses ADD COLUMN landlordPhone TEXT"
            )

            database.execSQL(
                "ALTER TABLE houses ADD COLUMN depositAmount REAL"
            )

            database.execSQL(
                "ALTER TABLE houses ADD COLUMN depositDate TEXT"
            )

            database.execSQL(
                "ALTER TABLE houses ADD COLUMN contractFilePath TEXT"
            )
        }
    }
    private val MIGRATION_3_4 = object : Migration(3, 4) {
        override fun migrate(database: SupportSQLiteDatabase) {
            database.execSQL(
                "ALTER TABLE tutanaklar ADD COLUMN houseId INTEGER"
            )

            database.execSQL(
                "ALTER TABLE tutanaklar ADD COLUMN tutanakTuru TEXT NOT NULL DEFAULT 'Eski kayıt'"
            )

        }
    }
    private val MIGRATION_4_5 = object : Migration(4, 5) {
        override fun migrate(database: SupportSQLiteDatabase) {
            database.execSQL(
                """
            CREATE TABLE IF NOT EXISTS reminders (
                id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                title TEXT NOT NULL,
                description TEXT NOT NULL,
                triggerAtMillis INTEGER NOT NULL,
                isActive INTEGER NOT NULL
            )
            """.trimIndent()
            )
        }
    }
    @Volatile
    private var INSTANCE: AppDatabase? = null

    fun getDatabase(context: Context): AppDatabase {
        return INSTANCE ?: synchronized(this) {

            val instance = Room.databaseBuilder(
                context.applicationContext,
                AppDatabase::class.java,
                "evora_database"
            )
                .addMigrations(
                    MIGRATION_1_2,
                    MIGRATION_2_3,
                    MIGRATION_3_4,
                    MIGRATION_4_5
                )
                .build()

            INSTANCE = instance
            instance
        }
    }
}
