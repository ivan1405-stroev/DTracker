package com.example.dtracker.domain.repository

import com.example.dtracker.domain.model.Npc
import kotlinx.coroutines.flow.Flow

interface NpcsRepository {
    fun observeNpcs(): Flow<List<Npc>>

    fun createNpc(
        name: String,
        armorClass: Int,
        hitPoints: Int,
        strength: Int,
        dexterity: Int,
        constitution: Int,
        intelligence: Int,
        wisdom: Int,
        charisma: Int
    ): Npc

    fun getNpcById(id: String): Npc?
}
