package com.example.domain.calc

import com.example.data.local.ToolType
import com.example.domain.estimation.CostCategoryType
import com.example.domain.estimation.IranMeasurementUnit
import kotlin.math.ceil
import kotlin.math.floor
import kotlin.math.hypot
import kotlin.math.roundToInt

enum class ToolCategoryFilter(val id: String) {
    ALL("all"),
    AREA_PLANNING("area_planning"),
    STRUCTURE_MASONRY("structure_masonry"),
    FINISHING_FACADE("finishing_facade"),
    MEP_OPENINGS("mep_openings"),
    COST_RISK("cost_risk")
}

data class SpecialtyMetricOutput(
    val labelFa: String,
    val labelEn: String,
    val value: Double,
    val unitFa: String,
    val unitEn: String,
    val isInteger: Boolean = false
)

data class SpecialtyTransferHint(
    val category: CostCategoryType,
    val quantity: Double,
    val unit: IranMeasurementUnit,
    val materialUnitPrice: Double = 0.0,
    val wastePercent: Double = 0.0
)

data class SpecialtyCalculationOutput(
    val toolType: ToolType,
    val highlightLabelFa: String,
    val highlightLabelEn: String,
    val highlightValue: Double,
    val highlightUnitFa: String,
    val highlightUnitEn: String,
    val highlightIsInteger: Boolean = false,
    val highlightIsCurrency: Boolean = false,
    val metrics: List<SpecialtyMetricOutput>,
    val estimatedCost: Double? = null,
    val formulaNote: String = "",
    val inputSummary: String = "",
    val resultSummary: String = "",
    val transferHint: SpecialtyTransferHint? = null
)

object SpecialtyCalculators {

    private const val EPSILON = 1e-9

    private fun safeCeil(value: Double): Double =
        if (value <= 0.0) 0.0 else ceil(value - EPSILON)

    private fun requirePositive(
        values: Map<String, Double?>,
        keys: List<String>,
        errors: MutableMap<String, ValidationErrorCode>
    ) {
        keys.forEach { key ->
            val v = values[key]
            if (v == null || v.isNaN()) errors[key] = ValidationErrorCode.INVALID_NUMBER
            else if (v <= 0.0) errors[key] = ValidationErrorCode.REQUIRED_POSITIVE
        }
    }

    private fun requireNonNegative(
        values: Map<String, Double?>,
        keys: List<String>,
        errors: MutableMap<String, ValidationErrorCode>
    ) {
        keys.forEach { key ->
            val v = values[key]
            if (v == null || v.isNaN()) errors[key] = ValidationErrorCode.INVALID_NUMBER
            else if (v < 0.0) errors[key] = ValidationErrorCode.NON_NEGATIVE
        }
    }

    private fun requirePercent(
        values: Map<String, Double?>,
        keys: List<String>,
        errors: MutableMap<String, ValidationErrorCode>,
        maxPercent: Double = 100.0
    ) {
        keys.forEach { key ->
            val v = values[key]
            if (v == null || v.isNaN()) errors[key] = ValidationErrorCode.INVALID_NUMBER
            else if (v < 0.0 || v > maxPercent) errors[key] = ValidationErrorCode.WASTE_RANGE
        }
    }

    private fun validateOptionalPrice(
        unitPrice: Double?,
        errors: MutableMap<String, ValidationErrorCode>
    ) {
        if (unitPrice != null) {
            if (unitPrice.isNaN()) errors["unitPrice"] = ValidationErrorCode.INVALID_NUMBER
            else if (unitPrice < 0.0) errors["unitPrice"] = ValidationErrorCode.NON_NEGATIVE
        }
    }

    fun calculate(
        toolType: ToolType,
        inputs: Map<String, Double?>,
        unitPrice: Double? = null
    ): CalculationResult<SpecialtyCalculationOutput> {
        val errors = mutableMapOf<String, ValidationErrorCode>()
        validateOptionalPrice(unitPrice, errors)

        return when (toolType) {
            ToolType.BUILT_UP_AREA -> calcBuiltUpArea(inputs, unitPrice, errors)
            ToolType.FLOOR_COUNT -> calcFloorCount(inputs, unitPrice, errors)
            ToolType.BUILDING_MATERIALS -> calcBuildingMaterials(inputs, unitPrice, errors)
            ToolType.FOUNDATION -> calcFoundation(inputs, unitPrice, errors)
            ToolType.CONCRETE_STRUCTURE -> calcConcreteStructure(inputs, unitPrice, errors)
            ToolType.STEEL_STRUCTURE -> calcSteelStructure(inputs, unitPrice, errors)
            ToolType.BRICK_BLOCK -> calcBrickBlock(inputs, unitPrice, errors)
            ToolType.PLASTER_CEMENT -> calcPlasterCement(inputs, unitPrice, errors)
            ToolType.PLASTERING_WHITEWASH -> calcPlasteringWhitewash(inputs, unitPrice, errors)
            ToolType.MORTAR_SAND -> calcMortarSand(inputs, unitPrice, errors)
            ToolType.FACADE_STONE -> calcFacadeStone(inputs, unitPrice, errors)
            ToolType.WATERPROOFING_ISOGAM -> calcWaterproofingIsogam(inputs, unitPrice, errors)
            ToolType.PIPES_FITTINGS -> calcPipesFittings(inputs, unitPrice, errors)
            ToolType.ELECTRICAL_WIRING -> calcElectricalWiring(inputs, unitPrice, errors)
            ToolType.DOORS_WINDOWS -> calcDoorsWindows(inputs, unitPrice, errors)
            ToolType.ROOF_CEILING -> calcRoofCeiling(inputs, unitPrice, errors)
            ToolType.STAIRS -> calcStairs(inputs, unitPrice, errors)
            ToolType.WALL_PARTITIONING -> calcWallPartitioning(inputs, unitPrice, errors)
            ToolType.LABOR_WAGE -> calcLaborWage(inputs, errors)
            ToolType.TRANSPORT_MACHINERY -> calcTransportMachinery(inputs, errors)
            ToolType.MATERIAL_WASTE -> calcMaterialWaste(inputs, unitPrice, errors)
            ToolType.PERMITS_OVERHEAD -> calcPermitsOverhead(inputs, errors)
            ToolType.CONTINGENCY_RISK -> calcContingencyRisk(inputs, errors)
            else -> CalculationResult.Error(mapOf("general" to ValidationErrorCode.INVALID_NUMBER))
        }
    }

    private fun calcBuiltUpArea(
        inputs: Map<String, Double?>,
        unitPrice: Double?,
        errors: MutableMap<String, ValidationErrorCode>
    ): CalculationResult<SpecialtyCalculationOutput> {
        requirePositive(inputs, listOf("landArea", "floors", "usefulRatio"), errors)
        requirePercent(inputs, listOf("occupancy"), errors, maxPercent = 100.0)
        val util = inputs["usefulRatio"]
        if (util != null && (util <= 0.0 || util > 100.0)) errors["usefulRatio"] = ValidationErrorCode.WASTE_RANGE
        if (errors.isNotEmpty()) return CalculationResult.Error(errors)

        val land = inputs["landArea"]!!
        val occ = inputs["occupancy"]!!
        val floors = inputs["floors"]!!
        val usefulRatio = util!!

        val footprint = land * (occ / 100.0)
        val grossBuiltUp = footprint * floors
        val netUseful = grossBuiltUp * (usefulRatio / 100.0)
        val densityPct = (grossBuiltUp / land) * 100.0

        return CalculationResult.Success(
            SpecialtyCalculationOutput(
                toolType = ToolType.BUILT_UP_AREA,
                highlightLabelFa = "زیربنای کل ناخالص",
                highlightLabelEn = "Total Gross Built-up Area",
                highlightValue = grossBuiltUp,
                highlightUnitFa = "مترمربع",
                highlightUnitEn = "m²",
                metrics = listOf(
                    SpecialtyMetricOutput("سطح اشغال هر طبقه", "Footprint per Floor", footprint, "مترمربع", "m²"),
                    SpecialtyMetricOutput("زیربنای مفید تخمینی", "Est. Net Useful Area", netUseful, "مترمربع", "m²"),
                    SpecialtyMetricOutput("تراکم ساختمانی کل", "Total Building Density", densityPct, "٪", "%")
                ),
                estimatedCost = unitPrice?.let { grossBuiltUp * it },
                formulaNote = "Gross = Land × (Occupancy / 100) × Floors",
                inputSummary = "${NumberFormatter.formatDecimal(land)}m² | ${occ.toInt()}% | ${floors.toInt()}F",
                resultSummary = "${NumberFormatter.formatDecimal(grossBuiltUp)} m²",
                transferHint = SpecialtyTransferHint(
                    category = CostCategoryType.PRE_CONSTRUCTION,
                    quantity = grossBuiltUp,
                    unit = IranMeasurementUnit.SQ_METER,
                    materialUnitPrice = unitPrice ?: 0.0
                )
            )
        )
    }

