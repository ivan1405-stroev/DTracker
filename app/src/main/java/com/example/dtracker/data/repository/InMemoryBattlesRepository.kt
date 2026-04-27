package com.example.dtracker.data.repository

import com.example.dtracker.data.storage.InMemoryBattlesStorage
import com.example.dtracker.domain.model.Battle
import com.example.dtracker.domain.model.BattleParticipant
import com.example.dtracker.domain.model.BattleStatus
import com.example.dtracker.domain.repository.BattlesRepository
import kotlinx.coroutines.flow.Flow
import java.util.UUID

class InMemoryBattlesRepository(
    private val storage: InMemoryBattlesStorage = InMemoryBattlesStorage()
) : BattlesRepository {

    override fun observeBattles(): Flow<List<Battle>> = storage.battles

    override fun createBattle(title: String): Battle {
        require(title.isNotBlank()) { "Battle title must not be blank" }
        val battle = Battle(
            id = UUID.randomUUID().toString(),
            title = title.trim(),
            createdAtMillis = System.currentTimeMillis(),
            status = BattleStatus.PLANNED
        )
        storage.saveBattle(battle)
        return battle
    }

    override fun getBattleById(id: String): Battle? = storage.battles.value.firstOrNull { it.id == id }

    override fun addParticipantToBattle(battleId: String, participant: BattleParticipant) {
        require(getBattleById(battleId) != null) { "Battle not found: $battleId" }
        storage.addParticipant(battleId, participant)
    }

    override fun observeBattleParticipants(battleId: String): Flow<List<BattleParticipant>> {
        return storage.observeParticipants(battleId)
    }

    override fun getBattleParticipants(battleId: String): List<BattleParticipant> {
        require(getBattleById(battleId) != null) { "Battle not found: $battleId" }
        return storage.getParticipants(battleId)
    }

    override fun setBattleParticipants(battleId: String, participants: List<BattleParticipant>) {
        require(getBattleById(battleId) != null) { "Battle not found: $battleId" }
        storage.setParticipants(battleId, participants)
    }
}
