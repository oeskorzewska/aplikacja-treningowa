package com.example.pazig.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

// glowna baza, budowa bazy
@Database(
    entities = [
        WorkoutPlanEntity::class,
        TrainingDayEntity::class,
        ExerciseEntity::class,
        WorkoutSetEntity::class,
        SetLogEntity::class,
        TrainingGoalEntity::class
    ],
    version = 3,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun workoutDao(): WorkoutDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        // v1 -> v2: dodanie tabeli z zapisem wykonanych serii (istniejące plany zostają)
        private val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    "CREATE TABLE IF NOT EXISTS set_logs (" +
                            "id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, " +
                            "planId INTEGER NOT NULL, " +
                            "exerciseName TEXT NOT NULL, " +
                            "sessionTimestamp INTEGER NOT NULL, " +
                            "setNumber INTEGER NOT NULL, " +
                            "weight REAL NOT NULL, " +
                            "reps INTEGER NOT NULL, " +
                            "difficulty INTEGER NOT NULL)"
                )
            }
        }

        // v2 -> v3: dodanie tabeli z celami treningowymi
        private val MIGRATION_2_3 = object : Migration(2, 3) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    "CREATE TABLE IF NOT EXISTS training_goals (" +
                            "id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, " +
                            "title TEXT NOT NULL, " +
                            "startDate TEXT NOT NULL, " +
                            "targetWeeks INTEGER, " +
                            "status TEXT NOT NULL, " +
                            "completedInWeeks INTEGER, " +
                            "note TEXT NOT NULL)"
                )
            }
        }

        fun getDatabase(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "workout_database"
                )
                    .addMigrations(MIGRATION_1_2, MIGRATION_2_3)
                    .build()
                INSTANCE = instance
                instance
            }
        }
    }
}