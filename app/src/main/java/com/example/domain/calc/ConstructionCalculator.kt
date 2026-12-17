package com.example.domain.calc

import com.example.localization.MeasurementUnitSystem
import kotlin.math.PI
import kotlin.math.ceil

enum class ValidationErrorCode {
    REQUIRED_POSITIVE,
    NON_NEGATIVE,
    INVALID_NUMBER,
    WASTE_RANGE,
    ZERO_TILE_AREA,
    ZERO_COVERAGE,
    OPENING_EXCEEDS_WALL,
    AT_LEAST_ONE_MATERIAL
}

sealed class CalculationResult<out T> {
    data class Success<T>(val data: T) : CalculationResult<T>()
    data class Error(val fieldErrors: Map<String, ValidationErrorCode>) : CalculationResult<Nothing>()
}

// 1. Tile & Ceramic
data class TileCalculationOutput(
    val totalFloorArea: Double,
    val netTilesCount: Int,
    val extraWasteTiles: Int,
    val finalPurchaseQuantity: Int,
    val estimatedCost: Double? = null
)

// 2. Paint
data class PaintCalculationOutput(
    val grossWallArea: Double,
    val deductedOpeningArea: Double,
    val totalPaintableArea: Double,
    val requiredPaintVolume: Double,
    val recommendedPurchaseQuantity: Double,
    val estimatedCost: Double? = null
)

// 3. Concrete
data class ConcreteCalculationOutput(
    val netVolume: Double,
    val safetyMarginVolume: Double,
    val totalVolume: Double,
    val estimatedCementBags: Int,
    val estimatedCost: Double? = null
)

// 4. Flooring & Parquet
data class FlooringCalculationOutput(
    val requiredArea: Double,
    val areaWithWaste: Double,
    val numberOfPackages: Int,
    val totalPackageCoverage: Double,
    val estimatedCost: Double? = null
)

// 5. Area & Dimensions
enum class GeometryShape {
    RECTANGLE,
    SQUARE,
    TRIANGLE,
    CIRCLE
}

data class AreaCalculationOutput(
    val shape: GeometryShape,
    val area: Double,
    val perimeter: Double?,
    val formulaText: String,
    val estimatedCost: Double? = null
)

// 6. Cost Estimator
data class MaterialCostInput(
    val id: Long,
    val name: String,
    val quantity: Double,
    val unitPrice: Double
)

data class CostCalculationOutput(
    val materialSubtotal: Double,
    val laborSubtotal: Double,
    val additionalSubtotal: Double,
    val totalEstimatedCost: Double
)

object ConstructionCalculator {

    const val STANDARD_DOOR_AREA_M2 = 1.89 // 0.9m x 2.1m
    const val STANDARD_WINDOW_AREA_M2 = 1.50 // 1.2m x 1.25m
    const val STANDARD_DOOR_AREA_FT2 = 20.34 // ~3ft x 6.78ft
    const val STANDARD_WINDOW_AREA_FT2 = 16.15 // ~4ft x 4ft
    private const val CEMENT_BAGS_PER_CUBIC_METER = 7.0
    private const val FT3_TO_M3 = 0.0283168466
    private const val EPSILON = 1e-9

    private fun safeCeil(value: Double): Double =
        if (value <= 0.0) 0.0 else ceil(value - EPSILON)

    private fun validateOptionalUnitPrice(
        unitPrice: Double?,
        errors: MutableMap<String, ValidationErrorCode>
    ) {
        if (unitPrice != null) {
            if (unitPrice.isNaN()) errors["unitPrice"] = ValidationErrorCode.INVALID_NUMBER
            else if (unitPrice < 0.0) errors["unitPrice"] = ValidationErrorCode.NON_NEGATIVE
        }
    }

