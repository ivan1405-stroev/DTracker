package com.example.dtracker.domain.model

import org.junit.Assert.assertEquals
import org.junit.Test

class BattleCommandsHpStage5Test {

    @Test
    fun addParticipant_addsParticipantToBattleState() {
        val battleState = BattleState(participants = emptyList())
        val participant = participant(
            id = "cp-1",
            currentHp = 20,
            maxHp = 20,
            tempHp = 0
        )

        val updated = BattleCommands.addParticipant(battleState, participant)

        assertEquals(1, updated.participants.size)
        assertEquals("cp-1", updated.participants.first().id)
    }

    @Test
    fun applyDamage_consumesTempHpBeforeCurrentHp() {
        val initial = BattleState(
            participants = listOf(
                participant(id = "cp-1", currentHp = 20, maxHp = 20, tempHp = 5)
            )
        )

        val updated = BattleCommands.applyDamage(initial, participantId = "cp-1", amount = 7)
        val target = updated.participants.first { it.id == "cp-1" }

        assertEquals(0, target.tempHp)
        assertEquals(18, target.currentHp)
    }

    @Test
    fun applyDamage_neverDropsCurrentHpBelowZero() {
        val initial = BattleState(
            participants = listOf(
                participant(id = "cp-1", currentHp = 3, maxHp = 20, tempHp = 0)
            )
        )

        val updated = BattleCommands.applyDamage(initial, participantId = "cp-1", amount = 999)
        val target = updated.participants.first { it.id == "cp-1" }

        assertEquals(0, target.currentHp)
    }

    @Test
    fun applyHealing_doesNotExceedMaxHp() {
        val initial = BattleState(
            participants = listOf(
                participant(id = "cp-1", currentHp = 15, maxHp = 20, tempHp = 4)
            )
        )

        val updated = BattleCommands.applyHealing(initial, participantId = "cp-1", amount = 99)
        val target = updated.participants.first { it.id == "cp-1" }

        assertEquals(20, target.currentHp)
    }

    @Test
    fun applyHealing_doesNotChangeTempHp() {
        val initial = BattleState(
            participants = listOf(
                participant(id = "cp-1", currentHp = 10, maxHp = 20, tempHp = 6)
            )
        )

        val updated = BattleCommands.applyHealing(initial, participantId = "cp-1", amount = 5)
        val target = updated.participants.first { it.id == "cp-1" }

        assertEquals(15, target.currentHp)
        assertEquals(6, target.tempHp)
    }

    @Test
    fun applyHealing_fromZeroByLargeValue_fullyRestoresToMaxHp() {
        val initial = BattleState(
            participants = listOf(
                participant(id = "cp-1", currentHp = 0, maxHp = 20, tempHp = 0)
            )
        )

        val updated = BattleCommands.applyHealing(initial, participantId = "cp-1", amount = 999)
        val target = updated.participants.first { it.id == "cp-1" }

        assertEquals(20, target.currentHp)
    }

    @Test
    fun applyHealing_withVeryLargeAmount_doesNotOverflowAndCapsAtMaxHp() {
        val initial = BattleState(
            participants = listOf(
                participant(id = "cp-1", currentHp = 1, maxHp = 20, tempHp = 0)
            )
        )

        val updated = BattleCommands.applyHealing(initial, participantId = "cp-1", amount = Int.MAX_VALUE)
        val target = updated.participants.first { it.id == "cp-1" }

        assertEquals(20, target.currentHp)
    }

    @Test
    fun grantTemporaryHp_withVeryLargeAmount_doesNotOverflow() {
        val initial = BattleState(
            participants = listOf(
                participant(id = "cp-1", currentHp = 10, maxHp = 20, tempHp = 1)
            )
        )

        val updated = BattleCommands.grantTemporaryHp(initial, participantId = "cp-1", amount = Int.MAX_VALUE)
        val target = updated.participants.first { it.id == "cp-1" }

        assertEquals(Int.MAX_VALUE, target.tempHp)
    }

    @Test
    fun damageHealingAndTempHp_withZeroAmount_doNotChangeParticipant() {
        val initial = BattleState(
            participants = listOf(
                participant(id = "cp-1", currentHp = 7, maxHp = 20, tempHp = 4)
            )
        )

        val afterDamage = BattleCommands.applyDamage(initial, participantId = "cp-1", amount = 0)
        val afterHealing = BattleCommands.applyHealing(afterDamage, participantId = "cp-1", amount = 0)
        val afterTempHp = BattleCommands.grantTemporaryHp(afterHealing, participantId = "cp-1", amount = 0)
        val target = afterTempHp.participants.first { it.id == "cp-1" }

        assertEquals(7, target.currentHp)
        assertEquals(4, target.tempHp)
    }

    @Test(expected = IllegalArgumentException::class)
    fun applyDamage_negativeAmount_throws() {
        val initial = BattleState(
            participants = listOf(
                participant(id = "cp-1", currentHp = 20, maxHp = 20, tempHp = 0)
            )
        )

        BattleCommands.applyDamage(initial, participantId = "cp-1", amount = -1)
    }

    @Test(expected = IllegalArgumentException::class)
    fun applyHealing_negativeAmount_throws() {
        val initial = BattleState(
            participants = listOf(
                participant(id = "cp-1", currentHp = 20, maxHp = 20, tempHp = 0)
            )
        )

        BattleCommands.applyHealing(initial, participantId = "cp-1", amount = -1)
    }

    @Test(expected = IllegalArgumentException::class)
    fun grantTemporaryHp_negativeAmount_throws() {
        val initial = BattleState(
            participants = listOf(
                participant(id = "cp-1", currentHp = 20, maxHp = 20, tempHp = 0)
            )
        )

        BattleCommands.grantTemporaryHp(initial, participantId = "cp-1", amount = -1)
    }

    @Test(expected = IllegalArgumentException::class)
    fun applyDamage_participantNotFound_throws() {
        val initial = BattleState(participants = emptyList())

        BattleCommands.applyDamage(initial, participantId = "missing", amount = 1)
    }

    private fun participant(
        id: String,
        currentHp: Int,
        maxHp: Int,
        tempHp: Int
    ): BattleParticipant {
        return BattleParticipant(
            id = id,
            sourceType = BattleParticipantSourceType.PLAYER,
            sourceId = "player-$id",
            name = "Participant $id",
            dexterity = 12,
            maxHp = maxHp,
            currentHp = currentHp,
            tempHp = tempHp,
            initiative = null
        )
    }
}
