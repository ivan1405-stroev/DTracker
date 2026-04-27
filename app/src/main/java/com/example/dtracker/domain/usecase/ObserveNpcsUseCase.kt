package com.example.dtracker.domain.usecase

import com.example.dtracker.domain.model.Npc
import com.example.dtracker.domain.repository.NpcsRepository
import kotlinx.coroutines.flow.Flow

class ObserveNpcsUseCase(
    private val npcsRepository: NpcsRepository
) {
    operator fun invoke(): Flow<List<Npc>> = npcsRepository.observeNpcs()
}
