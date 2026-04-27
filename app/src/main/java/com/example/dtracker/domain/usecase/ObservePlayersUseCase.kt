package com.example.dtracker.domain.usecase

import com.example.dtracker.domain.model.Player
import com.example.dtracker.domain.repository.PlayersRepository
import kotlinx.coroutines.flow.Flow

class ObservePlayersUseCase(
    private val playersRepository: PlayersRepository
) {
    operator fun invoke(): Flow<List<Player>> = playersRepository.observePlayers()
}