    private fun calcFloorCount(
        inputs: Map<String, Double?>,
        unitPrice: Double?,
        errors: MutableMap<String, ValidationErrorCode>
    ): CalculationResult<SpecialtyCalculationOutput> {
        requirePositive(inputs, listOf("landArea", "densityPercent", "occupancy", "floorHeight"), errors)
        val occ = inputs["occupancy"]
        if (occ != null && (occ <= 0.0 || occ > 100.0)) errors["occupancy"] = ValidationErrorCode.WASTE_RANGE
        if (errors.isNotEmpty()) return CalculationResult.Error(errors)

        val land = inputs["landArea"]!!
        val density = inputs["densityPercent"]!!
        val occupancy = occ!!
        val floorH = inputs["floorHeight"]!!

        val maxBuiltUp = land * (density / 100.0)
        val perFloor = land * (occupancy / 100.0)
        val exactFloors = maxBuiltUp / perFloor
        val fullFloors = floor(exactFloors + EPSILON).toInt()
        val heightTotal = exactFloors * floorH

        return CalculationResult.Success(
            SpecialtyCalculationOutput(
                toolType = ToolType.FLOOR_COUNT,
                highlightLabelFa = "تعداد طبقات مجاز کامل",
                highlightLabelEn = "Allowed Full Floors",
                highlightValue = fullFloors.toDouble(),
                highlightUnitFa = "طبقه",
                highlightUnitEn = "floors",
                highlightIsInteger = true,
                metrics = listOf(
                    SpecialtyMetricOutput("نسبت دقیق طبقات", "Exact Floor Ratio", exactFloors, "طبقه", "floors"),
                    SpecialtyMetricOutput("کل زیربنای مجاز", "Max Allowable Built-up", maxBuiltUp, "مترمربع", "m²"),
                    SpecialtyMetricOutput("مساحت هر طبقه", "Area per Floor", perFloor, "مترمربع", "m²"),
                    SpecialtyMetricOutput("ارتفاع کل تخمینی", "Est. Total Height", heightTotal, "متر", "m")
                ),
                estimatedCost = unitPrice?.let { fullFloors * it },
                formulaNote = "Floors = (Land × Density%) / (Land × Occupancy%)",
                inputSummary = "${NumberFormatter.formatDecimal(land)}m² | ${density.toInt()}% | ${occupancy.toInt()}%",
                resultSummary = "$fullFloors طبقات (${NumberFormatter.formatDecimal(maxBuiltUp)} m²)",
                transferHint = SpecialtyTransferHint(
                    category = CostCategoryType.LEGAL_ADMIN,
                    quantity = maxBuiltUp,
                    unit = IranMeasurementUnit.SQ_METER,
                    materialUnitPrice = unitPrice ?: 0.0
                )
            )
        )
    }

    private fun calcBuildingMaterials(
        inputs: Map<String, Double?>,
        unitPrice: Double?,
        errors: MutableMap<String, ValidationErrorCode>
    ): CalculationResult<SpecialtyCalculationOutput> {
        requirePositive(inputs, listOf("volume", "cementKgPerM3", "sandKgPerM3", "gravelKgPerM3"), errors)
        requirePercent(inputs, listOf("wastePercent"), errors)
        if (errors.isNotEmpty()) return CalculationResult.Error(errors)

        val vol = inputs["volume"]!!
        val waste = inputs["wastePercent"]!!
        val effectiveVol = vol * (1.0 + waste / 100.0)
        val cementKg = effectiveVol * inputs["cementKgPerM3"]!!
        val cementBags = safeCeil(cementKg / 50.0)
        val sandTons = (effectiveVol * inputs["sandKgPerM3"]!!) / 1000.0
        val gravelTons = (effectiveVol * inputs["gravelKgPerM3"]!!) / 1000.0
        val waterLiters = cementKg * 0.50

        return CalculationResult.Success(
            SpecialtyCalculationOutput(
                toolType = ToolType.BUILDING_MATERIALS,
                highlightLabelFa = "سیمان موردنیاز (کیسه ۵۰ ک‌گ)",
                highlightLabelEn = "Cement Required (50kg Bags)",
                highlightValue = cementBags,
                highlightUnitFa = "کیسه",
                highlightUnitEn = "bags",
                highlightIsInteger = true,
                metrics = listOf(
                    SpecialtyMetricOutput("حجم کل با احتساب پرت", "Effective Volume", effectiveVol, "مترمکعب", "m³"),
                    SpecialtyMetricOutput("وزن سیمان", "Cement Weight", cementKg, "کیلوگرم", "kg"),
                    SpecialtyMetricOutput("ماسه شسته موردنیاز", "Washed Sand", sandTons, "تن", "ton"),
                    SpecialtyMetricOutput("شن نخودی و بادامی", "Gravel Aggregate", gravelTons, "تن", "ton"),
                    SpecialtyMetricOutput("آب طرح اختلاط", "Mix Water", waterLiters, "لیتر", "L")
                ),
                estimatedCost = unitPrice?.let { effectiveVol * it },
                formulaNote = "V_eff = V × (1 + Waste%), Bags = ceil(V_eff × Grade / 50)",
                inputSummary = "${NumberFormatter.formatDecimal(vol)} m³ | +${waste.toInt()}%",
                resultSummary = "${cementBags.toInt()} کیسه سیمان + ${NumberFormatter.formatDecimal(sandTons)} تن ماسه",
                transferHint = SpecialtyTransferHint(
                    category = CostCategoryType.MASONRY_ROUGH,
                    quantity = effectiveVol,
                    unit = IranMeasurementUnit.CUBIC_METER,
                    materialUnitPrice = unitPrice ?: 0.0
                )
            )
        )
    }

    private fun calcFoundation(
        inputs: Map<String, Double?>,
        unitPrice: Double?,
        errors: MutableMap<String, ValidationErrorCode>
    ): CalculationResult<SpecialtyCalculationOutput> {
        requirePositive(inputs, listOf("length", "width", "thicknessCm", "rebarRatio"), errors)
        requireNonNegative(inputs, listOf("leanConcreteCm"), errors)
        requirePercent(inputs, listOf("safetyMargin"), errors)
        if (errors.isNotEmpty()) return CalculationResult.Error(errors)

        val l = inputs["length"]!!
        val w = inputs["width"]!!
        val tM = inputs["thicknessCm"]!! / 100.0
        val leanM = inputs["leanConcreteCm"]!! / 100.0
        val rebarRatio = inputs["rebarRatio"]!!
        val margin = inputs["safetyMargin"]!!

        val netConcrete = l * w * tM
        val totalConcrete = netConcrete * (1.0 + margin / 100.0)
        val leanVolume = l * w * leanM
        val rebarKg = totalConcrete * rebarRatio
        val formworkArea = 2.0 * (l + w) * tM

        return CalculationResult.Success(
            SpecialtyCalculationOutput(
                toolType = ToolType.FOUNDATION,
                highlightLabelFa = "بتن سازه‌ای فونداسیون",
                highlightLabelEn = "Foundation Structural Concrete",
                highlightValue = totalConcrete,
                highlightUnitFa = "مترمکعب",
                highlightUnitEn = "m³",
                metrics = listOf(
                    SpecialtyMetricOutput("بتن مگر (نظافت)", "Lean Concrete", leanVolume, "مترمکعب", "m³"),
                    SpecialtyMetricOutput("وزن میلگرد تخمینی", "Est. Rebar Weight", rebarKg, "کیلوگرم", "kg"),
                    SpecialtyMetricOutput("قالب‌بندی پیرامون", "Perimeter Formwork", formworkArea, "مترمربع", "m²")
                ),
                estimatedCost = unitPrice?.let { totalConcrete * it },
                formulaNote = "Concrete = L × W × H × (1 + Margin%), Rebar = Concrete × Ratio",
                inputSummary = "${NumberFormatter.formatDecimal(l)}×${NumberFormatter.formatDecimal(w)}m | ${inputs["thicknessCm"]!!.toInt()}cm",
                resultSummary = "${NumberFormatter.formatDecimal(totalConcrete)} m³ | ${NumberFormatter.formatDecimal(rebarKg, false)} kg میلگرد",
                transferHint = SpecialtyTransferHint(
                    category = CostCategoryType.FOUNDATION,
                    quantity = totalConcrete,
                    unit = IranMeasurementUnit.CUBIC_METER,
                    materialUnitPrice = unitPrice ?: 0.0
                )
            )
        )
    }

