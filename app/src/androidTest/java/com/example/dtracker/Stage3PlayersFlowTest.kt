package com.example.dtracker

import androidx.compose.ui.test.assertIsDisplayed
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
class Stage3PlayersFlowTest {

    @get:Rule
    val composeRule = createAndroidComposeRule<MainActivity>()

    @Test
    fun players_addButton_opensCreateScreen() {
        waitForMainContent()

        composeRule.onNodeWithText(UiText.PLAYERS).performClick()
        composeRule.onNodeWithTag(TestTags.ADD_PLAYER_BUTTON).performClick()

        composeRule.onNodeWithTag(TestTags.PLAYER_CREATE_SCREEN).assertIsDisplayed()
    }

    @Test
    fun players_createPlayer_returnsToList_andShowsPlayer() {
        waitForMainContent()

        composeRule.onNodeWithText(UiText.PLAYERS).performClick()
        composeRule.onNodeWithTag(TestTags.ADD_PLAYER_BUTTON).performClick()
        composeRule.onNodeWithTag(TestTags.NEW_PLAYER_NAME_INPUT).performTextInput("Алиса")
        composeRule.onNodeWithTag(TestTags.NEW_CHARACTER_NAME_INPUT).performTextInput("Сильвия")
        composeRule.onNodeWithTag(TestTags.CREATE_PLAYER_BUTTON).performClick()

        composeRule.onNodeWithTag(TestTags.PLAYERS_LIST_SCREEN).assertIsDisplayed()
        composeRule.onNodeWithText("Алиса (Сильвия) HP: 0").assertIsDisplayed()
    }

    private fun waitForMainContent() {
        composeRule.waitUntil(timeoutMillis = 15_000) {
            composeRule.onAllNodesWithTag(TestTags.BOTTOM_NAV).fetchSemanticsNodes().isNotEmpty()
        }
    }

    private object UiText {
        const val PLAYERS = "Игроки"
    }

    private object TestTags {
        const val BOTTOM_NAV = "bottom_nav"
        const val PLAYERS_LIST_SCREEN = "players_list_screen"
        const val PLAYER_CREATE_SCREEN = "player_create_screen"
        const val ADD_PLAYER_BUTTON = "add_player_button"
        const val NEW_PLAYER_NAME_INPUT = "new_player_name_input"
        const val NEW_CHARACTER_NAME_INPUT = "new_character_name_input"
        const val CREATE_PLAYER_BUTTON = "create_player_button"
    }
}
