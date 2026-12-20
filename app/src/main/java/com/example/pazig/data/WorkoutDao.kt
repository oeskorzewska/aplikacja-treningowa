package com.example.pazig.data

import androidx.room.*
import kotlinx.coroutines.flow.Flow

// ZAPYTANIA
@Dao
interface WorkoutDao {
    @Insert
    suspend fun insertPlan(plan: WorkoutPlanEntity): Long

    @Insert
    suspend fun insertDay(day: TrainingDayEntity): Long

    @Insert
    suspend fun insertExercise(exercise: ExerciseEntity): Long

    @Insert
    suspend fun insertSet(set: WorkoutSetEntity)

    @Query("SELECT * FROM workout_plans")
    fun getAllPlans(): Flow<List<WorkoutPlanEntity>>

    @Transaction
    @Query("SELECT * FROM workout_plans WHERE id = :planId")
    fun getPlanWithDetails(planId: Long): Flow<WorkoutPlanWithDetails?>

    @Query("UPDATE workout_plans SET name = :newName, duration = :newDuration WHERE id = :planId")
    suspend fun updatePlanInfo(planId: Long, newName: String, newDuration: String)

    @Query("DELETE FROM training_days WHERE planId = :planId")
    suspend fun deleteDaysForPlan(planId: Long)

    // Sprzątanie powiązanych danych planu (serie -> ćwiczenia -> dni), żeby nie zostawały osierocone rekordy
    @Query("DELETE FROM workout_sets WHERE exerciseId IN (SELECT e.id FROM exercises e INNER JOIN training_days d ON e.dayId = d.id WHERE d.planId = :planId)")
    suspend fun deleteSetsForPlan(planId: Long)

    @Query("DELETE FROM exercises WHERE dayId IN (SELECT id FROM training_days WHERE planId = :planId)")
    suspend fun deleteExercisesForPlan(planId: Long)

    @Query("DELETE FROM workout_plans WHERE id = :planId")
    suspend fun deletePlanById(planId: Long)

    @Insert
    suspend fun insertSetLogs(logs: List<SetLogEntity>)

    // Serie z ostatniego treningu, w którym wykonano dane ćwiczenie w danym planie
    @Query("""
        SELECT * FROM set_logs
        WHERE planId = :planId AND exerciseName = :exerciseName
        AND sessionTimestamp = (
            SELECT MAX(sessionTimestamp) FROM set_logs
            WHERE planId = :planId AND exerciseName = :exerciseName
        )
        ORDER BY setNumber
    """)
    suspend fun getLastSessionLogs(planId: Long, exerciseName: String): List<SetLogEntity>

    // Wszystkie zapisane serie (do ekranu progresu i rekordów)
    @Query("SELECT * FROM set_logs ORDER BY sessionTimestamp, setNumber")
    fun getAllSetLogs(): Flow<List<SetLogEntity>>

    @Query("SELECT * FROM training_goals ORDER BY id DESC")
    fun getAllGoals(): Flow<List<TrainingGoalEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertGoal(goal: TrainingGoalEntity)

    @Update
    suspend fun updateGoal(goal: TrainingGoalEntity)

    @Delete
    suspend fun deleteGoal(goal: TrainingGoalEntity)
}
