package com.example.domain.estimation

import com.example.domain.calc.ValidationErrorCode
import com.example.localization.AppCurrency

object CurrencyConverter {
    const val RIALS_PER_TOMAN = 10.0

    fun tomanToRial(toman: Double): Double = toman * RIALS_PER_TOMAN

    fun rialToToman(rial: Double): Double = rial / RIALS_PER_TOMAN

    fun convertFromToman(amountToman: Double, targetCurrency: AppCurrency): Double = when (targetCurrency) {
        AppCurrency.IRT -> amountToman
        AppCurrency.IRR -> tomanToRial(amountToman)
        // Foreign currency values are not fabricated with live FX rates; keep numerical input untouched unless user edits.
        AppCurrency.USD, AppCurrency.EUR -> amountToman
    }
}

data class QuickEstimateInput(
    val projectType: QuickProjectType,
    val province: String,
    val city: String,
    val landArea: Double?,
    val builtUpPerFloor: Double?,
    val aboveGroundFloors: Int?,
    val basementFloors: Int?,
    val structuralSystem: StructuralSystem,
    val quality: ConstructionQuality,
    val condition: ProjectCondition,
    val startDateText: String,
    val customBaseCostPerSqmToman: Double? = null,
    val profileBaseCostPerSqmToman: Double? = null,
    val profileName: String? = null,
    val profileUpdatedAtMillis: Long? = null,
    val isSampleProfile: Boolean = false,
    val contingencyPercent: Double? = null
)

data class QuickStageBreakdown(
    val id: String,
    val titleFa: String,
    val titleEn: String,
    val percent: Double,
    val amountToman: Double
)

data class QualityComparisonRow(
    val quality: ConstructionQuality,
    val costPerSqmToman: Double,
    val totalCostToman: Double
)

data class QuickEstimateOutput(
    val totalConstructionArea: Double,
    val costPerSqmToman: Double,
    val baseConstructionCostToman: Double,
    val contingencyPercent: Double,
    val contingencyAmountToman: Double,
    val totalEstimatedCostToman: Double,
    val lowScenarioToman: Double,
    val mediumScenarioToman: Double,
    val highScenarioToman: Double,
    val stageBreakdowns: List<QuickStageBreakdown>,
    val qualityComparisons: List<QualityComparisonRow>,
    val isIllustrativeEstimate: Boolean,
    val priceProfileName: String?,
    val priceProfileUpdatedAtMillis: Long?
)

sealed class QuickEstimateResult {
    data class Success(val data: QuickEstimateOutput) : QuickEstimateResult()
    data class Error(val fieldErrors: Map<String, ValidationErrorCode>) : QuickEstimateResult()
}

data class DetailedCostItemInput(
    val id: Long = 0L,
    val category: CostCategoryType,
    val itemName: String,
    val quantity: Double,
    val unit: IranMeasurementUnit,
    val materialUnitPrice: Double,
    val laborUnitPrice: Double,
    val equipmentUnitPrice: Double,
    val additionalCost: Double,
    val wastePercent: Double = 0.0,
    val applyWaste: Boolean = false,
    val targetCategoryForLabor: CostCategoryType? = null
)

data class DetailedCostItemBreakdown(
    val itemId: Long,
    val effectiveMaterialQuantity: Double,
    val materialCost: Double,
    val laborCost: Double,
    val equipmentCost: Double,
    val additionalCost: Double,
    val itemTotal: Double,
    val hasEmbeddedLabor: Boolean
)

data class CategoryCostBreakdown(
    val category: CostCategoryType,
    val materialCost: Double,
    val laborCost: Double,
    val equipmentCost: Double,
    val additionalCost: Double,
    val categoryTotal: Double,
    val percentageOfSubtotal: Double,
    val itemCount: Int
)

data class DuplicateLaborWarning(
    val targetCategory: CostCategoryType,
    val laborItemName: String,
    val excludedLaborAmount: Double
)

