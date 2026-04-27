package com.example.dtracker.domain.model

data class Npc(
    val id: String,
    val name: String,
    val armorClass: Int,
    val hitPoints: Int,
    val strength: Int,
    val dexterity: Int,
    val constitution: Int,
    val intelligence: Int,
    val wisdom: Int,
    val charisma: Int
)
