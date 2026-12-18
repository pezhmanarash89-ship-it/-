package com.example.domain.estimation

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class CostEstimationEngineTest {

    @Test
    fun `item calculation without waste sums material labor equipment and additional`() {
        val item = DetailedCostItemInput(
            id = 1L,
            category = CostCategoryType.INTERIOR_FINISHING,
            itemName = "گچ‌کاری",
            quantity = 100.0,
            unit = IranMeasurementUnit.SQ_METER,
            materialUnitPrice = 80_000.0,
            laborUnitPrice = 120_000.0,
            equipmentUnitPrice = 10_000.0,
            additionalCost = 500_000.0,
            wastePercent = 10.0,
            applyWaste = false
        )
        val res = CostEstimationEngine.calculateItemBreakdown(item)
        assertEquals(100.0, res.effectiveMaterialQuantity, 0.001)
        assertEquals(8_000_000.0, res.materialCost, 0.001)
        assertEquals(12_000_000.0, res.laborCost, 0.001)
        assertEquals(1_000_000.0, res.equipmentCost, 0.001)
        assertEquals(500_000.0, res.additionalCost, 0.001)
        assertEquals(21_500_000.0, res.itemTotal, 0.001)
        assertTrue(res.hasEmbeddedLabor)
    }

    @Test
    fun `item calculation applies waste only to material quantity when enabled`() {
        val item = DetailedCostItemInput(
            id = 2L,
            category = CostCategoryType.INTERIOR_FINISHING,
            itemName = "کاشی و سرامیک",
            quantity = 50.0,
            unit = IranMeasurementUnit.SQ_METER,
            materialUnitPrice = 500_000.0,
            laborUnitPrice = 300_000.0,
            equipmentUnitPrice = 0.0,
            additionalCost = 0.0,
            wastePercent = 10.0,
            applyWaste = true
        )
        val res = CostEstimationEngine.calculateItemBreakdown(item)
        assertEquals(55.0, res.effectiveMaterialQuantity, 0.001)
        assertEquals(27_500_000.0, res.materialCost, 0.001)
        assertEquals(15_000_000.0, res.laborCost, 0.001)
        assertEquals(42_500_000.0, res.itemTotal, 0.001)
    }

    @Test
    fun `detailed summary prevents duplicate labor charges for same category`() {
        val items = listOf(
            DetailedCostItemInput(
                id = 10L,
                category = CostCategoryType.FOUNDATION,
                itemName = "بتن‌ریزی فونداسیون",
                quantity = 40.0,
                unit = IranMeasurementUnit.CUBIC_METER,
                materialUnitPrice = 2_000_000.0,
                laborUnitPrice = 500_000.0, // 20M embedded labor
                equipmentUnitPrice = 200_000.0,
                additionalCost = 0.0
            ),
            DetailedCostItemInput(
                id = 11L,
                category = CostCategoryType.LABOR_WORKFORCE,
                itemName = "دستمزد اضافه فونداسیون",
                quantity = 1.0,
                unit = IranMeasurementUnit.LUMP_SUM_LABOR,
                materialUnitPrice = 0.0,
                laborUnitPrice = 15_000_000.0, // overlaps FOUNDATION!
                equipmentUnitPrice = 0.0,
                additionalCost = 0.0,
                targetCategoryForLabor = CostCategoryType.FOUNDATION
            ),
            DetailedCostItemInput(
                id = 12L,
                category = CostCategoryType.LEGAL_ADMIN,
                itemName = "پروانه ساختمان",
                quantity = 1.0,
                unit = IranMeasurementUnit.PROJECT,
                materialUnitPrice = 0.0,
                laborUnitPrice = 0.0,
                equipmentUnitPrice = 0.0,
                additionalCost = 30_000_000.0
            )
        )

        val summary = CostEstimationEngine.calculateDetailedEstimateSummary(
            items = items,
            totalBuiltArea = 200.0,
            contingencyPercent = 10.0,
            preventDuplicateLabor = true
        )

        assertEquals(1, summary.duplicateLaborWarnings.size)
        assertEquals(15_000_000.0, summary.excludedDuplicateLaborTotal, 0.001)
        assertEquals(80_000_000.0, summary.totalMaterialCost, 0.001)
        assertEquals(20_000_000.0, summary.totalLaborCost, 0.001)
        assertEquals(8_000_000.0, summary.totalEquipmentCost, 0.001)
        assertEquals(30_000_000.0, summary.totalAdditionalCost, 0.001)
        assertEquals(30_000_000.0, summary.administrativeAndIndirectCost, 0.001)
        assertEquals(138_000_000.0, summary.subtotalBeforeContingency, 0.001)
        assertEquals(13_800_000.0, summary.contingencyAmount, 0.001)
        assertEquals(151_800_000.0, summary.grandTotal, 0.001)
        assertEquals(151_800_000.0 / 200.0, summary.costPerSqm!!, 0.001)
    }

    @Test
    fun `quick estimate flags illustrative mode when no verified profile or custom cost exists`() {
        val result = CostEstimationEngine.calculateQuickEstimate(
            QuickEstimateInput(
                projectType = QuickProjectType.APARTMENT,
                province = "تهران",
                city = "تهران",
                landArea = 300.0,
                builtUpPerFloor = 180.0,
                aboveGroundFloors = 4,
                basementFloors = 1,
                structuralSystem = StructuralSystem.REINFORCED_CONCRETE,
                quality = ConstructionQuality.STANDARD,
                condition = ProjectCondition.NEW_CONSTRUCTION,
                startDateText = "۱۴۰۵/۱۰/۰۱"
            )
        )
        assertTrue(result is QuickEstimateResult.Success)
        val out = (result as QuickEstimateResult.Success).data
        assertTrue(out.isIllustrativeEstimate)
        assertEquals(900.0, out.totalConstructionArea, 0.001)
        assertEquals(4, out.qualityComparisons.size)
        assertTrue(out.lowScenarioToman < out.mediumScenarioToman)
        assertTrue(out.highScenarioToman > out.mediumScenarioToman)
    }

    @Test
    fun `quick estimate with user custom unit cost is not illustrative`() {
        val result = CostEstimationEngine.calculateQuickEstimate(
            QuickEstimateInput(
                projectType = QuickProjectType.VILLA,
                province = "مازندران",
                city = "نوشهر",
                landArea = 500.0,
                builtUpPerFloor = 150.0,
                aboveGroundFloors = 2,
                basementFloors = 0,
                structuralSystem = StructuralSystem.STEEL_STRUCTURE,
                quality = ConstructionQuality.PREMIUM,
                condition = ProjectCondition.NEW_CONSTRUCTION,
                startDateText = "۱۴۰۵/۱۱/۱۵",
                customBaseCostPerSqmToman = 25_000_000.0
            )
        )
        val out = (result as QuickEstimateResult.Success).data
        assertFalse(out.isIllustrativeEstimate)
        assertEquals(300.0, out.totalConstructionArea, 0.001)
        assertEquals(10.0, out.contingencyPercent, 0.001)
    }

    @Test
    fun `toman and rial conversion is exact`() {
        assertEquals(150_000_000.0, CurrencyConverter.tomanToRial(15_000_000.0), 0.001)
        assertEquals(15_000_000.0, CurrencyConverter.rialToToman(150_000_000.0), 0.001)
    }

    @Test
    fun `jalali calendar conversion matches known reference date`() {
        // 2026-03-21 is 1405-01-01 (Nowruz 1405)
        val jalali = PersianCalendarUtils.gregorianToJalali(2026, 3, 21)
        assertEquals(1405, jalali.year)
        assertEquals(1, jalali.month)
        assertEquals(1, jalali.day)
    }
}
