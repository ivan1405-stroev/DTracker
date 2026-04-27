package com.example.dtracker.domain.usecase

import com.example.dtracker.domain.model.Player
import com.example.dtracker.domain.repository.PlayersRepository

class CreatePlayerUseCase(
    private val playersRepository: PlayersRepository
) {
    operator fun invoke(
        playerName: String,
        characterName: String,
        characterClass: String,
        race: String,
        armorClass: Int,
        hitPoints: Int,
        strength: Int,
        dexterity: Int,
        constitution: Int,
        intelligence: Int,
        wisdom: Int,
        charisma: Int
    ): Player = playersRepository.createPlayer(
        playerName = playerName,
        characterName = characterName,
        characterClass = characterClass,
        race = race,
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
