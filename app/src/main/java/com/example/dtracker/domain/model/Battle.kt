package com.example.dtracker.domain.model

data class Battle(
    val id: String,
    val title: String,
    val createdAtMillis: Long,
    val status: BattleStatus
)