    private fun calcConcreteStructure(
        inputs: Map<String, Double?>,
        unitPrice: Double?,
        errors: MutableMap<String, ValidationErrorCode>
    ): CalculationResult<SpecialtyCalculationOutput> {
        requirePositive(inputs, listOf("builtUpArea", "concretePerSqm", "rebarPerSqm", "formworkRatio"), errors)
        requirePercent(inputs, listOf("wastePercent"), errors)
        if (errors.isNotEmpty()) return CalculationResult.Error(errors)

        val area = inputs["builtUpArea"]!!
        val factor = 1.0 + (inputs["wastePercent"]!! / 100.0)
        val totalConcrete = area * inputs["concretePerSqm"]!! * factor
        val totalRebarKg = area * inputs["rebarPerSqm"]!! * factor
        val rebarTons = totalRebarKg / 1000.0
        val formworkArea = area * inputs["formworkRatio"]!!

        return CalculationResult.Success(
            SpecialtyCalculationOutput(
                toolType = ToolType.CONCRETE_STRUCTURE,
                highlightLabelFa = "حجم کل بتن اسکلت",
                highlightLabelEn = "Total Structural Concrete",
                highlightValue = totalConcrete,
                highlightUnitFa = "مترمکعب",
                highlightUnitEn = "m³",
                metrics = listOf(
                    SpecialtyMetricOutput("میلگرد مصرفی کل (کیلوگرم)", "Total Rebar (kg)", totalRebarKg, "کیلوگرم", "kg"),
                    SpecialtyMetricOutput("تناژ میلگرد اسکلت", "Total Rebar (ton)", rebarTons, "تن", "ton"),
                    SpecialtyMetricOutput("سطح قالب‌بندی تخمینی", "Est. Formwork Area", formworkArea, "مترمربع", "m²")
                ),
                estimatedCost = unitPrice?.let { area * it },
                formulaNote = "Concrete = Area × Rate_c × (1+W%), Rebar = Area × Rate_s × (1+W%)",
                inputSummary = "${NumberFormatter.formatDecimal(area)} m²",
                resultSummary = "${NumberFormatter.formatDecimal(totalConcrete)} m³ بتن | ${NumberFormatter.formatDecimal(rebarTons)} تن میلگرد",
                transferHint = SpecialtyTransferHint(
                    category = CostCategoryType.STRUCTURAL_FRAMEWORK,
                    quantity = area,
                    unit = IranMeasurementUnit.SQ_METER,
                    materialUnitPrice = unitPrice ?: 0.0
                )
            )
        )
    }

    private fun calcSteelStructure(
        inputs: Map<String, Double?>,
        unitPrice: Double?,
        errors: MutableMap<String, ValidationErrorCode>
    ): CalculationResult<SpecialtyCalculationOutput> {
        requirePositive(inputs, listOf("weightPerMeter", "memberLength", "memberCount"), errors)
        requirePercent(inputs, listOf("connectionPercent"), errors)
        if (errors.isNotEmpty()) return CalculationResult.Error(errors)

        val wPm = inputs["weightPerMeter"]!!
        val len = inputs["memberLength"]!!
        val cnt = inputs["memberCount"]!!
        val connPct = inputs["connectionPercent"]!!

        val totalLen = len * cnt
        val netKg = totalLen * wPm
        val connKg = netKg * (connPct / 100.0)
        val totalKg = netKg + connKg
        val totalTons = totalKg / 1000.0

        return CalculationResult.Success(
            SpecialtyCalculationOutput(
                toolType = ToolType.STEEL_STRUCTURE,
                highlightLabelFa = "وزن کل فولاد مصرفی",
                highlightLabelEn = "Total Steel Weight",
                highlightValue = totalKg,
                highlightUnitFa = "کیلوگرم",
                highlightUnitEn = "kg",
                metrics = listOf(
                    SpecialtyMetricOutput("تناژ کل اسکلت", "Total Tonnage", totalTons, "تن", "ton"),
                    SpecialtyMetricOutput("طول کل پروفیل", "Total Profile Length", totalLen, "متر", "m"),
                    SpecialtyMetricOutput("وزن خالص پروفیل", "Net Profile Weight", netKg, "کیلوگرم", "kg"),
                    SpecialtyMetricOutput("ورق، پیچ و اتصالات", "Connections & Plates", connKg, "کیلوگرم", "kg")
                ),
                estimatedCost = unitPrice?.let { totalKg * it },
                formulaNote = "Total = (Count × Length × kg/m) × (1 + Conn%)",
                inputSummary = "${cnt.toInt()} × ${NumberFormatter.formatDecimal(len)}m @ ${NumberFormatter.formatDecimal(wPm)} kg/m",
                resultSummary = "${NumberFormatter.formatDecimal(totalKg, false)} kg (${NumberFormatter.formatDecimal(totalTons)} تن)",
                transferHint = SpecialtyTransferHint(
                    category = CostCategoryType.STRUCTURAL_FRAMEWORK,
                    quantity = totalKg,
                    unit = IranMeasurementUnit.KILOGRAM,
                    materialUnitPrice = unitPrice ?: 0.0
                )
            )
        )
    }

    private fun calcBrickBlock(
        inputs: Map<String, Double?>,
        unitPrice: Double?,
        errors: MutableMap<String, ValidationErrorCode>
    ): CalculationResult<SpecialtyCalculationOutput> {
        requirePositive(inputs, listOf("wallLength", "wallHeight", "unitLengthCm", "unitHeightCm"), errors)
        requireNonNegative(inputs, listOf("openingsArea", "mortarJointCm"), errors)
        requirePercent(inputs, listOf("wastePercent"), errors)

        val l = inputs["wallLength"]
        val h = inputs["wallHeight"]
        val open = inputs["openingsArea"]
        if (l != null && h != null && open != null && open >= l * h) {
            errors["openingsArea"] = ValidationErrorCode.OPENING_EXCEEDS_WALL
        }
        if (errors.isNotEmpty()) return CalculationResult.Error(errors)

        val netArea = (l!! * h!!) - open!!
        val effLenM = (inputs["unitLengthCm"]!! + inputs["mortarJointCm"]!!) / 100.0
        val effHeightM = (inputs["unitHeightCm"]!! + inputs["mortarJointCm"]!!) / 100.0
        val netCount = safeCeil(netArea / (effLenM * effHeightM))
        val waste = inputs["wastePercent"]!!
        val totalCount = safeCeil((netArea / (effLenM * effHeightM)) * (1.0 + waste / 100.0))
        val estMortar = netArea * 0.025

        return CalculationResult.Success(
            SpecialtyCalculationOutput(
                toolType = ToolType.BRICK_BLOCK,
                highlightLabelFa = "تعداد کل آجر / بلوک موردنیاز",
                highlightLabelEn = "Total Bricks / Blocks Needed",
                highlightValue = totalCount,
                highlightUnitFa = "عدد",
                highlightUnitEn = "pcs",
                highlightIsInteger = true,
                metrics = listOf(
                    SpecialtyMetricOutput("مساحت خالص دیوار", "Net Wall Area", netArea, "مترمربع", "m²"),
                    SpecialtyMetricOutput("تعداد خالص", "Net Count", netCount, "عدد", "pcs", isInteger = true),
                    SpecialtyMetricOutput("ملات تخمینی موردنیاز", "Est. Mortar Volume", estMortar, "مترمکعب", "m³")
                ),
                estimatedCost = unitPrice?.let { totalCount * it },
                formulaNote = "Count = ceil((NetArea / UnitWithJoint) × (1 + Waste%))",
                inputSummary = "${NumberFormatter.formatDecimal(netArea)} m² | +${waste.toInt()}%",
                resultSummary = "${totalCount.toInt()} عدد",
                transferHint = SpecialtyTransferHint(
                    category = CostCategoryType.MASONRY_ROUGH,
                    quantity = totalCount,
                    unit = IranMeasurementUnit.PIECE,
                    materialUnitPrice = unitPrice ?: 0.0
                )
            )
        )
    }