data class DetailedEstimateSummary(
    val itemBreakdowns: Map<Long, DetailedCostItemBreakdown>,
    val categoryBreakdowns: List<CategoryCostBreakdown>,
    val totalMaterialCost: Double,
    val totalLaborCost: Double,
    val totalEquipmentCost: Double,
    val totalAdditionalCost: Double,
    val administrativeAndIndirectCost: Double,
    val subtotalBeforeContingency: Double,
    val contingencyPercent: Double,
    val contingencyAmount: Double,
    val grandTotal: Double,
    val costPerSqm: Double?,
    val duplicateLaborWarnings: List<DuplicateLaborWarning>,
    val excludedDuplicateLaborTotal: Double
)

object CostEstimationEngine {

    /**
     * Illustrative reference baseline (in Toman/m²) used ONLY when the user has not provided
     * a custom rate or a verified local price profile. Results using this baseline are always
     * flagged with `isIllustrativeEstimate = true`.
     */
    const val ILLUSTRATIVE_BASE_COST_PER_SQM_TOMAN = 18_000_000.0

    fun calculateQuickEstimate(input: QuickEstimateInput): QuickEstimateResult {
        val errors = mutableMapOf<String, ValidationErrorCode>()

        if (input.landArea == null) errors["landArea"] = ValidationErrorCode.INVALID_NUMBER
        else if (input.landArea <= 0.0) errors["landArea"] = ValidationErrorCode.REQUIRED_POSITIVE

        if (input.builtUpPerFloor == null) errors["builtUpPerFloor"] = ValidationErrorCode.INVALID_NUMBER
        else if (input.builtUpPerFloor <= 0.0) errors["builtUpPerFloor"] = ValidationErrorCode.REQUIRED_POSITIVE

        if (input.aboveGroundFloors == null) errors["aboveGroundFloors"] = ValidationErrorCode.INVALID_NUMBER
        else if (input.aboveGroundFloors <= 0) errors["aboveGroundFloors"] = ValidationErrorCode.REQUIRED_POSITIVE

        if (input.basementFloors == null) errors["basementFloors"] = ValidationErrorCode.INVALID_NUMBER
        else if (input.basementFloors < 0) errors["basementFloors"] = ValidationErrorCode.NON_NEGATIVE

        if (input.customBaseCostPerSqmToman != null) {
            if (input.customBaseCostPerSqmToman.isNaN()) errors["customUnitCost"] = ValidationErrorCode.INVALID_NUMBER
            else if (input.customBaseCostPerSqmToman <= 0.0) errors["customUnitCost"] = ValidationErrorCode.REQUIRED_POSITIVE
        }

        val contingency = input.contingencyPercent ?: input.condition.defaultContingencyPercent
        if (contingency < 0.0 || contingency > 100.0) {
            errors["contingency"] = ValidationErrorCode.WASTE_RANGE
        }

        if (errors.isNotEmpty()) return QuickEstimateResult.Error(errors)

        val totalFloors = input.aboveGroundFloors!! + input.basementFloors!!
        val totalConstructionArea = input.builtUpPerFloor!! * totalFloors

        val hasCustomRate = input.customBaseCostPerSqmToman != null && input.customBaseCostPerSqmToman > 0.0
        val hasProfileRate = input.profileBaseCostPerSqmToman != null && input.profileBaseCostPerSqmToman > 0.0

        val baseStandardRate = when {
            hasCustomRate -> input.customBaseCostPerSqmToman!!
            hasProfileRate -> input.profileBaseCostPerSqmToman!!
            else -> ILLUSTRATIVE_BASE_COST_PER_SQM_TOMAN
        }

        val isIllustrative = !hasCustomRate && (!hasProfileRate || input.isSampleProfile)

        // Basements require extra excavation, shoring, and waterproofing (+6% per basement up to +18%)
        val basementFactor = 1.0 + (input.basementFloors!! * 0.06).coerceAtMost(0.18)

        fun computeForQuality(q: ConstructionQuality): Pair<Double, Double> {
            val perSqm = baseStandardRate *
                input.projectType.multiplier *
                input.structuralSystem.multiplier *
                q.multiplier *
                input.condition.multiplier *
                basementFactor
            val baseTotal = totalConstructionArea * perSqm
            val cont = baseTotal * (contingency / 100.0)
            return perSqm to (baseTotal + cont)
        }

        val (costPerSqm, totalEstimatedCost) = computeForQuality(input.quality)
        val baseConstructionCost = totalConstructionArea * costPerSqm
        val contingencyAmount = baseConstructionCost * (contingency / 100.0)

        val stages = listOf(
            QuickStageBreakdown("legal", "مطالعات، طراحی و پروانه", "Design & Permits", 8.0, baseConstructionCost * 0.08),
            QuickStageBreakdown("foundation", "گودبرداری و فونداسیون", "Excavation & Foundation", 12.0, baseConstructionCost * 0.12),
            QuickStageBreakdown("structure", "اسکلت و سازه", "Structural Framework", 28.0, baseConstructionCost * 0.28),
            QuickStageBreakdown("masonry", "سفت‌کاری و نما", "Masonry & Facade", 18.0, baseConstructionCost * 0.18),
            QuickStageBreakdown("mep", "تأسیسات مکانیکی و برقی", "Mechanical & Electrical", 14.0, baseConstructionCost * 0.14),
            QuickStageBreakdown("finishing", "نازک‌کاری و تجهیزات داخلی", "Finishing & Equipment", 14.0, baseConstructionCost * 0.14),
            QuickStageBreakdown("indirect", "ماشین‌آلات و هزینه‌های بالاسری", "Machinery & Indirect", 6.0, baseConstructionCost * 0.06)
        )

        val comparisons = ConstructionQuality.entries.map { q ->
            val (qPerSqm, qTotal) = computeForQuality(q)
            QualityComparisonRow(
                quality = q,
                costPerSqmToman = qPerSqm,
                totalCostToman = qTotal
            )
        }

        return QuickEstimateResult.Success(
            QuickEstimateOutput(
                totalConstructionArea = totalConstructionArea,
                costPerSqmToman = costPerSqm,
                baseConstructionCostToman = baseConstructionCost,
                contingencyPercent = contingency,
                contingencyAmountToman = contingencyAmount,
                totalEstimatedCostToman = totalEstimatedCost,
                lowScenarioToman = totalEstimatedCost * 0.88,
                mediumScenarioToman = totalEstimatedCost,
                highScenarioToman = totalEstimatedCost * 1.18,
                stageBreakdowns = stages,
                qualityComparisons = comparisons,
                isIllustrativeEstimate = isIllustrative,
                priceProfileName = input.profileName,
                priceProfileUpdatedAtMillis = input.profileUpdatedAtMillis
            )
        )
    }

