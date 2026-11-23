package com.example.pazig.ui.screens

// obsługa stanu formularza w interfejsie
data class WorkoutSet(
    val reps: String = ""
)

data class Exercise(
    val name: String = "",
    val sets: List<WorkoutSet> = listOf(WorkoutSet())
)

data class TrainingDay(
    val dayName: String = "",
    val exercises: List<Exercise> = emptyList()
)