package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.tween
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.audio.HighwayAudioEngine
import com.example.data.ActiveModal
import com.example.data.GamePreferencesRepository
import com.example.data.GameScreen
import com.example.game.GameViewModel
import com.example.ui.screens.GameModalsHost
import com.example.ui.screens.GarageScreen
import com.example.ui.screens.HighwayGameScreen
import com.example.ui.screens.LoadingScreen
import com.example.ui.screens.MainMenuScreen
import com.example.ui.screens.ModesScreen
import com.example.ui.screens.SplashScreen
import com.example.ui.theme.JKHighwayTheme
import kotlinx.coroutines.delay

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT)
        )

        val repository = GamePreferencesRepository(applicationContext)
        val audioEngine = HighwayAudioEngine()
        val factory = GameViewModel.Factory(repository, audioEngine)

        setContent {
            JKHighwayTheme {
                val vm: GameViewModel = viewModel(factory = factory)
                val uiState by vm.uiState.collectAsStateWithLifecycle()

                // Auto-dismiss transient toast feedback
                LaunchedEffect(uiState.statusToast) {
                    if (uiState.statusToast != null) {
                        delay(2000)
                        vm.clearToast()
                    }
                }

                // Back navigation for secondary screens & active modals
                BackHandler(
                    enabled = uiState.activeModal != ActiveModal.NONE ||
                        uiState.currentScreen == GameScreen.MODES ||
                        uiState.currentScreen == GameScreen.GARAGE ||
                        uiState.currentScreen == GameScreen.GAMEPLAY ||
                        uiState.currentScreen == GameScreen.LOADING
                ) {
                    vm.navigateBack()
                }

                Crossfade(
                    targetState = uiState.currentScreen,
                    animationSpec = tween(durationMillis = 260),
                    label = "screen_crossfade"
                ) { screen ->
                    when (screen) {
                        GameScreen.SPLASH -> {
                            SplashScreen(onFinished = vm::advanceFromSplash)
                        }

                        GameScreen.LOADING -> {
                            LoadingScreen(onLoaded = vm::advanceFromLoading)
                        }

                        GameScreen.MENU -> {
                            MainMenuScreen(
                                uiState = uiState,
                                onStartClick = { vm.navigateTo(GameScreen.GAMEPLAY) },
                                onGarageClick = { vm.navigateTo(GameScreen.GARAGE) },
                                onModesClick = { vm.navigateTo(GameScreen.MODES) },
                                onOpenModal = vm::openModal
                            )
                        }

                        GameScreen.MODES -> {
                            ModesScreen(
                                uiState = uiState,
                                onBack = vm::navigateBack,
                                onSelectRoute = vm::selectRouteAndStart,
                                onOpenBonus = { vm.openModal(ActiveModal.COIN_BONUS) }
                            )
                        }

                        GameScreen.GARAGE -> {
                            GarageScreen(
                                uiState = uiState,
                                upgradeCostProvider = vm::upgradeCostFor,
                                onBack = vm::navigateBack,
                                onOpenBonus = { vm.openModal(ActiveModal.COIN_BONUS) },
                                onCycleBus = vm::cyclePreviewBus,
                                onSelectOrBuy = vm::selectOrBuyPreviewBus,
                                onUpgrade = vm::purchaseUpgrade
                            )
                        }

                        GameScreen.GAMEPLAY -> {
                            HighwayGameScreen(
                                uiState = uiState,
                                audioEngine = vm.audioEngine,
                                onTripFinished = vm::recordTripCompletion,
                                onExitToMenu = { vm.navigateTo(GameScreen.MENU) },
                                onOpenRoutes = { vm.navigateTo(GameScreen.MODES) }
                            )
                        }
                    }
                }

                // Shared modals accessible from Menu, Modes, and Garage
                GameModalsHost(
                    uiState = uiState,
                    onClose = vm::closeModal,
                    onClaimPiggy = vm::claimPiggyBank,
                    onClaimBonus = vm::claimRouteBonus,
                    onToggleSound = vm::toggleSound,
                    onToggleHaptics = vm::toggleHaptics,
                    onSetSteeringMode = vm::setSteeringMode
                )
            }
        }
    }
}
