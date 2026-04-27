package com.example.dtracker.domain.repository

import com.example.dtracker.domain.model.Player
import kotlinx.coroutines.flow.Flow

interface PlayersRepository {
    fun observePlayers(): Flow<List<Player>>

    fun createPlayer(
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
    ): Player

    fun getPlayerById(id: String): Player?
}
