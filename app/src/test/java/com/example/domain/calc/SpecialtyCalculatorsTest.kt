package com.example.domain.calc

import com.example.data.local.ToolType
import com.example.localization.AppLanguage
import com.example.localization.PersianStrings
import com.example.localization.SpecialtyToolCatalog
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class SpecialtyCalculatorsTest {

    private fun runDefaultSuccess(toolType: ToolType, unitPrice: Double? = null): SpecialtyCalculationOutput {
        val spec = SpecialtyToolCatalog.getSpec(toolType)
        assertNotNull("Missing spec for ${toolType.id}", spec)
        val inputs = spec!!.fields.associate { it.key to it.defaultValue.toDouble() }
        val result = SpecialtyCalculators.calculate(toolType, inputs, unitPrice)
        assertTrue("Expected Success for ${toolType.id} but got $result", result is CalculationResult.Success)
        return (result as CalculationResult.Success).data
    }

    @Test
    fun catalog_includesAll31ToolsWithUniqueIds() {
        val all = SpecialtyToolCatalog.allTools(PersianStrings, AppLanguage.PERSIAN)
        assertEquals(31, all.size)
        assertEquals(ToolType.entries.size, all.map { it.type }.toSet().size)
    }

    @Test
    fun all23SpecialtyCalculators_succeedWithDefaults() {
        SpecialtyToolCatalog.specialtySpecs.keys.forEach { toolType ->
            val output = runDefaultSuccess(toolType, unitPrice = 100_000.0)
            assertTrue("Highlight value should be positive for ${toolType.id}", output.highlightValue > 0.0)
            assertNotNull("Transfer hint missing for ${toolType.id}", output.transferHint)
        }
    }

    @Test
    fun builtUpArea_calculatesGrossNetAndDensityAccurately() {
        val res = SpecialtyCalculators.calculate(
            ToolType.BUILT_UP_AREA,
            mapOf("landArea" to 250.0, "occupancy" to 60.0, "floors" to 4.0, "usefulRatio" to 85.0),
            unitPrice = 10_000_000.0
        ) as CalculationResult.Success
        assertEquals(600.0, res.data.highlightValue, 0.001)
        assertEquals(150.0, res.data.metrics[0].value, 0.001)
        assertEquals(510.0, res.data.metrics[1].value, 0.001)
        assertEquals(240.0, res.data.metrics[2].value, 0.001)
        assertEquals(6_000_000_000.0, res.data.estimatedCost ?: 0.0, 0.001)
    }

    @Test
    fun floorCount_calculatesAllowedFloorsAndHeight() {
        val res = SpecialtyCalculators.calculate(
            ToolType.FLOOR_COUNT,
            mapOf("landArea" to 300.0, "densityPercent" to 240.0, "occupancy" to 60.0, "floorHeight" to 3.2)
        ) as CalculationResult.Success
        assertEquals(4.0, res.data.highlightValue, 0.001)
        assertEquals(720.0, res.data.metrics[1].value, 0.001)
        assertEquals(12.8, res.data.metrics[3].value, 0.001)
    }

    @Test
    fun foundation_calculatesConcreteLeanRebarAndFormwork() {
        val res = SpecialtyCalculators.calculate(
            ToolType.FOUNDATION,
            mapOf(
                "length" to 10.0,
                "width" to 5.0,
                "thicknessCm" to 60.0,
                "leanConcreteCm" to 10.0,
                "rebarRatio" to 100.0,
                "safetyMargin" to 10.0
            )
        ) as CalculationResult.Success
        // net concrete = 10*5*0.6 = 30m3, +10% = 33m3
        assertEquals(33.0, res.data.highlightValue, 0.001)
        assertEquals(5.0, res.data.metrics[0].value, 0.001) // lean concrete
        assertEquals(3300.0, res.data.metrics[1].value, 0.001) // rebar kg
        assertEquals(18.0, res.data.metrics[2].value, 0.001) // formwork 2*(10+5)*0.6
    }

    @Test
    fun steelStructure_calculatesWeightAndConnections() {
        val res = SpecialtyCalculators.calculate(
            ToolType.STEEL_STRUCTURE,
            mapOf("weightPerMeter" to 20.0, "memberLength" to 6.0, "memberCount" to 10.0, "connectionPercent" to 10.0)
        ) as CalculationResult.Success
        // net = 1200 kg, +10% = 1320 kg
        assertEquals(1320.0, res.data.highlightValue, 0.001)
        assertEquals(1.32, res.data.metrics[0].value, 0.001)
    }

    @Test
    fun stairs_calculatesStepsRiserConcreteAndStone() {
        val res = SpecialtyCalculators.calculate(
            ToolType.STAIRS,
            mapOf(
                "floorHeightCm" to 324.0,
                "targetRiserCm" to 18.0,
                "treadCm" to 30.0,
                "stairWidthCm" to 100.0,
                "waistCm" to 15.0
            )
        ) as CalculationResult.Success
        assertEquals(18.0, res.data.highlightValue, 0.001) // 324/18 = 18 steps
        assertEquals(18.0, res.data.metrics[0].value, 0.001) // actual riser
        assertTrue(res.data.metrics[3].value > 0.0) // concrete volume
    }

    @Test
    fun waterproofingIsogam_calculatesRollsIncludingParapet() {
        val res = SpecialtyCalculators.calculate(
            ToolType.WATERPROOFING_ISOGAM,
            mapOf(
                "area" to 100.0,
                "parapetPerimeter" to 40.0,
                "turnUpCm" to 25.0,
                "overlapWaste" to 10.0,
                "rollCoverage" to 10.0
            )
        ) as CalculationResult.Success
        // total surface = 100 + 40*0.25 = 110; gross = 110*1.1 = 121; rolls = ceil(12.1) = 13
        assertEquals(13.0, res.data.highlightValue, 0.001)
    }

    @Test
    fun laborWage_and_contingencyRisk_computeFinancialTotalsCorrectly() {
        val labor = SpecialtyCalculators.calculate(
            ToolType.LABOR_WAGE,
            mapOf(
                "workersCount" to 4.0,
                "workingDays" to 10.0,
                "dailyWage" to 1_000_000.0,
                "overtimePercent" to 10.0,
                "insurancePercent" to 15.0
            )
        ) as CalculationResult.Success
        // 40 person-days * 1M = 40M; +25% = 50M
        assertEquals(50_000_000.0, labor.data.highlightValue, 0.001)

        val risk = SpecialtyCalculators.calculate(
            ToolType.CONTINGENCY_RISK,
            mapOf("baseBudget" to 1_000_000_000.0, "contingencyPercent" to 10.0, "inflationRiskPercent" to 20.0)
        ) as CalculationResult.Success
        assertEquals(1_300_000_000.0, risk.data.highlightValue, 0.001)
        assertEquals(300_000_000.0, risk.data.estimatedCost ?: 0.0, 0.001)
    }

    @Test
    fun brickBlock_rejectsOpeningsExceedingWallArea() {
        val err = SpecialtyCalculators.calculate(
            ToolType.BRICK_BLOCK,
            mapOf(
                "wallLength" to 4.0,
                "wallHeight" to 3.0,
                "openingsArea" to 12.0,
                "unitLengthCm" to 40.0,
                "unitHeightCm" to 20.0,
                "mortarJointCm" to 1.5,
                "wastePercent" to 5.0
            )
        )
        assertTrue(err is CalculationResult.Error)
        assertEquals(
            ValidationErrorCode.OPENING_EXCEEDS_WALL,
            (err as CalculationResult.Error).fieldErrors["openingsArea"]
        )
    }
}
