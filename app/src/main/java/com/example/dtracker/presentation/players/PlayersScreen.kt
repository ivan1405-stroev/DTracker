package com.example.dtracker.presentation.players

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp

@Composable
fun PlayersScreen(
    state: PlayersUiState,
    onAddPlayerClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(16.dp)
            .testTag("players_list_screen"),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Button(
            onClick = onAddPlayerClick,
            modifier = Modifier
                .fillMaxWidth()
                .testTag("add_player_button")
        ) {
            Text("Добавить нового игрока")
        }

        if (state.players.isEmpty()) {
            Text(
                text = "Список игроков пуст",
                style = MaterialTheme.typography.bodyMedium
            )
        } else {
            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxSize()
            ) {
                items(state.players, key = { it.id }) { player ->
                    Text(
                        text = "${player.playerName} (${player.characterName}) HP: ${player.hitPoints}",
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("player_list_item")
                            .padding(8.dp)
                    )
                }
            }
        }
    }
}
