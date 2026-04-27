package com.example.dtracker.domain.usecase

import com.example.dtracker.domain.model.BattleParticipant
import com.example.dtracker.domain.model.BattleParticipantSourceType
import com.example.dtracker.domain.repository.BattlesRepository
import com.example.dtracker.domain.repository.PlayersRepository
import java.util.UUID

class AddPlayerToBattleUseCase(
    private val battlesRepository: BattlesRepository,
    private val playersRepository: PlayersRepository
) {
    operator fun invoke(battleId: String, playerId: String): Boolean {
        val player = requireNotNull(playersRepository.getPlayerById(playerId)) {
            "Player not found: $playerId"
        }
        val alreadyInBattle = battlesRepository.getBattleParticipants(battleId).any { participant ->
            participant.sourceType == BattleParticipantSourceType.PLAYER &&
                participant.sourceId == player.id
        }
        if (alreadyInBattle) return false

        battlesRepository.addParticipantToBattle(
            battleId = battleId,
            participant = BattleParticipant(
                id = UUID.randomUUID().toString(),
                sourceType = BattleParticipantSourceType.PLAYER,
                sourceId = player.id,
                name = player.characterName,
                dexterity = player.dexterity,
                maxHp = player.hitPoints,
                currentHp = player.hitPoints,
                tempHp = 0,
                initiative = null
            )
        )
        return true
    }
}
