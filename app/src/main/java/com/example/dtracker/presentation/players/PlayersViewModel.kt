package com.example.dtracker.presentation.players

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.dtracker.domain.usecase.CreatePlayerUseCase
import com.example.dtracker.domain.usecase.ObservePlayersUseCase
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn

class PlayersViewModel(
    observePlayersUseCase: ObservePlayersUseCase,
    private val createPlayerUseCase: CreatePlayerUseCase
) : ViewModel() {
    private val draftState = MutableStateFlow(PlayersUiState())

    val uiState: StateFlow<PlayersUiState> = observePlayersUseCase()
        .combine(draftState.asStateFlow()) { players, draft ->
            draft.copy(players = players)
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = PlayersUiState()
        )

    fun onDraftPlayerNameChange(value: String) = updateDraft { copy(draftPlayerName = value, formError = null) }
    fun onDraftCharacterNameChange(value: String) = updateDraft { copy(draftCharacterName = value, formError = null) }
    fun onDraftCharacterClassChange(value: String) = updateDraft { copy(draftCharacterClass = value, formError = null) }
    fun onDraftRaceChange(value: String) = updateDraft { copy(draftRace = value, formError = null) }
    fun onDraftArmorClassChange(value: String) = updateDraft { copy(draftArmorClass = value, formError = null) }
    fun onDraftHitPointsChange(value: String) = updateDraft { copy(draftHitPoints = value, formError = null) }
    fun onDraftStrengthChange(value: String) = updateDraft { copy(draftStrength = value, formError = null) }
    fun onDraftDexterityChange(value: String) = updateDraft { copy(draftDexterity = value, formError = null) }
    fun onDraftConstitutionChange(value: String) = updateDraft { copy(draftConstitution = value, formError = null) }
    fun onDraftIntelligenceChange(value: String) = updateDraft { copy(draftIntelligence = value, formError = null) }
    fun onDraftWisdomChange(value: String) = updateDraft { copy(draftWisdom = value, formError = null) }
    fun onDraftCharismaChange(value: String) = updateDraft { copy(draftCharisma = value, formError = null) }

    fun onCreatePlayerClick(): Boolean {
        val draft = draftState.value
        val armorClass = draft.draftArmorClass.toIntOrNull()
            ?: return setError("КБ должно быть числом")
        val hitPoints = draft.draftHitPoints.toIntOrNull()
            ?: return setError("HP должно быть числом")
        val strength = draft.draftStrength.toIntOrNull()
            ?: return setError("СИЛ должна быть числом")
        val dexterity = draft.draftDexterity.toIntOrNull()
            ?: return setError("ЛОВ должна быть числом")
        val constitution = draft.draftConstitution.toIntOrNull()
            ?: return setError("ТЕЛ должна быть числом")
        val intelligence = draft.draftIntelligence.toIntOrNull()
            ?: return setError("ИНТ должна быть числом")
        val wisdom = draft.draftWisdom.toIntOrNull()
            ?: return setError("МДР должна быть числом")
        val charisma = draft.draftCharisma.toIntOrNull()
            ?: return setError("ХАР должна быть числом")

        if (draft.draftPlayerName.isBlank()) {
            return setError("Введите имя игрока")
        }
        if (draft.draftCharacterName.isBlank()) {
            return setError("Введите имя персонажа")
        }
        if (hitPoints < 0) {
            return setError("HP не может быть отрицательным")
        }

        createPlayerUseCase(
            playerName = draft.draftPlayerName,
            characterName = draft.draftCharacterName,
            characterClass = draft.draftCharacterClass,
            race = draft.draftRace,
            armorClass = armorClass,
            hitPoints = hitPoints,
            strength = strength,
            dexterity = dexterity,
            constitution = constitution,
            intelligence = intelligence,
            wisdom = wisdom,
            charisma = charisma
        )

        draftState.value = PlayersUiState(players = draft.players)
        return true
    }

    private fun setError(message: String): Boolean {
        updateDraft { copy(formError = message) }
        return false
    }

    private inline fun updateDraft(update: PlayersUiState.() -> PlayersUiState) {
        draftState.value = draftState.value.update()
    }
}
