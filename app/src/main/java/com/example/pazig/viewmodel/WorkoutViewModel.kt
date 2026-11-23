package com.example.pazig.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.pazig.data.*
import com.example.pazig.ui.screens.TrainingDay
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.flow.Flow

// zapisuje dane do bazy z screena (pol tekstowych w formularzu)
class WorkoutViewModel(application: Application) : AndroidViewModel(application) {
    private val dao = AppDatabase.getDatabase(application).workoutDao()

    val allPlans: StateFlow<List<WorkoutPlanEntity>> = dao.getAllPlans()
        .stateIn(viewModelScope, SharingStarted.Lazily, emptyList())

    fun saveWorkoutPlan(name: String, duration: String, days: List<TrainingDay>, onSaved: () -> Unit) {
        viewModelScope.launch {
            val planId = dao.insertPlan(WorkoutPlanEntity(name = name, duration = duration))

            for (day in days) {
                val dayId = dao.insertDay(TrainingDayEntity(planId = planId,
                    dayName = day.dayName))

                for (exercise in day.exercises) {
                    if (exercise.name.isNotBlank()) {
                        val exerciseId = dao.insertExercise(ExerciseEntity(dayId = dayId,
                            exerciseName = exercise.name))

                        for (set in exercise.sets) {
                            dao.insertSet(WorkoutSetEntity(exerciseId = exerciseId,
                                reps = set.reps))
                        }
                    }
                }
            }
            onSaved()
        }
    }
    fun getPlanDetails(planId: Long): Flow<WorkoutPlanWithDetails?> {
        return dao.getPlanWithDetails(planId)
    }

    fun updateFullWorkoutPlan(
        planId: Long,
        newName: String,
        newDuration: String,
        days: List<TrainingDay>,
        onUpdated: () -> Unit
    ) {
        viewModelScope.launch {
            // 1. Aktualizujemy nazwę i czas trwania planu
            dao.updatePlanInfo(planId, newName, newDuration)

            // 2. Usuwamy stare dni tego planu (zależne ćwiczenia i serie też powinny zostać wyczyszczone)
            dao.deleteDaysForPlan(planId)

            // 3. Wstawiamy nową strukturę dni, ćwiczeń i serii (dokładnie tak jak przy tworzeniu!)
            for (day in days) {
                val dayId = dao.insertDay(
                    TrainingDayEntity(planId = planId, dayName = day.dayName)
                )

                for (exercise in day.exercises) {
                    if (exercise.name.isNotBlank()) {
                        val exerciseId = dao.insertExercise(
                            ExerciseEntity(dayId = dayId, exerciseName = exercise.name)
                        )

                        for (set in exercise.sets) {
                            dao.insertSet(
                                WorkoutSetEntity(exerciseId = exerciseId, reps = set.reps)
                            )
                        }
                    }
                }
            }
            onUpdated()
        }
    }

    // --- Realizacja treningu ---
    fun saveSessionLogs(logs: List<SetLogEntity>, onSaved: () -> Unit) {
        viewModelScope.launch {
            if (logs.isNotEmpty()) dao.insertSetLogs(logs)
            onSaved()
        }
    }

    suspend fun getLastSessionLogs(planId: Long, exerciseName: String): List<SetLogEntity> {
        return dao.getLastSessionLogs(planId, exerciseName)
    }
}
