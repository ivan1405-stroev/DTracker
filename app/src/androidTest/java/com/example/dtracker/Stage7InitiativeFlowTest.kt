package com.example.dtracker

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertTextContains
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextInput
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class Stage7InitiativeFlowTest {

    @get:Rule
    val composeRule = createAndroidComposeRule<MainActivity>()

    @Test
    fun currentBattle_manualInitiativeAndSort_ordersByInitiativeDescending() {
        waitForMainContent()
        val npc1 = unique("Воин")
        val npc2 = unique("Маг")
        openCreatedBattle(title = unique("Stage7 Ручная инициатива"))

        addManualNpcToCurrentBattle(npc1)
        addManualNpcToCurrentBattle(npc2)

        setManualInitiativeAtRow(rowIndex = 0, initiative = "5")
        setManualInitiativeAtRow(rowIndex = 1, initiative = "18")
        composeRule.onNodeWithTag(TestTags.SORT_INITIATIVE_BUTTON).performClick()

        composeRule.onAllNodesWithTag(TestTags.BATTLE_PARTICIPANT_NAME)[0].assertTextContains(npc2)
        composeRule.onAllNodesWithTag(TestTags.BATTLE_PARTICIPANT_NAME)[1].assertTextContains(npc1)
    }

    @Test
    fun currentBattle_autoInitiativeGeneration_displaysRolledInitiative() {
        waitForMainContent()
        val npc = unique("Плут")
        openCreatedBattle(title = unique("Stage7 Авто инициатива"))
        addManualNpcToCurrentBattle(npc)

        composeRule.onAllNodesWithText("Бросить d20 + dex")[0].performClick()
        composeRule.onNodeWithText("Инициатива:", substring = true).assertIsDisplayed()
    }

    @Test
    fun currentBattle_nextTurn_movesToNextParticipant() {
        waitForMainContent()
        val npc1 = unique("Рога")
        val npc2 = unique("Жрец")
        openCreatedBattle(title = unique("Stage7 Порядок хода"))

        addManualNpcToCurrentBattle(npc1)
        addManualNpcToCurrentBattle(npc2)

        composeRule.onAllNodesWithTag(TestTags.BATTLE_PARTICIPANT_NAME)[0].assertTextContains(npc1)
        composeRule.onNodeWithTag(TestTags.NEXT_TURN_BUTTON).performClick()
        composeRule.waitUntil(timeoutMillis = TEST_WAIT_TIMEOUT_MS) {
            val nodes = composeRule.onAllNodesWithTag(TestTags.BATTLE_PARTICIPANT_NAME).fetchSemanticsNodes()
            nodes.isNotEmpty() && nodes.first().config.toString().contains(npc2)
        }
        composeRule.onAllNodesWithTag(TestTags.BATTLE_PARTICIPANT_NAME)[0].assertTextContains(npc2)
    }

    private fun setManualInitiativeAtRow(rowIndex: Int, initiative: String) {
        composeRule.onAllNodesWithTag(TestTags.SET_MANUAL_INITIATIVE_BUTTON)[rowIndex].performClick()
        composeRule.waitUntil(timeoutMillis = TEST_WAIT_TIMEOUT_MS) {
            composeRule.onAllNodesWithTag(TestTags.MANUAL_INITIATIVE_INPUT).fetchSemanticsNodes().isNotEmpty()
        }
        composeRule.onNodeWithTag(TestTags.MANUAL_INITIATIVE_INPUT).performTextInput(initiative)
        composeRule.onNodeWithTag(TestTags.CONFIRM_MANUAL_INITIATIVE_BUTTON).performClick()
    }

    private fun addManualNpcToCurrentBattle(name: String) {
        composeRule.onNodeWithTag(TestTags.ADD_MANUAL_NPC_BUTTON).performClick()
        composeRule.onNodeWithTag(TestTags.NPC_CREATE_SCREEN).assertIsDisplayed()
        composeRule.onNodeWithTag(TestTags.NEW_NPC_NAME_INPUT).performTextInput(name)
        composeRule.onNodeWithTag(TestTags.CREATE_NPC_BUTTON).performClick()
        composeRule.onNodeWithTag(TestTags.CURRENT_BATTLE_SCREEN).assertIsDisplayed()
    }

    private fun openCreatedBattle(title: String) {
        composeRule.onNodeWithText(UiText.ALL_BATTLES).performClick()
        composeRule.onNodeWithTag(TestTags.ADD_BATTLE_BUTTON).performClick()
        composeRule.onNodeWithTag(TestTags.NEW_BATTLE_TITLE_INPUT).performTextInput(title)
        composeRule.onNodeWithTag(TestTags.CREATE_BATTLE_BUTTON).performClick()
        composeRule.onNodeWithText(title).performClick()
        composeRule.onNodeWithTag(TestTags.CURRENT_BATTLE_SCREEN).assertIsDisplayed()
    }

    private fun waitForMainContent() {
        composeRule.waitUntil(timeoutMillis = TEST_WAIT_TIMEOUT_MS) {
            composeRule.onAllNodesWithTag(TestTags.BOTTOM_NAV).fetchSemanticsNodes().isNotEmpty()
        }
    }

    private fun unique(base: String): String {
        return "$base-${System.currentTimeMillis()}"
    }

    private object UiText {
        const val ALL_BATTLES = "Все бои"
    }

    private companion object {
        const val TEST_WAIT_TIMEOUT_MS = 15_000L
    }

    private object TestTags {
        const val BOTTOM_NAV = "bottom_nav"
        const val CURRENT_BATTLE_SCREEN = "current_battle_screen"
        const val ADD_BATTLE_BUTTON = "add_battle_button"
        const val NEW_BATTLE_TITLE_INPUT = "new_battle_title_input"
        const val CREATE_BATTLE_BUTTON = "create_battle_button"
        const val ADD_MANUAL_NPC_BUTTON = "add_manual_npc_button"
        const val NPC_CREATE_SCREEN = "npc_create_screen"
        const val NEW_NPC_NAME_INPUT = "new_npc_name_input"
        const val CREATE_NPC_BUTTON = "create_npc_button"
        const val BATTLE_PARTICIPANT_NAME = "battle_participant_name"
        const val SORT_INITIATIVE_BUTTON = "sort_initiative_button"
        const val NEXT_TURN_BUTTON = "next_turn_button"
        const val SET_MANUAL_INITIATIVE_BUTTON = "set_manual_initiative_button"
        const val MANUAL_INITIATIVE_INPUT = "manual_initiative_input"
        const val CONFIRM_MANUAL_INITIATIVE_BUTTON = "confirm_manual_initiative_button"
    }
}
