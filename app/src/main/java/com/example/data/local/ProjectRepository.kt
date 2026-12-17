package com.example.data.local

import kotlinx.coroutines.flow.Flow

class ProjectRepository(private val dao: ProjectDao) {

    fun observeAllProjects(): Flow<List<ProjectWithCalculations>> =
        dao.observeProjectsWithCalculations()

    fun observeProject(projectId: Long): Flow<ProjectWithCalculations?> =
        dao.observeProjectWithCalculations(projectId)

    fun observeProjectCount(): Flow<Int> = dao.observeProjectCount()

    suspend fun getProjectCount(): Int = dao.getProjectCount()

    suspend fun createProject(name: String, description: String): Long {
        val now = System.currentTimeMillis()
        return dao.insertProject(
            ProjectEntity(
                name = name.trim(),
                description = description.trim(),
                createdAtMillis = now,
                updatedAtMillis = now
            )
        )
    }

    suspend fun updateProject(project: ProjectEntity, newName: String, newDescription: String) {
        dao.updateProject(
            project.copy(
                name = newName.trim(),
                description = newDescription.trim(),
                updatedAtMillis = System.currentTimeMillis()
            )
        )
    }

    suspend fun deleteProject(projectId: Long) {
        dao.deleteProjectById(projectId)
    }

    suspend fun saveCalculation(
        projectId: Long,
        toolType: ToolType,
        title: String,
        inputSummary: String,
        resultSummary: String,
        estimatedCost: Double = 0.0
    ): Long {
        val now = System.currentTimeMillis()
        val id = dao.insertCalculation(
            SavedCalculationEntity(
                projectId = projectId,
                toolType = toolType.id,
                title = title.trim(),
                inputSummary = inputSummary,
                resultSummary = resultSummary,
                estimatedCost = estimatedCost,
                createdAtMillis = now
            )
        )
        dao.touchProject(projectId, now)
        return id
    }

    suspend fun deleteCalculation(calculationId: Long) {
        dao.deleteCalculationById(calculationId)
    }
}
