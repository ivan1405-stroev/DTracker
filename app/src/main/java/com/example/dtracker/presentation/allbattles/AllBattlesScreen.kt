package com.example.dtracker.presentation.allbattles

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp

@Composable
fun AllBattlesScreen(
    state: AllBattlesUiState,
    onDraftTitleChange: (String) -> Unit,
    onCreateBattleClick: () -> Unit,
    onBattleClick: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            OutlinedTextField(
                value = state.draftTitle,
                onValueChange = onDraftTitleChange,
                label = { Text("Название боя") },
                isError = state.draftError != null,
                modifier = Modifier
                    .weight(1f)
                    .testTag("new_battle_title_input")
            )
            Button(
                onClick = onCreateBattleClick,
                modifier = Modifier.testTag("create_battle_button")
            ) {
                Text("Создать")
            }
        }
        if (state.draftError != null) {
            Text(
                text = state.draftError,
                style = MaterialTheme.typography.bodySmall
            )
        }

        if (state.battles.isEmpty()) {
            Text(
                text = "Список боев пуст",
                style = MaterialTheme.typography.bodyMedium
            )
        } else {
            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxSize()
            ) {
                items(state.battles, key = { it.id }) { battle ->
                    Text(
                        text = battle.title,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("battle_list_item")
                            .clickable { onBattleClick(battle.id) }
                            .padding(8.dp)
                    )
                }
            }
        }
    }
}
