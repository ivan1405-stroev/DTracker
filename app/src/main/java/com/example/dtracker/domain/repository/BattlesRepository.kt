package com.example.dtracker.domain.repository

import com.example.dtracker.domain.model.Battle
import com.example.dtracker.domain.model.BattleParticipant
import kotlinx.coroutines.flow.Flow

interface BattlesRepository {
    fun observeBattles(): Flow<List<Battle>>

    fun createBattle(title: String): Battle

    fun getBattleById(id: String): Battle?

    fun addParticipantToBattle(battleId: String, participant: BattleParticipant)

    fun observeBattleParticipants(battleId: String): Flow<List<BattleParticipant>>

    fun getBattleParticipants(battleId: String): List<BattleParticipant>

    fun setBattleParticipants(battleId: String, participants: List<BattleParticipant>)
}