    fun calculateTile(
        roomLength: Double?,
        roomWidth: Double?,
        tileLength: Double?,
        tileWidth: Double?,
        wastePercent: Double?,
        unitSystem: MeasurementUnitSystem = MeasurementUnitSystem.METRIC,
        unitPrice: Double? = null
    ): CalculationResult<TileCalculationOutput> {
        val errors = mutableMapOf<String, ValidationErrorCode>()

        if (roomLength == null) errors["roomLength"] = ValidationErrorCode.INVALID_NUMBER
        else if (roomLength <= 0.0) errors["roomLength"] = ValidationErrorCode.REQUIRED_POSITIVE

        if (roomWidth == null) errors["roomWidth"] = ValidationErrorCode.INVALID_NUMBER
        else if (roomWidth <= 0.0) errors["roomWidth"] = ValidationErrorCode.REQUIRED_POSITIVE

        if (tileLength == null) errors["tileLength"] = ValidationErrorCode.INVALID_NUMBER
        else if (tileLength <= 0.0) errors["tileLength"] = ValidationErrorCode.REQUIRED_POSITIVE

        if (tileWidth == null) errors["tileWidth"] = ValidationErrorCode.INVALID_NUMBER
        else if (tileWidth <= 0.0) errors["tileWidth"] = ValidationErrorCode.REQUIRED_POSITIVE

        if (wastePercent == null) errors["wastePercent"] = ValidationErrorCode.INVALID_NUMBER
        else if (wastePercent < 0.0 || wastePercent > 100.0) errors["wastePercent"] = ValidationErrorCode.WASTE_RANGE

        validateOptionalUnitPrice(unitPrice, errors)

        if (errors.isNotEmpty()) return CalculationResult.Error(errors)

        val rLen = roomLength!!
        val rWid = roomWidth!!
        val tLen = tileLength!!
        val tWid = tileWidth!!
        val waste = wastePercent!!

        val divisor = if (unitSystem == MeasurementUnitSystem.METRIC) 100.0 else 12.0
        val totalFloorArea = rLen * rWid
        val tileArea = (tLen / divisor) * (tWid / divisor)
        if (tileArea <= 0.0) {
            return CalculationResult.Error(mapOf("tileLength" to ValidationErrorCode.ZERO_TILE_AREA))
        }

        val exactNetTiles = totalFloorArea / tileArea
        val netTiles = safeCeil(exactNetTiles).toInt()
        val finalPurchase = if (waste == 0.0) {
            netTiles
        } else {
            safeCeil(exactNetTiles * (1.0 + waste / 100.0)).toInt()
        }
        val extraWaste = (finalPurchase - netTiles).coerceAtLeast(0)

        return CalculationResult.Success(
            TileCalculationOutput(
                totalFloorArea = totalFloorArea,
                netTilesCount = netTiles,
                extraWasteTiles = extraWaste,
                finalPurchaseQuantity = finalPurchase,
                estimatedCost = unitPrice?.let { finalPurchase * it }
            )
        )
    }

    fun calculatePaint(
        wallLength: Double?,
        wallHeight: Double?,
        numberOfWalls: Int?,
        doorsCount: Int?,
        windowsCount: Int?,
        numberOfCoats: Int?,
        coveragePerUnit: Double?,
        unitSystem: MeasurementUnitSystem = MeasurementUnitSystem.METRIC,
        unitPrice: Double? = null
    ): CalculationResult<PaintCalculationOutput> {
        val errors = mutableMapOf<String, ValidationErrorCode>()

        if (wallLength == null) errors["wallLength"] = ValidationErrorCode.INVALID_NUMBER
        else if (wallLength <= 0.0) errors["wallLength"] = ValidationErrorCode.REQUIRED_POSITIVE

        if (wallHeight == null) errors["wallHeight"] = ValidationErrorCode.INVALID_NUMBER
        else if (wallHeight <= 0.0) errors["wallHeight"] = ValidationErrorCode.REQUIRED_POSITIVE

        if (numberOfWalls == null) errors["numberOfWalls"] = ValidationErrorCode.INVALID_NUMBER
        else if (numberOfWalls <= 0) errors["numberOfWalls"] = ValidationErrorCode.REQUIRED_POSITIVE

        if (doorsCount == null) errors["doorsCount"] = ValidationErrorCode.INVALID_NUMBER
        else if (doorsCount < 0) errors["doorsCount"] = ValidationErrorCode.NON_NEGATIVE

        if (windowsCount == null) errors["windowsCount"] = ValidationErrorCode.INVALID_NUMBER
        else if (windowsCount < 0) errors["windowsCount"] = ValidationErrorCode.NON_NEGATIVE

        if (numberOfCoats == null) errors["numberOfCoats"] = ValidationErrorCode.INVALID_NUMBER
        else if (numberOfCoats <= 0) errors["numberOfCoats"] = ValidationErrorCode.REQUIRED_POSITIVE

        if (coveragePerUnit == null) errors["coverage"] = ValidationErrorCode.INVALID_NUMBER
        else if (coveragePerUnit <= 0.0) errors["coverage"] = ValidationErrorCode.ZERO_COVERAGE

        validateOptionalUnitPrice(unitPrice, errors)

        if (errors.isNotEmpty()) return CalculationResult.Error(errors)

        val grossWallArea = wallLength!! * wallHeight!! * numberOfWalls!!
        val doorArea = if (unitSystem == MeasurementUnitSystem.METRIC) STANDARD_DOOR_AREA_M2 else STANDARD_DOOR_AREA_FT2
        val windowArea = if (unitSystem == MeasurementUnitSystem.METRIC) STANDARD_WINDOW_AREA_M2 else STANDARD_WINDOW_AREA_FT2
        val deductedArea = (doorsCount!! * doorArea) + (windowsCount!! * windowArea)
        val paintableArea = grossWallArea - deductedArea

        if (paintableArea <= 0.0) {
            return CalculationResult.Error(mapOf("doorsCount" to ValidationErrorCode.OPENING_EXCEEDS_WALL))
        }

        val requiredVolume = (paintableArea * numberOfCoats!!) / coveragePerUnit!!
        // Round up to nearest 0.5 unit for practical container purchase
        val recommendedPurchase = safeCeil(requiredVolume * 2.0) / 2.0

        return CalculationResult.Success(
            PaintCalculationOutput(
                grossWallArea = grossWallArea,
                deductedOpeningArea = deductedArea,
                totalPaintableArea = paintableArea,
                requiredPaintVolume = requiredVolume,
                recommendedPurchaseQuantity = recommendedPurchase,
                estimatedCost = unitPrice?.let { recommendedPurchase * it }
            )
        )
    }

