package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface ProjectDao {
    @Transaction
    @Query("SELECT * FROM projects ORDER BY updatedAtMillis DESC")
    fun observeProjectsWithCalculations(): Flow<List<ProjectWithCalculations>>

    @Transaction
    @Query("SELECT * FROM projects WHERE id = :projectId")
    fun observeProjectWithCalculations(projectId: Long): Flow<ProjectWithCalculations?>

    @Query("SELECT COUNT(*) FROM projects")
    fun observeProjectCount(): Flow<Int>

    @Query("SELECT COUNT(*) FROM projects")
    suspend fun getProjectCount(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertProject(project: ProjectEntity): Long

    @Update
    suspend fun updateProject(project: ProjectEntity)

    @Query("DELETE FROM projects WHERE id = :projectId")
    suspend fun deleteProjectById(projectId: Long)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCalculation(calculation: SavedCalculationEntity): Long

    @Query("UPDATE projects SET updatedAtMillis = :timestamp WHERE id = :projectId")
    suspend fun touchProject(projectId: Long, timestamp: Long)

    @Query("DELETE FROM saved_calculations WHERE id = :calculationId")
    suspend fun deleteCalculationById(calculationId: Long)
}