    private fun calcPlasterCement(
        inputs: Map<String, Double?>,
        unitPrice: Double?,
        errors: MutableMap<String, ValidationErrorCode>
    ): CalculationResult<SpecialtyCalculationOutput> {
        requirePositive(inputs, listOf("surfaceArea", "thicknessCm", "consumptionKgPerSqmCm", "bagWeightKg"), errors)
        requirePercent(inputs, listOf("wastePercent"), errors)
        if (errors.isNotEmpty()) return CalculationResult.Error(errors)

        val area = inputs["surfaceArea"]!!
        val thick = inputs["thicknessCm"]!!
        val rate = inputs["consumptionKgPerSqmCm"]!!
        val bagW = inputs["bagWeightKg"]!!
        val waste = inputs["wastePercent"]!!

        val netKg = area * thick * rate
        val totalKg = netKg * (1.0 + waste / 100.0)
        val bags = safeCeil(totalKg / bagW)

        return CalculationResult.Success(
            SpecialtyCalculationOutput(
                toolType = ToolType.PLASTER_CEMENT,
                highlightLabelFa = "تعداد کیسه گچ یا سیمان",
                highlightLabelEn = "Plaster / Cement Bags Needed",
                highlightValue = bags,
                highlightUnitFa = "کیسه",
                highlightUnitEn = "bags",
                highlightIsInteger = true,
                metrics = listOf(
                    SpecialtyMetricOutput("مقدار خالص مصالح", "Net Weight", netKg, "کیلوگرم", "kg"),
                    SpecialtyMetricOutput("وزن کل با پرت", "Gross Weight w/ Waste", totalKg, "کیلوگرم", "kg")
                ),
                estimatedCost = unitPrice?.let { bags * it },
                formulaNote = "Weight = Area × Thickness × Rate × (1 + Waste%)",
                inputSummary = "${NumberFormatter.formatDecimal(area)} m² | ${NumberFormatter.formatDecimal(thick)}cm",
                resultSummary = "${bags.toInt()} کیسه (${NumberFormatter.formatDecimal(totalKg, false)} kg)",
                transferHint = SpecialtyTransferHint(
                    category = CostCategoryType.MASONRY_ROUGH,
                    quantity = bags,
                    unit = IranMeasurementUnit.PIECE,
                    materialUnitPrice = unitPrice ?: 0.0
                )
            )
        )
    }

    private fun calcPlasteringWhitewash(
        inputs: Map<String, Double?>,
        unitPrice: Double?,
        errors: MutableMap<String, ValidationErrorCode>
    ): CalculationResult<SpecialtyCalculationOutput> {
        requirePositive(inputs, listOf("grossArea", "baseCoatCm", "finishCoatMm"), errors)
        requireNonNegative(inputs, listOf("openingsArea"), errors)
        requirePercent(inputs, listOf("wastePercent"), errors)

        val gross = inputs["grossArea"]
        val open = inputs["openingsArea"]
        if (gross != null && open != null && open >= gross) {
            errors["openingsArea"] = ValidationErrorCode.OPENING_EXCEEDS_WALL
        }
        if (errors.isNotEmpty()) return CalculationResult.Error(errors)

        val netArea = gross!! - open!!
        val factor = 1.0 + inputs["wastePercent"]!! / 100.0
        val baseKg = netArea * inputs["baseCoatCm"]!! * 10.0 * factor
        val baseBags = safeCeil(baseKg / 40.0)
        val finishKg = netArea * inputs["finishCoatMm"]!! * 1.1 * factor
        val finishBags = safeCeil(finishKg / 40.0)
        val totalBags = baseBags + finishBags

        return CalculationResult.Success(
            SpecialtyCalculationOutput(
                toolType = ToolType.PLASTERING_WHITEWASH,
                highlightLabelFa = "متراژ خالص گچ‌کاری و سفیدکاری",
                highlightLabelEn = "Net Plastering & Whitewash Area",
                highlightValue = netArea,
                highlightUnitFa = "مترمربع",
                highlightUnitEn = "m²",
                metrics = listOf(
                    SpecialtyMetricOutput("گچ زیرکار (گچ و خاک)", "Base Coat (Gypsum-Clay)", baseBags, "کیسه ۴۰ک‌گ", "40kg bags", isInteger = true),
                    SpecialtyMetricOutput("گچ سفیدکاری رویه", "Finish Whitewash Gypsum", finishBags, "کیسه ۴۰ک‌گ", "40kg bags", isInteger = true),
                    SpecialtyMetricOutput("مجموع کل کیسه‌ها", "Total Gypsum Bags", totalBags, "کیسه", "bags", isInteger = true)
                ),
                estimatedCost = unitPrice?.let { netArea * it },
                formulaNote = "Base ≈ 10 kg/m²/cm, Whitewash ≈ 1.1 kg/m²/mm",
                inputSummary = "${NumberFormatter.formatDecimal(netArea)} m²",
                resultSummary = "${totalBags.toInt()} کیسه (${baseBags.toInt()} زیرکار + ${finishBags.toInt()} رویه)",
                transferHint = SpecialtyTransferHint(
                    category = CostCategoryType.INTERIOR_FINISHING,
                    quantity = netArea,
                    unit = IranMeasurementUnit.SQ_METER,
                    materialUnitPrice = unitPrice ?: 0.0
                )
            )
        )
    }

    private fun calcMortarSand(
        inputs: Map<String, Double?>,
        unitPrice: Double?,
        errors: MutableMap<String, ValidationErrorCode>
    ): CalculationResult<SpecialtyCalculationOutput> {
        requirePositive(inputs, listOf("area", "thicknessCm", "sandParts", "dryFactor"), errors)
        requirePercent(inputs, listOf("wastePercent"), errors)
        if (errors.isNotEmpty()) return CalculationResult.Error(errors)

        val area = inputs["area"]!!
        val thickM = inputs["thicknessCm"]!! / 100.0
        val sandParts = inputs["sandParts"]!!
        val dryFactor = inputs["dryFactor"]!!
        val waste = inputs["wastePercent"]!!

        val wetVol = area * thickM * (1.0 + waste / 100.0)
        val dryVol = wetVol * dryFactor
        val cementVol = dryVol / (1.0 + sandParts)
        val sandVol = dryVol - cementVol
        val cementKg = cementVol * 1440.0
        val cementBags = safeCeil(cementKg / 50.0)
        val waterL = cementKg * 0.55

        return CalculationResult.Success(
            SpecialtyCalculationOutput(
                toolType = ToolType.MORTAR_SAND,
                highlightLabelFa = "حجم کل ملات موردنیاز",
                highlightLabelEn = "Total Wet Mortar Volume",
                highlightValue = wetVol,
                highlightUnitFa = "مترمکعب",
                highlightUnitEn = "m³",
                metrics = listOf(
                    SpecialtyMetricOutput("ماسه شسته موردنیاز", "Washed Sand Needed", sandVol, "مترمکعب", "m³"),
                    SpecialtyMetricOutput("سیمان (کیسه ۵۰ ک‌گ)", "Cement (50kg Bags)", cementBags, "کیسه", "bags", isInteger = true),
                    SpecialtyMetricOutput("آب اختلاط تخمینی", "Est. Mixing Water", waterL, "لیتر", "L")
                ),
                estimatedCost = unitPrice?.let { wetVol * it },
                formulaNote = "Dry = Wet × DryFactor, Ratio = 1 : $sandParts",
                inputSummary = "${NumberFormatter.formatDecimal(area)} m² | 1:${sandParts.toInt()}",
                resultSummary = "${NumberFormatter.formatDecimal(sandVol)} m³ ماسه + ${cementBags.toInt()} کیسه سیمان",
                transferHint = SpecialtyTransferHint(
                    category = CostCategoryType.MASONRY_ROUGH,
                    quantity = wetVol,
                    unit = IranMeasurementUnit.CUBIC_METER,
                    materialUnitPrice = unitPrice ?: 0.0
                )
            )
        )
    }

