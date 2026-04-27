package com.example.dtracker.domain.model

object BattleCommands {

    fun addParticipant(state: BattleState, participant: BattleParticipant): BattleState {
        return state.copy(participants = state.participants + participant)
    }

    fun setManualInitiative(state: BattleState, participantId: String, initiative: Int): BattleState {
        require(initiative >= 0) { "initiative must be >= 0" }
        return updateParticipant(state, participantId) { it.copy(initiative = initiative) }
    }

    fun createNpcGroup(
        state: BattleState,
        npcParticipantIds: Set<String>,
        groupId: String,
        groupName: String
    ): BattleState {
        require(npcParticipantIds.isNotEmpty()) { "npcParticipantIds must not be empty" }
        require(groupId.isNotBlank()) { "groupId must not be blank" }
        require(groupName.isNotBlank()) { "groupName must not be blank" }

        val participantsById = state.participants.associateBy { it.id }
        npcParticipantIds.forEach { participantId ->
            val participant = requireNotNull(participantsById[participantId]) {
                "participant not found: $participantId"
            }
            require(participant.sourceType == BattleParticipantSourceType.NPC) {
                "Only NPC participants can be grouped: $participantId"
            }
        }

        val updated = state.participants.map { participant ->
            if (participant.id in npcParticipantIds) {
                participant.copy(
                    npcGroupId = groupId.trim(),
                    npcGroupName = groupName.trim()
                )
            } else {
                participant
            }
        }
        return state.copy(participants = updated)
    }

    fun setNpcGroupInitiative(state: BattleState, groupId: String, initiative: Int): BattleState {
        require(groupId.isNotBlank()) { "groupId must not be blank" }
        require(initiative >= 0) { "initiative must be >= 0" }
        val normalizedGroupId = groupId.trim()

        var foundAny = false
        val updated = state.participants.map { participant ->
            if (participant.npcGroupId == normalizedGroupId) {
                require(participant.sourceType == BattleParticipantSourceType.NPC) {
                    "Only NPC participants can belong to npc group"
                }
                foundAny = true
                participant.copy(initiative = initiative)
            } else {
                participant
            }
        }
        require(foundAny) { "npc group not found: $normalizedGroupId" }
        return state.copy(participants = updated)
    }

    fun rollInitiative(
        state: BattleState,
        participantId: String,
        d20: () -> Int
    ): BattleState {
        val roll = d20()
        return updateParticipant(state, participantId) { participant ->
            participant.copy(initiative = roll + participant.dexterity)
        }
    }

    fun applyDamage(state: BattleState, participantId: String, amount: Int): BattleState {
        require(amount >= 0) { "damage amount must be >= 0" }
        return updateParticipant(state, participantId) { participant ->
            val tempDamage = minOf(participant.tempHp, amount)
            val hpDamage = amount - tempDamage
            val newTempHp = participant.tempHp - tempDamage
            val newCurrentHp = (participant.currentHp - hpDamage).coerceAtLeast(0)
            participant.copy(
                tempHp = newTempHp,
                currentHp = newCurrentHp
            )
        }
    }

    fun applyHealing(state: BattleState, participantId: String, amount: Int): BattleState {
        require(amount >= 0) { "healing amount must be >= 0" }
        return updateParticipant(state, participantId) { participant ->
            val healed = participant.currentHp.toLong() + amount.toLong()
            val newCurrentHp = minOf(healed, participant.maxHp.toLong()).toInt()
            participant.copy(currentHp = newCurrentHp)
        }
    }

    fun grantTemporaryHp(state: BattleState, participantId: String, amount: Int): BattleState {
        require(amount >= 0) { "temporary hp amount must be >= 0" }
        return updateParticipant(state, participantId) { participant ->
            val granted = participant.tempHp.toLong() + amount.toLong()
            participant.copy(tempHp = minOf(granted, Int.MAX_VALUE.toLong()).toInt())
        }
    }

    fun sortByInitiative(
        state: BattleState,
        randomIndex: (Int) -> Int = { bound -> kotlin.random.Random.nextInt(bound) }
    ): BattleState {
        val orderedGroups = state.participants
            .groupBy { (it.initiative ?: -1) to it.dexterity }
            .toList()
            .sortedWith(
                compareByDescending<Pair<Pair<Int, Int>, List<BattleParticipant>>> { it.first.first }
                    .thenByDescending { it.first.second }
            )

        val sortedParticipants = buildList {
            for ((_, group) in orderedGroups) {
                addAll(shuffleByRandomIndex(group, randomIndex))
            }
        }
        return state.copy(participants = sortedParticipants)
    }

    private fun shuffleByRandomIndex(
        source: List<BattleParticipant>,
        randomIndex: (Int) -> Int
    ): List<BattleParticipant> {
        if (source.size < 2) return source
        val pool = source.toMutableList()
        val result = mutableListOf<BattleParticipant>()
        while (pool.size > 1) {
            val idx = randomIndex(pool.size)
            require(idx in 0 until pool.size) { "randomIndex must return value in range" }
            result += pool.removeAt(idx)
        }
        if (pool.isNotEmpty()) {
            result += pool.removeAt(0)
        }
        return result
    }

    private fun updateParticipant(
        state: BattleState,
        participantId: String,
        updater: (BattleParticipant) -> BattleParticipant
    ): BattleState {
        var found = false
        val updated = state.participants.map { participant ->
            if (participant.id == participantId) {
                found = true
                updater(participant)
            } else {
                participant
            }
        }
        require(found) { "participant not found: $participantId" }
        return state.copy(participants = updated)
    }
}
