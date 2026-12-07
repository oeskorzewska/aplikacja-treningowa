package com.example.pazig.data

import androidx.room.Entity
import androidx.room.PrimaryKey

//ENCJE -> czyli definicje tabeli
@Entity(tableName = "workout_plans")
data class WorkoutPlanEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val duration: String
)

@Entity(tableName = "training_days")
data class TrainingDayEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val planId: Long,
    val dayName: String
)

@Entity(tableName = "exercises")
data class ExerciseEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val dayId: Long,
    val exerciseName: String
)

@Entity(tableName = "workout_sets")
data class WorkoutSetEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val exerciseId: Long,
    val reps: String
)

// Zapis wykonanej serii podczas treningu (ciężar, powtórzenia, trudność).
// Ćwiczenie identyfikujemy po planId + nazwie, bo edycja planu tworzy ćwiczenia od nowa (nowe id).
@Entity(tableName = "set_logs")
data class SetLogEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val planId: Long,
    val exerciseName: String,
    val sessionTimestamp: Long, // wspólny dla wszystkich serii z jednego treningu
    val setNumber: Int,
    val weight: Double,
    val reps: Int,
    val difficulty: Int // 1 (łatwo) - 5 (bardzo ciężko)
)

@Entity(tableName = "training_goals")
data class TrainingGoalEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val startDate: String,
    val targetWeeks: Int?, // null = bez ustalonego czasu
    val status: String = "IN_PROGRESS",
    val completedInWeeks: Int? = null,
    val note: String = ""
)
