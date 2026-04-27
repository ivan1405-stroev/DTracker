package com.example.dtracker.data.repository

import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Assert.fail
import org.junit.Test

class InMemoryNpcsRepositoryTest {

    @Test
    fun observeNpcs_initiallyEmpty() = runBlocking {
        val repository = InMemoryNpcsRepository()

        val npcs = repository.observeNpcs().first()

        assertTrue(npcs.isEmpty())
    }

    @Test
    fun createNpc_validData_npcAppearsInObservedList() = runBlocking {
        val repository = InMemoryNpcsRepository()

        val created = repository.createNpc(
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

        val npcs = repository.observeNpcs().first()
        assertEquals(1, npcs.size)
        assertEquals(created.id, npcs.first().id)
        assertEquals("Гоблин-разведчик", npcs.first().name)
        assertEquals(7, npcs.first().hitPoints)
    }

    @Test
    fun createNpc_stringsContainOuterSpaces_stringsAreTrimmed() = runBlocking {
        val repository = InMemoryNpcsRepository()

        val created = repository.createNpc(
            name = "  Гоблин-разведчик  ",
            armorClass = 15,
            hitPoints = 7,
            strength = 8,
            dexterity = 14,
            constitution = 10,
            intelligence = 10,
            wisdom = 8,
            charisma = 8
        )

        assertEquals("Гоблин-разведчик", created.name)
    }

    @Test
    fun createNpc_blankName_throwsIllegalArgumentException() = runBlocking {
        val repository = InMemoryNpcsRepository()

        try {
            repository.createNpc(
                name = "   ",
                armorClass = 15,
                hitPoints = 7,
                strength = 8,
                dexterity = 14,
                constitution = 10,
                intelligence = 10,
                wisdom = 8,
                charisma = 8
            )
            fail("Expected IllegalArgumentException for blank NPC name")
        } catch (_: IllegalArgumentException) {
            // Expected path.
        }
    }

    @Test
    fun createNpc_negativeHitPoints_throwsIllegalArgumentException() = runBlocking {
        val repository = InMemoryNpcsRepository()

        try {
            repository.createNpc(
                name = "Гоблин-разведчик",
                armorClass = 15,
                hitPoints = -1,
                strength = 8,
                dexterity = 14,
                constitution = 10,
                intelligence = 10,
                wisdom = 8,
                charisma = 8
            )
            fail("Expected IllegalArgumentException for negative hit points")
        } catch (_: IllegalArgumentException) {
            // Expected path.
        }
    }

    @Test
    fun createNpc_zeroHitPoints_allowed() = runBlocking {
        val repository = InMemoryNpcsRepository()

        val created = repository.createNpc(
            name = "Гоблин-разведчик",
            armorClass = 15,
            hitPoints = 0,
            strength = 8,
            dexterity = 14,
            constitution = 10,
            intelligence = 10,
            wisdom = 8,
            charisma = 8
        )

        assertEquals(0, created.hitPoints)
    }

    @Test
    fun createNpc_multipleCalls_idsAreUnique() = runBlocking {
        val repository = InMemoryNpcsRepository()

        val first = repository.createNpc(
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
        val second = repository.createNpc(
            name = "Орк-берсерк",
            armorClass = 13,
            hitPoints = 30,
            strength = 16,
            dexterity = 12,
            constitution = 16,
            intelligence = 7,
            wisdom = 11,
            charisma = 10
        )

        assertNotEquals(first.id, second.id)
    }

    @Test
    fun getNpcById_existingId_returnsNpc() = runBlocking {
        val repository = InMemoryNpcsRepository()
        val created = repository.createNpc(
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

        val found = repository.getNpcById(created.id)

        assertEquals(created.id, found?.id)
        assertEquals("Гоблин-разведчик", found?.name)
    }

    @Test
    fun getNpcById_unknownId_returnsNull() = runBlocking {
        val repository = InMemoryNpcsRepository()

        val found = repository.getNpcById("unknown-id")

        assertNull(found)
    }
}
