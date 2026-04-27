package com.example.dtracker.domain.usecase

import com.example.dtracker.data.repository.InMemoryBattlesRepository
import com.example.dtracker.domain.model.BattleParticipant
import com.example.dtracker.domain.model.BattleParticipantSourceType
import org.junit.Assert.assertEquals
import org.junit.Test

class Stage9HpUseCasesTest {

    @Test
    fun applyDamage_updatesParticipantHpWithTempHpConsumedFirst() {
        val repository = InMemoryBattlesRepository()
        val battle = repository.createBattle("Stage9")
        repository.addParticipantToBattle(
            battle.id,
            participant(id = "p1", maxHp = 20, currentHp = 20, tempHp = 5)
        )

        ApplyDamageToParticipantUseCase(repository)(
            battleId = battle.id,
            participantId = "p1",
            amount = 7
        )

        val updated = repository.getBattleParticipants(battle.id).first()
        assertEquals(18, updated.currentHp)
        assertEquals(0, updated.tempHp)
    }

    @Test
    fun applyHealing_capsCurrentHpAtMaxHp() {
        val repository = InMemoryBattlesRepository()
        val battle = repository.createBattle("Stage9")
        repository.addParticipantToBattle(
            battle.id,
            participant(id = "p1", maxHp = 20, currentHp = 15, tempHp = 3)
        )

        ApplyHealingToParticipantUseCase(repository)(
            battleId = battle.id,
            participantId = "p1",
            amount = 10
        )

        val updated = repository.getBattleParticipants(battle.id).first()
        assertEquals(20, updated.currentHp)
        assertEquals(3, updated.tempHp)
    }

    @Test
    fun grantTemporaryHp_addsTempHpWithoutChangingCurrentHp() {
        val repository = InMemoryBattlesRepository()
        val battle = repository.createBattle("Stage9")
        repository.addParticipantToBattle(
            battle.id,
            participant(id = "p1", maxHp = 20, currentHp = 8, tempHp = 2)
        )

        GrantTemporaryHpToParticipantUseCase(repository)(
            battleId = battle.id,
            participantId = "p1",
            amount = 6
        )

        val updated = repository.getBattleParticipants(battle.id).first()
        assertEquals(8, updated.currentHp)
        assertEquals(8, updated.tempHp)
    }

    @Test
    fun fullHealing_fromZero_restoresToMaxHp() {
        val repository = InMemoryBattlesRepository()
        val battle = repository.createBattle("Stage9")
        repository.addParticipantToBattle(
            battle.id,
            participant(id = "p1", maxHp = 20, currentHp = 0, tempHp = 4)
        )

        ApplyHealingToParticipantUseCase(repository)(
            battleId = battle.id,
            participantId = "p1",
            amount = 999
        )

        val updated = repository.getBattleParticipants(battle.id).first()
        assertEquals(20, updated.currentHp)
        assertEquals(4, updated.tempHp)
    }

    @Test(expected = IllegalArgumentException::class)
    fun applyDamage_participantNotFound_throws() {
        val repository = InMemoryBattlesRepository()
        val battle = repository.createBattle("Stage9")

        ApplyDamageToParticipantUseCase(repository)(
            battleId = battle.id,
            participantId = "missing",
            amount = 1
        )
    }

    @Test(expected = IllegalArgumentException::class)
    fun applyDamage_negativeAmount_throws() {
        val repository = InMemoryBattlesRepository()
        val battle = repository.createBattle("Stage9")
        repository.addParticipantToBattle(
            battle.id,
            participant(id = "p1", maxHp = 20, currentHp = 10, tempHp = 2)
        )

        ApplyDamageToParticipantUseCase(repository)(
            battleId = battle.id,
            participantId = "p1",
            amount = -1
        )
    }

    @Test
    fun hpOperations_zeroAmount_areNoOp() {
        val repository = InMemoryBattlesRepository()
        val battle = repository.createBattle("Stage9")
        repository.addParticipantToBattle(
            battle.id,
            participant(id = "p1", maxHp = 20, currentHp = 8, tempHp = 3)
        )

        ApplyDamageToParticipantUseCase(repository)(battle.id, "p1", 0)
        ApplyHealingToParticipantUseCase(repository)(battle.id, "p1", 0)
        GrantTemporaryHpToParticipantUseCase(repository)(battle.id, "p1", 0)

        val updated = repository.getBattleParticipants(battle.id).first()
        assertEquals(8, updated.currentHp)
        assertEquals(3, updated.tempHp)
    }

    @Test(expected = IllegalArgumentException::class)
    fun applyHealing_negativeAmount_throws() {
        val repository = InMemoryBattlesRepository()
        val battle = repository.createBattle("Stage9")
        repository.addParticipantToBattle(
            battle.id,
            participant(id = "p1", maxHp = 20, currentHp = 10, tempHp = 2)
        )

        ApplyHealingToParticipantUseCase(repository)(
            battleId = battle.id,
            participantId = "p1",
            amount = -1
        )
    }

    @Test(expected = IllegalArgumentException::class)
    fun grantTemporaryHp_negativeAmount_throws() {
        val repository = InMemoryBattlesRepository()
        val battle = repository.createBattle("Stage9")
        repository.addParticipantToBattle(
            battle.id,
            participant(id = "p1", maxHp = 20, currentHp = 10, tempHp = 2)
        )

        GrantTemporaryHpToParticipantUseCase(repository)(
            battleId = battle.id,
            participantId = "p1",
            amount = -1
        )
    }

    @Test(expected = IllegalArgumentException::class)
    fun applyHealing_participantNotFound_throws() {
        val repository = InMemoryBattlesRepository()
        val battle = repository.createBattle("Stage9")

        ApplyHealingToParticipantUseCase(repository)(
            battleId = battle.id,
            participantId = "missing",
            amount = 5
        )
    }

    @Test(expected = IllegalArgumentException::class)
    fun grantTemporaryHp_participantNotFound_throws() {
        val repository = InMemoryBattlesRepository()
        val battle = repository.createBattle("Stage9")

        GrantTemporaryHpToParticipantUseCase(repository)(
            battleId = battle.id,
            participantId = "missing",
            amount = 5
        )
    }

    private fun participant(
        id: String,
        maxHp: Int,
        currentHp: Int,
        tempHp: Int
    ): BattleParticipant {
        return BattleParticipant(
            id = id,
            sourceType = BattleParticipantSourceType.PLAYER,
            sourceId = "source-$id",
            name = id,
            dexterity = 1,
            maxHp = maxHp,
            currentHp = currentHp,
            tempHp = tempHp,
            initiative = null
        )
    }
}
