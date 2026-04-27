package com.example.dtracker.domain.model

import org.junit.Assert.assertEquals
import org.junit.Test

class BattleInitiativeStage5Test {

    @Test
    fun setManualInitiative_acceptsZeroAndPositiveInteger() {
        val initial = BattleState(
            participants = listOf(participant(id = "cp-1", dexterity = 3, initiative = null))
        )

        val withZero = BattleCommands.setManualInitiative(initial, "cp-1", 0)
        val withPositive = BattleCommands.setManualInitiative(withZero, "cp-1", 17)

        val target = withPositive.participants.first { it.id == "cp-1" }
        assertEquals(17, target.initiative)
    }

    @Test(expected = IllegalArgumentException::class)
    fun setManualInitiative_rejectsNegativeValue() {
        val initial = BattleState(
            participants = listOf(participant(id = "cp-1", dexterity = 3, initiative = null))
        )

        BattleCommands.setManualInitiative(initial, "cp-1", -1)
    }

    @Test
    fun rollInitiative_setsValueAsD20PlusDex() {
        val initial = BattleState(
            participants = listOf(participant(id = "cp-1", dexterity = 4, initiative = null))
        )

        val updated = BattleCommands.rollInitiative(
            initial,
            participantId = "cp-1",
            d20 = { 13 }
        )

        val target = updated.participants.first { it.id == "cp-1" }
        assertEquals(17, target.initiative)
    }

    @Test
    fun sortByInitiative_ordersByInitiativeDescending() {
        val initial = BattleState(
            participants = listOf(
                participant(id = "a", dexterity = 1, initiative = 8),
                participant(id = "b", dexterity = 10, initiative = 20),
                participant(id = "c", dexterity = 5, initiative = 12)
            )
        )

        val sorted = BattleCommands.sortByInitiative(initial) { 0 }

        assertEquals(listOf("b", "c", "a"), sorted.participants.map { it.id })
    }

    @Test
    fun sortByInitiative_tieBreaksByDexDescending() {
        val initial = BattleState(
            participants = listOf(
                participant(id = "a", dexterity = 2, initiative = 15),
                participant(id = "b", dexterity = 5, initiative = 15),
                participant(id = "c", dexterity = 1, initiative = 10)
            )
        )

        val sorted = BattleCommands.sortByInitiative(initial) { 0 }

        assertEquals(listOf("b", "a", "c"), sorted.participants.map { it.id })
    }

    @Test
    fun sortByInitiative_whenInitiativeAndDexEqual_usesInjectedRandomSourceDeterministically() {
        val initial = BattleState(
            participants = listOf(
                participant(id = "a", dexterity = 3, initiative = 15),
                participant(id = "b", dexterity = 3, initiative = 15),
                participant(id = "c", dexterity = 1, initiative = 10)
            )
        )

        val sorted = BattleCommands.sortByInitiative(initial) { bound ->
            assertEquals(2, bound)
            1
        }

        assertEquals(listOf("b", "a", "c"), sorted.participants.map { it.id })
    }

    @Test(expected = IllegalArgumentException::class)
    fun setManualInitiative_whenParticipantNotFound_throws() {
        val initial = BattleState(participants = emptyList())

        BattleCommands.setManualInitiative(initial, "missing", 10)
    }

    @Test(expected = IllegalArgumentException::class)
    fun rollInitiative_whenParticipantNotFound_throws() {
        val initial = BattleState(participants = emptyList())

        BattleCommands.rollInitiative(initial, "missing") { 10 }
    }

    @Test
    fun sortByInitiative_emptyParticipants_returnsEmpty() {
        val initial = BattleState(participants = emptyList())

        val sorted = BattleCommands.sortByInitiative(initial) { 0 }

        assertEquals(emptyList<String>(), sorted.participants.map { it.id })
    }

    private fun participant(
        id: String,
        dexterity: Int,
        initiative: Int?
    ): BattleParticipant {
        return BattleParticipant(
            id = id,
            sourceType = BattleParticipantSourceType.PLAYER,
            sourceId = "player-$id",
            name = "Participant $id",
            dexterity = dexterity,
            maxHp = 20,
            currentHp = 20,
            tempHp = 0,
            initiative = initiative
        )
    }
}