    fun calculateItemBreakdown(item: DetailedCostItemInput): DetailedCostItemBreakdown {
        val safeQty = item.quantity.coerceAtLeast(0.0)
        val safeWaste = item.wastePercent.coerceIn(0.0, 100.0)
        val effectiveMatQty = if (item.applyWaste) safeQty * (1.0 + safeWaste / 100.0) else safeQty

        val matCost = effectiveMatQty * item.materialUnitPrice.coerceAtLeast(0.0)
        val labCost = safeQty * item.laborUnitPrice.coerceAtLeast(0.0)
        val eqCost = safeQty * item.equipmentUnitPrice.coerceAtLeast(0.0)
        val addCost = item.additionalCost.coerceAtLeast(0.0)
        val total = matCost + labCost + eqCost + addCost

        return DetailedCostItemBreakdown(
            itemId = item.id,
            effectiveMaterialQuantity = effectiveMatQty,
            materialCost = matCost,
            laborCost = labCost,
            equipmentCost = eqCost,
            additionalCost = addCost,
            itemTotal = total,
            hasEmbeddedLabor = item.category != CostCategoryType.LABOR_WORKFORCE && labCost > 0.0
        )
    }

    fun calculateDetailedEstimateSummary(
        items: List<DetailedCostItemInput>,
        totalBuiltArea: Double?,
        contingencyPercent: Double,
        preventDuplicateLabor: Boolean = true
    ): DetailedEstimateSummary {
        val rawBreakdowns = items.associate { it.id to calculateItemBreakdown(it) }

        // Detect which non-labor categories already include embedded item-level labor
        val categoriesWithEmbeddedLabor = items
            .filter { it.category != CostCategoryType.LABOR_WORKFORCE }
            .filter { (rawBreakdowns[it.id]?.laborCost ?: 0.0) > 0.0 }
            .map { it.category }
            .toSet()

        val duplicateWarnings = mutableListOf<DuplicateLaborWarning>()
        var excludedDuplicateLaborTotal = 0.0
        val adjustedBreakdowns = mutableMapOf<Long, DetailedCostItemBreakdown>()

        items.forEach { item ->
            val raw = rawBreakdowns.getValue(item.id)
            val targetCat = item.targetCategoryForLabor
            val isOverlappingLabor = item.category == CostCategoryType.LABOR_WORKFORCE &&
                targetCat != null &&
                targetCat in categoriesWithEmbeddedLabor &&
                raw.laborCost > 0.0

            if (isOverlappingLabor && preventDuplicateLabor) {
                duplicateWarnings.add(
                    DuplicateLaborWarning(
                        targetCategory = targetCat!!,
                        laborItemName = item.itemName,
                        excludedLaborAmount = raw.laborCost
                    )
                )
                excludedDuplicateLaborTotal += raw.laborCost
                adjustedBreakdowns[item.id] = raw.copy(
                    laborCost = 0.0,
                    itemTotal = raw.materialCost + raw.equipmentCost + raw.additionalCost
                )
            } else {
                adjustedBreakdowns[item.id] = raw
            }
        }

        val itemsByCategory = items.groupBy { it.category }
        val subtotalBeforeContingency = adjustedBreakdowns.values.sumOf { it.itemTotal }

        val categoryBreakdowns = CostCategoryType.entries.map { category ->
            val catItems = itemsByCategory[category].orEmpty()
            val mat = catItems.sumOf { adjustedBreakdowns[it.id]?.materialCost ?: 0.0 }
            val lab = catItems.sumOf { adjustedBreakdowns[it.id]?.laborCost ?: 0.0 }
            val eq = catItems.sumOf { adjustedBreakdowns[it.id]?.equipmentCost ?: 0.0 }
            val add = catItems.sumOf { adjustedBreakdowns[it.id]?.additionalCost ?: 0.0 }
            val total = mat + lab + eq + add
            val pct = if (subtotalBeforeContingency > 0.0) (total / subtotalBeforeContingency) * 100.0 else 0.0
            CategoryCostBreakdown(
                category = category,
                materialCost = mat,
                laborCost = lab,
                equipmentCost = eq,
                additionalCost = add,
                categoryTotal = total,
                percentageOfSubtotal = pct,
                itemCount = catItems.size
            )
        }

        val totalMaterial = categoryBreakdowns.sumOf { it.materialCost }
        val totalLabor = categoryBreakdowns.sumOf { it.laborCost }
        val totalEquipment = categoryBreakdowns.sumOf { it.equipmentCost }
        val totalAdditional = categoryBreakdowns.sumOf { it.additionalCost }
        val adminAndIndirect = categoryBreakdowns
            .filter { it.category.isIndirectOrLegal }
            .sumOf { it.categoryTotal }

        val safeContingencyPct = contingencyPercent.coerceIn(0.0, 100.0)
        val contingencyAmount = subtotalBeforeContingency * (safeContingencyPct / 100.0)
        val grandTotal = subtotalBeforeContingency + contingencyAmount
        val costPerSqm = if (totalBuiltArea != null && totalBuiltArea > 0.0) {
            grandTotal / totalBuiltArea
        } else {
            null
        }

        return DetailedEstimateSummary(
            itemBreakdowns = adjustedBreakdowns,
            categoryBreakdowns = categoryBreakdowns,
            totalMaterialCost = totalMaterial,
            totalLaborCost = totalLabor,
            totalEquipmentCost = totalEquipment,
            totalAdditionalCost = totalAdditional,
            administrativeAndIndirectCost = adminAndIndirect,
            subtotalBeforeContingency = subtotalBeforeContingency,
            contingencyPercent = safeContingencyPct,
            contingencyAmount = contingencyAmount,
            grandTotal = grandTotal,
            costPerSqm = costPerSqm,
            duplicateLaborWarnings = duplicateWarnings,
            excludedDuplicateLaborTotal = excludedDuplicateLaborTotal
        )
    }
}
