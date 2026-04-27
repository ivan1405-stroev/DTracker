package com.example.dtracker.presentation.players

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp

@Composable
fun CreatePlayerScreen(
    state: PlayersUiState,
    onDraftPlayerNameChange: (String) -> Unit,
    onDraftCharacterNameChange: (String) -> Unit,
    onDraftCharacterClassChange: (String) -> Unit,
    onDraftRaceChange: (String) -> Unit,
    onDraftArmorClassChange: (String) -> Unit,
    onDraftHitPointsChange: (String) -> Unit,
    onDraftStrengthChange: (String) -> Unit,
    onDraftDexterityChange: (String) -> Unit,
    onDraftConstitutionChange: (String) -> Unit,
    onDraftIntelligenceChange: (String) -> Unit,
    onDraftWisdomChange: (String) -> Unit,
    onDraftCharismaChange: (String) -> Unit,
    onSavePlayerClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    var showAdvancedStats by rememberSaveable { mutableStateOf(false) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(16.dp)
            .verticalScroll(rememberScrollState())
            .testTag("player_create_screen"),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        OutlinedTextField(
            value = state.draftPlayerName,
            onValueChange = onDraftPlayerNameChange,
            label = { Text("Имя игрока") },
            modifier = Modifier
                .fillMaxWidth()
                .testTag("new_player_name_input")
        )
        OutlinedTextField(
            value = state.draftCharacterName,
            onValueChange = onDraftCharacterNameChange,
            label = { Text("Имя персонажа") },
            modifier = Modifier
                .fillMaxWidth()
                .testTag("new_character_name_input")
        )
        OutlinedTextField(
            value = state.draftCharacterClass,
            onValueChange = onDraftCharacterClassChange,
            label = { Text("Класс") },
            modifier = Modifier.fillMaxWidth()
        )
        OutlinedTextField(
            value = state.draftRace,
            onValueChange = onDraftRaceChange,
            label = { Text("Раса") },
            modifier = Modifier.fillMaxWidth()
        )
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            OutlinedTextField(
                value = state.draftArmorClass,
                onValueChange = onDraftArmorClassChange,
                label = { Text("КБ") },
                modifier = Modifier.weight(1f)
            )
            OutlinedTextField(
                value = state.draftHitPoints,
                onValueChange = onDraftHitPointsChange,
                label = { Text("HP") },
                modifier = Modifier
                    .weight(1f)
                    .testTag("new_player_hp_input")
            )
        }
        Button(
            onClick = { showAdvancedStats = !showAdvancedStats },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(if (showAdvancedStats) "Скрыть характеристики" else "Показать характеристики")
        }
        if (showAdvancedStats) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(
                    value = state.draftStrength,
                    onValueChange = onDraftStrengthChange,
                    label = { Text("СИЛ") },
                    modifier = Modifier.weight(1f)
                )
                OutlinedTextField(
                    value = state.draftDexterity,
                    onValueChange = onDraftDexterityChange,
                    label = { Text("ЛОВ") },
                    modifier = Modifier.weight(1f)
                )
                OutlinedTextField(
                    value = state.draftConstitution,
                    onValueChange = onDraftConstitutionChange,
                    label = { Text("ТЕЛ") },
                    modifier = Modifier.weight(1f)
                )
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(
                    value = state.draftIntelligence,
                    onValueChange = onDraftIntelligenceChange,
                    label = { Text("ИНТ") },
                    modifier = Modifier.weight(1f)
                )
                OutlinedTextField(
                    value = state.draftWisdom,
                    onValueChange = onDraftWisdomChange,
                    label = { Text("МДР") },
                    modifier = Modifier.weight(1f)
                )
                OutlinedTextField(
                    value = state.draftCharisma,
                    onValueChange = onDraftCharismaChange,
                    label = { Text("ХАР") },
                    modifier = Modifier.weight(1f)
                )
            }
        }
        if (state.formError != null) {
            Text(text = state.formError)
        }
        Button(
            onClick = onSavePlayerClick,
            modifier = Modifier
                .fillMaxWidth()
                .testTag("create_player_button")
        ) {
            Text("Сохранить")
        }
    }
}
