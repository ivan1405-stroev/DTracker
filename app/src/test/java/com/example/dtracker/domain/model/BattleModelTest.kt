package com.example.dtracker.domain.model

import org.junit.Assert.assertEquals
import org.junit.Test

class BattleModelTest {

    @Test
    fun battle_containsRequiredFields() {
        val battle = Battle(
            id = "battle-1",
            title = "Засада у моста",
            createdAtMillis = 123456789L,
            status = BattleStatus.PLANNED
        )

        assertEquals("battle-1", battle.id)
        assertEquals("Засада у моста", battle.title)
        assertEquals(123456789L, battle.createdAtMillis)
        assertEquals(BattleStatus.PLANNED, battle.status)
    }
}