    private fun calcFacadeStone(
        inputs: Map<String, Double?>,
        unitPrice: Double?,
        errors: MutableMap<String, ValidationErrorCode>
    ): CalculationResult<SpecialtyCalculationOutput> {
        requirePositive(inputs, listOf("grossArea", "anchorsPerSqm", "mortarCm"), errors)
        requireNonNegative(inputs, listOf("openingsArea"), errors)
        requirePercent(inputs, listOf("wastePercent"), errors)

        val gross = inputs["grossArea"]
        val open = inputs["openingsArea"]
        if (gross != null && open != null && open >= gross) {
            errors["openingsArea"] = ValidationErrorCode.OPENING_EXCEEDS_WALL
        }
        if (errors.isNotEmpty()) return CalculationResult.Error(errors)

        val netArea = gross!! - open!!
        val waste = inputs["wastePercent"]!!
        val purchaseArea = netArea * (1.0 + waste / 100.0)
        val anchors = safeCeil(netArea * inputs["anchorsPerSqm"]!!)
        val mortarVol = netArea * (inputs["mortarCm"]!! / 100.0)

        return CalculationResult.Success(
            SpecialtyCalculationOutput(
                toolType = ToolType.FACADE_STONE,
                highlightLabelFa = "متراژ خرید سنگ / سرامیک نما",
                highlightLabelEn = "Facade Stone / Tile Purchase Area",
                highlightValue = purchaseArea,
                highlightUnitFa = "مترمربع",
                highlightUnitEn = "m²",
                metrics = listOf(
                    SpecialtyMetricOutput("مساحت خالص نما", "Net Facade Area", netArea, "مترمربع", "m²"),
                    SpecialtyMetricOutput("تعداد اسکوپ و بست نما", "Facade Anchors / Scoops", anchors, "عدد", "pcs", isInteger = true),
                    SpecialtyMetricOutput("دوغاب / ملات پشت سنگ", "Backing Mortar", mortarVol, "مترمکعب", "m³")
                ),
                estimatedCost = unitPrice?.let { purchaseArea * it },
                formulaNote = "Purchase = (Gross - Openings) × (1 + Waste%)",
                inputSummary = "${NumberFormatter.formatDecimal(netArea)} m² | +${waste.toInt()}%",
                resultSummary = "${NumberFormatter.formatDecimal(purchaseArea)} m² | ${anchors.toInt()} اسکوپ",
                transferHint = SpecialtyTransferHint(
                    category = CostCategoryType.FACADE_ENVELOPE,
                    quantity = purchaseArea,
                    unit = IranMeasurementUnit.SQ_METER,
                    materialUnitPrice = unitPrice ?: 0.0
                )
            )
        )
    }

    private fun calcWaterproofingIsogam(
        inputs: Map<String, Double?>,
        unitPrice: Double?,
        errors: MutableMap<String, ValidationErrorCode>
    ): CalculationResult<SpecialtyCalculationOutput> {
        requirePositive(inputs, listOf("area", "rollCoverage"), errors)
        requireNonNegative(inputs, listOf("parapetPerimeter", "turnUpCm"), errors)
        requirePercent(inputs, listOf("overlapWaste"), errors)
        if (errors.isNotEmpty()) return CalculationResult.Error(errors)

        val base = inputs["area"]!!
        val parapetArea = inputs["parapetPerimeter"]!! * (inputs["turnUpCm"]!! / 100.0)
        val totalSurface = base + parapetArea
        val grossArea = totalSurface * (1.0 + inputs["overlapWaste"]!! / 100.0)
        val rolls = safeCeil(grossArea / inputs["rollCoverage"]!!)
        val primerLiters = totalSurface * 0.35

        return CalculationResult.Success(
            SpecialtyCalculationOutput(
                toolType = ToolType.WATERPROOFING_ISOGAM,
                highlightLabelFa = "تعداد رول ایزوگام موردنیاز",
                highlightLabelEn = "Isogam / Membrane Rolls Needed",
                highlightValue = rolls,
                highlightUnitFa = "رول",
                highlightUnitEn = "rolls",
                highlightIsInteger = true,
                metrics = listOf(
                    SpecialtyMetricOutput("سطح خالص با ماهیچه و جانپناه", "Surface incl. Turn-up", totalSurface, "مترمربع", "m²"),
                    SpecialtyMetricOutput("متراژ کل با همپوشانی و پرت", "Gross Area w/ Overlap", grossArea, "مترمربع", "m²"),
                    SpecialtyMetricOutput("پرایمر / قیر زیرکار تخمینی", "Est. Primer Consumption", primerLiters, "لیتر", "L")
                ),
                estimatedCost = unitPrice?.let { grossArea * it },
                formulaNote = "Rolls = ceil((Area + Perimeter×TurnUp) × (1+Overlap%) / RollSize)",
                inputSummary = "${NumberFormatter.formatDecimal(totalSurface)} m²",
                resultSummary = "${rolls.toInt()} رول (${NumberFormatter.formatDecimal(grossArea)} m²)",
                transferHint = SpecialtyTransferHint(
                    category = CostCategoryType.FACADE_ENVELOPE,
                    quantity = grossArea,
                    unit = IranMeasurementUnit.SQ_METER,
                    materialUnitPrice = unitPrice ?: 0.0
                )
            )
        )
    }

    private fun calcPipesFittings(
        inputs: Map<String, Double?>,
        unitPrice: Double?,
        errors: MutableMap<String, ValidationErrorCode>
    ): CalculationResult<SpecialtyCalculationOutput> {
        requirePositive(inputs, listOf("pipeRunM", "stockPipeM"), errors)
        requireNonNegative(inputs, listOf("fittingsPer10m"), errors)
        requirePercent(inputs, listOf("wastePercent"), errors)
        if (errors.isNotEmpty()) return CalculationResult.Error(errors)

        val run = inputs["pipeRunM"]!!
        val stockLen = inputs["stockPipeM"]!!
        val fPer10 = inputs["fittingsPer10m"]!!
        val waste = inputs["wastePercent"]!!

        val effectiveRun = run * (1.0 + waste / 100.0)
        val sticks = safeCeil(effectiveRun / stockLen)
        val fittings = safeCeil((run / 10.0) * fPer10)

        return CalculationResult.Success(
            SpecialtyCalculationOutput(
                toolType = ToolType.PIPES_FITTINGS,
                highlightLabelFa = "تعداد شاخه لوله موردنیاز",
                highlightLabelEn = "Pipe Sticks Required",
                highlightValue = sticks,
                highlightUnitFa = "شاخه",
                highlightUnitEn = "sticks",
                highlightIsInteger = true,
                metrics = listOf(
                    SpecialtyMetricOutput("متراژ کل لوله با پرت", "Effective Pipe Length", effectiveRun, "متر", "m"),
                    SpecialtyMetricOutput("تخمین تعداد اتصالات (زانو/سه‌راه)", "Est. Fittings Count", fittings, "عدد", "pcs", isInteger = true)
                ),
                estimatedCost = unitPrice?.let { effectiveRun * it },
                formulaNote = "Sticks = ceil(Run × (1 + Waste%) / StockLength)",
                inputSummary = "${NumberFormatter.formatDecimal(run)}m | شاخه ${NumberFormatter.formatDecimal(stockLen)}m",
                resultSummary = "${sticks.toInt()} شاخه (${NumberFormatter.formatDecimal(effectiveRun)} m) + ${fittings.toInt()} اتصال",
                transferHint = SpecialtyTransferHint(
                    category = CostCategoryType.MECHANICAL,
                    quantity = effectiveRun,
                    unit = IranMeasurementUnit.LINEAR_METER,
                    materialUnitPrice = unitPrice ?: 0.0
                )
            )
        )
    }

