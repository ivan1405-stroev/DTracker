package com.example.dtracker.presentation.players

import com.example.dtracker.domain.model.Player

data class PlayersUiState(
    val players: List<Player> = emptyList(),
    val draftPlayerName: String = "",
    val draftCharacterName: String = "",
    val draftCharacterClass: String = "",
    val draftRace: String = "",
    val draftArmorClass: String = "10",
    val draftHitPoints: String = "0",
    val draftStrength: String = "10",
    val draftDexterity: String = "10",
    val draftConstitution: String = "10",
    val draftIntelligence: String = "10",
    val draftWisdom: String = "10",
    val draftCharisma: String = "10",
    val formError: String? = null
)
