package com.example.dtracker.presentation.allbattles

import com.example.dtracker.domain.model.Battle

data class AllBattlesUiState(
    val battles: List<Battle> = emptyList(),
    val draftTitle: String = "",
    val draftError: String? = null
)
