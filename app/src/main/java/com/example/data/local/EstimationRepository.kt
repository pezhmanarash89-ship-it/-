package com.example.data.local

import com.example.domain.estimation.ConstructionQuality
import com.example.domain.estimation.CostCategoryType
import com.example.domain.estimation.CostEstimationEngine
import com.example.domain.estimation.CostItemCatalog
import com.example.domain.estimation.DetailedCostItemInput
import com.example.domain.estimation.DetailedEstimateSummary
import com.example.domain.estimation.IranMeasurementUnit
import com.example.domain.estimation.ProjectCondition
import com.example.domain.estimation.QuickProjectType
import com.example.domain.estimation.StructuralSystem
import kotlinx.coroutines.flow.Flow
import org.json.JSONArray
import org.json.JSONObject

class EstimationRepository(private val dao: EstimationDao) {

    fun observeAllPriceProfiles(): Flow<List<PriceProfileWithItems>> =
        dao.observeAllPriceProfiles()

    fun observePriceProfile(profileId: Long): Flow<PriceProfileWithItems?> =
        dao.observePriceProfile(profileId)

    fun observePriceHistory(profileId: Long): Flow<List<PriceHistoryEntity>> =
        dao.observePriceHistory(profileId)

    fun observeAllEstimates(): Flow<List<CostEstimateFull>> =
        dao.observeAllEstimates()

    fun observeEstimate(estimateId: Long): Flow<CostEstimateFull?> =
        dao.observeEstimate(estimateId)

    suspend fun getPriceProfileCount(): Int = dao.getPriceProfileCount()

    suspend fun getDetailedEstimateCount(): Int = dao.getDetailedEstimateCount()

    suspend fun createPriceProfile(
        name: String,
        description: String,
        province: String,
        city: String,
        baseCostPerSqmToman: Double,
        isSample: Boolean = false
    ): Long {
        val now = System.currentTimeMillis()
        return dao.insertPriceProfile(
            PriceProfileEntity(
                name = name.trim(),
                description = description.trim(),
                province = province,
                city = city,
                baseCostPerSqmToman = baseCostPerSqmToman.coerceAtLeast(0.0),
                isSampleProfile = isSample,
                updatedAtMillis = now,
                createdAtMillis = now
            )
        )
    }

    suspend fun updatePriceProfile(profile: PriceProfileEntity) {
        dao.updatePriceProfile(profile.copy(updatedAtMillis = System.currentTimeMillis()))
    }

    suspend fun duplicatePriceProfile(profileId: Long, newName: String): Long? {
        val existing = dao.getPriceProfile(profileId) ?: return null
        val now = System.currentTimeMillis()
        val newProfileId = dao.insertPriceProfile(
            existing.profile.copy(
                id = 0L,
                name = newName.trim(),
                isSampleProfile = false,
                createdAtMillis = now,
                updatedAtMillis = now
            )
        )
        if (existing.items.isNotEmpty()) {
            dao.insertPriceItems(
                existing.items.map { item ->
                    item.copy(id = 0L, profileId = newProfileId, updatedAtMillis = now)
                }
            )
        }
        return newProfileId
    }

    suspend fun deletePriceProfile(profileId: Long) {
        dao.deletePriceProfileById(profileId)
    }

    suspend fun addPriceItem(
        profileId: Long,
        category: CostCategoryType,
        itemName: String,
        unit: IranMeasurementUnit,
        materialUnitPrice: Double,
        laborUnitPrice: Double,
        equipmentUnitPrice: Double,
        notes: String = ""
    ): Long {
        val now = System.currentTimeMillis()
        val id = dao.insertPriceItem(
            PriceItemEntity(
                profileId = profileId,
                categoryId = category.id,
                itemName = itemName.trim(),
                unitId = unit.id,
                materialUnitPrice = materialUnitPrice.coerceAtLeast(0.0),
                laborUnitPrice = laborUnitPrice.coerceAtLeast(0.0),
                equipmentUnitPrice = equipmentUnitPrice.coerceAtLeast(0.0),
                notes = notes.trim(),
                updatedAtMillis = now
            )
        )
        dao.getPriceProfile(profileId)?.profile?.let { profile ->
            dao.updatePriceProfile(profile.copy(updatedAtMillis = now))
        }
        return id
    }

