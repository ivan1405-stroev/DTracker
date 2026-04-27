package com.example.dtracker.domain.usecase

import com.example.dtracker.domain.model.Battle
import com.example.dtracker.domain.repository.BattlesRepository

class GetBattleByIdUseCase(
    private val battlesRepository: BattlesRepository
) {
    operator fun invoke(id: String): Battle? = battlesRepository.getBattleById(id)
}
