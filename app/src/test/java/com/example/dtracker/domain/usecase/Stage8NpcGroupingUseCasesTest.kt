package com.example.dtracker.domain.usecase

import com.example.dtracker.data.repository.InMemoryBattlesRepository
import com.example.dtracker.domain.model.BattleParticipant
import com.example.dtracker.domain.model.BattleParticipantSourceType
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class Stage8NpcGroupingUseCasesTest {

    @Test
    fun createNpcGroup_assignsGroupToNpcOnly_andKeepsEachNpcHpIndependent() {
        val repository = InMemoryBattlesRepository()
        val battle = repository.createBattle("Stage8")

        val npcA = participant(id = "npc-a", sourceType = BattleParticipantSourceType.NPC, currentHp = 12)
        val npcB = participant(id = "npc-b", sourceType = BattleParticipantSourceType.NPC, currentHp = 7)
        val player = participant(id = "player-a", sourceType = BattleParticipantSourceType.PLAYER, currentHp = 15)

        repository.addParticipantToBattle(battle.id, npcA)
        repository.addParticipantToBattle(battle.id, npcB)
        repository.addParticipantToBattle(battle.id, player)

        CreateNpcGroupInBattleUseCase(repository)(
            battleId = battle.id,
            npcParticipantIds = setOf("npc-a", "npc-b"),
            groupId = "goblins-1",
            groupName = "Гоблины"
        )

        val participantsById = repository.getBattleParticipants(battle.id).associateBy { it.id }
        val updatedNpcA = participantsById.getValue("npc-a")
        val updatedNpcB = participantsById.getValue("npc-b")
        val updatedPlayer = participantsById.getValue("player-a")

        assertEquals("goblins-1", updatedNpcA.npcGroupId)
        assertEquals("goblins-1", updatedNpcB.npcGroupId)
        assertEquals("Гоблины", updatedNpcA.npcGroupName)
        assertEquals("Гоблины", updatedNpcB.npcGroupName)
        assertNull(updatedPlayer.npcGroupId)
        assertNull(updatedPlayer.npcGroupName)
        assertEquals(12, updatedNpcA.currentHp)
        assertEquals(7, updatedNpcB.currentHp)
        assertEquals(15, updatedPlayer.currentHp)
    }

    @Test
    fun setGroupInitiative_updatesWholeGroup_andResortsParticipants() {
        val repository = InMemoryBattlesRepository()
        val battle = repository.createBattle("Stage8")

        val npcA = participant(
            id = "npc-a",
            sourceType = BattleParticipantSourceType.NPC,
            initiative = 1
        )
        val npcB = participant(
            id = "npc-b",
            sourceType = BattleParticipantSourceType.NPC,
            initiative = 2
        )
        val player = participant(
            id = "player-a",
            sourceType = BattleParticipantSourceType.PLAYER,
            initiative = 15
        )

        repository.addParticipantToBattle(battle.id, npcA)
        repository.addParticipantToBattle(battle.id, npcB)
        repository.addParticipantToBattle(battle.id, player)

        CreateNpcGroupInBattleUseCase(repository)(
            battleId = battle.id,
            npcParticipantIds = setOf("npc-a", "npc-b"),
            groupId = "wolves",
            groupName = "Волки"
        )

        SetNpcGroupInitiativeUseCase(repository)(
            battleId = battle.id,
            groupId = "wolves",
            initiative = 20
        )

        val participants = repository.getBattleParticipants(battle.id)
        val participantsById = participants.associateBy { it.id }

        assertEquals(20, participantsById.getValue("npc-a").initiative)
        assertEquals(20, participantsById.getValue("npc-b").initiative)
        assertEquals(15, participantsById.getValue("player-a").initiative)
        assertTrue(participants.take(2).all { it.id == "npc-a" || it.id == "npc-b" })
    }

    @Test
    fun setGroupInitiative_withTrimmedGroupId_updatesWholeGroup() {
        val repository = InMemoryBattlesRepository()
        val battle = repository.createBattle("Stage8")
        repository.addParticipantToBattle(
            battle.id,
            participant(id = "npc-1", sourceType = BattleParticipantSourceType.NPC, initiative = 5)
        )
        CreateNpcGroupInBattleUseCase(repository)(
            battleId = battle.id,
            npcParticipantIds = setOf("npc-1"),
            groupId = "wolves",
            groupName = "Волки"
        )

        SetNpcGroupInitiativeUseCase(repository)(
            battleId = battle.id,
            groupId = " wolves ",
            initiative = 18
        )

        val updated = repository.getBattleParticipants(battle.id).first()
        assertEquals(18, updated.initiative)
    }

    @Test(expected = IllegalArgumentException::class)
    fun createNpcGroup_rejectsEmptyNpcIds() {
        val repository = InMemoryBattlesRepository()
        val battle = repository.createBattle("Stage8")

        CreateNpcGroupInBattleUseCase(repository)(
            battleId = battle.id,
            npcParticipantIds = emptySet(),
            groupId = "g-1",
            groupName = "Group"
        )
    }

    @Test(expected = IllegalArgumentException::class)
    fun createNpcGroup_rejectsPlayerParticipant() {
        val repository = InMemoryBattlesRepository()
        val battle = repository.createBattle("Stage8")
        repository.addParticipantToBattle(
            battle.id,
            participant(id = "player-1", sourceType = BattleParticipantSourceType.PLAYER)
        )

        CreateNpcGroupInBattleUseCase(repository)(
            battleId = battle.id,
            npcParticipantIds = setOf("player-1"),
            groupId = "g-1",
            groupName = "Group"
        )
    }

    @Test(expected = IllegalArgumentException::class)
    fun setGroupInitiative_unknownGroup_throws() {
        val repository = InMemoryBattlesRepository()
        val battle = repository.createBattle("Stage8")
        repository.addParticipantToBattle(
            battle.id,
            participant(id = "npc-1", sourceType = BattleParticipantSourceType.NPC)
        )

        SetNpcGroupInitiativeUseCase(repository)(
            battleId = battle.id,
            groupId = "missing-group",
            initiative = 10
        )
    }

    @Test(expected = IllegalArgumentException::class)
    fun createNpcGroup_blankGroupId_throws() {
        val repository = InMemoryBattlesRepository()
        val battle = repository.createBattle("Stage8")
        repository.addParticipantToBattle(
            battle.id,
            participant(id = "npc-1", sourceType = BattleParticipantSourceType.NPC)
        )

        CreateNpcGroupInBattleUseCase(repository)(
            battleId = battle.id,
            npcParticipantIds = setOf("npc-1"),
            groupId = "   ",
            groupName = "Group"
        )
    }

    @Test(expected = IllegalArgumentException::class)
    fun createNpcGroup_blankGroupName_throws() {
        val repository = InMemoryBattlesRepository()
        val battle = repository.createBattle("Stage8")
        repository.addParticipantToBattle(
            battle.id,
            participant(id = "npc-1", sourceType = BattleParticipantSourceType.NPC)
        )

        CreateNpcGroupInBattleUseCase(repository)(
            battleId = battle.id,
            npcParticipantIds = setOf("npc-1"),
            groupId = "g-1",
            groupName = "   "
        )
    }

    @Test(expected = IllegalArgumentException::class)
    fun setGroupInitiative_negativeValue_throws() {
        val repository = InMemoryBattlesRepository()
        val battle = repository.createBattle("Stage8")
        repository.addParticipantToBattle(
            battle.id,
            participant(id = "npc-1", sourceType = BattleParticipantSourceType.NPC)
        )
        CreateNpcGroupInBattleUseCase(repository)(
            battleId = battle.id,
            npcParticipantIds = setOf("npc-1"),
            groupId = "g-1",
            groupName = "Group"
        )

        SetNpcGroupInitiativeUseCase(repository)(
            battleId = battle.id,
            groupId = "g-1",
            initiative = -1
        )
    }

    private fun participant(
        id: String,
        sourceType: BattleParticipantSourceType,
        currentHp: Int = 10,
        initiative: Int? = null
    ): BattleParticipant {
        return BattleParticipant(
            id = id,
            sourceType = sourceType,
            sourceId = "source-$id",
            name = id,
            dexterity = if (sourceType == BattleParticipantSourceType.NPC) 2 else 1,
            maxHp = 20,
            currentHp = currentHp,
            tempHp = 0,
            initiative = initiative
        )
    }
}
