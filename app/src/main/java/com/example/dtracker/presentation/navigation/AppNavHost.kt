package com.example.dtracker.presentation.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.foundation.layout.padding
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.navArgument
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import com.example.dtracker.domain.model.Battle
import com.example.dtracker.presentation.allbattles.AllBattlesScreen
import com.example.dtracker.presentation.allbattles.AllBattlesViewModel
import com.example.dtracker.presentation.bestiary.CreateNpcScreen
import com.example.dtracker.presentation.bestiary.NpcsScreen
import com.example.dtracker.presentation.bestiary.NpcsViewModel
import com.example.dtracker.presentation.core.di.AppContainer
import com.example.dtracker.presentation.currentbattle.CurrentBattleScreen
import com.example.dtracker.presentation.currentbattle.CreateBattleNpcViewModel
import com.example.dtracker.presentation.currentbattle.CurrentBattleViewModel
import com.example.dtracker.presentation.players.CreatePlayerScreen
import com.example.dtracker.presentation.players.PlayersScreen
import com.example.dtracker.presentation.players.PlayersViewModel
import com.example.dtracker.presentation.startup.StartupScreen
import com.example.dtracker.presentation.startup.StartupViewModel

private object AppDestinations {
    const val STARTUP = "startup"
    const val CURRENT_BATTLE = "current_battle"
    const val ALL_BATTLES = "all_battles"
    const val PLAYERS = "players"
    const val CREATE_PLAYER = "players/create"
    const val BESTIARY = "bestiary"
    const val CREATE_NPC = "bestiary/create"
    const val CURRENT_BATTLE_DETAILS = "current_battle/{battleId}"
    const val CREATE_BATTLE_NPC = "current_battle/{battleId}/create_npc"
}

