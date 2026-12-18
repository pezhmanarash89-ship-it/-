package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.local.CostEstimateEntity
import com.example.data.local.CostEstimateFull
import com.example.data.local.EstimateCostItemEntity
import com.example.data.local.EstimationRepository
import com.example.data.local.PriceHistoryEntity
import com.example.data.local.PriceItemEntity
import com.example.data.local.PriceProfileEntity
import com.example.data.local.PriceProfileWithItems
import com.example.data.local.ProjectEntity
import com.example.data.local.ProjectRepository
import com.example.data.local.ProjectWithCalculations
import com.example.data.local.SakhtYarDatabase
import com.example.data.local.ToolType
import com.example.data.preferences.UserPreferences
import com.example.data.preferences.UserPreferencesRepository
import com.example.domain.estimation.ConstructionQuality
import com.example.domain.estimation.CostCategoryType
import com.example.domain.estimation.IranMeasurementUnit
import com.example.domain.estimation.ProjectCondition
import com.example.domain.estimation.QuickProjectType
import com.example.domain.estimation.StructuralSystem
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

sealed class CreateEstimateOutcome {
    data class Created(val estimateId: Long) : CreateEstimateOutcome()
    data object FreeTierLimitReached : CreateEstimateOutcome()
    data object EmptyTitle : CreateEstimateOutcome()
}

sealed class CreateProfileOutcome {
    data class Created(val profileId: Long) : CreateProfileOutcome()
    data object FreeTierLimitReached : CreateProfileOutcome()
    data object EmptyName : CreateProfileOutcome()
}

