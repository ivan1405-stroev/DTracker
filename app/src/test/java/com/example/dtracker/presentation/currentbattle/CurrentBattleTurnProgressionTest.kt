package com.example.dtracker.presentation.currentbattle

import com.example.dtracker.domain.model.BattleParticipant
import com.example.dtracker.domain.model.BattleParticipantSourceType
import org.junit.Assert.assertEquals
import org.junit.Test

class CurrentBattleTurnProgressionTest {

    @Test
    fun nextTurn_usesDisplayedOrderAndCyclesAfterLast() {
        val displayed = listOf(
            participant("b"),
            participant("a"),
            participant("c")
        )

        val nextFromMiddle = nextTurnParticipantId(displayed, currentTurnParticipantId = "a")
        val nextFromLast = nextTurnParticipantId(displayed, currentTurnParticipantId = "c")

        assertEquals("c", nextFromMiddle)
        assertEquals("b", nextFromLast)
    }

    @Test
    fun nextTurn_fallsBackToFirstWhenCurrentParticipantMissing() {
        val displayed = listOf(participant("x"), participant("y"))

        val next = nextTurnParticipantId(displayed, currentTurnParticipantId = "missing")

        assertEquals("x", next)
    }

    @Test
    fun nextTurn_keepsCurrentWhenDisplayedListIsEmpty() {
        val next = nextTurnParticipantId(emptyList(), currentTurnParticipantId = "current-id")

        assertEquals("current-id", next)
    }

    private fun participant(id: String): BattleParticipant {
        return BattleParticipant(
            id = id,
            sourceType = BattleParticipantSourceType.PLAYER,
            sourceId = "source-$id",
            name = "P$id",
            dexterity = 10,
            maxHp = 10,
            currentHp = 10,
            tempHp = 0,
            initiative = null
        )
    }
}
