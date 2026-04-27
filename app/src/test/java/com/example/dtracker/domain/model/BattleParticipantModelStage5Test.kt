package com.example.dtracker.domain.model

import org.junit.Assert.assertEquals
import org.junit.Test

class BattleParticipantModelStage5Test {

    @Test
    fun battleParticipant_canRepresentPlayerSource() {
        val participant = BattleParticipant(
            id = "cp-1",
            sourceType = BattleParticipantSourceType.PLAYER,
            sourceId = "player-1",
            name = "Сильвия",
            dexterity = 18,
            maxHp = 27,
            currentHp = 27,
            tempHp = 0,
            initiative = null
        )

        assertEquals(BattleParticipantSourceType.PLAYER, participant.sourceType)
        assertEquals("player-1", participant.sourceId)
        assertEquals("Сильвия", participant.name)
    }

    @Test
    fun battleParticipant_canRepresentNpcSource() {
        val participant = BattleParticipant(
            id = "cp-2",
            sourceType = BattleParticipantSourceType.NPC,
            sourceId = "npc-1",
            name = "Гоблин-разведчик",
            dexterity = 14,
            maxHp = 7,
            currentHp = 7,
            tempHp = 0,
            initiative = null
        )

        assertEquals(BattleParticipantSourceType.NPC, participant.sourceType)
        assertEquals("npc-1", participant.sourceId)
        assertEquals("Гоблин-разведчик", participant.name)
    }

    @Test(expected = IllegalArgumentException::class)
    fun battleParticipant_rejectsCurrentHpBelowZero() {
        BattleParticipant(
            id = "cp-3",
            sourceType = BattleParticipantSourceType.PLAYER,
            sourceId = "player-2",
            name = "Бран",
            dexterity = 10,
            maxHp = 20,
            currentHp = -1,
            tempHp = 0,
            initiative = null
        )
    }

    @Test(expected = IllegalArgumentException::class)
    fun battleParticipant_rejectsCurrentHpAboveMaxHp() {
        BattleParticipant(
            id = "cp-4",
            sourceType = BattleParticipantSourceType.NPC,
            sourceId = "npc-2",
            name = "Орк",
            dexterity = 12,
            maxHp = 15,
            currentHp = 16,
            tempHp = 0,
            initiative = null
        )
    }

    @Test
    fun battleParticipant_allowsTempHpAboveMaxHp() {
        val participant = BattleParticipant(
            id = "cp-5",
            sourceType = BattleParticipantSourceType.PLAYER,
            sourceId = "player-3",
            name = "Клирик",
            dexterity = 8,
            maxHp = 12,
            currentHp = 12,
            tempHp = 20,
            initiative = null
        )

        assertEquals(20, participant.tempHp)
    }
}