class SakhtYarViewModel(
    application: Application,
    private val projectRepository: ProjectRepository,
    private val estimationRepository: EstimationRepository,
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

    val priceProfiles: StateFlow<List<PriceProfileWithItems>> = estimationRepository.observeAllPriceProfiles()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    val estimates: StateFlow<List<CostEstimateFull>> = estimationRepository.observeAllEstimates()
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

    fun observeEstimate(estimateId: Long): Flow<CostEstimateFull?> =
        estimationRepository.observeEstimate(estimateId)

    fun observePriceProfile(profileId: Long): Flow<PriceProfileWithItems?> =
        estimationRepository.observePriceProfile(profileId)

    fun observePriceHistory(profileId: Long): Flow<List<PriceHistoryEntity>> =
        estimationRepository.observePriceHistory(profileId)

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

    // --- Quick & Detailed Cost Estimation ---

    suspend fun saveQuickEstimate(
        title: String,
        projectType: QuickProjectType,
        province: String,
        city: String,
        landArea: Double,
        builtUpPerFloor: Double,
        aboveGroundFloors: Int,
        basementFloors: Int,
        structuralSystem: StructuralSystem,
        quality: ConstructionQuality,
        condition: ProjectCondition,
        startDateText: String,
        totalBuiltArea: Double,
        contingencyPercent: Double,
        priceProfile: PriceProfileWithItems?,
        customBaseCostPerSqmToman: Double?,
        isIllustrative: Boolean,
        cachedTotalToman: Double
    ): Long {
        return estimationRepository.saveQuickEstimate(
            title = title,
            projectType = projectType,
            province = province,
            city = city,
            landArea = landArea,
            builtUpPerFloor = builtUpPerFloor,
            aboveGroundFloors = aboveGroundFloors,
            basementFloors = basementFloors,
            structuralSystem = structuralSystem,
            quality = quality,
            condition = condition,
            startDateText = startDateText,
            totalBuiltArea = totalBuiltArea,
            contingencyPercent = contingencyPercent,
            priceProfileId = priceProfile?.profile?.id,
            priceProfileNameSnapshot = priceProfile?.profile?.name.orEmpty(),
            priceProfileUpdatedAtSnapshot = priceProfile?.profile?.updatedAtMillis,
            customBaseCostPerSqmToman = customBaseCostPerSqmToman,
            isIllustrative = isIllustrative,
            cachedTotalToman = cachedTotalToman
        )
    }

    suspend fun createDetailedEstimate(
        title: String,
        province: String,
        city: String,
        totalBuiltArea: Double,
        structuralSystem: StructuralSystem,
        quality: ConstructionQuality,
        contingencyPercent: Double,
        priceProfile: PriceProfileWithItems?,
        populateStarterTemplate: Boolean
    ): CreateEstimateOutcome {
        val trimmed = title.trim()
        if (trimmed.isEmpty()) return CreateEstimateOutcome.EmptyTitle
        val count = estimationRepository.getDetailedEstimateCount()
        if (!entitlement.value.canCreateDetailedEstimate(count)) {
            return CreateEstimateOutcome.FreeTierLimitReached
        }
        val id = estimationRepository.createDetailedEstimate(
            title = trimmed,
            province = province,
            city = city,
            totalBuiltArea = totalBuiltArea,
            structuralSystem = structuralSystem,
            quality = quality,
            contingencyPercent = contingencyPercent,
            priceProfile = priceProfile,
            populateStarterTemplate = populateStarterTemplate
        )
        return CreateEstimateOutcome.Created(id)
    }

    fun updateEstimateSettings(estimate: CostEstimateEntity) {
        viewModelScope.launch {
            estimationRepository.updateEstimateSettings(estimate)
        }
    }

    fun deleteEstimate(estimateId: Long) {
        viewModelScope.launch {
            estimationRepository.deleteEstimate(estimateId)
        }
    }

    fun saveEstimateItem(item: EstimateCostItemEntity) {
        viewModelScope.launch {
            estimationRepository.addOrUpdateEstimateItem(item)
        }
    }

    fun duplicateEstimateItem(item: EstimateCostItemEntity) {
        viewModelScope.launch {
            estimationRepository.duplicateEstimateItem(item)
        }
    }

    fun deleteEstimateItem(itemId: Long, estimateId: Long) {
        viewModelScope.launch {
            estimationRepository.deleteEstimateItem(itemId, estimateId)
        }
    }

    fun createEstimateSnapshot(estimateId: Long, snapshotTitle: String) {
        viewModelScope.launch {
            estimationRepository.createEstimateSnapshot(estimateId, snapshotTitle)
        }
    }

    fun transferCalculatorResultToEstimate(
        estimateId: Long,
        category: CostCategoryType,
        itemName: String,
        quantity: Double,
        unit: IranMeasurementUnit,
        materialUnitPrice: Double,
        laborUnitPrice: Double,
        wastePercent: Double,
        linkedToolType: ToolType,
        notes: String
    ) {
        viewModelScope.launch {
            estimationRepository.addOrUpdateEstimateItem(
                EstimateCostItemEntity(
                    estimateId = estimateId,
                    categoryId = category.id,
                    itemName = itemName.trim(),
                    quantity = quantity.coerceAtLeast(0.0),
                    unitId = unit.id,
                    materialUnitPrice = materialUnitPrice.coerceAtLeast(0.0),
                    laborUnitPrice = laborUnitPrice.coerceAtLeast(0.0),
                    equipmentUnitPrice = 0.0,
                    additionalCost = 0.0,
                    wastePercent = wastePercent.coerceIn(0.0, 100.0),
                    applyWaste = wastePercent > 0.0,
                    linkedToolType = linkedToolType.id,
                    notes = notes.trim()
                )
            )
        }
    }

    // --- Local Price Profiles ---

    suspend fun createPriceProfile(
        name: String,
        description: String,
        province: String,
        city: String,
        baseCostPerSqmToman: Double
    ): CreateProfileOutcome {
        val trimmed = name.trim()
        if (trimmed.isEmpty()) return CreateProfileOutcome.EmptyName
        val count = estimationRepository.getPriceProfileCount()
        if (!entitlement.value.canCreatePriceProfile(count)) {
            return CreateProfileOutcome.FreeTierLimitReached
        }
        val id = estimationRepository.createPriceProfile(
            name = trimmed,
            description = description,
            province = province,
            city = city,
            baseCostPerSqmToman = baseCostPerSqmToman
        )
        return CreateProfileOutcome.Created(id)
    }

    suspend fun createSampleDemoProfile(): CreateProfileOutcome {
        val count = estimationRepository.getPriceProfileCount()
        if (!entitlement.value.canCreatePriceProfile(count)) {
            return CreateProfileOutcome.FreeTierLimitReached
        }
        val id = estimationRepository.createSampleDemoProfile()
        return CreateProfileOutcome.Created(id)
    }

    suspend fun duplicatePriceProfile(profileId: Long, newName: String): CreateProfileOutcome {
        val trimmed = newName.trim()
        if (trimmed.isEmpty()) return CreateProfileOutcome.EmptyName
        val count = estimationRepository.getPriceProfileCount()
        if (!entitlement.value.canCreatePriceProfile(count)) {
            return CreateProfileOutcome.FreeTierLimitReached
        }
        val id = estimationRepository.duplicatePriceProfile(profileId, trimmed)
            ?: return CreateProfileOutcome.EmptyName
        return CreateProfileOutcome.Created(id)
    }

    fun updatePriceProfile(profile: PriceProfileEntity) {
        viewModelScope.launch {
            estimationRepository.updatePriceProfile(profile)
        }
    }

    fun deletePriceProfile(profileId: Long) {
        viewModelScope.launch {
            estimationRepository.deletePriceProfile(profileId)
        }
    }

    fun addPriceItem(
        profileId: Long,
        category: CostCategoryType,
        itemName: String,
        unit: IranMeasurementUnit,
        materialUnitPrice: Double,
        laborUnitPrice: Double,
        equipmentUnitPrice: Double,
        notes: String
    ) {
        viewModelScope.launch {
            estimationRepository.addPriceItem(
                profileId = profileId,
                category = category,
                itemName = itemName,
                unit = unit,
                materialUnitPrice = materialUnitPrice,
                laborUnitPrice = laborUnitPrice,
                equipmentUnitPrice = equipmentUnitPrice,
                notes = notes
            )
        }
    }

    fun updatePriceItem(item: PriceItemEntity) {
        viewModelScope.launch {
            estimationRepository.updatePriceItemWithHistory(item)
        }
    }

    fun deletePriceItem(itemId: Long) {
        viewModelScope.launch {
            estimationRepository.deletePriceItem(itemId)
        }
    }

    fun exportProfileJson(profileWithItems: PriceProfileWithItems): String =
        estimationRepository.exportProfileToJson(profileWithItems)

    suspend fun importProfileJson(jsonString: String): CreateProfileOutcome {
        val count = estimationRepository.getPriceProfileCount()
        if (!entitlement.value.canCreatePriceProfile(count)) {
            return CreateProfileOutcome.FreeTierLimitReached
        }
        val id = estimationRepository.importProfileFromJson(jsonString)
        return CreateProfileOutcome.Created(id)
    }

    companion object {
        fun factory(application: Application): ViewModelProvider.Factory =
            object : ViewModelProvider.Factory {
                @Suppress("UNCHECKED_CAST")
                override fun <T : ViewModel> create(modelClass: Class<T>): T {
                    val db = SakhtYarDatabase.getInstance(application)
                    val projectRepo = ProjectRepository(db.projectDao())
                    val estimationRepo = EstimationRepository(db.estimationDao())
                    val prefsRepo = UserPreferencesRepository(application)
                    val entitlementRepo = LocalEntitlementRepository()
                    return SakhtYarViewModel(
                        application = application,
                        projectRepository = projectRepo,
                        estimationRepository = estimationRepo,
                        preferencesRepository = prefsRepo,
                        entitlementRepository = entitlementRepo
                    ) as T
                }
            }
    }
}
