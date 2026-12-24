package com.example.trackflow.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

// Adds the flow table and leaves all existing data as it is
private val MIGRATION_3_4 = object : Migration(3, 4) {
    override fun migrate(db: SupportSQLiteDatabase) {
        db.execSQL("CREATE TABLE IF NOT EXISTS `flow` (`date` TEXT NOT NULL, `level` TEXT NOT NULL, PRIMARY KEY(`date`))")
    }
}

@Database(
    entities = [
        PeriodEntry::class,
        SymptomEntry::class,
        MoodEntry::class,
        NoteEntry::class,
        FlowEntry::class
    ],
    version = 4,
    exportSchema = false
)
@TypeConverters(Converters::class)
abstract class PeriodDatabase : RoomDatabase() {
    abstract fun periodDao(): PeriodDao
    abstract fun symptomDao(): SymptomDao
    abstract fun moodDao(): MoodDao
    abstract fun noteDao(): NoteDao
    abstract fun flowDao(): FlowDao

    companion object {
        @Volatile
        private var Instance: PeriodDatabase? = null

        fun getDatabase(context: Context): PeriodDatabase {
            return Instance ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    PeriodDatabase::class.java,
                    "period_database"
                )
                    .addMigrations(MIGRATION_3_4)
                    .build()
                Instance = instance
                instance
            }
        }
    }
}
