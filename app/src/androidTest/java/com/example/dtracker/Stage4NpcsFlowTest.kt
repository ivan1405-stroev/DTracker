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
class Stage4NpcsFlowTest {

    @get:Rule
    val composeRule = createAndroidComposeRule<MainActivity>()

    @Test
    fun npcs_addButton_opensCreateScreen() {
        waitForMainContent()

        composeRule.onNodeWithText(UiText.BESTIARY).performClick()
        composeRule.onNodeWithTag(TestTags.ADD_NPC_BUTTON).performClick()

        composeRule.onNodeWithTag(TestTags.NPC_CREATE_SCREEN).assertIsDisplayed()
    }

    @Test
    fun npcs_createNpc_returnsToList_andShowsNpc() {
        waitForMainContent()

        composeRule.onNodeWithText(UiText.BESTIARY).performClick()
        composeRule.onNodeWithTag(TestTags.ADD_NPC_BUTTON).performClick()
        composeRule.onNodeWithTag(TestTags.NEW_NPC_NAME_INPUT).performTextInput("Гоблин-разведчик")
        composeRule.onNodeWithTag(TestTags.CREATE_NPC_BUTTON).performClick()

        composeRule.onNodeWithTag(TestTags.NPCS_LIST_SCREEN).assertIsDisplayed()
        composeRule.onNodeWithText("Гоблин-разведчик HP: 0").assertIsDisplayed()
    }

    @Test
    fun npcs_createNpc_blankName_staysOnCreateScreen() {
        waitForMainContent()

        composeRule.onNodeWithText(UiText.BESTIARY).performClick()
        composeRule.onNodeWithTag(TestTags.ADD_NPC_BUTTON).performClick()
        composeRule.onNodeWithTag(TestTags.CREATE_NPC_BUTTON).performClick()

        composeRule.onNodeWithTag(TestTags.NPC_CREATE_SCREEN).assertIsDisplayed()
    }

    private fun waitForMainContent() {
        composeRule.waitUntil(timeoutMillis = 15_000) {
            composeRule.onAllNodesWithTag(TestTags.BOTTOM_NAV).fetchSemanticsNodes().isNotEmpty()
        }
    }

    private object UiText {
        const val BESTIARY = "Бестиарий"
    }

    private object TestTags {
        const val BOTTOM_NAV = "bottom_nav"
        const val NPCS_LIST_SCREEN = "npcs_list_screen"
        const val NPC_CREATE_SCREEN = "npc_create_screen"
        const val ADD_NPC_BUTTON = "add_npc_button"
        const val NEW_NPC_NAME_INPUT = "new_npc_name_input"
        const val CREATE_NPC_BUTTON = "create_npc_button"
    }
}