    private fun calcElectricalWiring(
        inputs: Map<String, Double?>,
        unitPrice: Double?,
        errors: MutableMap<String, ValidationErrorCode>
    ): CalculationResult<SpecialtyCalculationOutput> {
        requirePositive(inputs, listOf("routeLengthM", "wiresPerRoute", "coilLengthM"), errors)
        requirePercent(inputs, listOf("slackPercent"), errors)
        if (errors.isNotEmpty()) return CalculationResult.Error(errors)

        val route = inputs["routeLengthM"]!!
        val cores = inputs["wiresPerRoute"]!!
        val coilLen = inputs["coilLengthM"]!!
        val slack = inputs["slackPercent"]!!

        val netWire = route * cores
        val totalWire = netWire * (1.0 + slack / 100.0)
        val coils = safeCeil(totalWire / coilLen)

        return CalculationResult.Success(
            SpecialtyCalculationOutput(
                toolType = ToolType.ELECTRICAL_WIRING,
                highlightLabelFa = "متراژ کل سیم و کابل",
                highlightLabelEn = "Total Wire / Cable Length",
                highlightValue = totalWire,
                highlightUnitFa = "متر",
                highlightUnitEn = "m",
                metrics = listOf(
                    SpecialtyMetricOutput("تعداد حلقه / کلاف", "Standard Coils Needed", coils, "حلقه", "coils", isInteger = true),
                    SpecialtyMetricOutput("متراژ خالص مسیر", "Net Wire Length", netWire, "متر", "m")
                ),
                estimatedCost = unitPrice?.let { totalWire * it },
                formulaNote = "Total = Route × Cores × (1 + Slack%)",
                inputSummary = "${NumberFormatter.formatDecimal(route)}m × ${cores.toInt()} رشته",
                resultSummary = "${NumberFormatter.formatDecimal(totalWire)} m (${coils.toInt()} حلقه)",
                transferHint = SpecialtyTransferHint(
                    category = CostCategoryType.ELECTRICAL,
                    quantity = totalWire,
                    unit = IranMeasurementUnit.LINEAR_METER,
                    materialUnitPrice = unitPrice ?: 0.0
                )
            )
        )
    }

    private fun calcDoorsWindows(
        inputs: Map<String, Double?>,
        unitPrice: Double?,
        errors: MutableMap<String, ValidationErrorCode>
    ): CalculationResult<SpecialtyCalculationOutput> {
        requireNonNegative(inputs, listOf("doorsCount", "windowsCount"), errors)
        requirePositive(inputs, listOf("doorWidthCm", "doorHeightCm", "windowWidthCm", "windowHeightCm"), errors)
        val dc = inputs["doorsCount"] ?: 0.0
        val wc = inputs["windowsCount"] ?: 0.0
        if (dc <= 0.0 && wc <= 0.0 && errors.isEmpty()) {
            errors["doorsCount"] = ValidationErrorCode.AT_LEAST_ONE_MATERIAL
        }
        if (errors.isNotEmpty()) return CalculationResult.Error(errors)

        val doorAreaOne = (inputs["doorWidthCm"]!! / 100.0) * (inputs["doorHeightCm"]!! / 100.0)
        val winAreaOne = (inputs["windowWidthCm"]!! / 100.0) * (inputs["windowHeightCm"]!! / 100.0)
        val doorsArea = dc * doorAreaOne
        val windowsArea = wc * winAreaOne
        val totalArea = doorsArea + windowsArea
        val totalCount = dc + wc
        val framePerimeter = dc * 2.0 * ((inputs["doorWidthCm"]!! + inputs["doorHeightCm"]!!) / 100.0) +
            wc * 2.0 * ((inputs["windowWidthCm"]!! + inputs["windowHeightCm"]!!) / 100.0)

        return CalculationResult.Success(
            SpecialtyCalculationOutput(
                toolType = ToolType.DOORS_WINDOWS,
                highlightLabelFa = "مساحت کل بازشوها (در و پنجره)",
                highlightLabelEn = "Total Doors & Windows Area",
                highlightValue = totalArea,
                highlightUnitFa = "مترمربع",
                highlightUnitEn = "m²",
                metrics = listOf(
                    SpecialtyMetricOutput("تعداد کل در و پنجره", "Total Units", totalCount, "عدد", "pcs", isInteger = true),
                    SpecialtyMetricOutput("مساحت کل درها", "Total Doors Area", doorsArea, "مترمربع", "m²"),
                    SpecialtyMetricOutput("مساحت کل پنجره‌ها", "Total Windows Area", windowsArea, "مترمربع", "m²"),
                    SpecialtyMetricOutput("مجموع محیط فریم و قاب", "Total Frame Perimeter", framePerimeter, "متر", "m")
                ),
                estimatedCost = unitPrice?.let { totalArea * it },
                formulaNote = "Area = (Doors × W_d × H_d) + (Windows × W_w × H_w)",
                inputSummary = "${dc.toInt()} در | ${wc.toInt()} پنجره",
                resultSummary = "${NumberFormatter.formatDecimal(totalArea)} m² (${totalCount.toInt()} عدد)",
                transferHint = SpecialtyTransferHint(
                    category = CostCategoryType.FACADE_ENVELOPE,
                    quantity = totalArea,
                    unit = IranMeasurementUnit.SQ_METER,
                    materialUnitPrice = unitPrice ?: 0.0
                )
            )
        )
    }

    private fun calcRoofCeiling(
        inputs: Map<String, Double?>,
        unitPrice: Double?,
        errors: MutableMap<String, ValidationErrorCode>
    ): CalculationResult<SpecialtyCalculationOutput> {
        requirePositive(inputs, listOf("length", "width", "joistSpacingCm", "unitCoverageSqm"), errors)
        requirePercent(inputs, listOf("wastePercent"), errors)
        if (errors.isNotEmpty()) return CalculationResult.Error(errors)

        val l = inputs["length"]!!
        val w = inputs["width"]!!
        val spacing = inputs["joistSpacingCm"]!!
        val cov = inputs["unitCoverageSqm"]!!
        val waste = inputs["wastePercent"]!!

        val area = l * w
        val joistRows = floor((l * 100.0) / spacing + EPSILON).toInt() + 1
        val joistTotalLen = joistRows * w
        val coverUnits = safeCeil((area * (1.0 + waste / 100.0)) / cov)

        return CalculationResult.Success(
            SpecialtyCalculationOutput(
                toolType = ToolType.ROOF_CEILING,
                highlightLabelFa = "مساحت سقف و پوشش",
                highlightLabelEn = "Total Roof / Ceiling Area",
                highlightValue = area,
                highlightUnitFa = "مترمربع",
                highlightUnitEn = "m²",
                metrics = listOf(
                    SpecialtyMetricOutput("تعداد ردیف تیرچه / پروفیل", "Joist / Runner Count", joistRows.toDouble(), "ردیف", "rows", isInteger = true),
                    SpecialtyMetricOutput("متراژ طول کل تیرچه / سازه", "Total Joist Linear Length", joistTotalLen, "متر", "m"),
                    SpecialtyMetricOutput("تعداد یونولیت / بلوک / پانل", "Blocks / Panels Needed", coverUnits, "عدد", "pcs", isInteger = true)
                ),
                estimatedCost = unitPrice?.let { area * it },
                formulaNote = "Joists = floor(L_cm / Spacing) + 1",
                inputSummary = "${NumberFormatter.formatDecimal(l)}×${NumberFormatter.formatDecimal(w)}m",
                resultSummary = "${NumberFormatter.formatDecimal(area)} m² | ${coverUnits.toInt()} بلوک/پانل",
                transferHint = SpecialtyTransferHint(
                    category = CostCategoryType.STRUCTURAL_FRAMEWORK,
                    quantity = area,
                    unit = IranMeasurementUnit.SQ_METER,
                    materialUnitPrice = unitPrice ?: 0.0
                )
            )
        )
    }

