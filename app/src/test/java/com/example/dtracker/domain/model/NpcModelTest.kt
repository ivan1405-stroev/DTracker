package com.example.dtracker.domain.model

import org.junit.Assert.assertEquals
import org.junit.Test

class NpcModelTest {

    @Test
    fun npc_containsRequiredFields() {
        val npc = Npc(
            id = "npc-1",
            name = "Гоблин-разведчик",
            armorClass = 15,
            hitPoints = 7,
            strength = 8,
            dexterity = 14,
            constitution = 10,
            intelligence = 10,
            wisdom = 8,
            charisma = 8
        )

        assertEquals("npc-1", npc.id)
        assertEquals("Гоблин-разведчик", npc.name)
        assertEquals(15, npc.armorClass)
        assertEquals(7, npc.hitPoints)
        assertEquals(8, npc.strength)
        assertEquals(14, npc.dexterity)
        assertEquals(10, npc.constitution)
        assertEquals(10, npc.intelligence)
        assertEquals(8, npc.wisdom)
        assertEquals(8, npc.charisma)
    }
}
