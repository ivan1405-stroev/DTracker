package com.example.dtracker.domain.usecase

import com.example.dtracker.data.repository.InMemoryBattlesRepository
import com.example.dtracker.data.repository.InMemoryNpcsRepository
import com.example.dtracker.data.repository.InMemoryPlayersRepository
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class Stage6AddParticipantsUseCasesTest {

    @Test
    fun addPlayerToBattle_addsPlayerParticipant_andSecondAddReturnsFalse() {
        val battlesRepository = InMemoryBattlesRepository()
        val playersRepository = InMemoryPlayersRepository()
        val battle = battlesRepository.createBattle("Stage6")
        val player = playersRepository.createPlayer(
            playerName = "Alice",
            characterName = "Lyra",
            characterClass = "Wizard",
            race = "Elf",
            armorClass = 14,
            hitPoints = 18,
            strength = 8,
            dexterity = 16,
            constitution = 12,
            intelligence = 17,
            wisdom = 13,
            charisma = 10
        )
        val useCase = AddPlayerToBattleUseCase(battlesRepository, playersRepository)

        val firstAdded = useCase(battle.id, player.id)
        val secondAdded = useCase(battle.id, player.id)
        val participants = battlesRepository.getBattleParticipants(battle.id)

        assertTrue(firstAdded)
        assertFalse(secondAdded)
        assertEquals(1, participants.size)
        assertEquals("Lyra", participants.first().name)
    }

    @Test(expected = IllegalArgumentException::class)
    fun addPlayerToBattle_whenPlayerNotFound_throws() {
        val battlesRepository = InMemoryBattlesRepository()
        val playersRepository = InMemoryPlayersRepository()
        val battle = battlesRepository.createBattle("Stage6")

        AddPlayerToBattleUseCase(battlesRepository, playersRepository)(
            battleId = battle.id,
            playerId = "missing-player"
        )
    }

    @Test
    fun addManualNpcToBattle_createsNpcAndAddsParticipant() {
        val battlesRepository = InMemoryBattlesRepository()
        val npcsRepository = InMemoryNpcsRepository()
        val battle = battlesRepository.createBattle("Stage6")

        AddManualNpcToBattleUseCase(battlesRepository, npcsRepository)(
            battleId = battle.id,
            name = "Goblin Scout"
        )

        val participants = battlesRepository.getBattleParticipants(battle.id)
        assertEquals(1, participants.size)
        assertEquals("Goblin Scout", participants.first().name)
    }

    @Test(expected = IllegalArgumentException::class)
    fun addManualNpcToBattle_blankName_throws() {
        val battlesRepository = InMemoryBattlesRepository()
        val npcsRepository = InMemoryNpcsRepository()
        val battle = battlesRepository.createBattle("Stage6")

        AddManualNpcToBattleUseCase(battlesRepository, npcsRepository)(
            battleId = battle.id,
            name = "   "
        )
    }

    @Test
    fun addNpcFromBestiaryToBattle_addsNpcParticipant() {
        val battlesRepository = InMemoryBattlesRepository()
        val npcsRepository = InMemoryNpcsRepository()
        val battle = battlesRepository.createBattle("Stage6")
        val npc = npcsRepository.createNpc(
            name = "Wolf",
            armorClass = 13,
            hitPoints = 11,
            strength = 12,
            dexterity = 15,
            constitution = 12,
            intelligence = 3,
            wisdom = 12,
            charisma = 6
        )

        AddNpcFromBestiaryToBattleUseCase(battlesRepository, npcsRepository)(
            battleId = battle.id,
            npcId = npc.id
        )

        val participants = battlesRepository.getBattleParticipants(battle.id)
        assertEquals(1, participants.size)
        assertEquals("Wolf", participants.first().name)
    }

    @Test(expected = IllegalArgumentException::class)
    fun addNpcFromBestiaryToBattle_whenNpcNotFound_throws() {
        val battlesRepository = InMemoryBattlesRepository()
        val npcsRepository = InMemoryNpcsRepository()
        val battle = battlesRepository.createBattle("Stage6")

        AddNpcFromBestiaryToBattleUseCase(battlesRepository, npcsRepository)(
            battleId = battle.id,
            npcId = "missing-npc"
        )
    }
}
