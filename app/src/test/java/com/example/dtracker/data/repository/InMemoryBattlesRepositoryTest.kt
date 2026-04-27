package com.example.dtracker.data.repository

import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.fail
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import com.example.dtracker.domain.model.BattleStatus
import org.junit.Test

class InMemoryBattlesRepositoryTest {

    @Test
    fun observeBattles_initiallyEmpty() = runBlocking {
        val repository = InMemoryBattlesRepository()

        val battles = repository.observeBattles().first()

        assertTrue(battles.isEmpty())
    }

    @Test
    fun createBattle_validTitle_battleAppearsInObservedList() = runBlocking {
        val repository = InMemoryBattlesRepository()

        val created = repository.createBattle("Бой в трактире")

        val battles = repository.observeBattles().first()
        assertEquals(1, battles.size)
        assertEquals(created.id, battles.first().id)
        assertEquals("Бой в трактире", battles.first().title)
        assertEquals(BattleStatus.PLANNED, battles.first().status)
    }

    @Test
    fun battleStatus_containsLifecycleStates_plannedActiveFinished() {
        val statuses = BattleStatus.entries.toSet()

        assertTrue(statuses.contains(BattleStatus.PLANNED))
        assertTrue(statuses.contains(BattleStatus.ACTIVE))
        assertTrue(statuses.contains(BattleStatus.FINISHED))
    }

    @Test
    fun createBattle_blankTitle_throwsIllegalArgumentException() = runBlocking {
        val repository = InMemoryBattlesRepository()

        try {
            repository.createBattle("   ")
            fail("Expected IllegalArgumentException for blank title")
        } catch (_: IllegalArgumentException) {
            // Expected path.
        }
    }

    @Test
    fun createBattle_multipleCalls_idsAreUnique() = runBlocking {
        val repository = InMemoryBattlesRepository()

        val first = repository.createBattle("Бой #1")
        val second = repository.createBattle("Бой #2")

        assertNotEquals(first.id, second.id)
    }

    @Test
    fun getBattleById_existingId_returnsBattle() = runBlocking {
        val repository = InMemoryBattlesRepository()
        val created = repository.createBattle("Штурм башни")

        val found = repository.getBattleById(created.id)

        assertEquals(created.id, found?.id)
        assertEquals("Штурм башни", found?.title)
    }

    @Test
    fun getBattleById_unknownId_returnsNull() = runBlocking {
        val repository = InMemoryBattlesRepository()

        val found = repository.getBattleById("unknown-id")

        assertNull(found)
    }
}
