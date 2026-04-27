package com.example.dtracker.data.storage

import android.content.Context
import com.example.dtracker.domain.model.Battle
import com.example.dtracker.domain.model.BattleParticipant
import com.example.dtracker.domain.model.BattleParticipantSourceType
import com.example.dtracker.domain.model.BattleStatus
import com.example.dtracker.domain.model.Npc
import com.example.dtracker.domain.model.Player
import org.json.JSONArray
import org.json.JSONObject

data class AppStateSnapshot(
    val battles: List<Battle> = emptyList(),
    val participantsByBattle: Map<String, List<BattleParticipant>> = emptyMap(),
    val players: List<Player> = emptyList(),
    val npcs: List<Npc> = emptyList()
)

class AppStatePersistence(private val context: Context) {
    private val preferences by lazy {
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
    }

    fun load(): AppStateSnapshot {
        val raw = preferences.getString(KEY_APP_STATE, null) ?: return AppStateSnapshot()
        return runCatching { decode(raw) }.getOrDefault(AppStateSnapshot())
    }

    fun save(snapshot: AppStateSnapshot) {
        val encoded = encode(snapshot)
        preferences.edit().putString(KEY_APP_STATE, encoded).apply()
    }

    private fun encode(snapshot: AppStateSnapshot): String {
        val root = JSONObject()
        root.put("battles", JSONArray().apply {
            snapshot.battles.forEach { battle ->
                put(
                    JSONObject()
                        .put("id", battle.id)
                        .put("title", battle.title)
                        .put("createdAtMillis", battle.createdAtMillis)
                        .put("status", battle.status.name)
                )
            }
        })
        root.put("participantsByBattle", JSONObject().apply {
            snapshot.participantsByBattle.forEach { (battleId, participants) ->
                put(battleId, JSONArray().apply {
                    participants.forEach { participant ->
                        put(
                            JSONObject()
                                .put("id", participant.id)
                                .put("sourceType", participant.sourceType.name)
                                .put("sourceId", participant.sourceId)
                                .put("name", participant.name)
                                .put("npcGroupId", participant.npcGroupId)
                                .put("npcGroupName", participant.npcGroupName)
                                .put("dexterity", participant.dexterity)
                                .put("maxHp", participant.maxHp)
                                .put("currentHp", participant.currentHp)
                                .put("tempHp", participant.tempHp)
                                .put("initiative", participant.initiative)
                        )
                    }
                })
            }
        })
        root.put("players", JSONArray().apply {
            snapshot.players.forEach { player ->
                put(
                    JSONObject()
                        .put("id", player.id)
                        .put("playerName", player.playerName)
                        .put("characterName", player.characterName)
                        .put("characterClass", player.characterClass)
                        .put("race", player.race)
                        .put("armorClass", player.armorClass)
                        .put("hitPoints", player.hitPoints)
                        .put("strength", player.strength)
                        .put("dexterity", player.dexterity)
                        .put("constitution", player.constitution)
                        .put("intelligence", player.intelligence)
                        .put("wisdom", player.wisdom)
                        .put("charisma", player.charisma)
                )
            }
        })
        root.put("npcs", JSONArray().apply {
            snapshot.npcs.forEach { npc ->
                put(
                    JSONObject()
                        .put("id", npc.id)
                        .put("name", npc.name)
                        .put("armorClass", npc.armorClass)
                        .put("hitPoints", npc.hitPoints)
                        .put("strength", npc.strength)
                        .put("dexterity", npc.dexterity)
                        .put("constitution", npc.constitution)
                        .put("intelligence", npc.intelligence)
                        .put("wisdom", npc.wisdom)
                        .put("charisma", npc.charisma)
                )
            }
        })
        return root.toString()
    }

    private fun decode(raw: String): AppStateSnapshot {
        val root = JSONObject(raw)
        val battles = root.optJSONArray("battles").orEmpty().mapNotNull { item ->
            item as? JSONObject ?: return@mapNotNull null
            runCatching {
                Battle(
                    id = item.getString("id"),
                    title = item.getString("title"),
                    createdAtMillis = item.getLong("createdAtMillis"),
                    status = BattleStatus.valueOf(item.getString("status"))
                )
            }.getOrNull()
        }
        val participantsByBattle = buildMap {
            val participantsRoot = root.optJSONObject("participantsByBattle") ?: JSONObject()
            participantsRoot.keys().forEach { battleId ->
                val arr = participantsRoot.optJSONArray(battleId).orEmpty()
                val participants = arr.mapNotNull { item ->
                    item as? JSONObject ?: return@mapNotNull null
                    runCatching {
                        BattleParticipant(
                            id = item.getString("id"),
                            sourceType = BattleParticipantSourceType.valueOf(item.getString("sourceType")),
                            sourceId = item.getString("sourceId"),
                            name = item.getString("name"),
                            npcGroupId = item.optString("npcGroupId").takeIf { it.isNotBlank() },
                            npcGroupName = item.optString("npcGroupName").takeIf { it.isNotBlank() },
                            dexterity = item.getInt("dexterity"),
                            maxHp = item.getInt("maxHp"),
                            currentHp = item.getInt("currentHp"),
                            tempHp = item.getInt("tempHp"),
                            initiative = item.optIntOrNull("initiative")
                        )
                    }.getOrNull()
                }
                put(battleId, participants)
            }
        }
        val players = root.optJSONArray("players").orEmpty().mapNotNull { item ->
            item as? JSONObject ?: return@mapNotNull null
            runCatching {
                Player(
                    id = item.getString("id"),
                    playerName = item.getString("playerName"),
                    characterName = item.getString("characterName"),
                    characterClass = item.getString("characterClass"),
                    race = item.getString("race"),
                    armorClass = item.getInt("armorClass"),
                    hitPoints = item.getInt("hitPoints"),
                    strength = item.getInt("strength"),
                    dexterity = item.getInt("dexterity"),
                    constitution = item.getInt("constitution"),
                    intelligence = item.getInt("intelligence"),
                    wisdom = item.getInt("wisdom"),
                    charisma = item.getInt("charisma")
                )
            }.getOrNull()
        }
        val npcs = root.optJSONArray("npcs").orEmpty().mapNotNull { item ->
            item as? JSONObject ?: return@mapNotNull null
            runCatching {
                Npc(
                    id = item.getString("id"),
                    name = item.getString("name"),
                    armorClass = item.getInt("armorClass"),
                    hitPoints = item.getInt("hitPoints"),
                    strength = item.getInt("strength"),
                    dexterity = item.getInt("dexterity"),
                    constitution = item.getInt("constitution"),
                    intelligence = item.getInt("intelligence"),
                    wisdom = item.getInt("wisdom"),
                    charisma = item.getInt("charisma")
                )
            }.getOrNull()
        }
        return AppStateSnapshot(
            battles = battles,
            participantsByBattle = participantsByBattle,
            players = players,
            npcs = npcs
        )
    }

    private fun JSONArray?.orEmpty(): List<Any?> {
        if (this == null) return emptyList()
        return (0 until length()).map { index -> opt(index) }
    }

    private fun JSONObject.optIntOrNull(key: String): Int? {
        if (isNull(key) || !has(key)) return null
        return optInt(key)
    }

    private companion object {
        const val PREFS_NAME = "dtracker_state"
        const val KEY_APP_STATE = "app_state"
    }
}
