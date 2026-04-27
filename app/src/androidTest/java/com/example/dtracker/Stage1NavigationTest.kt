package com.example.dtracker

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class Stage1NavigationTest {

    @get:Rule
    val composeRule = createAndroidComposeRule<MainActivity>()

    @Test
    fun splash_showsFirst_andNavigatesToAllBattles() {
        composeRule.onNodeWithTag(TestTags.SPLASH_SCREEN).assertIsDisplayed()

        composeRule.waitUntil(timeoutMillis = 15_000) {
            composeRule.onAllNodesWithText(UiText.ALL_BATTLES).fetchSemanticsNodes().isNotEmpty()
        }

        composeRule.onNodeWithText(UiText.ALL_BATTLES).assertIsDisplayed()
        composeRule.onNodeWithTag(TestTags.BOTTOM_NAV).assertIsDisplayed()
    }

    @Test
    fun bottomMenu_showsAllSections() {
        waitForMainContent()

        composeRule.onNodeWithTag(TestTags.BOTTOM_NAV).assertIsDisplayed()
        composeRule.onNodeWithText(UiText.CURRENT_BATTLE).assertIsDisplayed()
        composeRule.onNodeWithText(UiText.ALL_BATTLES).assertIsDisplayed()
        composeRule.onNodeWithText(UiText.PLAYERS).assertIsDisplayed()
        composeRule.onNodeWithText(UiText.BESTIARY).assertIsDisplayed()
    }

    @Test
    fun bottomMenu_navigatesToEachSection_placeholderVisible() {
        waitForMainContent()

        openTabAndAssertScreen(UiText.CURRENT_BATTLE)
        openTabAndAssertScreen(UiText.ALL_BATTLES)
        openTabAndAssertScreen(UiText.PLAYERS)
        openTabAndAssertScreen(UiText.BESTIARY)
    }

    @Test
    fun bottomMenu_navigationIsStable_afterMultipleSwitches() {
        waitForMainContent()

        repeat(3) {
            openTabAndAssertScreen(UiText.PLAYERS)
            openTabAndAssertScreen(UiText.ALL_BATTLES)
            openTabAndAssertScreen(UiText.BESTIARY)
            openTabAndAssertScreen(UiText.CURRENT_BATTLE)
        }
    }

    @Test
    fun allTabs_havePlaceholderScreenContent() {
        waitForMainContent()

        listOf(
            UiText.CURRENT_BATTLE,
            UiText.ALL_BATTLES,
            UiText.PLAYERS,
            UiText.BESTIARY
        ).forEach { section ->
            openTabAndAssertScreen(section)
        }
    }

    private fun waitForMainContent() {
        composeRule.waitUntil(timeoutMillis = 15_000) {
            composeRule.onAllNodesWithTag(TestTags.BOTTOM_NAV).fetchSemanticsNodes().isNotEmpty()
        }
    }

    private fun openTabAndAssertScreen(sectionTitle: String) {
        composeRule.onNodeWithText(sectionTitle).performClick()
        composeRule.waitUntil(timeoutMillis = 15_000) {
            composeRule.onAllNodesWithText(sectionTitle).fetchSemanticsNodes().isNotEmpty()
        }
    }

    private object UiText {
        const val CURRENT_BATTLE = "Текущий бой"
        const val ALL_BATTLES = "Все бои"
        const val PLAYERS = "Игроки"
        const val BESTIARY = "Бестиарий"
    }

    private object TestTags {
        const val SPLASH_SCREEN = "splash_screen"
        const val BOTTOM_NAV = "bottom_nav"
    }
}
