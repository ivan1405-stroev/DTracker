package com.example.dtracker.presentation.bestiary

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
fun NpcsScreen(
    state: NpcsUiState,
    onAddNpcClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(16.dp)
            .testTag("npcs_list_screen"),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Button(
            onClick = onAddNpcClick,
            modifier = Modifier
                .fillMaxWidth()
                .testTag("add_npc_button")
        ) {
            Text("Добавить NPC")
        }

        if (state.npcs.isEmpty()) {
            Text(
                text = "Список NPC пуст",
                style = MaterialTheme.typography.bodyMedium
            )
        } else {
            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxSize()
            ) {
                items(state.npcs, key = { it.id }) { npc ->
                    Text(
                        text = "${npc.name} HP: ${npc.hitPoints}",
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(8.dp)
                            .testTag("npc_list_item")
                    )
                }
            }
        }
    }
}
