package com.example.dtracker.domain.model

import org.junit.Assert.assertEquals
import org.junit.Test

class PlayerModelTest {

    @Test
    fun player_containsRequiredFields() {
        val player = Player(
            id = "player-1",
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

        assertEquals("player-1", player.id)
        assertEquals("Алиса", player.playerName)
        assertEquals("Сильвия", player.characterName)
        assertEquals("Rogue", player.characterClass)
        assertEquals("Elf", player.race)
        assertEquals(15, player.armorClass)
        assertEquals(27, player.hitPoints)
        assertEquals(10, player.strength)
        assertEquals(18, player.dexterity)
        assertEquals(12, player.constitution)
        assertEquals(14, player.intelligence)
        assertEquals(13, player.wisdom)
        assertEquals(11, player.charisma)
    }
}
