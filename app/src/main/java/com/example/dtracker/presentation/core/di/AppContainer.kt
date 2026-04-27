package com.example.dtracker.presentation.core.di

import android.content.Context
import com.example.dtracker.data.repository.InMemoryStartupRepository
import com.example.dtracker.data.repository.InMemoryBattlesRepository
import com.example.dtracker.data.repository.InMemoryNpcsRepository
import com.example.dtracker.data.repository.InMemoryPlayersRepository
import com.example.dtracker.data.storage.AppStatePersistence
import com.example.dtracker.data.storage.AppStateSnapshot
import com.example.dtracker.data.storage.InMemoryBattlesStorage
import com.example.dtracker.data.storage.InMemoryNpcsStorage
import com.example.dtracker.data.storage.InMemoryPlayersStorage
import com.example.dtracker.data.storage.InMemoryStartupStorage
import com.example.dtracker.domain.usecase.CreateBattleUseCase
import com.example.dtracker.domain.usecase.CreateNpcUseCase
import com.example.dtracker.domain.usecase.CreatePlayerUseCase
import com.example.dtracker.domain.usecase.AddManualNpcToBattleUseCase
import com.example.dtracker.domain.usecase.AddNpcFromBestiaryToBattleUseCase
import com.example.dtracker.domain.usecase.AddPlayerToBattleUseCase
import com.example.dtracker.domain.usecase.ApplyDamageToParticipantUseCase
import com.example.dtracker.domain.usecase.ApplyHealingToParticipantUseCase
import com.example.dtracker.domain.usecase.GetBattleByIdUseCase
import com.example.dtracker.domain.usecase.GrantTemporaryHpToParticipantUseCase
import com.example.dtracker.domain.usecase.ObserveBattleParticipantsUseCase
import com.example.dtracker.domain.usecase.ObserveBattlesUseCase
import com.example.dtracker.domain.usecase.ObserveNpcsUseCase
import com.example.dtracker.domain.usecase.ObservePlayersUseCase
import com.example.dtracker.domain.usecase.ObserveStartupStateUseCase
import com.example.dtracker.domain.usecase.RollInitiativeUseCase
import com.example.dtracker.domain.usecase.SetManualInitiativeUseCase
import com.example.dtracker.domain.usecase.SortBattleParticipantsByInitiativeUseCase

object AppContainer {
    private var isInitialized = false
    private lateinit var statePersistence: AppStatePersistence
    private lateinit var startupStorage: InMemoryStartupStorage
    private lateinit var startupRepository: InMemoryStartupRepository
    private lateinit var battlesStorage: InMemoryBattlesStorage
    private lateinit var battlesRepository: InMemoryBattlesRepository
    private lateinit var playersStorage: InMemoryPlayersStorage
    private lateinit var playersRepository: InMemoryPlayersRepository
    private lateinit var npcsStorage: InMemoryNpcsStorage
    private lateinit var npcsRepository: InMemoryNpcsRepository

    fun initialize(context: Context) {
        if (isInitialized) {
            if (isRunningInstrumentation()) {
                clearInMemoryState()
            }
            return
        }

        val persistenceEnabled = !isRunningInstrumentation()
        val snapshot = if (persistenceEnabled) {
            statePersistence = AppStatePersistence(context.applicationContext)
            statePersistence.load()
        } else {
            AppStateSnapshot()
        }
        val persistCurrentState = {
            if (persistenceEnabled) {
                statePersistence.save(
                    AppStateSnapshot(
                        battles = battlesStorage.battles.value,
                        participantsByBattle = battlesStorage.participantsByBattle.value,
                        players = playersStorage.players.value,
                        npcs = npcsStorage.npcs.value
                    )
                )
            }
        }

        startupStorage = InMemoryStartupStorage()
        startupRepository = InMemoryStartupRepository(startupStorage)
        battlesStorage = InMemoryBattlesStorage(
            initialBattles = snapshot.battles,
            initialParticipantsByBattle = snapshot.participantsByBattle,
            onChanged = persistCurrentState
        )
        battlesRepository = InMemoryBattlesRepository(battlesStorage)
        playersStorage = InMemoryPlayersStorage(
            initialPlayers = snapshot.players,
            onChanged = persistCurrentState
        )
        playersRepository = InMemoryPlayersRepository(playersStorage)
        npcsStorage = InMemoryNpcsStorage(
            initialNpcs = snapshot.npcs,
            onChanged = persistCurrentState
        )
        npcsRepository = InMemoryNpcsRepository(npcsStorage)
        isInitialized = true
    }

