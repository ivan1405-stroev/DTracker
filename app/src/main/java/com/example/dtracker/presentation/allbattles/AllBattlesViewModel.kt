package com.example.dtracker.presentation.allbattles

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.dtracker.domain.usecase.CreateBattleUseCase
import com.example.dtracker.domain.usecase.ObserveBattlesUseCase
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow

class AllBattlesViewModel(
    observeBattlesUseCase: ObserveBattlesUseCase,
    private val createBattleUseCase: CreateBattleUseCase
) : ViewModel() {
    private val draftState = MutableStateFlow(AllBattlesUiState())

    val uiState: StateFlow<AllBattlesUiState> = observeBattlesUseCase()
        .combine(draftState.asStateFlow()) { battles, draft ->
            draft.copy(battles = battles)
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = AllBattlesUiState()
        )

    fun onDraftTitleChange(value: String) {
        draftState.value = draftState.value.copy(
            draftTitle = value,
            draftError = null
        )
    }

    fun onCreateBattleClick() {
        val title = draftState.value.draftTitle
        if (title.isBlank()) {
            draftState.value = draftState.value.copy(
                draftError = "Введите название боя"
            )
            return
        }
        createBattleUseCase(title)
        draftState.value = draftState.value.copy(
            draftTitle = "",
            draftError = null
        )
    }
}
