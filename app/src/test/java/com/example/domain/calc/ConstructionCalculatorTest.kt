package com.example.domain.calc

import com.example.localization.MeasurementUnitSystem
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.math.PI

class ConstructionCalculatorTest {

    @Test
    fun `tile calculation matches metric room with waste`() {
        val result = ConstructionCalculator.calculateTile(
            roomLength = 5.0,
            roomWidth = 4.0,
            tileLength = 30.0,
            tileWidth = 30.0,
            wastePercent = 10.0,
            unitSystem = MeasurementUnitSystem.METRIC
        )
        assertTrue(result is CalculationResult.Success)
        val data = (result as CalculationResult.Success).data
        assertEquals(20.0, data.totalFloorArea, 0.001)
        assertEquals(223, data.netTilesCount)
        assertEquals(22, data.extraWasteTiles)
        assertEquals(245, data.finalPurchaseQuantity)
    }

    @Test
    fun `tile calculation with zero waste adds zero extra tiles`() {
        val result = ConstructionCalculator.calculateTile(
            roomLength = 3.0,
            roomWidth = 3.0,
            tileLength = 50.0,
            tileWidth = 50.0,
            wastePercent = 0.0
        )
        val data = (result as CalculationResult.Success).data
        assertEquals(9.0, data.totalFloorArea, 0.001)
        assertEquals(36, data.netTilesCount)
        assertEquals(0, data.extraWasteTiles)
        assertEquals(36, data.finalPurchaseQuantity)
    }

    @Test
    fun `tile calculation rejects negative and zero dimensions`() {
        val result = ConstructionCalculator.calculateTile(
            roomLength = 0.0,
            roomWidth = -4.0,
            tileLength = 30.0,
            tileWidth = 30.0,
            wastePercent = 120.0
        )
        assertTrue(result is CalculationResult.Error)
        val errors = (result as CalculationResult.Error).fieldErrors
        assertEquals(ValidationErrorCode.REQUIRED_POSITIVE, errors["roomLength"])
        assertEquals(ValidationErrorCode.REQUIRED_POSITIVE, errors["roomWidth"])
        assertEquals(ValidationErrorCode.WASTE_RANGE, errors["wastePercent"])
    }

    @Test
    fun `paint calculation deducts openings and calculates coats`() {
        val result = ConstructionCalculator.calculatePaint(
            wallLength = 4.0,
            wallHeight = 3.0,
            numberOfWalls = 4,
            doorsCount = 1,
            windowsCount = 2,
            numberOfCoats = 2,
            coveragePerUnit = 10.0,
            unitSystem = MeasurementUnitSystem.METRIC
        )
        assertTrue(result is CalculationResult.Success)
        val data = (result as CalculationResult.Success).data
        assertEquals(48.0, data.grossWallArea, 0.001)
        assertEquals(4.89, data.deductedOpeningArea, 0.001)
        assertEquals(43.11, data.totalPaintableArea, 0.001)
        assertEquals(8.622, data.requiredPaintVolume, 0.001)
        assertEquals(9.0, data.recommendedPurchaseQuantity, 0.001)
    }

    @Test
    fun `paint calculation rejects openings exceeding wall area`() {
        val result = ConstructionCalculator.calculatePaint(
            wallLength = 2.0,
            wallHeight = 2.0,
            numberOfWalls = 1,
            doorsCount = 3,
            windowsCount = 0,
            numberOfCoats = 1,
            coveragePerUnit = 10.0
        )
        assertTrue(result is CalculationResult.Error)
        val errors = (result as CalculationResult.Error).fieldErrors
        assertEquals(ValidationErrorCode.OPENING_EXCEEDS_WALL, errors["doorsCount"])
    }

    @Test
    fun `concrete calculation computes cubic meters and safety margin`() {
        val result = ConstructionCalculator.calculateConcrete(
            length = 10.0,
            width = 5.0,
            thicknessSmallUnit = 20.0,
            safetyMarginPercent = 10.0,
            unitSystem = MeasurementUnitSystem.METRIC
        )
        val data = (result as CalculationResult.Success).data
        assertEquals(10.0, data.netVolume, 0.001)
        assertEquals(1.0, data.safetyMarginVolume, 0.001)
        assertEquals(11.0, data.totalVolume, 0.001)
        assertEquals(77, data.estimatedCementBags)
    }

    @Test
    fun `concrete calculation allows zero safety margin`() {
        val result = ConstructionCalculator.calculateConcrete(
            length = 4.0,
            width = 2.5,
            thicknessSmallUnit = 10.0,
            safetyMarginPercent = 0.0
        )
        val data = (result as CalculationResult.Success).data
        assertEquals(1.0, data.netVolume, 0.001)
        assertEquals(0.0, data.safetyMarginVolume, 0.001)
        assertEquals(1.0, data.totalVolume, 0.001)
    }