    suspend fun updatePriceItemWithHistory(updatedItem: PriceItemEntity) {
        val now = System.currentTimeMillis()
        val previous = dao.getPriceItemById(updatedItem.id)
        if (previous != null &&
            (previous.materialUnitPrice != updatedItem.materialUnitPrice ||
                previous.laborUnitPrice != updatedItem.laborUnitPrice)
        ) {
            dao.insertPriceHistory(
                PriceHistoryEntity(
                    profileId = updatedItem.profileId,
                    priceItemId = updatedItem.id,
                    itemName = updatedItem.itemName,
                    previousMaterialPrice = previous.materialUnitPrice,
                    newMaterialPrice = updatedItem.materialUnitPrice,
                    previousLaborPrice = previous.laborUnitPrice,
                    newLaborPrice = updatedItem.laborUnitPrice,
                    changedAtMillis = now
                )
            )
        }
        dao.updatePriceItem(updatedItem.copy(updatedAtMillis = now))
        dao.getPriceProfile(updatedItem.profileId)?.profile?.let { profile ->
            dao.updatePriceProfile(profile.copy(updatedAtMillis = now))
        }
    }

    suspend fun deletePriceItem(itemId: Long) {
        dao.deletePriceItemById(itemId)
    }

    /**
     * Creates an explicitly-labeled fictional sample demonstration price profile.
     * Never misrepresents sample values as real market rates.
     */
    suspend fun createSampleDemoProfile(): Long {
        val now = System.currentTimeMillis()
        val profileId = dao.insertPriceProfile(
            PriceProfileEntity(
                name = "پروفایل نمونه آزمایشی (غیرواقعی)",
                description = "مقادیر فرضی صرفاً جهت آشنایی با ساختار برآورد — پیش از استفاده واقعی قیمت‌ها را ویرایش کنید.",
                province = "تهران",
                city = "تهران",
                baseCostPerSqmToman = 18_000_000.0,
                isSampleProfile = true,
                updatedAtMillis = now,
                createdAtMillis = now
            )
        )
        val demoItems = listOf(
            PriceItemEntity(profileId = profileId, categoryId = CostCategoryType.PRE_CONSTRUCTION.id, itemName = "طراحی معماری", unitId = IranMeasurementUnit.SQ_METER.id, materialUnitPrice = 0.0, laborUnitPrice = 250_000.0, notes = "نمونه فرضی"),
            PriceItemEntity(profileId = profileId, categoryId = CostCategoryType.SITE_PREPARATION.id, itemName = "گودبرداری و خاک‌برداری", unitId = IranMeasurementUnit.CUBIC_METER.id, materialUnitPrice = 0.0, laborUnitPrice = 180_000.0, equipmentUnitPrice = 220_000.0, notes = "نمونه فرضی"),
            PriceItemEntity(profileId = profileId, categoryId = CostCategoryType.FOUNDATION.id, itemName = "بتن‌ریزی فونداسیون", unitId = IranMeasurementUnit.CUBIC_METER.id, materialUnitPrice = 2_400_000.0, laborUnitPrice = 450_000.0, equipmentUnitPrice = 250_000.0, notes = "نمونه فرضی"),
            PriceItemEntity(profileId = profileId, categoryId = CostCategoryType.FOUNDATION.id, itemName = "آرماتوربندی و میلگرد فونداسیون", unitId = IranMeasurementUnit.KILOGRAM.id, materialUnitPrice = 32_000.0, laborUnitPrice = 7_000.0, notes = "نمونه فرضی"),
            PriceItemEntity(profileId = profileId, categoryId = CostCategoryType.STRUCTURAL_FRAMEWORK.id, itemName = "سقف و دال بتنی", unitId = IranMeasurementUnit.SQ_METER.id, materialUnitPrice = 1_650_000.0, laborUnitPrice = 550_000.0, notes = "نمونه فرضی"),
            PriceItemEntity(profileId = profileId, categoryId = CostCategoryType.MASONRY_ROUGH.id, itemName = "بلوک‌چینی (سفالی/سیمانی/هبلکس)", unitId = IranMeasurementUnit.SQ_METER.id, materialUnitPrice = 320_000.0, laborUnitPrice = 210_000.0, notes = "نمونه فرضی"),
            PriceItemEntity(profileId = profileId, categoryId = CostCategoryType.FACADE_ENVELOPE.id, itemName = "نمای سنگی و اسکوپ", unitId = IranMeasurementUnit.SQ_METER.id, materialUnitPrice = 1_100_000.0, laborUnitPrice = 650_000.0, notes = "نمونه فرضی"),
            PriceItemEntity(profileId = profileId, categoryId = CostCategoryType.INTERIOR_FINISHING.id, itemName = "کاشی و سرامیک", unitId = IranMeasurementUnit.SQ_METER.id, materialUnitPrice = 580_000.0, laborUnitPrice = 350_000.0, notes = "نمونه فرضی"),
            PriceItemEntity(profileId = profileId, categoryId = CostCategoryType.INTERIOR_FINISHING.id, itemName = "نقاشی ساختمان", unitId = IranMeasurementUnit.SQ_METER.id, materialUnitPrice = 110_000.0, laborUnitPrice = 150_000.0, notes = "نمونه فرضی"),
            PriceItemEntity(profileId = profileId, categoryId = CostCategoryType.INTERIOR_FINISHING.id, itemName = "پارکت و لمینت", unitId = IranMeasurementUnit.SQ_METER.id, materialUnitPrice = 750_000.0, laborUnitPrice = 200_000.0, notes = "نمونه فرضی")
        )
        dao.insertPriceItems(demoItems)
        return profileId
    }

