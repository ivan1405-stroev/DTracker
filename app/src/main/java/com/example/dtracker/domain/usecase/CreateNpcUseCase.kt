package com.example.dtracker.domain.usecase

import com.example.dtracker.domain.model.Npc
import com.example.dtracker.domain.repository.NpcsRepository

class CreateNpcUseCase(
    private val npcsRepository: NpcsRepository
) {
    operator fun invoke(
        name: String,
        armorClass: Int,
        hitPoints: Int,
        strength: Int,
        dexterity: Int,
        constitution: Int,
        intelligence: Int,
        wisdom: Int,
        charisma: Int
    ): Npc = npcsRepository.createNpc(
        name = name,
        armorClass = armorClass,
        hitPoints = hitPoints,
        strength = strength,
        dexterity = dexterity,
        constitution = constitution,
        intelligence = intelligence,
        wisdom = wisdom,
        charisma = charisma
    )
}
