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

    @Query("SELECT * FROM training_goals ORDER BY id DESC")
    fun getAllGoals(): Flow<List<TrainingGoalEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertGoal(goal: TrainingGoalEntity)

    @Update
    suspend fun updateGoal(goal: TrainingGoalEntity)

    @Delete
    suspend fun deleteGoal(goal: TrainingGoalEntity)
}
