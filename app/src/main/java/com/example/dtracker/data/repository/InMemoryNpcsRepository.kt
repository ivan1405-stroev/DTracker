package com.example.dtracker.data.repository

import com.example.dtracker.data.storage.InMemoryNpcsStorage
import com.example.dtracker.domain.model.Npc
import com.example.dtracker.domain.repository.NpcsRepository
import kotlinx.coroutines.flow.Flow
import java.util.UUID

class InMemoryNpcsRepository(
    private val storage: InMemoryNpcsStorage = InMemoryNpcsStorage()
) : NpcsRepository {

    override fun observeNpcs(): Flow<List<Npc>> = storage.npcs

    override fun createNpc(
        name: String,
        armorClass: Int,
        hitPoints: Int,
        strength: Int,
        dexterity: Int,
        constitution: Int,
        intelligence: Int,
        wisdom: Int,
        charisma: Int
    ): Npc {
        require(name.isNotBlank()) { "NPC name must not be blank" }
        require(hitPoints >= 0) { "Hit points must be >= 0" }

        val npc = Npc(
            id = UUID.randomUUID().toString(),
            name = name.trim(),
            armorClass = armorClass,
            hitPoints = hitPoints,
            strength = strength,
            dexterity = dexterity,
            constitution = constitution,
            intelligence = intelligence,
            wisdom = wisdom,
            charisma = charisma
        )
        storage.saveNpc(npc)
        return npc
    }

    override fun getNpcById(id: String): Npc? = storage.npcs.value.firstOrNull { it.id == id }
}
