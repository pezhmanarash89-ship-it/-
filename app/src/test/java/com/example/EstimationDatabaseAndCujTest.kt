package com.example

import android.content.Context
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.example.data.local.EstimateCostItemEntity
import com.example.data.local.EstimationRepository
import com.example.data.local.SakhtYarDatabase
import com.example.domain.estimation.ConstructionQuality
import com.example.domain.estimation.CostCategoryType
import com.example.domain.estimation.IranMeasurementUnit
import com.example.domain.estimation.StructuralSystem
import com.example.localization.AppCurrency
import com.example.localization.AppLanguage
import com.example.ui.screens.estimation.ReportExportUtils
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class EstimationDatabaseAndCujTest {

    @get:Rule
    val composeRule = createAndroidComposeRule<MainActivity>()

    private lateinit var context: Context
    private lateinit var database: SakhtYarDatabase
    private lateinit var repository: EstimationRepository

    @Before
    fun setUp() {
        context = ApplicationProvider.getApplicationContext()
        database = Room.inMemoryDatabaseBuilder(context, SakhtYarDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        repository = EstimationRepository(database.estimationDao())
    }

    @After
    fun tearDown() {
        database.close()
    }

    @Test
    fun priceHistoryAndSnapshotIsolation_changingProfileDoesNotAlterExistingSnapshot() = runTest {
        val profileId = repository.createSampleDemoProfile()
        val profileWithItems = repository.observePriceProfile(profileId).first()!!

        val estimateId = repository.createDetailedEstimate(
            title = "پروژه مسکونی ونک",
            province = "تهران",
            city = "تهران",
            totalBuiltArea = 400.0,
            structuralSystem = StructuralSystem.REINFORCED_CONCRETE,
            quality = ConstructionQuality.STANDARD,
            contingencyPercent = 10.0,
            priceProfile = profileWithItems,
            populateStarterTemplate = false
        )

        repository.addOrUpdateEstimateItem(
            EstimateCostItemEntity(
                estimateId = estimateId,
                categoryId = CostCategoryType.INTERIOR_FINISHING.id,
                itemName = "کاشی و سرامیک",
                quantity = 100.0,
                unitId = IranMeasurementUnit.SQ_METER.id,
                materialUnitPrice = 580_000.0,
                laborUnitPrice = 350_000.0,
                equipmentUnitPrice = 0.0,
                additionalCost = 0.0
            )
        )

        repository.createEstimateSnapshot(estimateId, "نسخه اول")

        // Now modify the price profile item -> should record PriceHistoryEntity and NOT mutate snapshot!
        val tilePriceItem = profileWithItems.items.first { it.itemName == "کاشی و سرامیک" }
        repository.updatePriceItemWithHistory(
            tilePriceItem.copy(materialUnitPrice = 900_000.0)
        )

        val history = repository.observePriceHistory(profileId).first()
        assertEquals(1, history.size)
        assertEquals(580_000.0, history.first().previousMaterialPrice, 0.001)
        assertEquals(900_000.0, history.first().newMaterialPrice, 0.001)

        val estimateFull = repository.observeEstimate(estimateId).first()!!
        assertEquals(1, estimateFull.snapshots.size)
        val snap = estimateFull.snapshots.first()
        // 100 * (580k + 350k) = 93M + 10% contingency = 102.3M
        assertEquals(102_300_000.0, snap.grandTotal, 0.001)
    }

    @Test
    fun profileJsonExportImportAndPdfCsvGenerationWorkOffline() = runTest {
        val profileId = repository.createSampleDemoProfile()
        val profile = repository.observePriceProfile(profileId).first()!!
        val json = repository.exportProfileToJson(profile)
        assertTrue(json.contains("پروفایل نمونه آزمایشی"))

        val importedId = repository.importProfileFromJson(json)
        val imported = repository.observePriceProfile(importedId).first()!!
        assertEquals(profile.items.size, imported.items.size)

        val estId = repository.createDetailedEstimate(
            title = "گزارش تست",
            province = "اصفهان",
            city = "اصفهان",
            totalBuiltArea = 250.0,
            structuralSystem = StructuralSystem.STEEL_STRUCTURE,
            quality = ConstructionQuality.PREMIUM,
            contingencyPercent = 10.0,
            priceProfile = imported,
            populateStarterTemplate = false
        )
        repository.addOrUpdateEstimateItem(
            EstimateCostItemEntity(
                estimateId = estId,
                categoryId = CostCategoryType.FOUNDATION.id,
                itemName = "بتن‌ریزی فونداسیون",
                quantity = 30.0,
                unitId = IranMeasurementUnit.CUBIC_METER.id,
                materialUnitPrice = 2_400_000.0,
                laborUnitPrice = 450_000.0,
                equipmentUnitPrice = 250_000.0,
                additionalCost = 0.0
            )
        )

        val estFull = repository.observeEstimate(estId).first()!!
        val summary = repository.computeSummaryForFullEstimate(estFull)

        val reportLines = ReportExportUtils.buildReportLines(
            estimateFull = estFull,
            summary = summary,
            quickOutput = null,
            currency = AppCurrency.IRT,
            language = AppLanguage.PERSIAN
        )
        assertTrue(reportLines.any { it.first.contains("گزارش تست") })
        assertTrue(reportLines.any { it.first.contains("جمع کل برآورد") })

        val csv = ReportExportUtils.generateEstimateCsv(estFull, summary, AppCurrency.IRT, AppLanguage.PERSIAN)
        assertTrue(csv.startsWith("\uFEFF"))
        assertTrue(csv.contains("بتن‌ریزی فونداسیون"))
    }

    @Test
    fun cuj_homeToQuickEstimatorCalculateAndShowIllustrativeBanner() {
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("home_open_estimation_hub_card").performScrollTo().performClick()
        composeRule.waitForIdle()

        composeRule.onNodeWithTag("estimation_hub_screen").assertIsDisplayed()
        composeRule.onNodeWithTag("hub_quick_estimation_card").performScrollTo().performClick()
        composeRule.waitForIdle()

        composeRule.onNodeWithTag("quick_estimator_screen").assertIsDisplayed()
        composeRule.onNodeWithTag("quick_calculate_button").performScrollTo().performClick()
        composeRule.waitForIdle()

        composeRule.onNodeWithTag("illustrative_warning_banner").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithTag("quick_results_card").performScrollTo().assertIsDisplayed()
    }

    @Test
    fun cuj_tileCalculatorShowsTransferToEstimateButton() {
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("home_start_calculating_button").performScrollTo().performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("tool_card_tile").performClick()
        composeRule.waitForIdle()

        composeRule.onNodeWithTag("tile_calculate_button").performScrollTo().performClick()
        composeRule.waitForIdle()

        composeRule.onNodeWithTag("transfer_to_estimate_button").performScrollTo().assertIsDisplayed()
    }
}
