package com.example.dtracker.presentation.currentbattle

import com.example.dtracker.domain.model.BattleParticipant
import com.example.dtracker.domain.model.BattleParticipantSourceType
import org.junit.Assert.assertEquals
import org.junit.Test

class HealthStateMappingTest {

    @Test
    fun healthState_mapsThresholdsByEffectiveCurrentHpPercent() {
        assertEquals(HealthState.HEALTHY, participant(currentHp = 100, maxHp = 100).healthState())
        assertEquals(HealthState.GRAZED, participant(currentHp = 99, maxHp = 100).healthState())
        assertEquals(HealthState.WOUNDED, participant(currentHp = 74, maxHp = 100).healthState())
        assertEquals(HealthState.HEAVILY_WOUNDED, participant(currentHp = 49, maxHp = 100).healthState())
        assertEquals(HealthState.NEAR_DEATH, participant(currentHp = 24, maxHp = 100).healthState())
        assertEquals(HealthState.DEAD, participant(currentHp = 0, maxHp = 100).healthState())
    }

    @Test
    fun healthState_countsTemporaryHpInStatusCalculation() {
        assertEquals(
            HealthState.NEAR_DEATH,
            participant(currentHp = 0, maxHp = 100, tempHp = 10).healthState()
        )
        assertEquals(
            HealthState.HEALTHY,
            participant(currentHp = 90, maxHp = 100, tempHp = 20).healthState()
        )
    }

    @Test
    fun healthState_withNonPositiveMaxHp_staysDead() {
        assertEquals(
            HealthState.DEAD,
            participant(currentHp = 0, maxHp = 0, tempHp = 10).healthState()
        )
    }

    private fun participant(currentHp: Int, maxHp: Int, tempHp: Int = 0): BattleParticipant {
        return BattleParticipant(
            id = "p",
            sourceType = BattleParticipantSourceType.PLAYER,
            sourceId = "source-p",
            name = "p",
            dexterity = 1,
            maxHp = maxHp,
            currentHp = currentHp,
            tempHp = tempHp,
            initiative = null
        )
    }
}
