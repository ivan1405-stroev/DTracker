package com.example.dtracker.presentation.currentbattle

import androidx.lifecycle.ViewModel
import com.example.dtracker.presentation.bestiary.NpcsUiState
import com.example.dtracker.domain.usecase.AddNpcFromBestiaryToBattleUseCase
import com.example.dtracker.domain.usecase.CreateNpcUseCase
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class CreateBattleNpcViewModel(
    private val battleId: String,
    private val createNpcUseCase: CreateNpcUseCase,
    private val addNpcFromBestiaryToBattleUseCase: AddNpcFromBestiaryToBattleUseCase
) : ViewModel() {
    private val state = MutableStateFlow(NpcsUiState())
    val uiState: StateFlow<NpcsUiState> = state.asStateFlow()

    fun onDraftNameChange(value: String) = updateDraft { copy(draftName = value) }
    fun onDraftArmorClassChange(value: String) = updateDraft { copy(draftArmorClass = value) }
    fun onDraftHitPointsChange(value: String) = updateDraft { copy(draftHitPoints = value) }
    fun onDraftStrengthChange(value: String) = updateDraft { copy(draftStrength = value) }
    fun onDraftDexterityChange(value: String) = updateDraft { copy(draftDexterity = value) }
    fun onDraftConstitutionChange(value: String) = updateDraft { copy(draftConstitution = value) }
    fun onDraftIntelligenceChange(value: String) = updateDraft { copy(draftIntelligence = value) }
    fun onDraftWisdomChange(value: String) = updateDraft { copy(draftWisdom = value) }
    fun onDraftCharismaChange(value: String) = updateDraft { copy(draftCharisma = value) }

    fun onCreateNpcClick(): Boolean {
        val draft = state.value
        val armorClass = draft.draftArmorClass.toIntOrNull() ?: return false
        val hitPoints = draft.draftHitPoints.toIntOrNull() ?: return false
        val strength = draft.draftStrength.toIntOrNull() ?: return false
        val dexterity = draft.draftDexterity.toIntOrNull() ?: return false
        val constitution = draft.draftConstitution.toIntOrNull() ?: return false
        val intelligence = draft.draftIntelligence.toIntOrNull() ?: return false
        val wisdom = draft.draftWisdom.toIntOrNull() ?: return false
        val charisma = draft.draftCharisma.toIntOrNull() ?: return false

        if (draft.draftName.isBlank() || hitPoints < 0) return false

        val npc = createNpcUseCase(
            name = draft.draftName,
            armorClass = armorClass,
            hitPoints = hitPoints,
            strength = strength,
            dexterity = dexterity,
            constitution = constitution,
            intelligence = intelligence,
            wisdom = wisdom,
            charisma = charisma
        )
        addNpcFromBestiaryToBattleUseCase(battleId, npc.id)
        state.value = NpcsUiState()
        return true
    }

    private inline fun updateDraft(update: NpcsUiState.() -> NpcsUiState) {
        state.value = state.value.update()
    }
}
