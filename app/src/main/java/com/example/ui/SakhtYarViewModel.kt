package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.local.ProjectEntity
import com.example.data.local.ProjectRepository
import com.example.data.local.ProjectWithCalculations
import com.example.data.local.SakhtYarDatabase
import com.example.data.local.ToolType
import com.example.data.preferences.UserPreferences
import com.example.data.preferences.UserPreferencesRepository
import com.example.domain.monetization.EntitlementRepository
import com.example.domain.monetization.EntitlementState
import com.example.domain.monetization.LocalEntitlementRepository
import com.example.localization.AppCurrency
import com.example.localization.AppLanguage
import com.example.localization.AppThemeMode
import com.example.localization.MeasurementUnitSystem
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

sealed class CreateProjectOutcome {
    data class Created(val projectId: Long) : CreateProjectOutcome()
    data object FreeTierLimitReached : CreateProjectOutcome()
    data object EmptyName : CreateProjectOutcome()
}

class SakhtYarViewModel(
    application: Application,
    private val projectRepository: ProjectRepository,
    private val preferencesRepository: UserPreferencesRepository,
    private val entitlementRepository: EntitlementRepository
) : AndroidViewModel(application) {

    val preferences: StateFlow<UserPreferences> = preferencesRepository.preferencesFlow
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = UserPreferences()
        )

    val projects: StateFlow<List<ProjectWithCalculations>> = projectRepository.observeAllProjects()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    val entitlement: StateFlow<EntitlementState> = entitlementRepository.observeEntitlement()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = EntitlementState()
        )

    fun observeProject(projectId: Long): Flow<ProjectWithCalculations?> =
        projectRepository.observeProject(projectId)

    fun setLanguage(language: AppLanguage) {
        viewModelScope.launch { preferencesRepository.setLanguage(language) }
    }

    fun setThemeMode(mode: AppThemeMode) {
        viewModelScope.launch { preferencesRepository.setThemeMode(mode) }
    }

    fun setUnitSystem(unitSystem: MeasurementUnitSystem) {
        viewModelScope.launch { preferencesRepository.setUnitSystem(unitSystem) }
    }

    fun setCurrency(currency: AppCurrency) {
        viewModelScope.launch { preferencesRepository.setCurrency(currency) }
    }

    suspend fun createProject(name: String, description: String): CreateProjectOutcome {
        val trimmed = name.trim()
        if (trimmed.isEmpty()) return CreateProjectOutcome.EmptyName
        val count = projectRepository.getProjectCount()
        if (!entitlement.value.canCreateProject(count)) {
            return CreateProjectOutcome.FreeTierLimitReached
        }
        val id = projectRepository.createProject(trimmed, description)
        return CreateProjectOutcome.Created(id)
    }

    fun updateProject(project: ProjectEntity, newName: String, newDescription: String) {
        if (newName.trim().isEmpty()) return
        viewModelScope.launch {
            projectRepository.updateProject(project, newName, newDescription)
        }
    }

    fun deleteProject(projectId: Long) {
        viewModelScope.launch {
            projectRepository.deleteProject(projectId)
        }
    }

    fun saveCalculationToProject(
        projectId: Long,
        toolType: ToolType,
        title: String,
        inputSummary: String,
        resultSummary: String,
        estimatedCost: Double = 0.0
    ) {
        viewModelScope.launch {
            projectRepository.saveCalculation(
                projectId = projectId,
                toolType = toolType,
                title = title,
                inputSummary = inputSummary,
                resultSummary = resultSummary,
                estimatedCost = estimatedCost
            )
        }
    }

    fun deleteCalculation(calculationId: Long) {
        viewModelScope.launch {
            projectRepository.deleteCalculation(calculationId)
        }
    }

    companion object {
        fun factory(application: Application): ViewModelProvider.Factory =
            object : ViewModelProvider.Factory {
                @Suppress("UNCHECKED_CAST")
                override fun <T : ViewModel> create(modelClass: Class<T>): T {
                    val db = SakhtYarDatabase.getInstance(application)
                    val projectRepo = ProjectRepository(db.projectDao())
                    val prefsRepo = UserPreferencesRepository(application)
                    val entitlementRepo = LocalEntitlementRepository()
                    return SakhtYarViewModel(
                        application = application,
                        projectRepository = projectRepo,
                        preferencesRepository = prefsRepo,
                        entitlementRepository = entitlementRepo
                    ) as T
                }
            }
    }
}
