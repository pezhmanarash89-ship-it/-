package com.example

import android.content.Context
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTextInput
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.example.data.local.ProjectRepository
import com.example.data.local.SakhtYarDatabase
import com.example.data.local.ToolType
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35])
class SakhtYarRobolectricTest {

    @get:Rule
    val composeRule = createAndroidComposeRule<MainActivity>()

    private lateinit var database: SakhtYarDatabase
    private lateinit var repository: ProjectRepository

    @Before
    fun setUp() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        database = Room.inMemoryDatabaseBuilder(context, SakhtYarDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        repository = ProjectRepository(database.projectDao())
    }

    @After
    fun tearDown() {
        database.close()
    }

    @Test
    fun roomPersistence_createSaveAndDeleteProject() = runTest {
        val projectId = repository.createProject("Villa Renovation", "Living room & kitchen")
        repository.saveCalculation(
            projectId = projectId,
            toolType = ToolType.TILE,
            title = "Kitchen Floor",
            inputSummary = "5x4m | 30x30cm",
            resultSummary = "245 pcs",
            estimatedCost = 12_000_000.0
        )

        val loaded = repository.observeProject(projectId).first()
        assertEquals("Villa Renovation", loaded?.project?.name)
        assertEquals(1, loaded?.calculationCount)
        assertEquals(12_000_000.0, loaded?.totalEstimatedCost ?: 0.0, 0.001)

        repository.deleteProject(projectId)
        val allProjects = repository.observeAllProjects().first()
        assertEquals(0, allProjects.size)
    }

    @Test
    fun cuj_homeToToolsToTileCalculatorAndCalculate() {
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("home_screen").assertIsDisplayed()
        composeRule.onNodeWithTag("home_start_calculating_button").performScrollTo().performClick()
        composeRule.waitForIdle()

        composeRule.onNodeWithTag("tools_screen").assertIsDisplayed()
        composeRule.onNodeWithTag("tool_card_tile").performClick()
        composeRule.waitForIdle()

        composeRule.onNodeWithTag("tile_calculator_screen").assertIsDisplayed()
        composeRule.onNodeWithTag("tile_calculate_button").performScrollTo().performClick()
        composeRule.waitForIdle()

        composeRule.onNodeWithTag("results_card").performScrollTo().assertIsDisplayed()
    }

    @Test
    fun cuj_navigateAllPrimaryTabs() {
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("nav_projects").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("projects_screen").assertIsDisplayed()

        composeRule.onNodeWithTag("nav_settings").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("settings_screen").assertIsDisplayed()
    }

    @Test
    fun cuj_tileCalculatorWithUnitPriceDisplaysSectionCost() {
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("home_start_calculating_button").performScrollTo().performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("tool_card_tile").performClick()
        composeRule.waitForIdle()

        composeRule.onNodeWithTag("tile_unit_price_input").performScrollTo().performTextInput("50000")
        composeRule.onNodeWithTag("tile_calculate_button").performScrollTo().performClick()
        composeRule.waitForIdle()

        composeRule.onNodeWithTag("results_card").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithTag("section_cost_banner").performScrollTo().assertIsDisplayed()
    }

    @Test
    fun cuj_filterSearchAndCalculateFoundationTool() {
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("home_start_calculating_button").performScrollTo().performClick()
        composeRule.waitForIdle()

        composeRule.onNodeWithTag("tools_filter_structure_masonry").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("tools_search_toggle").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("tools_search_input").performTextInput("فونداسیون")
        composeRule.waitForIdle()

        composeRule.onNodeWithTag("tool_card_foundation").performClick()
        composeRule.waitForIdle()

        composeRule.onNodeWithTag("specialty_calculator_foundation").assertIsDisplayed()
        composeRule.onNodeWithTag("foundation_unit_price_input").performScrollTo().performTextInput("2500000")
        composeRule.onNodeWithTag("foundation_calculate_button").performScrollTo().performClick()
        composeRule.waitForIdle()

        composeRule.onNodeWithTag("results_card").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithTag("section_cost_banner").performScrollTo().assertIsDisplayed()
    }
}