    private fun clearInMemoryState() {
        battlesStorage.replaceAll(
            battles = emptyList(),
            participantsByBattle = emptyMap()
        )
        playersStorage.replaceAll(emptyList())
        npcsStorage.replaceAll(emptyList())
    }

    private fun isRunningInstrumentation(): Boolean {
        return runCatching {
            val clazz = Class.forName("androidx.test.platform.app.InstrumentationRegistry")
            val method = clazz.getMethod("getInstrumentation")
            method.invoke(null) != null
        }.getOrDefault(false)
    }

    val observeStartupStateUseCase by lazy {
        check(isInitialized) { "AppContainer is not initialized" }
        ObserveStartupStateUseCase(startupRepository)
    }

    val observeBattlesUseCase by lazy {
        check(isInitialized) { "AppContainer is not initialized" }
        ObserveBattlesUseCase(battlesRepository)
    }

    val createBattleUseCase by lazy {
        check(isInitialized) { "AppContainer is not initialized" }
        CreateBattleUseCase(battlesRepository)
    }

    val getBattleByIdUseCase by lazy {
        check(isInitialized) { "AppContainer is not initialized" }
        GetBattleByIdUseCase(battlesRepository)
    }

    val observePlayersUseCase by lazy {
        check(isInitialized) { "AppContainer is not initialized" }
        ObservePlayersUseCase(playersRepository)
    }

    val createPlayerUseCase by lazy {
        check(isInitialized) { "AppContainer is not initialized" }
        CreatePlayerUseCase(playersRepository)
    }

    val observeNpcsUseCase by lazy {
        check(isInitialized) { "AppContainer is not initialized" }
        ObserveNpcsUseCase(npcsRepository)
    }

    val createNpcUseCase by lazy {
        check(isInitialized) { "AppContainer is not initialized" }
        CreateNpcUseCase(npcsRepository)
    }

    val observeBattleParticipantsUseCase by lazy {
        check(isInitialized) { "AppContainer is not initialized" }
        ObserveBattleParticipantsUseCase(battlesRepository)
    }

    val addPlayerToBattleUseCase by lazy {
        check(isInitialized) { "AppContainer is not initialized" }
        AddPlayerToBattleUseCase(
            battlesRepository = battlesRepository,
            playersRepository = playersRepository
        )
    }

    val addManualNpcToBattleUseCase by lazy {
        check(isInitialized) { "AppContainer is not initialized" }
        AddManualNpcToBattleUseCase(
            battlesRepository = battlesRepository,
            npcsRepository = npcsRepository
        )
    }

    val addNpcFromBestiaryToBattleUseCase by lazy {
        check(isInitialized) { "AppContainer is not initialized" }
        AddNpcFromBestiaryToBattleUseCase(
            battlesRepository = battlesRepository,
            npcsRepository = npcsRepository
        )
    }

    val setManualInitiativeUseCase by lazy {
        check(isInitialized) { "AppContainer is not initialized" }
        SetManualInitiativeUseCase(battlesRepository)
    }

    val rollInitiativeUseCase by lazy {
        check(isInitialized) { "AppContainer is not initialized" }
        RollInitiativeUseCase(battlesRepository)
    }

    val sortBattleParticipantsByInitiativeUseCase by lazy {
        check(isInitialized) { "AppContainer is not initialized" }
        SortBattleParticipantsByInitiativeUseCase(battlesRepository)
    }

    val applyDamageToParticipantUseCase by lazy {
        check(isInitialized) { "AppContainer is not initialized" }
        ApplyDamageToParticipantUseCase(battlesRepository)
    }

    val applyHealingToParticipantUseCase by lazy {
        check(isInitialized) { "AppContainer is not initialized" }
        ApplyHealingToParticipantUseCase(battlesRepository)
    }

    val grantTemporaryHpToParticipantUseCase by lazy {
        check(isInitialized) { "AppContainer is not initialized" }
        GrantTemporaryHpToParticipantUseCase(battlesRepository)
    }
}