    private fun calcStairs(
        inputs: Map<String, Double?>,
        unitPrice: Double?,
        errors: MutableMap<String, ValidationErrorCode>
    ): CalculationResult<SpecialtyCalculationOutput> {
        requirePositive(inputs, listOf("floorHeightCm", "targetRiserCm", "treadCm", "stairWidthCm", "waistCm"), errors)
        if (errors.isNotEmpty()) return CalculationResult.Error(errors)

        val totalH = inputs["floorHeightCm"]!!
        val targetRiser = inputs["targetRiserCm"]!!
        val treadM = inputs["treadCm"]!! / 100.0
        val widthM = inputs["stairWidthCm"]!! / 100.0
        val waistM = inputs["waistCm"]!! / 100.0

        val steps = (totalH / targetRiser).roundToInt().coerceAtLeast(1)
        val actualRiserCm = totalH / steps
        val actualRiserM = actualRiserCm / 100.0
        val runM = (steps - 1).coerceAtLeast(1) * treadM
        val riseM = totalH / 100.0
        val slopeM = hypot(runM, riseM)
        val waistVol = slopeM * widthM * waistM
        val stepsVol = steps * (0.5 * actualRiserM * treadM * widthM)
        val totalConcrete = waistVol + stepsVol
        val stoneArea = steps * (treadM + actualRiserM) * widthM

        return CalculationResult.Success(
            SpecialtyCalculationOutput(
                toolType = ToolType.STAIRS,
                highlightLabelFa = "تعداد پله‌ها",
                highlightLabelEn = "Number of Steps",
                highlightValue = steps.toDouble(),
                highlightUnitFa = "پله",
                highlightUnitEn = "steps",
                highlightIsInteger = true,
                metrics = listOf(
                    SpecialtyMetricOutput("ارتفاع واقعی هر خیز پله", "Actual Riser Height", actualRiserCm, "سانتی‌متر", "cm"),
                    SpecialtyMetricOutput("طول افقی راه‌پله", "Horizontal Stair Run", runM, "متر", "m"),
                    SpecialtyMetricOutput("طول مایل شیب پله", "Slope Length", slopeM, "متر", "m"),
                    SpecialtyMetricOutput("حجم بتن راه‌پله", "Stair Concrete Volume", totalConcrete, "مترمکعب", "m³"),
                    SpecialtyMetricOutput("سنگ پله و زیرپله", "Tread & Riser Stone Area", stoneArea, "مترمربع", "m²")
                ),
                estimatedCost = unitPrice?.let { steps * it },
                formulaNote = "Steps = round(H / Riser), 2×R + T ≈ 60–64 cm",
                inputSummary = "ارتفاع ${totalH.toInt()}cm | کف ${inputs["treadCm"]!!.toInt()}cm",
                resultSummary = "$steps پله (${NumberFormatter.formatDecimal(actualRiserCm)} cm) | ${NumberFormatter.formatDecimal(totalConcrete)} m³ بتن",
                transferHint = SpecialtyTransferHint(
                    category = CostCategoryType.STRUCTURAL_FRAMEWORK,
                    quantity = totalConcrete,
                    unit = IranMeasurementUnit.CUBIC_METER,
                    materialUnitPrice = unitPrice ?: 0.0
                )
            )
        )
    }

    private fun calcWallPartitioning(
        inputs: Map<String, Double?>,
        unitPrice: Double?,
        errors: MutableMap<String, ValidationErrorCode>
    ): CalculationResult<SpecialtyCalculationOutput> {
        requirePositive(inputs, listOf("wallLength", "wallHeight", "unitsPerSqm", "postSpacingM"), errors)
        requireNonNegative(inputs, listOf("openingsArea"), errors)
        requirePercent(inputs, listOf("wastePercent"), errors)

        val l = inputs["wallLength"]
        val h = inputs["wallHeight"]
        val open = inputs["openingsArea"]
        if (l != null && h != null && open != null && open >= l * h) {
            errors["openingsArea"] = ValidationErrorCode.OPENING_EXCEEDS_WALL
        }
        if (errors.isNotEmpty()) return CalculationResult.Error(errors)

        val netArea = (l!! * h!!) - open!!
        val waste = inputs["wastePercent"]!!
        val unitsNeeded = safeCeil(netArea * inputs["unitsPerSqm"]!! * (1.0 + waste / 100.0))
        val postsCount = safeCeil(l / inputs["postSpacingM"]!!) + 1.0
        val wallPostLinearM = postsCount * h

        return CalculationResult.Success(
            SpecialtyCalculationOutput(
                toolType = ToolType.WALL_PARTITIONING,
                highlightLabelFa = "متراژ خالص دیوار و تیغه",
                highlightLabelEn = "Net Partition Area",
                highlightValue = netArea,
                highlightUnitFa = "مترمربع",
                highlightUnitEn = "m²",
                metrics = listOf(
                    SpecialtyMetricOutput("تعداد بلوک / پانل تیغه", "Blocks / Drywall Units", unitsNeeded, "عدد", "pcs", isInteger = true),
                    SpecialtyMetricOutput("متراژ طول وال‌پست / ناودانی", "Wall-Post Linear Length", wallPostLinearM, "متر", "m")
                ),
                estimatedCost = unitPrice?.let { netArea * it },
                formulaNote = "NetArea = (L × H) - Openings",
                inputSummary = "${NumberFormatter.formatDecimal(l)}×${NumberFormatter.formatDecimal(h)}m",
                resultSummary = "${NumberFormatter.formatDecimal(netArea)} m² | ${unitsNeeded.toInt()} بلوک",
                transferHint = SpecialtyTransferHint(
                    category = CostCategoryType.MASONRY_ROUGH,
                    quantity = netArea,
                    unit = IranMeasurementUnit.SQ_METER,
                    materialUnitPrice = unitPrice ?: 0.0
                )
            )
        )
    }

    private fun calcLaborWage(
        inputs: Map<String, Double?>,
        errors: MutableMap<String, ValidationErrorCode>
    ): CalculationResult<SpecialtyCalculationOutput> {
        requirePositive(inputs, listOf("workersCount", "workingDays", "dailyWage"), errors)
        requirePercent(inputs, listOf("overtimePercent", "insurancePercent"), errors, maxPercent = 200.0)
        if (errors.isNotEmpty()) return CalculationResult.Error(errors)

        val workers = inputs["workersCount"]!!
        val days = inputs["workingDays"]!!
        val daily = inputs["dailyWage"]!!
        val otPct = inputs["overtimePercent"]!!
        val insPct = inputs["insurancePercent"]!!

        val personDays = workers * days
        val baseCost = personDays * daily
        val extraAmount = baseCost * ((otPct + insPct) / 100.0)
        val totalLabor = baseCost + extraAmount

        return CalculationResult.Success(
            SpecialtyCalculationOutput(
                toolType = ToolType.LABOR_WAGE,
                highlightLabelFa = "جمع کل دستمزد نیروی انسانی",
                highlightLabelEn = "Total Workforce Labor Cost",
                highlightValue = totalLabor,
                highlightUnitFa = "",
                highlightUnitEn = "",
                highlightIsCurrency = true,
                metrics = listOf(
                    SpecialtyMetricOutput("مجموع نفر-روز کاری", "Total Person-Days", personDays, "نفر-روز", "person-days"),
                    SpecialtyMetricOutput("دستمزد پایه تیم", "Base Crew Wage", baseCost, "", "", isInteger = false),
                    SpecialtyMetricOutput("اضافه‌کاری و بیمه", "Overtime & Insurance", extraAmount, "", "", isInteger = false)
                ),
                estimatedCost = totalLabor,
                formulaNote = "Total = Workers × Days × DailyWage × (1 + OT% + Ins%)",
                inputSummary = "${workers.toInt()} نفر × ${days.toInt()} روز",
                resultSummary = "${NumberFormatter.formatCurrency(totalLabor)}",
                transferHint = SpecialtyTransferHint(
                    category = CostCategoryType.LABOR_WORKFORCE,
                    quantity = personDays,
                    unit = IranMeasurementUnit.PERSON_DAY,
                    materialUnitPrice = 0.0
                )
            )
        )
    }

