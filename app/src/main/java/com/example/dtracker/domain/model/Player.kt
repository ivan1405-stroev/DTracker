package com.example.dtracker.domain.model

data class Player(
    val id: String,
    val playerName: String,
    val characterName: String,
    val characterClass: String,
    val race: String,
    val armorClass: Int,
    val hitPoints: Int,
    val strength: Int,
    val dexterity: Int,
    val constitution: Int,
    val intelligence: Int,
    val wisdom: Int,
    val charisma: Int
)
