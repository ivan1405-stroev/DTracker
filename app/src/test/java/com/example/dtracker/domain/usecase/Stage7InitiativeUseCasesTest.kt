package com.example.dtracker.domain.usecase

import com.example.dtracker.data.repository.InMemoryBattlesRepository
import com.example.dtracker.domain.model.BattleParticipant
import com.example.dtracker.domain.model.BattleParticipantSourceType
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class Stage7InitiativeUseCasesTest {

    @Test
    fun manualInitiativeInput_setsExactValueForParticipant() {
        val repository = InMemoryBattlesRepository()
        val battle = repository.createBattle("Stage7")
        val participant = participant(id = "p1", dexterity = 2)
        repository.addParticipantToBattle(battle.id, participant)

        SetManualInitiativeUseCase(repository)(
            battleId = battle.id,
            participantId = participant.id,
            initiative = 14
        )

        val updated = repository.getBattleParticipants(battle.id).first()
        assertEquals(14, updated.initiative)
    }

    @Test
    fun autoInitiativeGeneration_setsValueWithinD20PlusDexRange() {
        val repository = InMemoryBattlesRepository()
        val battle = repository.createBattle("Stage7")
        val participant = participant(id = "p1", dexterity = 3)
        repository.addParticipantToBattle(battle.id, participant)

        RollInitiativeUseCase(repository)(
            battleId = battle.id,
            participantId = participant.id
        )

        val initiative = repository.getBattleParticipants(battle.id).first().initiative ?: -1
        assertTrue(initiative in 4..23)
    }

    @Test
    fun sortingParticipants_ordersByInitiativeThenDexDescending() {
        val repository = InMemoryBattlesRepository()
        val battle = repository.createBattle("Stage7")
        repository.addParticipantToBattle(battle.id, participant(id = "a", dexterity = 1, initiative = 10))
        repository.addParticipantToBattle(battle.id, participant(id = "b", dexterity = 5, initiative = 10))
        repository.addParticipantToBattle(battle.id, participant(id = "c", dexterity = 2, initiative = 18))

        SortBattleParticipantsByInitiativeUseCase(repository)(battle.id)

        assertEquals(listOf("c", "b", "a"), repository.getBattleParticipants(battle.id).map { it.id })
    }

    @Test(expected = IllegalArgumentException::class)
    fun manualInitiativeInput_negativeValue_throws() {
        val repository = InMemoryBattlesRepository()
        val battle = repository.createBattle("Stage7")
        val participant = participant(id = "p1", dexterity = 2)
        repository.addParticipantToBattle(battle.id, participant)

        SetManualInitiativeUseCase(repository)(
            battleId = battle.id,
            participantId = participant.id,
            initiative = -1
        )
    }

    @Test(expected = IllegalArgumentException::class)
    fun manualInitiativeInput_participantNotFound_throws() {
        val repository = InMemoryBattlesRepository()
        val battle = repository.createBattle("Stage7")

        SetManualInitiativeUseCase(repository)(
            battleId = battle.id,
            participantId = "missing",
            initiative = 5
        )
    }

    @Test
    fun sortParticipants_emptyList_staysEmpty() {
        val repository = InMemoryBattlesRepository()
        val battle = repository.createBattle("Stage7")

        SortBattleParticipantsByInitiativeUseCase(repository)(battle.id)

        assertTrue(repository.getBattleParticipants(battle.id).isEmpty())
    }

    private fun participant(
        id: String,
        dexterity: Int,
        initiative: Int? = null
    ): BattleParticipant {
        return BattleParticipant(
            id = id,
            sourceType = BattleParticipantSourceType.PLAYER,
            sourceId = "source-$id",
            name = "P$id",
            dexterity = dexterity,
            maxHp = 10,
            currentHp = 10,
            tempHp = 0,
            initiative = initiative
        )
    }
}
