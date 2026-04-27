package com.example.dtracker.domain.model

enum class BattleParticipantSourceType {
    PLAYER,
    NPC
}

data class BattleParticipant(
    val id: String,
    val sourceType: BattleParticipantSourceType,
    val sourceId: String,
    val name: String,
    val npcGroupId: String? = null,
    val npcGroupName: String? = null,
    val dexterity: Int,
    val maxHp: Int,
    val currentHp: Int,
    val tempHp: Int,
    val initiative: Int?
) {
    init {
        require(maxHp >= 0) { "maxHp must be >= 0" }
        require(currentHp in 0..maxHp) { "currentHp must be in range 0..maxHp" }
        require(tempHp >= 0) { "tempHp must be >= 0" }
        require(sourceType == BattleParticipantSourceType.NPC || npcGroupId == null) {
            "Only NPC participants can belong to npc group"
        }
        require(sourceType == BattleParticipantSourceType.NPC || npcGroupName == null) {
            "Only NPC participants can have npc group name"
        }
        require(npcGroupName == null || npcGroupName.isNotBlank()) {
            "npcGroupName must not be blank"
        }
    }
}