    @Test
    fun `flooring calculation computes packages and total coverage`() {
        val result = ConstructionCalculator.calculateFlooring(
            roomLength = 6.0,
            roomWidth = 4.0,
            packageCoverage = 2.4,
            wastePercent = 10.0
        )
        val data = (result as CalculationResult.Success).data
        assertEquals(24.0, data.requiredArea, 0.001)
        assertEquals(26.4, data.areaWithWaste, 0.001)
        assertEquals(11, data.numberOfPackages)
        assertEquals(26.4, data.totalPackageCoverage, 0.001)
    }

    @Test
    fun `area calculation handles all four shapes accurately`() {
        val rect = (ConstructionCalculator.calculateArea(GeometryShape.RECTANGLE, 5.0, 3.0) as CalculationResult.Success).data
        assertEquals(15.0, rect.area, 0.001)
        assertEquals(16.0, rect.perimeter!!, 0.001)

        val square = (ConstructionCalculator.calculateArea(GeometryShape.SQUARE, 4.0) as CalculationResult.Success).data
        assertEquals(16.0, square.area, 0.001)
        assertEquals(16.0, square.perimeter!!, 0.001)

        val tri = (ConstructionCalculator.calculateArea(GeometryShape.TRIANGLE, 6.0, 4.0) as CalculationResult.Success).data
        assertEquals(12.0, tri.area, 0.001)
        assertNull(tri.perimeter)

        val circle = (ConstructionCalculator.calculateArea(GeometryShape.CIRCLE, 3.0) as CalculationResult.Success).data
        assertEquals(PI * 9.0, circle.area, 0.001)
        assertEquals(2.0 * PI * 3.0, circle.perimeter!!, 0.001)
    }

    @Test
    fun `cost estimator sums materials labor and additional expenses`() {
        val result = ConstructionCalculator.calculateCost(
            materials = listOf(
                MaterialCostInput(1L, "Tile", 20.0, 500_000.0),
                MaterialCostInput(2L, "Adhesive", 5.0, 200_000.0)
            ),
            laborCost = 3_000_000.0,
            additionalExpenses = 500_000.0
        )
        val data = (result as CalculationResult.Success).data
        assertEquals(11_000_000.0, data.materialSubtotal, 0.001)
        assertEquals(3_000_000.0, data.laborSubtotal, 0.001)
        assertEquals(500_000.0, data.additionalSubtotal, 0.001)
        assertEquals(14_500_000.0, data.totalEstimatedCost, 0.001)
    }

    @Test
    fun `persian digits parse cleanly`() {
        assertEquals(25.5, NumberParser.parseDoubleOrNull("۲۵.۵")!!, 0.001)
        assertEquals(150000.0, NumberParser.parseDoubleOrNull("۱۵۰,۰۰۰")!!, 0.001)
        assertEquals(4, NumberParser.parseIntOrNull("۴"))
        assertNull(NumberParser.parseOptionalDouble("   "))
        assertTrue(NumberParser.parseOptionalDouble("abc")!!.isNaN())
    }

    @Test
    fun `optional unit price computes section cost across all five calculators`() {
        val tile = (ConstructionCalculator.calculateTile(5.0, 4.0, 30.0, 30.0, 10.0, unitPrice = 50_000.0) as CalculationResult.Success).data
        assertEquals(245 * 50_000.0, tile.estimatedCost!!, 0.001)

        val paint = (ConstructionCalculator.calculatePaint(4.0, 3.0, 4, 1, 2, 2, 10.0, unitPrice = 200_000.0) as CalculationResult.Success).data
        assertEquals(9.0 * 200_000.0, paint.estimatedCost!!, 0.001)

        val concrete = (ConstructionCalculator.calculateConcrete(10.0, 5.0, 20.0, 10.0, unitPrice = 2_500_000.0) as CalculationResult.Success).data
        assertEquals(11.0 * 2_500_000.0, concrete.estimatedCost!!, 0.001)

        val flooring = (ConstructionCalculator.calculateFlooring(6.0, 4.0, 2.4, 10.0, unitPrice = 1_200_000.0) as CalculationResult.Success).data
        assertEquals(11 * 1_200_000.0, flooring.estimatedCost!!, 0.001)

        val area = (ConstructionCalculator.calculateArea(GeometryShape.RECTANGLE, 5.0, 4.0, unitPrice = 300_000.0) as CalculationResult.Success).data
        assertEquals(20.0 * 300_000.0, area.estimatedCost!!, 0.001)
    }

    @Test
    fun `negative or invalid optional unit price is rejected`() {
        val negativeRes = ConstructionCalculator.calculateTile(5.0, 4.0, 30.0, 30.0, 10.0, unitPrice = -100.0)
        assertTrue(negativeRes is CalculationResult.Error)
        assertEquals(ValidationErrorCode.NON_NEGATIVE, (negativeRes as CalculationResult.Error).fieldErrors["unitPrice"])

        val nanRes = ConstructionCalculator.calculateFlooring(5.0, 4.0, 2.0, 10.0, unitPrice = Double.NaN)
        assertTrue(nanRes is CalculationResult.Error)
        assertEquals(ValidationErrorCode.INVALID_NUMBER, (nanRes as CalculationResult.Error).fieldErrors["unitPrice"])
    }
}
