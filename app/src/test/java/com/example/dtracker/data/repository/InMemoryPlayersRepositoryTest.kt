package com.example.dtracker.data.repository

import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Assert.fail
import org.junit.Test

class InMemoryPlayersRepositoryTest {

    @Test
    fun observePlayers_initiallyEmpty() = runBlocking {
        val repository = InMemoryPlayersRepository()

        val players = repository.observePlayers().first()

        assertTrue(players.isEmpty())
    }

    @Test
    fun createPlayer_validData_playerAppearsInObservedList() = runBlocking {
        val repository = InMemoryPlayersRepository()

        val created = repository.createPlayer(
            playerName = "Алиса",
            characterName = "Сильвия",
            characterClass = "Rogue",
            race = "Elf",
            armorClass = 15,
            hitPoints = 27,
            strength = 10,
            dexterity = 18,
            constitution = 12,
            intelligence = 14,
            wisdom = 13,
            charisma = 11
        )

        val players = repository.observePlayers().first()
        assertEquals(1, players.size)
        assertEquals(created.id, players.first().id)
        assertEquals("Алиса", players.first().playerName)
        assertEquals("Сильвия", players.first().characterName)
        assertEquals(27, players.first().hitPoints)
    }

    @Test
    fun createPlayer_namesContainOuterSpaces_namesAreTrimmed() = runBlocking {
        val repository = InMemoryPlayersRepository()

        val created = repository.createPlayer(
            playerName = "  Алиса  ",
            characterName = "  Сильвия  ",
            characterClass = "  Rogue  ",
            race = "  Elf  ",
            armorClass = 15,
            hitPoints = 27,
            strength = 10,
            dexterity = 18,
            constitution = 12,
            intelligence = 14,
            wisdom = 13,
            charisma = 11
        )

        assertEquals("Алиса", created.playerName)
        assertEquals("Сильвия", created.characterName)
        assertEquals("Rogue", created.characterClass)
        assertEquals("Elf", created.race)
    }

    @Test
    fun createPlayer_blankPlayerName_throwsIllegalArgumentException() = runBlocking {
        val repository = InMemoryPlayersRepository()

        try {
            repository.createPlayer(
                playerName = "   ",
                characterName = "Сильвия",
                characterClass = "Rogue",
                race = "Elf",
                armorClass = 15,
                hitPoints = 27,
                strength = 10,
                dexterity = 18,
                constitution = 12,
                intelligence = 14,
                wisdom = 13,
                charisma = 11
            )
            fail("Expected IllegalArgumentException for blank player name")
        } catch (_: IllegalArgumentException) {
            // Expected path.
        }
    }

    @Test
    fun createPlayer_blankCharacterName_throwsIllegalArgumentException() = runBlocking {
        val repository = InMemoryPlayersRepository()

        try {
            repository.createPlayer(
                playerName = "Алиса",
                characterName = "   ",
                characterClass = "Rogue",
                race = "Elf",
                armorClass = 15,
                hitPoints = 27,
                strength = 10,
                dexterity = 18,
                constitution = 12,
                intelligence = 14,
                wisdom = 13,
                charisma = 11
            )
            fail("Expected IllegalArgumentException for blank character name")
        } catch (_: IllegalArgumentException) {
            // Expected path.
        }
    }

    @Test
    fun createPlayer_negativeHitPoints_throwsIllegalArgumentException() = runBlocking {
        val repository = InMemoryPlayersRepository()

        try {
            repository.createPlayer(
                playerName = "Алиса",
                characterName = "Сильвия",
                characterClass = "Rogue",
                race = "Elf",
                armorClass = 15,
                hitPoints = -1,
                strength = 10,
                dexterity = 18,
                constitution = 12,
                intelligence = 14,
                wisdom = 13,
                charisma = 11
            )
            fail("Expected IllegalArgumentException for negative hit points")
        } catch (_: IllegalArgumentException) {
            // Expected path.
        }
    }

    @Test
    fun createPlayer_zeroHitPoints_allowed() = runBlocking {
        val repository = InMemoryPlayersRepository()

        val created = repository.createPlayer(
            playerName = "Алиса",
            characterName = "Сильвия",
            characterClass = "Rogue",
            race = "Elf",
            armorClass = 15,
            hitPoints = 0,
            strength = 10,
            dexterity = 18,
            constitution = 12,
            intelligence = 14,
            wisdom = 13,
            charisma = 11
        )

        assertEquals(0, created.hitPoints)
    }

    @Test
    fun createPlayer_multipleCalls_idsAreUnique() = runBlocking {
        val repository = InMemoryPlayersRepository()

        val first = repository.createPlayer(
            playerName = "Алиса",
            characterName = "Сильвия",
            characterClass = "Rogue",
            race = "Elf",
            armorClass = 15,
            hitPoints = 27,
            strength = 10,
            dexterity = 18,
            constitution = 12,
            intelligence = 14,
            wisdom = 13,
            charisma = 11
        )
        val second = repository.createPlayer(
            playerName = "Боб",
            characterName = "Торин",
            characterClass = "Fighter",
            race = "Dwarf",
            armorClass = 17,
            hitPoints = 34,
            strength = 17,
            dexterity = 12,
            constitution = 16,
            intelligence = 10,
            wisdom = 11,
            charisma = 9
        )

        assertNotEquals(first.id, second.id)
    }

    @Test
    fun getPlayerById_existingId_returnsPlayer() = runBlocking {
        val repository = InMemoryPlayersRepository()
        val created = repository.createPlayer(
            playerName = "Алиса",
            characterName = "Сильвия",
            characterClass = "Rogue",
            race = "Elf",
            armorClass = 15,
            hitPoints = 27,
            strength = 10,
            dexterity = 18,
            constitution = 12,
            intelligence = 14,
            wisdom = 13,
            charisma = 11
        )

        val found = repository.getPlayerById(created.id)

        assertEquals(created.id, found?.id)
        assertEquals("Алиса", found?.playerName)
    }

    @Test
    fun getPlayerById_unknownId_returnsNull() = runBlocking {
        val repository = InMemoryPlayersRepository()

        val found = repository.getPlayerById("unknown-id")

        assertNull(found)
    }
}
