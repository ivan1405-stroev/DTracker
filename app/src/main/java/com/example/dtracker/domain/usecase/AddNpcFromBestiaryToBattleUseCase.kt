package com.example.dtracker.domain.usecase

import com.example.dtracker.domain.model.BattleParticipant
import com.example.dtracker.domain.model.BattleParticipantSourceType
import com.example.dtracker.domain.repository.BattlesRepository
import com.example.dtracker.domain.repository.NpcsRepository
import java.util.UUID

class AddNpcFromBestiaryToBattleUseCase(
    private val battlesRepository: BattlesRepository,
    private val npcsRepository: NpcsRepository
) {
    operator fun invoke(battleId: String, npcId: String) {
        val npc = requireNotNull(npcsRepository.getNpcById(npcId)) { "NPC not found: $npcId" }
        battlesRepository.addParticipantToBattle(
            battleId = battleId,
            participant = BattleParticipant(
                id = UUID.randomUUID().toString(),
                sourceType = BattleParticipantSourceType.NPC,
                sourceId = npc.id,
                name = npc.name,
                dexterity = npc.dexterity,
                maxHp = npc.hitPoints,
                currentHp = npc.hitPoints,
                tempHp = 0,
                initiative = null
            )
        )
    }
}
