package com.example.dtracker.domain.usecase

import com.example.dtracker.domain.model.Battle
import com.example.dtracker.domain.repository.BattlesRepository

class CreateBattleUseCase(
    private val battlesRepository: BattlesRepository
) {
    operator fun invoke(title: String): Battle = battlesRepository.createBattle(title)
}
