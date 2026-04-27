package com.example.dtracker

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertCountEquals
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
class Stage6AddParticipantsFlowTest {

    @get:Rule
    val composeRule = createAndroidComposeRule<MainActivity>()

    @Test
    fun currentBattle_addFromPlayersList_addsSelectedPlayerToParticipants() {
        waitForMainContent()
        val playerName = unique("Алиса")
        val characterName = unique("Сильвия")
        createPlayer(name = playerName, characterName = characterName)
        openCreatedBattle(title = unique("Stage6 Бой игроков"))

        composeRule.onNodeWithTag(TestTags.ADD_PLAYER_FROM_PLAYERS_BUTTON).performClick()
        composeRule.onNodeWithText("$playerName ($characterName)").performClick()
        composeRule.onNodeWithTag(TestTags.CONFIRM_ADD_PLAYER_TO_BATTLE_BUTTON).performClick()

        composeRule.onNodeWithText(characterName, substring = true).assertIsDisplayed()
    }

    @Test
    fun currentBattle_addSamePlayerTwice_secondAddIsIgnored() {
        waitForMainContent()
        val playerName = unique("Рин")
        val characterName = unique("Лучница")
        createPlayer(name = playerName, characterName = characterName)
        openCreatedBattle(title = unique("Stage6 Дубликаты игроков"))

        composeRule.onNodeWithTag(TestTags.ADD_PLAYER_FROM_PLAYERS_BUTTON).performClick()
        composeRule.onNodeWithText("$playerName ($characterName)").performClick()
        composeRule.onNodeWithTag(TestTags.CONFIRM_ADD_PLAYER_TO_BATTLE_BUTTON).performClick()

        composeRule.onNodeWithTag(TestTags.ADD_PLAYER_FROM_PLAYERS_BUTTON).performClick()
        composeRule.onNodeWithText("$playerName ($characterName)").performClick()
        composeRule.onNodeWithTag(TestTags.CONFIRM_ADD_PLAYER_TO_BATTLE_BUTTON).performClick()

        composeRule.onAllNodesWithTag("battle_participant_name").assertCountEquals(1)
    }

    @Test
    fun currentBattle_addManualNpc_addsNpcToParticipants() {
        waitForMainContent()
        openCreatedBattle(title = unique("Stage6 Бой с ручным NPC"))
        val npcName = unique("Скелет-страж")

        composeRule.onNodeWithTag(TestTags.ADD_MANUAL_NPC_BUTTON).performClick()
        composeRule.onNodeWithTag(TestTags.NPC_CREATE_SCREEN).assertIsDisplayed()
        composeRule.onNodeWithTag(TestTags.NEW_NPC_NAME_INPUT).performTextInput(npcName)
        composeRule.onNodeWithTag(TestTags.CREATE_NPC_BUTTON).performClick()

        composeRule.onNodeWithText(npcName, substring = true).assertIsDisplayed()
    }

    @Test
    fun currentBattle_addManualNpc_savesNpcInBestiary() {
        waitForMainContent()
        openCreatedBattle(title = unique("Stage6 Сохранение ручного NPC"))
        val npcName = unique("Шаман культа")

        composeRule.onNodeWithTag(TestTags.ADD_MANUAL_NPC_BUTTON).performClick()
        composeRule.onNodeWithTag(TestTags.NPC_CREATE_SCREEN).assertIsDisplayed()
        composeRule.onNodeWithTag(TestTags.NEW_NPC_NAME_INPUT).performTextInput(npcName)
        composeRule.onNodeWithTag(TestTags.CREATE_NPC_BUTTON).performClick()
        composeRule.onNodeWithText(npcName, substring = true).assertIsDisplayed()

        composeRule.onNodeWithText(UiText.BESTIARY).performClick()
        composeRule.onNodeWithTag(TestTags.NPCS_LIST_SCREEN).assertIsDisplayed()
        composeRule.onNodeWithText("$npcName HP: 0").assertIsDisplayed()
    }

    @Test
    fun currentBattle_addNpcFromBestiary_addsSelectedNpcToParticipants() {
        waitForMainContent()
        val npcName = unique("Гоблин-разведчик")
        createNpcInBestiary(name = npcName)
        openCreatedBattle(title = unique("Stage6 Бой с NPC из бестиария"))

        composeRule.onNodeWithTag(TestTags.ADD_NPC_FROM_BESTIARY_BUTTON).performClick()
        composeRule.onNodeWithText(npcName).performClick()
        composeRule.onNodeWithTag(TestTags.CONFIRM_ADD_NPC_TO_BATTLE_BUTTON).performClick()

        composeRule.onNodeWithText(npcName, substring = true).assertIsDisplayed()
    }