    fun exportProfileToJson(profileWithItems: PriceProfileWithItems): String {
        val root = JSONObject()
        val p = profileWithItems.profile
        root.put("name", p.name)
        root.put("description", p.description)
        root.put("province", p.province)
        root.put("city", p.city)
        root.put("baseCostPerSqmToman", p.baseCostPerSqmToman)
        root.put("isSampleProfile", p.isSampleProfile)
        root.put("updatedAtMillis", p.updatedAtMillis)

        val itemsArray = JSONArray()
        profileWithItems.items.forEach { item ->
            val obj = JSONObject()
            obj.put("categoryId", item.categoryId)
            obj.put("itemName", item.itemName)
            obj.put("unitId", item.unitId)
            obj.put("materialUnitPrice", item.materialUnitPrice)
            obj.put("laborUnitPrice", item.laborUnitPrice)
            obj.put("equipmentUnitPrice", item.equipmentUnitPrice)
            obj.put("notes", item.notes)
            itemsArray.put(obj)
        }
        root.put("items", itemsArray)
        return root.toString(2)
    }

    suspend fun importProfileFromJson(jsonString: String): Long {
        val root = JSONObject(jsonString)
        val now = System.currentTimeMillis()
        val profileId = dao.insertPriceProfile(
            PriceProfileEntity(
                name = root.optString("name", "پروفایل واردشده").ifBlank { "پروفایل واردشده" },
                description = root.optString("description", ""),
                province = root.optString("province", "تهران"),
                city = root.optString("city", "تهران"),
                baseCostPerSqmToman = root.optDouble("baseCostPerSqmToman", 0.0).coerceAtLeast(0.0),
                isSampleProfile = root.optBoolean("isSampleProfile", false),
                updatedAtMillis = root.optLong("updatedAtMillis", now),
                createdAtMillis = now
            )
        )
        val itemsArray = root.optJSONArray("items") ?: JSONArray()
        val importedItems = mutableListOf<PriceItemEntity>()
        for (i in 0 until itemsArray.length()) {
            val obj = itemsArray.getJSONObject(i)
            importedItems.add(
                PriceItemEntity(
                    profileId = profileId,
                    categoryId = obj.optString("categoryId", CostCategoryType.INTERIOR_FINISHING.id),
                    itemName = obj.optString("itemName", ""),
                    unitId = obj.optString("unitId", IranMeasurementUnit.SQ_METER.id),
                    materialUnitPrice = obj.optDouble("materialUnitPrice", 0.0).coerceAtLeast(0.0),
                    laborUnitPrice = obj.optDouble("laborUnitPrice", 0.0).coerceAtLeast(0.0),
                    equipmentUnitPrice = obj.optDouble("equipmentUnitPrice", 0.0).coerceAtLeast(0.0),
                    notes = obj.optString("notes", ""),
                    updatedAtMillis = now
                )
            )
        }
        if (importedItems.isNotEmpty()) {
            dao.insertPriceItems(importedItems)
        }
        return profileId
    }

