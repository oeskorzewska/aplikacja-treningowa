package com.example.pazig.data

import androidx.room.Embedded
import androidx.room.Relation

// 1. Ćwiczenie wraz ze swoimi seriami
data class ExerciseWithSets(
    @Embedded val exercise: ExerciseEntity,
    @Relation(
        parentColumn = "id",
        entityColumn = "exerciseId"
    )
    val sets: List<WorkoutSetEntity>
)

// 2. Dzień treningowy wraz z listą ćwiczeń (i ich seriami)
data class DayWithExercises(
    @Embedded val day: TrainingDayEntity,
    @Relation(
        parentColumn = "id",
        entityColumn = "dayId",
        entity = ExerciseEntity::class // <--- KLUCZOWE: Mówimy Roomowi, że kolumna dayId jest w tabeli ExerciseEntity
    )
    val exercises: List<ExerciseWithSets>
)

// 3. Cały plan treningowy wraz ze wszystkimi dniami, ćwiczeniami i seriami
data class WorkoutPlanWithDetails(
    @Embedded val plan: WorkoutPlanEntity,
    @Relation(
        parentColumn = "id",
        entityColumn = "planId",
        entity = TrainingDayEntity::class // <--- Jawne wskazanie dla spójności
    )
    val trainingDays: List<DayWithExercises>
)