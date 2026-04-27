package com.example.dtracker.presentation.currentbattle

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.dtracker.domain.model.BattleParticipant
import com.example.dtracker.domain.usecase.AddNpcFromBestiaryToBattleUseCase
import com.example.dtracker.domain.usecase.AddPlayerToBattleUseCase
import com.example.dtracker.domain.usecase.ApplyDamageToParticipantUseCase
import com.example.dtracker.domain.usecase.ApplyHealingToParticipantUseCase
import com.example.dtracker.domain.usecase.GrantTemporaryHpToParticipantUseCase
import com.example.dtracker.domain.usecase.ObserveBattleParticipantsUseCase
import com.example.dtracker.domain.usecase.ObserveNpcsUseCase
import com.example.dtracker.domain.usecase.ObservePlayersUseCase
import com.example.dtracker.domain.usecase.RollInitiativeUseCase
import com.example.dtracker.domain.usecase.SetManualInitiativeUseCase
import com.example.dtracker.domain.usecase.SortBattleParticipantsByInitiativeUseCase
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn

class CurrentBattleViewModel(
    battleId: String,
    title: String,
    observeBattleParticipantsUseCase: ObserveBattleParticipantsUseCase,
    observePlayersUseCase: ObservePlayersUseCase,
    observeNpcsUseCase: ObserveNpcsUseCase,
    private val addPlayerToBattleUseCase: AddPlayerToBattleUseCase,
    private val addNpcFromBestiaryToBattleUseCase: AddNpcFromBestiaryToBattleUseCase,
    private val setManualInitiativeUseCase: SetManualInitiativeUseCase,
    private val rollInitiativeUseCase: RollInitiativeUseCase,
    private val sortBattleParticipantsByInitiativeUseCase: SortBattleParticipantsByInitiativeUseCase,
    private val applyDamageToParticipantUseCase: ApplyDamageToParticipantUseCase,
    private val applyHealingToParticipantUseCase: ApplyHealingToParticipantUseCase,
    private val grantTemporaryHpToParticipantUseCase: GrantTemporaryHpToParticipantUseCase
) : ViewModel() {
    private val battleIdState = battleId
    private val draftState = MutableStateFlow(CurrentBattleUiState(title = title))

    val uiState: StateFlow<CurrentBattleUiState> = combine(
        observeBattleParticipantsUseCase(battleIdState),
        observePlayersUseCase(),
        observeNpcsUseCase(),
        draftState.asStateFlow()
    ) { participants, players, npcs, draft ->
        val normalizedTurnParticipantId = draft.currentTurnParticipantId
            ?.takeIf { turnId -> participants.any { it.id == turnId } }
            ?: participants.firstOrNull()?.id
        draft.copy(
            participants = participants,
            players = players,
            npcs = npcs,
            currentTurnParticipantId = normalizedTurnParticipantId
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = CurrentBattleUiState(title = title)
    )

    fun onAddPlayerFromListClick() = updateDraft {
        copy(showPlayersSelection = !showPlayersSelection)
    }

    fun onPlayerSelected(playerId: String) = updateDraft {
        val added = addPlayerToBattleUseCase(battleIdState, playerId)
        if (!added) return@updateDraft this
        copy(selectedPlayerId = null, showPlayersSelection = false)
    }

    fun onConfirmAddPlayerClick() {
        val selectedPlayerId = draftState.value.selectedPlayerId ?: return
        onPlayerSelected(selectedPlayerId)
    }

    fun onAddNpcFromBestiaryClick() = updateDraft {
        copy(showBestiarySelection = !showBestiarySelection)
    }

    fun onNpcSelected(npcId: String) = updateDraft {
        addNpcFromBestiaryToBattleUseCase(battleIdState, npcId)
        copy(
            selectedNpcId = null,
            showBestiarySelection = false
        )
    }

    fun onConfirmAddNpcClick() {
        val selectedNpcId = draftState.value.selectedNpcId ?: return
        addNpcFromBestiaryToBattleUseCase(battleIdState, selectedNpcId)
        updateDraft {
            copy(
                selectedNpcId = null,
                showBestiarySelection = false
            )
        }
    }

    fun onSetManualInitiativeClick(participantId: String) = updateDraft {
        copy(
            selectedInitiativeParticipantId = participantId,
            initiativeInput = "",
            initiativeInputError = null
        )
    }

    fun onInitiativeInputChange(value: String) = updateDraft {
        copy(
            initiativeInput = value.filter { it.isDigit() },
            initiativeInputError = null
        )
    }

    fun onConfirmManualInitiativeClick() {
        val participantId = draftState.value.selectedInitiativeParticipantId ?: return
        val initiative = draftState.value.initiativeInput.toIntOrNull()
            ?: return updateDraft { copy(initiativeInputError = "Введите инициативу числом") }
        setManualInitiativeUseCase(
            battleId = battleIdState,
            participantId = participantId,
            initiative = initiative
        )
        updateDraft {
            copy(
                selectedInitiativeParticipantId = null,
                initiativeInput = "",
                initiativeInputError = null
            )
        }
    }

    fun onDismissManualInitiativeDialog() = updateDraft {
        copy(
            selectedInitiativeParticipantId = null,
            initiativeInput = "",
            initiativeInputError = null
        )
    }

    fun onAutoRollInitiativeClick(participantId: String) {
        rollInitiativeUseCase(
            battleId = battleIdState,
            participantId = participantId
        )
    }

    fun onSortByInitiativeClick() {
        sortBattleParticipantsByInitiativeUseCase(battleIdState)
    }

    fun onDamageClick(participantId: String) = updateDraft {
        copy(
            selectedHpParticipantId = participantId,
            hpActionType = HpActionType.DAMAGE,
            hpInput = "",
            hpInputError = null
        )
    }

    fun onHealingClick(participantId: String) = updateDraft {
        copy(
            selectedHpParticipantId = participantId,
            hpActionType = HpActionType.HEALING,
            hpInput = "",
            hpInputError = null
        )
    }

    fun onGrantTempHpClick(participantId: String) = updateDraft {
        copy(
            selectedHpParticipantId = participantId,
            hpActionType = HpActionType.TEMP_HP,
            hpInput = "",
            hpInputError = null
        )
    }

    fun onHpInputChange(value: String) = updateDraft {
        copy(
            hpInput = value.filter { it.isDigit() },
            hpInputError = null
        )
    }

    fun onConfirmHpActionClick() {
        val participantId = draftState.value.selectedHpParticipantId ?: return
        val amount = draftState.value.hpInput.toIntOrNull()
            ?: return updateDraft { copy(hpInputError = "Введите значение числом") }
        when (draftState.value.hpActionType) {
            HpActionType.DAMAGE -> applyDamageToParticipantUseCase(
                battleId = battleIdState,
                participantId = participantId,
                amount = amount
            )

            HpActionType.HEALING -> applyHealingToParticipantUseCase(
                battleId = battleIdState,
                participantId = participantId,
                amount = amount
            )

            HpActionType.TEMP_HP -> grantTemporaryHpToParticipantUseCase(
                battleId = battleIdState,
                participantId = participantId,
                amount = amount
            )

            null -> return
        }
        onDismissHpDialog()
    }

    fun onDismissHpDialog() = updateDraft {
        copy(
            selectedHpParticipantId = null,
            hpActionType = null,
            hpInput = "",
            hpInputError = null
        )
    }

    fun onNextTurnClick() {
        val displayedParticipants = uiState.value.participants
        val currentTurnParticipantId = uiState.value.currentTurnParticipantId
        updateDraft {
            copy(
                currentTurnParticipantId = nextTurnParticipantId(
                    displayedParticipants = displayedParticipants,
                    currentTurnParticipantId = currentTurnParticipantId
                )
            )
        }
    }

    private inline fun updateDraft(update: CurrentBattleUiState.() -> CurrentBattleUiState) {
        draftState.value = draftState.value.update()
    }
}

internal fun nextTurnParticipantId(
    displayedParticipants: List<BattleParticipant>,
    currentTurnParticipantId: String?
): String? {
    if (displayedParticipants.isEmpty()) return currentTurnParticipantId
    val currentIndex = displayedParticipants.indexOfFirst { it.id == currentTurnParticipantId }
    val nextIndex =
        if (currentIndex == -1 || currentIndex == displayedParticipants.lastIndex) 0 else currentIndex + 1
    return displayedParticipants[nextIndex].id
}