    @Test
    fun currentBattle_showsMixedParticipantsAfterAddingFromAllSources() {
        waitForMainContent()
        val playerName = unique("Бран")
        val characterName = unique("Щит")
        val bestiaryNpc = unique("Орк-ветеран")
        val manualNpc = unique("Культист")
        createPlayer(name = playerName, characterName = characterName)
        createNpcInBestiary(name = bestiaryNpc)
        openCreatedBattle(title = unique("Stage6 Смешанный бой"))

        composeRule.onNodeWithTag(TestTags.ADD_PLAYER_FROM_PLAYERS_BUTTON).performClick()
        composeRule.onNodeWithText("$playerName ($characterName)").performClick()
        composeRule.onNodeWithTag(TestTags.CONFIRM_ADD_PLAYER_TO_BATTLE_BUTTON).performClick()

        composeRule.onNodeWithTag(TestTags.ADD_MANUAL_NPC_BUTTON).performClick()
        composeRule.onNodeWithTag(TestTags.NPC_CREATE_SCREEN).assertIsDisplayed()
        composeRule.onNodeWithTag(TestTags.NEW_NPC_NAME_INPUT).performTextInput(manualNpc)
        composeRule.onNodeWithTag(TestTags.CREATE_NPC_BUTTON).performClick()

        composeRule.onNodeWithTag(TestTags.ADD_NPC_FROM_BESTIARY_BUTTON).performClick()
        composeRule.onAllNodesWithTag(TestTags.NPC_SELECT_ITEM)[0].performClick()
        composeRule.onNodeWithTag(TestTags.CONFIRM_ADD_NPC_TO_BATTLE_BUTTON).performClick()

        composeRule.onAllNodesWithTag("battle_participant_name").assertCountEquals(3)
        composeRule.onNodeWithText(characterName, substring = true).assertIsDisplayed()
        composeRule.onNodeWithText(manualNpc, substring = true).assertIsDisplayed()
    }

    private fun createPlayer(name: String, characterName: String) {
        composeRule.onNodeWithText(UiText.PLAYERS).performClick()
        composeRule.onNodeWithTag(TestTags.ADD_PLAYER_BUTTON).performClick()
        composeRule.onNodeWithTag(TestTags.NEW_PLAYER_NAME_INPUT).performTextInput(name)
        composeRule.onNodeWithTag(TestTags.NEW_CHARACTER_NAME_INPUT).performTextInput(characterName)
        composeRule.onNodeWithTag(TestTags.CREATE_PLAYER_BUTTON).performClick()
        composeRule.onNodeWithTag(TestTags.PLAYERS_LIST_SCREEN).assertIsDisplayed()
    }

    private fun createNpcInBestiary(name: String) {
        composeRule.onNodeWithText(UiText.BESTIARY).performClick()
        composeRule.onNodeWithTag(TestTags.ADD_NPC_BUTTON).performClick()
        composeRule.onNodeWithTag(TestTags.NEW_NPC_NAME_INPUT).performTextInput(name)
        composeRule.onNodeWithTag(TestTags.CREATE_NPC_BUTTON).performClick()
        composeRule.onNodeWithTag(TestTags.NPCS_LIST_SCREEN).assertIsDisplayed()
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
        composeRule.waitUntil(timeoutMillis = 15_000) {
            composeRule.onAllNodesWithTag(TestTags.BOTTOM_NAV).fetchSemanticsNodes().isNotEmpty()
        }
    }

    private fun unique(base: String): String {
        return "$base-${System.currentTimeMillis()}"
    }

    private object UiText {
        const val ALL_BATTLES = "Все бои"
        const val PLAYERS = "Игроки"
        const val BESTIARY = "Бестиарий"
    }

    private object TestTags {
        const val BOTTOM_NAV = "bottom_nav"
        const val CURRENT_BATTLE_SCREEN = "current_battle_screen"

        const val PLAYERS_LIST_SCREEN = "players_list_screen"
        const val ADD_PLAYER_BUTTON = "add_player_button"
        const val NEW_PLAYER_NAME_INPUT = "new_player_name_input"
        const val NEW_CHARACTER_NAME_INPUT = "new_character_name_input"
        const val CREATE_PLAYER_BUTTON = "create_player_button"

        const val NPCS_LIST_SCREEN = "npcs_list_screen"
        const val NPC_CREATE_SCREEN = "npc_create_screen"
        const val ADD_NPC_BUTTON = "add_npc_button"
        const val NEW_NPC_NAME_INPUT = "new_npc_name_input"
        const val CREATE_NPC_BUTTON = "create_npc_button"

        const val ADD_BATTLE_BUTTON = "add_battle_button"
        const val NEW_BATTLE_TITLE_INPUT = "new_battle_title_input"
        const val CREATE_BATTLE_BUTTON = "create_battle_button"

        const val ADD_PLAYER_FROM_PLAYERS_BUTTON = "add_player_from_players_button"
        const val CONFIRM_ADD_PLAYER_TO_BATTLE_BUTTON = "confirm_add_player_to_battle_button"
        const val ADD_MANUAL_NPC_BUTTON = "add_manual_npc_button"
        const val ADD_NPC_FROM_BESTIARY_BUTTON = "add_npc_from_bestiary_button"
        const val CONFIRM_ADD_NPC_TO_BATTLE_BUTTON = "confirm_add_npc_to_battle_button"
        const val NPC_SELECT_ITEM = "npc_select_item"
    }
}