    fun calculateConcrete(
        length: Double?,
        width: Double?,
        thicknessSmallUnit: Double?,
        safetyMarginPercent: Double?,
        unitSystem: MeasurementUnitSystem = MeasurementUnitSystem.METRIC,
        unitPrice: Double? = null
    ): CalculationResult<ConcreteCalculationOutput> {
        val errors = mutableMapOf<String, ValidationErrorCode>()

        if (length == null) errors["length"] = ValidationErrorCode.INVALID_NUMBER
        else if (length <= 0.0) errors["length"] = ValidationErrorCode.REQUIRED_POSITIVE

        if (width == null) errors["width"] = ValidationErrorCode.INVALID_NUMBER
        else if (width <= 0.0) errors["width"] = ValidationErrorCode.REQUIRED_POSITIVE

        if (thicknessSmallUnit == null) errors["thickness"] = ValidationErrorCode.INVALID_NUMBER
        else if (thicknessSmallUnit <= 0.0) errors["thickness"] = ValidationErrorCode.REQUIRED_POSITIVE

        if (safetyMarginPercent == null) errors["safetyMargin"] = ValidationErrorCode.INVALID_NUMBER
        else if (safetyMarginPercent < 0.0 || safetyMarginPercent > 100.0) {
            errors["safetyMargin"] = ValidationErrorCode.WASTE_RANGE
        }

        validateOptionalUnitPrice(unitPrice, errors)

        if (errors.isNotEmpty()) return CalculationResult.Error(errors)

        val divisor = if (unitSystem == MeasurementUnitSystem.METRIC) 100.0 else 12.0
        val thicknessMainUnit = thicknessSmallUnit!! / divisor
        val netVolume = length!! * width!! * thicknessMainUnit
        val marginVolume = netVolume * (safetyMarginPercent!! / 100.0)
        val totalVolume = netVolume + marginVolume

        val totalVolumeM3 = if (unitSystem == MeasurementUnitSystem.METRIC) {
            totalVolume
        } else {
            totalVolume * FT3_TO_M3
        }
        val estimatedCementBags = safeCeil(totalVolumeM3 * CEMENT_BAGS_PER_CUBIC_METER).toInt()

        return CalculationResult.Success(
            ConcreteCalculationOutput(
                netVolume = netVolume,
                safetyMarginVolume = marginVolume,
                totalVolume = totalVolume,
                estimatedCementBags = estimatedCementBags,
                estimatedCost = unitPrice?.let { totalVolume * it }
            )
        )
    }

    fun calculateFlooring(
        roomLength: Double?,
        roomWidth: Double?,
        packageCoverage: Double?,
        wastePercent: Double?,
        unitPrice: Double? = null
    ): CalculationResult<FlooringCalculationOutput> {
        val errors = mutableMapOf<String, ValidationErrorCode>()

        if (roomLength == null) errors["roomLength"] = ValidationErrorCode.INVALID_NUMBER
        else if (roomLength <= 0.0) errors["roomLength"] = ValidationErrorCode.REQUIRED_POSITIVE

        if (roomWidth == null) errors["roomWidth"] = ValidationErrorCode.INVALID_NUMBER
        else if (roomWidth <= 0.0) errors["roomWidth"] = ValidationErrorCode.REQUIRED_POSITIVE

        if (packageCoverage == null) errors["packageCoverage"] = ValidationErrorCode.INVALID_NUMBER
        else if (packageCoverage <= 0.0) errors["packageCoverage"] = ValidationErrorCode.ZERO_COVERAGE

        if (wastePercent == null) errors["wastePercent"] = ValidationErrorCode.INVALID_NUMBER
        else if (wastePercent < 0.0 || wastePercent > 100.0) errors["wastePercent"] = ValidationErrorCode.WASTE_RANGE

        validateOptionalUnitPrice(unitPrice, errors)

        if (errors.isNotEmpty()) return CalculationResult.Error(errors)

        val netArea = roomLength!! * roomWidth!!
        val areaWithWaste = netArea * (1.0 + wastePercent!! / 100.0)
        val packagesNeeded = safeCeil(areaWithWaste / packageCoverage!!).toInt()
        val totalCoverage = packagesNeeded * packageCoverage

        return CalculationResult.Success(
            FlooringCalculationOutput(
                requiredArea = netArea,
                areaWithWaste = areaWithWaste,
                numberOfPackages = packagesNeeded,
                totalPackageCoverage = totalCoverage,
                estimatedCost = unitPrice?.let { packagesNeeded * it }
            )
        )
    }

