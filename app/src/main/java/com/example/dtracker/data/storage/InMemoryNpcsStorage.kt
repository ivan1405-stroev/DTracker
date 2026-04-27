package com.example.dtracker.data.storage

import com.example.dtracker.domain.model.Npc
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class InMemoryNpcsStorage(
    initialNpcs: List<Npc> = emptyList(),
    private val onChanged: (() -> Unit)? = null
) {
    private val internalNpcs = MutableStateFlow(initialNpcs)
    val npcs: StateFlow<List<Npc>> = internalNpcs.asStateFlow()

    fun saveNpc(npc: Npc) {
        internalNpcs.value = internalNpcs.value + npc
        onChanged?.invoke()
    }

    fun replaceAll(npcs: List<Npc>) {
        internalNpcs.value = npcs
        onChanged?.invoke()
    }
}