    // Estimates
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
        priceProfileId: Long?,
        priceProfileNameSnapshot: String,
        priceProfileUpdatedAtSnapshot: Long?,
        customBaseCostPerSqmToman: Double?,
        isIllustrative: Boolean,
        cachedTotalToman: Double
    ): Long {
        val now = System.currentTimeMillis()
        return dao.insertEstimate(
            CostEstimateEntity(
                title = title.trim(),
                mode = "QUICK",
                projectTypeId = projectType.id,
                province = province,
                city = city,
                landArea = landArea,
                builtUpPerFloor = builtUpPerFloor,
                aboveGroundFloors = aboveGroundFloors,
                basementFloors = basementFloors,
                structuralSystemId = structuralSystem.id,
                qualityId = quality.id,
                conditionId = condition.id,
                startDateText = startDateText,
                totalBuiltArea = totalBuiltArea,
                contingencyPercent = contingencyPercent,
                priceProfileId = priceProfileId,
                priceProfileNameSnapshot = priceProfileNameSnapshot,
                priceProfileUpdatedAtSnapshot = priceProfileUpdatedAtSnapshot,
                customBaseCostPerSqmToman = customBaseCostPerSqmToman,
                isIllustrative = isIllustrative,
                cachedTotalToman = cachedTotalToman,
                createdAtMillis = now,
                updatedAtMillis = now
            )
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
        priceProfile: PriceProfileWithItems? = null,
        populateStarterTemplate: Boolean = true
    ): Long {
        val now = System.currentTimeMillis()
        val estimateId = dao.insertEstimate(
            CostEstimateEntity(
                title = title.trim(),
                mode = "DETAILED",
                projectTypeId = QuickProjectType.APARTMENT.id,
                province = province,
                city = city,
                landArea = totalBuiltArea,
                builtUpPerFloor = totalBuiltArea,
                aboveGroundFloors = 1,
                basementFloors = 0,
                structuralSystemId = structuralSystem.id,
                qualityId = quality.id,
                conditionId = ProjectCondition.NEW_CONSTRUCTION.id,
                startDateText = "",
                totalBuiltArea = totalBuiltArea,
                contingencyPercent = contingencyPercent,
                preventDuplicateLabor = true,
                priceProfileId = priceProfile?.profile?.id,
                priceProfileNameSnapshot = priceProfile?.profile?.name ?: "",
                priceProfileUpdatedAtSnapshot = priceProfile?.profile?.updatedAtMillis,
                isIllustrative = priceProfile == null || priceProfile.profile.isSampleProfile,
                cachedTotalToman = 0.0,
                createdAtMillis = now,
                updatedAtMillis = now
            )
        )

        if (populateStarterTemplate) {
            val priceLookup = priceProfile?.items?.associateBy { it.itemName }.orEmpty()
            val relevantTemplates = CostItemCatalog.templates.filter { tmpl ->
                tmpl.structuralSubType == null || tmpl.structuralSubType == structuralSystem
            }
            val initialItems = relevantTemplates.mapIndexed { idx, tmpl ->
                val matchedPrice = priceLookup[tmpl.titleFa]
                EstimateCostItemEntity(
                    estimateId = estimateId,
                    categoryId = tmpl.category.id,
                    itemName = tmpl.titleFa,
                    quantity = if (tmpl.defaultUnit == IranMeasurementUnit.SQ_METER && totalBuiltArea > 0) 0.0 else 0.0,
                    unitId = tmpl.defaultUnit.id,
                    materialUnitPrice = matchedPrice?.materialUnitPrice ?: 0.0,
                    laborUnitPrice = matchedPrice?.laborUnitPrice ?: 0.0,
                    equipmentUnitPrice = matchedPrice?.equipmentUnitPrice ?: 0.0,
                    additionalCost = 0.0,
                    wastePercent = if (tmpl.applyWasteByDefault) 5.0 else 0.0,
                    applyWaste = tmpl.applyWasteByDefault,
                    notes = matchedPrice?.notes ?: "",
                    sortOrder = idx
                )
            }
            dao.insertEstimateItems(initialItems)
        }

        recalculateAndCacheEstimateTotal(estimateId)
        return estimateId
    }

    suspend fun addOrUpdateEstimateItem(item: EstimateCostItemEntity): Long {
        val id = if (item.id == 0L) {
            dao.insertEstimateItem(item)
        } else {
            dao.updateEstimateItem(item)
            item.id
        }
        recalculateAndCacheEstimateTotal(item.estimateId)
        return id
    }

    suspend fun duplicateEstimateItem(item: EstimateCostItemEntity): Long {
        val newId = dao.insertEstimateItem(
            item.copy(
                id = 0L,
                itemName = "${item.itemName} (کپی)"
            )
        )
        recalculateAndCacheEstimateTotal(item.estimateId)
        return newId
    }

    suspend fun deleteEstimateItem(itemId: Long, estimateId: Long) {
        dao.deleteEstimateItemById(itemId)
        recalculateAndCacheEstimateTotal(estimateId)
    }

    suspend fun updateEstimateSettings(estimate: CostEstimateEntity) {
        dao.updateEstimate(estimate.copy(updatedAtMillis = System.currentTimeMillis()))
        recalculateAndCacheEstimateTotal(estimate.id)
    }

    suspend fun deleteEstimate(estimateId: Long) {
        dao.deleteEstimateById(estimateId)
    }

    suspend fun recalculateAndCacheEstimateTotal(estimateId: Long): DetailedEstimateSummary? {
        val full = dao.getEstimate(estimateId) ?: return null
        if (full.estimate.mode != "DETAILED") return null
        val summary = computeSummaryForFullEstimate(full)
        dao.updateEstimate(
            full.estimate.copy(
                cachedTotalToman = summary.grandTotal,
                updatedAtMillis = System.currentTimeMillis()
            )
        )
        return summary
    }

    suspend fun createEstimateSnapshot(estimateId: Long, snapshotTitle: String): Long? {
        val full = dao.getEstimate(estimateId) ?: return null
        val summary = computeSummaryForFullEstimate(full)
        val jsonArray = JSONArray()
        summary.categoryBreakdowns.filter { it.categoryTotal > 0.0 }.forEach { cat ->
            val obj = JSONObject()
            obj.put("categoryId", cat.category.id)
            obj.put("total", cat.categoryTotal)
            obj.put("percent", cat.percentageOfSubtotal)
            jsonArray.put(obj)
        }
        return dao.insertSnapshot(
            EstimateSnapshotEntity(
                estimateId = estimateId,
                snapshotTitle = snapshotTitle.ifBlank { full.estimate.title },
                totalMaterialCost = summary.totalMaterialCost,
                totalLaborCost = summary.totalLaborCost,
                totalEquipmentCost = summary.totalEquipmentCost,
                totalAdditionalCost = summary.totalAdditionalCost,
                adminAndIndirectCost = summary.administrativeAndIndirectCost,
                contingencyAmount = summary.contingencyAmount,
                grandTotal = summary.grandTotal,
                costPerSqm = summary.costPerSqm,
                priceProfileName = full.estimate.priceProfileNameSnapshot,
                priceProfileUpdatedAtMillis = full.estimate.priceProfileUpdatedAtSnapshot,
                isIllustrative = full.estimate.isIllustrative,
                categoryBreakdownJson = jsonArray.toString()
            )
        )
    }

    fun computeSummaryForFullEstimate(full: CostEstimateFull): DetailedEstimateSummary {
        val inputs = full.items.map { item ->
            DetailedCostItemInput(
                id = item.id,
                category = CostCategoryType.fromId(item.categoryId),
                itemName = item.itemName,
                quantity = item.quantity,
                unit = IranMeasurementUnit.fromId(item.unitId),
                materialUnitPrice = item.materialUnitPrice,
                laborUnitPrice = item.laborUnitPrice,
                equipmentUnitPrice = item.equipmentUnitPrice,
                additionalCost = item.additionalCost,
                wastePercent = item.wastePercent,
                applyWaste = item.applyWaste,
                targetCategoryForLabor = item.targetCategoryForLaborId?.let { CostCategoryType.fromId(it) }
            )
        }
        return CostEstimationEngine.calculateDetailedEstimateSummary(
            items = inputs,
            totalBuiltArea = full.estimate.totalBuiltArea,
            contingencyPercent = full.estimate.contingencyPercent,
            preventDuplicateLabor = full.estimate.preventDuplicateLabor
        )
    }
}
