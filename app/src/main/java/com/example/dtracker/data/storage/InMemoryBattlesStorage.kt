package com.example.dtracker.data.storage

import com.example.dtracker.domain.model.Battle
import com.example.dtracker.domain.model.BattleParticipant
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.map

class InMemoryBattlesStorage(
    initialBattles: List<Battle> = emptyList(),
    initialParticipantsByBattle: Map<String, List<BattleParticipant>> = emptyMap(),
    private val onChanged: (() -> Unit)? = null
) {
    private val internalBattles = MutableStateFlow(initialBattles)
    private val internalParticipantsByBattle = MutableStateFlow(initialParticipantsByBattle)
    val battles: StateFlow<List<Battle>> = internalBattles.asStateFlow()
    val participantsByBattle: StateFlow<Map<String, List<BattleParticipant>>> =
        internalParticipantsByBattle.asStateFlow()

    fun saveBattle(battle: Battle) {
        internalBattles.value = internalBattles.value + battle
        onChanged?.invoke()
    }

    fun addParticipant(battleId: String, participant: BattleParticipant) {
        val current = internalParticipantsByBattle.value[battleId].orEmpty()
        internalParticipantsByBattle.value = internalParticipantsByBattle.value + (battleId to (current + participant))
        onChanged?.invoke()
    }

    fun setParticipants(battleId: String, participants: List<BattleParticipant>) {
        internalParticipantsByBattle.value = internalParticipantsByBattle.value + (battleId to participants)
        onChanged?.invoke()
    }

    fun replaceAll(
        battles: List<Battle>,
        participantsByBattle: Map<String, List<BattleParticipant>>
    ) {
        internalBattles.value = battles
        internalParticipantsByBattle.value = participantsByBattle
        onChanged?.invoke()
    }

    fun observeParticipants(battleId: String) = internalParticipantsByBattle
        .map { byBattle -> byBattle[battleId].orEmpty() }

    fun getParticipants(battleId: String): List<BattleParticipant> {
        return internalParticipantsByBattle.value[battleId].orEmpty()
    }
}