    fun calculateArea(
        shape: GeometryShape,
        dim1: Double?,
        dim2: Double? = null,
        unitPrice: Double? = null
    ): CalculationResult<AreaCalculationOutput> {
        val errors = mutableMapOf<String, ValidationErrorCode>()

        if (dim1 == null) errors["dim1"] = ValidationErrorCode.INVALID_NUMBER
        else if (dim1 <= 0.0) errors["dim1"] = ValidationErrorCode.REQUIRED_POSITIVE

        if (shape == GeometryShape.RECTANGLE || shape == GeometryShape.TRIANGLE) {
            if (dim2 == null) errors["dim2"] = ValidationErrorCode.INVALID_NUMBER
            else if (dim2 <= 0.0) errors["dim2"] = ValidationErrorCode.REQUIRED_POSITIVE
        }

        validateOptionalUnitPrice(unitPrice, errors)

        if (errors.isNotEmpty()) return CalculationResult.Error(errors)

        val d1 = dim1!!
        val d2 = dim2 ?: 0.0

        return when (shape) {
            GeometryShape.RECTANGLE -> {
                val area = d1 * d2
                CalculationResult.Success(
                    AreaCalculationOutput(
                        shape = shape,
                        area = area,
                        perimeter = 2.0 * (d1 + d2),
                        formulaText = "A = L × W   |   P = 2 × (L + W)",
                        estimatedCost = unitPrice?.let { area * it }
                    )
                )
            }
            GeometryShape.SQUARE -> {
                val area = d1 * d1
                CalculationResult.Success(
                    AreaCalculationOutput(
                        shape = shape,
                        area = area,
                        perimeter = 4.0 * d1,
                        formulaText = "A = a²   |   P = 4 × a",
                        estimatedCost = unitPrice?.let { area * it }
                    )
                )
            }
            GeometryShape.TRIANGLE -> {
                val area = 0.5 * d1 * d2
                CalculationResult.Success(
                    AreaCalculationOutput(
                        shape = shape,
                        area = area,
                        perimeter = null,
                        formulaText = "A = (b × h) / 2",
                        estimatedCost = unitPrice?.let { area * it }
                    )
                )
            }
            GeometryShape.CIRCLE -> {
                val area = PI * d1 * d1
                CalculationResult.Success(
                    AreaCalculationOutput(
                        shape = shape,
                        area = area,
                        perimeter = 2.0 * PI * d1,
                        formulaText = "A = π × r²   |   C = 2 × π × r",
                        estimatedCost = unitPrice?.let { area * it }
                    )
                )
            }
        }
    }

    fun calculateCost(
        materials: List<MaterialCostInput>,
        laborCost: Double?,
        additionalExpenses: Double?
    ): CalculationResult<CostCalculationOutput> {
        val errors = mutableMapOf<String, ValidationErrorCode>()

        if (materials.isEmpty()) {
            errors["materials"] = ValidationErrorCode.AT_LEAST_ONE_MATERIAL
        } else {
            materials.forEachIndexed { index, item ->
                if (item.quantity < 0.0) {
                    errors["qty_$index"] = ValidationErrorCode.NON_NEGATIVE
                }
                if (item.unitPrice < 0.0) {
                    errors["price_$index"] = ValidationErrorCode.NON_NEGATIVE
                }
            }
        }

        if (laborCost == null) errors["labor"] = ValidationErrorCode.INVALID_NUMBER
        else if (laborCost < 0.0) errors["labor"] = ValidationErrorCode.NON_NEGATIVE

        if (additionalExpenses == null) errors["additional"] = ValidationErrorCode.INVALID_NUMBER
        else if (additionalExpenses < 0.0) errors["additional"] = ValidationErrorCode.NON_NEGATIVE

        if (errors.isNotEmpty()) return CalculationResult.Error(errors)

        val materialSubtotal = materials.sumOf { it.quantity * it.unitPrice }
        val labor = laborCost!!
        val additional = additionalExpenses!!
        val total = materialSubtotal + labor + additional

        return CalculationResult.Success(
            CostCalculationOutput(
                materialSubtotal = materialSubtotal,
                laborSubtotal = labor,
                additionalSubtotal = additional,
                totalEstimatedCost = total
            )
        )
    }
}
