package com.example.dtracker.presentation.bestiary

import com.example.dtracker.domain.model.Npc

data class NpcsUiState(
    val npcs: List<Npc> = emptyList(),
    val draftName: String = "",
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
