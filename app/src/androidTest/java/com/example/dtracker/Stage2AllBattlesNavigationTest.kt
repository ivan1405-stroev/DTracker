package com.example.dtracker

import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertTextEquals
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextInput
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class Stage2AllBattlesNavigationTest {

    @get:Rule
    val composeRule = createAndroidComposeRule<MainActivity>()

    @Test
    fun allBattles_addNewBattle_showsInList() {
        waitForMainContent()

        composeRule.onNodeWithText(UiText.ALL_BATTLES).performClick()
        composeRule.onNodeWithTag(TestTags.ADD_BATTLE_BUTTON).performClick()
        composeRule.onNodeWithTag(TestTags.NEW_BATTLE_TITLE_INPUT).performTextInput("Новый бой Stage2")
        composeRule.onNodeWithTag(TestTags.CREATE_BATTLE_BUTTON).performClick()

        composeRule.onNodeWithText("Новый бой Stage2").assertIsDisplayed()
    }

    @Test
    fun allBattles_clickBattle_navigatesToCurrentBattleDetails() {
        waitForMainContent()

        composeRule.onNodeWithText(UiText.ALL_BATTLES).performClick()
        composeRule.onNodeWithTag(TestTags.ADD_BATTLE_BUTTON).performClick()
        composeRule.onNodeWithTag(TestTags.NEW_BATTLE_TITLE_INPUT).performTextInput("Подземелье Крагмора")
        composeRule.onNodeWithTag(TestTags.CREATE_BATTLE_BUTTON).performClick()

        composeRule.onNodeWithText("Подземелье Крагмора").performClick()

        composeRule.onNodeWithTag(TestTags.CURRENT_BATTLE_SCREEN).assertIsDisplayed()
        composeRule.onNodeWithTag(TestTags.CURRENT_BATTLE_TITLE).assertTextEquals("Подземелье Крагмора")
    }

    @Test
    fun allBattles_blankTitle_createDisabled_orBattleNotCreated() {
        waitForMainContent()

        composeRule.onNodeWithText(UiText.ALL_BATTLES).performClick()
        composeRule.onNodeWithTag(TestTags.ADD_BATTLE_BUTTON).performClick()
        composeRule.onNodeWithTag(TestTags.NEW_BATTLE_TITLE_INPUT).performTextInput("   ")
        composeRule.onNodeWithTag(TestTags.CREATE_BATTLE_BUTTON).performClick()

        composeRule.onAllNodesWithTag(TestTags.BATTLE_LIST_ITEM).assertCountEquals(0)
    }

    private fun waitForMainContent() {
        composeRule.waitUntil(timeoutMillis = 15_000) {
            composeRule.onAllNodesWithTag(TestTags.BOTTOM_NAV).fetchSemanticsNodes().isNotEmpty()
        }
    }

    private object UiText {
        const val ALL_BATTLES = "Все бои"
    }

    private object TestTags {
        const val BOTTOM_NAV = "bottom_nav"
        const val ADD_BATTLE_BUTTON = "add_battle_button"
        const val NEW_BATTLE_TITLE_INPUT = "new_battle_title_input"
        const val CREATE_BATTLE_BUTTON = "create_battle_button"
        const val BATTLE_LIST_ITEM = "battle_list_item"
        const val CURRENT_BATTLE_SCREEN = "current_battle_screen"
        const val CURRENT_BATTLE_TITLE = "current_battle_title"
    }
}