@Composable
fun AppNavHost() {
    val navController = rememberNavController()
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentDestination = navBackStackEntry?.destination
    val battles by AppContainer.observeBattlesUseCase().collectAsState(initial = emptyList<Battle>())
    var lastOpenedBattleId by rememberSaveable { mutableStateOf<String?>(null) }
    val bottomTabs = listOf(
        BottomTab(AppDestinations.CURRENT_BATTLE, "Текущий бой"),
        BottomTab(AppDestinations.ALL_BATTLES, "Все бои"),
        BottomTab(AppDestinations.PLAYERS, "Игроки"),
        BottomTab(AppDestinations.BESTIARY, "Бестиарий")
    )
    val showBottomBar = currentDestination?.route != AppDestinations.STARTUP

    Scaffold(
        bottomBar = {
            if (showBottomBar) {
                NavigationBar(modifier = Modifier.testTag("bottom_nav")) {
                    bottomTabs.forEach { tab ->
                        val selected = when (tab.route) {
                            AppDestinations.CURRENT_BATTLE -> {
                                currentDestination?.hierarchy?.any {
                                    it.route == AppDestinations.CURRENT_BATTLE ||
                                        it.route == AppDestinations.CURRENT_BATTLE_DETAILS
                                } == true
                            }

                            else -> currentDestination?.hierarchy?.any { it.route == tab.route } == true
                        }
                        NavigationBarItem(
                            selected = selected,
                            onClick = {
                                navController.navigate(tab.route) {
                                    popUpTo(AppDestinations.ALL_BATTLES) {
                                        saveState = true
                                    }
                                    launchSingleTop = true
                                    restoreState = true
                                }
                            },
                            label = { Text(text = tab.label) },
                            icon = {}
                        )
                    }
                }
            }
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = AppDestinations.STARTUP,
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            composable(route = AppDestinations.STARTUP) {
                val startupViewModel = viewModel<StartupViewModel>(
                    factory = object : ViewModelProvider.Factory {
                        @Suppress("UNCHECKED_CAST")
                        override fun <T : ViewModel> create(modelClass: Class<T>): T {
                            return StartupViewModel(
                                observeStartupStateUseCase = AppContainer.observeStartupStateUseCase
                            ) as T
                        }
                    }
                )
                val state by startupViewModel.uiState.collectAsState()
                StartupScreen(
                    state = state,
                    modifier = Modifier.fillMaxSize()
                )
                LaunchedEffect(Unit) {
                    navController.navigate(AppDestinations.ALL_BATTLES) {
                        popUpTo(AppDestinations.STARTUP) { inclusive = true }
                        launchSingleTop = true
                    }
                }
            }
            composable(route = AppDestinations.CURRENT_BATTLE) {
                val targetBattleId = lastOpenedBattleId
                    ?.takeIf { id -> battles.any { it.id == id } }
                    ?: battles.firstOrNull()?.id
                if (targetBattleId == null) {
                    PlaceholderScreen(
                        title = "Нет активного боя. Откройте или создайте бой во вкладке \"Все бои\".",
                        modifier = Modifier.fillMaxSize()
                    )
                } else {
                    LaunchedEffect(targetBattleId) {
                        navController.navigate("current_battle/$targetBattleId") {
                            launchSingleTop = true
                        }
                    }
                }
            }
            composable(route = AppDestinations.ALL_BATTLES) {
                val allBattlesViewModel = viewModel<AllBattlesViewModel>(
                    factory = object : ViewModelProvider.Factory {
                        @Suppress("UNCHECKED_CAST")
                        override fun <T : ViewModel> create(modelClass: Class<T>): T {
                            return AllBattlesViewModel(
                                observeBattlesUseCase = AppContainer.observeBattlesUseCase,
                                createBattleUseCase = AppContainer.createBattleUseCase
                            ) as T
                        }
                    }
                )
                val state by allBattlesViewModel.uiState.collectAsState()
                AllBattlesScreen(
                    state = state,
                    onDraftTitleChange = allBattlesViewModel::onDraftTitleChange,
                    onCreateBattleClick = allBattlesViewModel::onCreateBattleClick,
                    onBattleClick = { battleId ->
                        lastOpenedBattleId = battleId
                        navController.navigate("current_battle/$battleId")
                    },
                    modifier = Modifier.fillMaxSize()
                )
            }
            composable(route = AppDestinations.PLAYERS) {
                val playersViewModel = viewModel<PlayersViewModel>(
                    factory = object : ViewModelProvider.Factory {
                        @Suppress("UNCHECKED_CAST")
                        override fun <T : ViewModel> create(modelClass: Class<T>): T {
                            return PlayersViewModel(
                                observePlayersUseCase = AppContainer.observePlayersUseCase,
                                createPlayerUseCase = AppContainer.createPlayerUseCase
                            ) as T
                        }
                    }
                )
                val state by playersViewModel.uiState.collectAsState()
                PlayersScreen(
                    state = state,
                    onAddPlayerClick = {
                        navController.navigate(AppDestinations.CREATE_PLAYER)
                    },
                    modifier = Modifier.fillMaxSize()
                )
            }
            composable(route = AppDestinations.CREATE_PLAYER) {
                val playersViewModel = viewModel<PlayersViewModel>(
                    factory = object : ViewModelProvider.Factory {
                        @Suppress("UNCHECKED_CAST")
                        override fun <T : ViewModel> create(modelClass: Class<T>): T {
                            return PlayersViewModel(
                                observePlayersUseCase = AppContainer.observePlayersUseCase,
                                createPlayerUseCase = AppContainer.createPlayerUseCase
                            ) as T
                        }
                    }
                )
                val state by playersViewModel.uiState.collectAsState()
                CreatePlayerScreen(
                    state = state,
                    onDraftPlayerNameChange = playersViewModel::onDraftPlayerNameChange,
                    onDraftCharacterNameChange = playersViewModel::onDraftCharacterNameChange,
                    onDraftCharacterClassChange = playersViewModel::onDraftCharacterClassChange,
                    onDraftRaceChange = playersViewModel::onDraftRaceChange,
                    onDraftArmorClassChange = playersViewModel::onDraftArmorClassChange,
                    onDraftHitPointsChange = playersViewModel::onDraftHitPointsChange,
                    onDraftStrengthChange = playersViewModel::onDraftStrengthChange,
                    onDraftDexterityChange = playersViewModel::onDraftDexterityChange,
                    onDraftConstitutionChange = playersViewModel::onDraftConstitutionChange,
                    onDraftIntelligenceChange = playersViewModel::onDraftIntelligenceChange,
                    onDraftWisdomChange = playersViewModel::onDraftWisdomChange,
                    onDraftCharismaChange = playersViewModel::onDraftCharismaChange,
                    onSavePlayerClick = {
                        if (playersViewModel.onCreatePlayerClick()) {
                            navController.popBackStack()
                        }
                    },
                    modifier = Modifier.fillMaxSize()
                )
            }
            composable(route = AppDestinations.BESTIARY) {
                val npcsViewModel = viewModel<NpcsViewModel>(
                    factory = object : ViewModelProvider.Factory {
                        @Suppress("UNCHECKED_CAST")
                        override fun <T : ViewModel> create(modelClass: Class<T>): T {
                            return NpcsViewModel(
                                observeNpcsUseCase = AppContainer.observeNpcsUseCase,
                                createNpcUseCase = AppContainer.createNpcUseCase
                            ) as T
                        }
                    }
                )
                val state by npcsViewModel.uiState.collectAsState()
                NpcsScreen(
                    state = state,
                    onAddNpcClick = {
                        navController.navigate(AppDestinations.CREATE_NPC)
                    },
                    modifier = Modifier.fillMaxSize()
                )
            }
            composable(route = AppDestinations.CREATE_NPC) {
                val npcsViewModel = viewModel<NpcsViewModel>(
                    factory = object : ViewModelProvider.Factory {
                        @Suppress("UNCHECKED_CAST")
                        override fun <T : ViewModel> create(modelClass: Class<T>): T {
                            return NpcsViewModel(
                                observeNpcsUseCase = AppContainer.observeNpcsUseCase,
                                createNpcUseCase = AppContainer.createNpcUseCase
                            ) as T
                        }
                    }
                )
                val state by npcsViewModel.uiState.collectAsState()
                CreateNpcScreen(
                    state = state,
                    onDraftNameChange = npcsViewModel::onDraftNameChange,
                    onDraftArmorClassChange = npcsViewModel::onDraftArmorClassChange,
                    onDraftHitPointsChange = npcsViewModel::onDraftHitPointsChange,
                    onDraftStrengthChange = npcsViewModel::onDraftStrengthChange,
                    onDraftDexterityChange = npcsViewModel::onDraftDexterityChange,
                    onDraftConstitutionChange = npcsViewModel::onDraftConstitutionChange,
                    onDraftIntelligenceChange = npcsViewModel::onDraftIntelligenceChange,
                    onDraftWisdomChange = npcsViewModel::onDraftWisdomChange,
                    onDraftCharismaChange = npcsViewModel::onDraftCharismaChange,
                    onSaveNpcClick = {
                        if (npcsViewModel.onCreateNpcClick()) {
                            navController.popBackStack()
                        }
                    },
                    modifier = Modifier.fillMaxSize()
                )
            }
            composable(
                route = AppDestinations.CREATE_BATTLE_NPC,
                arguments = listOf(navArgument("battleId") { type = NavType.StringType })
            ) { backStackEntry ->
                val battleId = backStackEntry.arguments?.getString("battleId").orEmpty()
                val createBattleNpcViewModel = viewModel<CreateBattleNpcViewModel>(
                    key = "createBattleNpc:$battleId",
                    factory = object : ViewModelProvider.Factory {
                        @Suppress("UNCHECKED_CAST")
                        override fun <T : ViewModel> create(modelClass: Class<T>): T {
                            return CreateBattleNpcViewModel(
                                battleId = battleId,
                                createNpcUseCase = AppContainer.createNpcUseCase,
                                addNpcFromBestiaryToBattleUseCase = AppContainer.addNpcFromBestiaryToBattleUseCase
                            ) as T
                        }
                    }
                )
                val state by createBattleNpcViewModel.uiState.collectAsState()
                CreateNpcScreen(
                    state = state,
                    onDraftNameChange = createBattleNpcViewModel::onDraftNameChange,
                    onDraftArmorClassChange = createBattleNpcViewModel::onDraftArmorClassChange,
                    onDraftHitPointsChange = createBattleNpcViewModel::onDraftHitPointsChange,
                    onDraftStrengthChange = createBattleNpcViewModel::onDraftStrengthChange,
                    onDraftDexterityChange = createBattleNpcViewModel::onDraftDexterityChange,
                    onDraftConstitutionChange = createBattleNpcViewModel::onDraftConstitutionChange,
                    onDraftIntelligenceChange = createBattleNpcViewModel::onDraftIntelligenceChange,
                    onDraftWisdomChange = createBattleNpcViewModel::onDraftWisdomChange,
                    onDraftCharismaChange = createBattleNpcViewModel::onDraftCharismaChange,
                    onSaveNpcClick = {
                        if (createBattleNpcViewModel.onCreateNpcClick()) {
                            navController.popBackStack()
                        }
                    },
                    modifier = Modifier.fillMaxSize()
                )
            }
            composable(
                route = AppDestinations.CURRENT_BATTLE_DETAILS,
                arguments = listOf(navArgument("battleId") { type = NavType.StringType })
            ) { backStackEntry ->
                val battleId = backStackEntry.arguments?.getString("battleId").orEmpty()
                LaunchedEffect(battleId) {
                    lastOpenedBattleId = battleId
                }
                val battleTitle = AppContainer.getBattleByIdUseCase(battleId)?.title ?: "Текущий бой"
                val currentBattleViewModel = viewModel<CurrentBattleViewModel>(
                    key = "currentBattle:$battleId",
                    factory = object : ViewModelProvider.Factory {
                        @Suppress("UNCHECKED_CAST")
                        override fun <T : ViewModel> create(modelClass: Class<T>): T {
                            return CurrentBattleViewModel(
                                battleId = battleId,
                                title = battleTitle,
                                observeBattleParticipantsUseCase = AppContainer.observeBattleParticipantsUseCase,
                                observePlayersUseCase = AppContainer.observePlayersUseCase,
                                observeNpcsUseCase = AppContainer.observeNpcsUseCase,
                                addPlayerToBattleUseCase = AppContainer.addPlayerToBattleUseCase,
                                addNpcFromBestiaryToBattleUseCase = AppContainer.addNpcFromBestiaryToBattleUseCase,
                                setManualInitiativeUseCase = AppContainer.setManualInitiativeUseCase,
                                rollInitiativeUseCase = AppContainer.rollInitiativeUseCase,
                                sortBattleParticipantsByInitiativeUseCase = AppContainer.sortBattleParticipantsByInitiativeUseCase,
                                applyDamageToParticipantUseCase = AppContainer.applyDamageToParticipantUseCase,
                                applyHealingToParticipantUseCase = AppContainer.applyHealingToParticipantUseCase,
                                grantTemporaryHpToParticipantUseCase = AppContainer.grantTemporaryHpToParticipantUseCase
                            ) as T
                        }
                    }
                )
                val state by currentBattleViewModel.uiState.collectAsState()
                CurrentBattleScreen(
                    state = state,
                    onAddPlayerFromListClick = currentBattleViewModel::onAddPlayerFromListClick,
                    onPlayerSelected = currentBattleViewModel::onPlayerSelected,
                    onConfirmAddPlayerClick = currentBattleViewModel::onConfirmAddPlayerClick,
                    onAddManualNpcClick = {
                        navController.navigate("current_battle/$battleId/create_npc")
                    },
                    onAddNpcFromBestiaryClick = currentBattleViewModel::onAddNpcFromBestiaryClick,
                    onNpcSelected = currentBattleViewModel::onNpcSelected,
                    onConfirmAddNpcClick = currentBattleViewModel::onConfirmAddNpcClick,
                    onSetManualInitiativeClick = currentBattleViewModel::onSetManualInitiativeClick,
                    onInitiativeInputChange = currentBattleViewModel::onInitiativeInputChange,
                    onConfirmManualInitiativeClick = currentBattleViewModel::onConfirmManualInitiativeClick,
                    onDismissManualInitiativeDialog = currentBattleViewModel::onDismissManualInitiativeDialog,
                    onAutoRollInitiativeClick = currentBattleViewModel::onAutoRollInitiativeClick,
                    onSortByInitiativeClick = currentBattleViewModel::onSortByInitiativeClick,
                    onDamageClick = currentBattleViewModel::onDamageClick,
                    onHealingClick = currentBattleViewModel::onHealingClick,
                    onGrantTempHpClick = currentBattleViewModel::onGrantTempHpClick,
                    onHpInputChange = currentBattleViewModel::onHpInputChange,
                    onConfirmHpActionClick = currentBattleViewModel::onConfirmHpActionClick,
                    onDismissHpDialog = currentBattleViewModel::onDismissHpDialog,
                    onNextTurnClick = currentBattleViewModel::onNextTurnClick,
                    onBackToAllBattlesClick = {
                        navController.navigate(AppDestinations.ALL_BATTLES) {
                            popUpTo(AppDestinations.ALL_BATTLES) { inclusive = false }
                            launchSingleTop = true
                        }
                    },
                    modifier = Modifier.fillMaxSize()
                )
            }
        }
    }
}

@Composable
private fun PlaceholderScreen(
    title: String,
    modifier: Modifier = Modifier
) {
    Box(modifier = modifier) {
        Text(text = title)
    }
}

private data class BottomTab(
    val route: String,
    val label: String
)
