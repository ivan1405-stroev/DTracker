package com.example.dtracker.data.storage

import com.example.dtracker.domain.model.Player
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class InMemoryPlayersStorage(
    initialPlayers: List<Player> = emptyList(),
    private val onChanged: (() -> Unit)? = null
) {
    private val internalPlayers = MutableStateFlow(initialPlayers)
    val players: StateFlow<List<Player>> = internalPlayers.asStateFlow()

    fun savePlayer(player: Player) {
        internalPlayers.value = internalPlayers.value + player
        onChanged?.invoke()
    }

    fun replaceAll(players: List<Player>) {
        internalPlayers.value = players
        onChanged?.invoke()
    }
}