    private fun calcTransportMachinery(
        inputs: Map<String, Double?>,
        errors: MutableMap<String, ValidationErrorCode>
    ): CalculationResult<SpecialtyCalculationOutput> {
        requireNonNegative(inputs, listOf("machineryHours", "machineryRate", "tripsCount", "tripRate", "extraLoading"), errors)
        val mh = inputs["machineryHours"] ?: 0.0
        val tr = inputs["tripsCount"] ?: 0.0
        val ex = inputs["extraLoading"] ?: 0.0
        if (mh <= 0.0 && tr <= 0.0 && ex <= 0.0 && errors.isEmpty()) {
            errors["machineryHours"] = ValidationErrorCode.AT_LEAST_ONE_MATERIAL
        }
        if (errors.isNotEmpty()) return CalculationResult.Error(errors)

        val machineryCost = mh * inputs["machineryRate"]!!
        val freightCost = tr * inputs["tripRate"]!!
        val total = machineryCost + freightCost + ex

        return CalculationResult.Success(
            SpecialtyCalculationOutput(
                toolType = ToolType.TRANSPORT_MACHINERY,
                highlightLabelFa = "جمع کل ماشین‌آلات و حمل‌ونقل",
                highlightLabelEn = "Total Machinery & Transport Cost",
                highlightValue = total,
                highlightUnitFa = "",
                highlightUnitEn = "",
                highlightIsCurrency = true,
                metrics = listOf(
                    SpecialtyMetricOutput("هزینه کارکرد ماشین‌آلات", "Machinery Subtotal", machineryCost, "", ""),
                    SpecialtyMetricOutput("هزینه کرایه حمل‌ونقل", "Freight Subtotal", freightCost, "", ""),
                    SpecialtyMetricOutput("بارگیری و سوخت جانبی", "Loading & Fuel Extra", ex, "", "")
                ),
                estimatedCost = total,
                formulaNote = "Total = (Hours × Rate) + (Trips × Freight) + Loading",
                inputSummary = "${mh.toInt()} ساعت/روز | ${tr.toInt()} سرویس",
                resultSummary = "${NumberFormatter.formatCurrency(total)}",
                transferHint = SpecialtyTransferHint(
                    category = CostCategoryType.MACHINERY_TRANSPORT,
                    quantity = 1.0,
                    unit = IranMeasurementUnit.PROJECT,
                    materialUnitPrice = total
                )
            )
        )
    }

    private fun calcMaterialWaste(
        inputs: Map<String, Double?>,
        unitPrice: Double?,
        errors: MutableMap<String, ValidationErrorCode>
    ): CalculationResult<SpecialtyCalculationOutput> {
        requirePositive(inputs, listOf("netQuantity"), errors)
        requirePercent(inputs, listOf("wastePercent"), errors)
        if (errors.isNotEmpty()) return CalculationResult.Error(errors)

        val net = inputs["netQuantity"]!!
        val waste = inputs["wastePercent"]!!
        val wasteQty = net * (waste / 100.0)
        val gross = net + wasteQty

        return CalculationResult.Success(
            SpecialtyCalculationOutput(
                toolType = ToolType.MATERIAL_WASTE,
                highlightLabelFa = "مقدار نهایی سفارش (با پرت)",
                highlightLabelEn = "Gross Order Qty (incl. Waste)",
                highlightValue = gross,
                highlightUnitFa = "واحد",
                highlightUnitEn = "units",
                metrics = listOf(
                    SpecialtyMetricOutput("مقدار خالص محاسبه‌شده", "Net Base Quantity", net, "واحد", "units"),
                    SpecialtyMetricOutput("مقدار پرت مصالح", "Waste Quantity", wasteQty, "واحد", "units")
                ),
                estimatedCost = unitPrice?.let { gross * it },
                formulaNote = "Gross = Net × (1 + Waste%)",
                inputSummary = "${NumberFormatter.formatDecimal(net)} | +${waste.toInt()}%",
                resultSummary = "${NumberFormatter.formatDecimal(gross)} (پرت: ${NumberFormatter.formatDecimal(wasteQty)})",
                transferHint = SpecialtyTransferHint(
                    category = CostCategoryType.MASONRY_ROUGH,
                    quantity = gross,
                    unit = IranMeasurementUnit.PIECE,
                    materialUnitPrice = unitPrice ?: 0.0
                )
            )
        )
    }

    private fun calcPermitsOverhead(
        inputs: Map<String, Double?>,
        errors: MutableMap<String, ValidationErrorCode>
    ): CalculationResult<SpecialtyCalculationOutput> {
        requirePositive(inputs, listOf("builtUpArea"), errors)
        requireNonNegative(inputs, listOf("permitRatePerSqm", "engineeringFees", "utilityFees", "insuranceAdmin"), errors)
        if (errors.isNotEmpty()) return CalculationResult.Error(errors)

        val area = inputs["builtUpArea"]!!
        val permitRate = inputs["permitRatePerSqm"]!!
        val eng = inputs["engineeringFees"]!!
        val util = inputs["utilityFees"]!!
        val ins = inputs["insuranceAdmin"]!!

        val municipalSubtotal = area * permitRate
        val totalLegal = municipalSubtotal + eng + util + ins

        return CalculationResult.Success(
            SpecialtyCalculationOutput(
                toolType = ToolType.PERMITS_OVERHEAD,
                highlightLabelFa = "جمع کل مجوزها و هزینه‌های جانبی",
                highlightLabelEn = "Total Permits & Legal Expenses",
                highlightValue = totalLegal,
                highlightUnitFa = "",
                highlightUnitEn = "",
                highlightIsCurrency = true,
                metrics = listOf(
                    SpecialtyMetricOutput("عوارض جواز و تراکم شهرداری", "Municipal Permit Subtotal", municipalSubtotal, "", ""),
                    SpecialtyMetricOutput("مهندسی، انشعابات و بیمه", "Engineering, Utilities & Insurance", eng + util + ins, "", "")
                ),
                estimatedCost = totalLegal,
                formulaNote = "Total = (Area × PermitRate) + Engineering + Utilities + Insurance",
                inputSummary = "${NumberFormatter.formatDecimal(area)} m²",
                resultSummary = "${NumberFormatter.formatCurrency(totalLegal)}",
                transferHint = SpecialtyTransferHint(
                    category = CostCategoryType.LEGAL_ADMIN,
                    quantity = 1.0,
                    unit = IranMeasurementUnit.PROJECT,
                    materialUnitPrice = totalLegal
                )
            )
        )
    }

    private fun calcContingencyRisk(
        inputs: Map<String, Double?>,
        errors: MutableMap<String, ValidationErrorCode>
    ): CalculationResult<SpecialtyCalculationOutput> {
        requirePositive(inputs, listOf("baseBudget"), errors)
        requirePercent(inputs, listOf("contingencyPercent", "inflationRiskPercent"), errors, maxPercent = 300.0)
        if (errors.isNotEmpty()) return CalculationResult.Error(errors)

        val base = inputs["baseBudget"]!!
        val contPct = inputs["contingencyPercent"]!!
        val infPct = inputs["inflationRiskPercent"]!!

        val contAmount = base * (contPct / 100.0)
        val infAmount = base * (infPct / 100.0)
        val totalReserve = contAmount + infAmount
        val riskAdjustedTotal = base + totalReserve

        return CalculationResult.Success(
            SpecialtyCalculationOutput(
                toolType = ToolType.CONTINGENCY_RISK,
                highlightLabelFa = "بودجه کل با احتساب ریسک و ذخیره",
                highlightLabelEn = "Risk-Adjusted Total Budget",
                highlightValue = riskAdjustedTotal,
                highlightUnitFa = "",
                highlightUnitEn = "",
                highlightIsCurrency = true,
                metrics = listOf(
                    SpecialtyMetricOutput("ذخیره پیش‌بینی‌نشده (Contingency)", "Unforeseen Contingency", contAmount, "", ""),
                    SpecialtyMetricOutput("ذخیره ریسک تورم و تعدیل", "Inflation / Escalation Buffer", infAmount, "", ""),
                    SpecialtyMetricOutput("مجموع ذخیره احتیاطی", "Total Risk Reserve", totalReserve, "", "")
                ),
                estimatedCost = totalReserve,
                formulaNote = "Adjusted = Base × (1 + Contingency% + Risk%)",
                inputSummary = "${NumberFormatter.formatCurrency(base)} | +${(contPct + infPct).toInt()}%",
                resultSummary = "${NumberFormatter.formatCurrency(riskAdjustedTotal)}",
                transferHint = SpecialtyTransferHint(
                    category = CostCategoryType.INDIRECT_OVERHEAD,
                    quantity = 1.0,
                    unit = IranMeasurementUnit.PROJECT,
                    materialUnitPrice = totalReserve
                )
            )
        )
    }
}
