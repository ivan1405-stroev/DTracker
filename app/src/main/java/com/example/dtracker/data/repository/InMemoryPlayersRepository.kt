package com.example.dtracker.data.repository

import com.example.dtracker.data.storage.InMemoryPlayersStorage
import com.example.dtracker.domain.model.Player
import com.example.dtracker.domain.repository.PlayersRepository
import kotlinx.coroutines.flow.Flow
import java.util.UUID

class InMemoryPlayersRepository(
    private val storage: InMemoryPlayersStorage = InMemoryPlayersStorage()
) : PlayersRepository {

    override fun observePlayers(): Flow<List<Player>> = storage.players

    override fun createPlayer(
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
    ): Player {
        require(playerName.isNotBlank()) { "Player name must not be blank" }
        require(characterName.isNotBlank()) { "Character name must not be blank" }
        require(hitPoints >= 0) { "Hit points must be >= 0" }

        val player = Player(
            id = UUID.randomUUID().toString(),
            playerName = playerName.trim(),
            characterName = characterName.trim(),
            characterClass = characterClass.trim(),
            race = race.trim(),
            armorClass = armorClass,
            hitPoints = hitPoints,
            strength = strength,
            dexterity = dexterity,
            constitution = constitution,
            intelligence = intelligence,
            wisdom = wisdom,
            charisma = charisma
        )
        storage.savePlayer(player)
        return player
    }

    override fun getPlayerById(id: String): Player? = storage.players.value.firstOrNull { it.id == id }
}
