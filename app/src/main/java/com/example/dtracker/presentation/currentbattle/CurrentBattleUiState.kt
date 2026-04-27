package com.example.dtracker.presentation.currentbattle

import com.example.dtracker.domain.model.BattleParticipant
import com.example.dtracker.domain.model.Npc
import com.example.dtracker.domain.model.Player

data class CurrentBattleUiState(
    val title: String = "Текущий бой",
    val participants: List<BattleParticipant> = emptyList(),
    val players: List<Player> = emptyList(),
    val npcs: List<Npc> = emptyList(),
    val selectedPlayerId: String? = null,
    val selectedNpcId: String? = null,
    val showPlayersSelection: Boolean = false,
    val showBestiarySelection: Boolean = false,
    val selectedInitiativeParticipantId: String? = null,
    val initiativeInput: String = "",
    val initiativeInputError: String? = null,
    val selectedHpParticipantId: String? = null,
    val hpActionType: HpActionType? = null,
    val hpInput: String = "",
    val hpInputError: String? = null,
    val currentTurnParticipantId: String? = null
)

enum class HpActionType {
    DAMAGE,
    HEALING,
    TEMP_HP
}

enum class HealthState {
    HEALTHY,
    GRAZED,
    WOUNDED,
    HEAVILY_WOUNDED,
    NEAR_DEATH,
    DEAD
}

fun BattleParticipant.healthState(): HealthState {
    if (maxHp <= 0) return HealthState.DEAD
    val effectiveCurrentHp = currentHp + tempHp
    val hpPercent = ((effectiveCurrentHp * 100) / maxHp).coerceAtMost(100)
    return when {
        hpPercent == 100 -> HealthState.HEALTHY
        hpPercent in 75..99 -> HealthState.GRAZED
        hpPercent in 50..74 -> HealthState.WOUNDED
        hpPercent in 25..49 -> HealthState.HEAVILY_WOUNDED
        hpPercent in 1..24 -> HealthState.NEAR_DEATH
        else -> HealthState.DEAD
    }
}

fun HealthState.asLocalizedLabel(): String {
    return when (this) {
        HealthState.HEALTHY -> "здоров"
        HealthState.GRAZED -> "задет"
        HealthState.WOUNDED -> "ранен"
        HealthState.HEAVILY_WOUNDED -> "тяжело ранен"
        HealthState.NEAR_DEATH -> "при смерти"
        HealthState.DEAD -> "мертв"
    }
}
