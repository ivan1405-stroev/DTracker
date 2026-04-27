package com.example.dtracker.presentation.currentbattle

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.AlertDialog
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
import com.example.dtracker.domain.model.BattleParticipant

@Composable
fun CurrentBattleScreen(
    state: CurrentBattleUiState,
    onAddPlayerFromListClick: () -> Unit,
    onPlayerSelected: (String) -> Unit,
    onConfirmAddPlayerClick: () -> Unit,
    onAddManualNpcClick: () -> Unit,
    onAddNpcFromBestiaryClick: () -> Unit,
    onNpcSelected: (String) -> Unit,
    onConfirmAddNpcClick: () -> Unit,
    onSetManualInitiativeClick: (String) -> Unit,
    onInitiativeInputChange: (String) -> Unit,
    onConfirmManualInitiativeClick: () -> Unit,
    onDismissManualInitiativeDialog: () -> Unit,
    onAutoRollInitiativeClick: (String) -> Unit,
    onSortByInitiativeClick: () -> Unit,
    onDamageClick: (String) -> Unit,
    onHealingClick: (String) -> Unit,
    onGrantTempHpClick: (String) -> Unit,
    onHpInputChange: (String) -> Unit,
    onConfirmHpActionClick: () -> Unit,
    onDismissHpDialog: () -> Unit,
    onNextTurnClick: () -> Unit,
    onBackToAllBattlesClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val displayedParticipants = participantsWithCurrentTurnFirst(
        participants = state.participants,
        currentTurnParticipantId = state.currentTurnParticipantId
    )
    val currentParticipant = displayedParticipants.firstOrNull { it.id == state.currentTurnParticipantId }
    val nextParticipant = nextParticipant(
        displayedParticipants = displayedParticipants,
        currentTurnParticipantId = state.currentTurnParticipantId
    )
    var expandedParticipantId by rememberSaveable { mutableStateOf<String?>(null) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .testTag("current_battle_screen")
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Text(
            text = state.title,
            modifier = Modifier.testTag("current_battle_title")
        )
        Text(text = "Сейчас ходит: ${currentParticipant?.name ?: "-"}")
        Text(text = "Следующий: ${nextParticipant?.name ?: "-"}")

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Button(
                onClick = onAddPlayerFromListClick,
                modifier = Modifier
                    .weight(1f)
                    .testTag("add_player_from_players_button")
            ) {
                Text(text = "Игрок")
            }
            Button(
                onClick = onAddNpcFromBestiaryClick,
                modifier = Modifier
                    .weight(1f)
                    .testTag("add_npc_from_bestiary_button")
            ) {
                Text(text = "NPC из бестиария")
            }
            Button(
                onClick = onAddManualNpcClick,
                modifier = Modifier
                    .weight(1f)
                    .testTag("add_manual_npc_button")
            ) {
                Text(text = "Новый NPC")
            }
        }
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Button(
                onClick = onSortByInitiativeClick,
                modifier = Modifier
                    .weight(1f)
                    .testTag("sort_initiative_button")
            ) {
                Text(text = "Сортировать")
            }
            Button(
                onClick = onNextTurnClick,
                modifier = Modifier
                    .weight(1f)
                    .testTag("next_turn_button")
            ) {
                Text(text = "Следующий ход")
            }
        }
        LazyColumn(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(displayedParticipants, key = { it.id }) { participant ->
                val isCurrentTurn = participant.id == state.currentTurnParticipantId
                val isExpanded = expandedParticipantId == participant.id
                Column(modifier = Modifier.fillMaxWidth()) {
                    Text(
                        text = participant.name + if (isCurrentTurn) " (ходит)" else "",
                        modifier = Modifier.testTag("battle_participant_name")
                    )
                    Text(
                        text = "Инициатива: ${participant.initiative ?: "-"}",
                        modifier = Modifier.testTag("battle_participant_initiative")
                    )
                    Text(
                        text = "HP: ${participant.currentHp}/${participant.maxHp} (temp: ${participant.tempHp})",
                        modifier = Modifier.testTag("battle_participant_hp")
                    )
                    Text(
                        text = "Состояние: ${participant.healthState().asLocalizedLabel()}",
                        modifier = Modifier.testTag("battle_participant_health_state")
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Button(
                            onClick = { onDamageClick(participant.id) },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("damage_button_${participant.id}")
                        ) {
                            Text(text = "Урон")
                        }
                        Button(
                            onClick = { onHealingClick(participant.id) },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("healing_button_${participant.id}")
                        ) {
                            Text(text = "Лечить")
                        }
                    }
                    Button(
                        onClick = {
                            expandedParticipantId =
                                if (isExpanded) null else participant.id
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(if (isExpanded) "Скрыть доп. действия" else "Доп. действия")
                    }
                    if (isExpanded) {
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Button(
                                onClick = { onSetManualInitiativeClick(participant.id) },
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("set_manual_initiative_button")
                            ) {
                                Text(text = "Инициатива")
                            }
                            Button(
                                onClick = { onAutoRollInitiativeClick(participant.id) },
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("auto_roll_initiative_button_${participant.id}")
                            ) {
                                Text(text = "Бросок d20")
                            }
                        }
                        Button(
                            onClick = { onGrantTempHpClick(participant.id) },
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("temp_hp_button_${participant.id}")
                        ) {
                            Text(text = "Выдать temp HP")
                        }
                    }
                }
            }
        }
        Button(onClick = onBackToAllBattlesClick) {
            Text(text = "Вернуться ко всем боям")
        }
    }

    if (state.showPlayersSelection) {
        AlertDialog(
            onDismissRequest = onAddPlayerFromListClick,
            title = { Text("Выбрать игрока") },
            text = {
                LazyColumn {
                    items(state.players, key = { it.id }) { player ->
                        Button(
                            onClick = { onPlayerSelected(player.id) },
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("player_select_item")
                        ) {
                            Text("${player.playerName} (${player.characterName})")
                        }
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = onConfirmAddPlayerClick,
                    modifier = Modifier.testTag("confirm_add_player_to_battle_button")
                ) {
                    Text("Добавить выбранного")
                }
            },
            dismissButton = {
                Button(onClick = onAddPlayerFromListClick) { Text("Отмена") }
            }
        )
    }

    if (state.showBestiarySelection) {
        AlertDialog(
            onDismissRequest = onAddNpcFromBestiaryClick,
            title = { Text("Выбрать NPC из бестиария") },
            text = {
                LazyColumn {
                    items(state.npcs, key = { it.id }) { npc ->
                        Button(
                            onClick = { onNpcSelected(npc.id) },
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("npc_select_item")
                        ) {
                            Text(npc.name)
                        }
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = onConfirmAddNpcClick,
                    modifier = Modifier.testTag("confirm_add_npc_to_battle_button")
                ) {
                    Text("Добавить выбранного")
                }
            },
            dismissButton = {
                Button(onClick = onAddNpcFromBestiaryClick) { Text("Отмена") }
            }
        )
    }

    if (state.selectedInitiativeParticipantId != null) {
        AlertDialog(
            onDismissRequest = onDismissManualInitiativeDialog,
            title = { Text("Ручной ввод инициативы") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    OutlinedTextField(
                        value = state.initiativeInput,
                        onValueChange = onInitiativeInputChange,
                        label = { Text("Инициатива") },
                        modifier = Modifier.testTag("manual_initiative_input")
                    )
                    if (state.initiativeInputError != null) {
                        Text(state.initiativeInputError)
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = onConfirmManualInitiativeClick,
                    modifier = Modifier.testTag("confirm_manual_initiative_button")
                ) {
                    Text("Сохранить")
                }
            },
            dismissButton = {
                Button(onClick = onDismissManualInitiativeDialog) {
                    Text("Отмена")
                }
            }
        )
    }

    if (state.selectedHpParticipantId != null && state.hpActionType != null) {
        val dialogTitle = when (state.hpActionType) {
            HpActionType.DAMAGE -> "Нанести урон"
            HpActionType.HEALING -> "Лечение"
            HpActionType.TEMP_HP -> "Выдать временное HP"
        }
        AlertDialog(
            onDismissRequest = onDismissHpDialog,
            title = { Text(dialogTitle) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    OutlinedTextField(
                        value = state.hpInput,
                        onValueChange = onHpInputChange,
                        label = { Text("Количество") },
                        modifier = Modifier.testTag("hp_action_input")
                    )
                    if (state.hpInputError != null) {
                        Text(state.hpInputError)
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = onConfirmHpActionClick,
                    modifier = Modifier.testTag("confirm_hp_action_button")
                ) {
                    Text("Применить")
                }
            },
            dismissButton = {
                Button(onClick = onDismissHpDialog) {
                    Text("Отмена")
                }
            }
        )
    }
}

private fun nextParticipant(
    displayedParticipants: List<BattleParticipant>,
    currentTurnParticipantId: String?
): BattleParticipant? {
    if (displayedParticipants.isEmpty()) return null
    val currentIndex = displayedParticipants.indexOfFirst { it.id == currentTurnParticipantId }
    if (currentIndex == -1) return displayedParticipants.firstOrNull()
    val nextIndex =
        if (currentIndex == displayedParticipants.lastIndex) 0 else currentIndex + 1
    return displayedParticipants[nextIndex]
}

private fun participantsWithCurrentTurnFirst(
    participants: List<BattleParticipant>,
    currentTurnParticipantId: String?
): List<BattleParticipant> {
    if (participants.isEmpty()) return participants
    val currentIndex = participants.indexOfFirst { it.id == currentTurnParticipantId }
    if (currentIndex <= 0) return participants
    return participants.drop(currentIndex) + participants.take(currentIndex)
}
