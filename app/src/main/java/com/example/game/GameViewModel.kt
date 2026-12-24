package com.example.game

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.audio.HighwayAudioEngine
import com.example.data.ActiveModal
import com.example.data.BusUpgradeLevels
import com.example.data.GamePreferencesRepository
import com.example.data.GameScreen
import com.example.data.GameUiState
import com.example.data.SteeringMode
import com.example.data.TripSummary
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlin.math.roundToInt

enum class UpgradeType {
    ENGINE,
    BRAKES,
    HANDLING
}

class GameViewModel(
    private val repository: GamePreferencesRepository,
    val audioEngine: HighwayAudioEngine
) : ViewModel() {

    private val _uiState = MutableStateFlow(GameUiState())
    val uiState: StateFlow<GameUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            val saved = repository.progressFlow.first()
            audioEngine.soundEnabled = saved.soundEnabled
            _uiState.update { state ->
                val busIdx = state.buses.indexOfFirst { it.id == saved.selectedBusId }.coerceAtLeast(0)
                state.copy(
                    coins = saved.coins,
                    piggyBankCoins = saved.piggyBankCoins,
                    selectedBusId = saved.selectedBusId,
                    previewBusIndex = busIdx,
                    unlockedBusIds = saved.unlockedBusIds.ifEmpty { setOf("jksrtc_express") },
                    upgradesByBusId = saved.upgradesByBusId,
                    selectedRouteId = saved.selectedRouteId,
                    bestDistanceKm = saved.bestDistanceKm,
                    tripsCompleted = saved.tripsCompleted,
                    soundEnabled = saved.soundEnabled,
                    hapticsEnabled = saved.hapticsEnabled,
                    steeringMode = saved.steeringMode
                )
            }
        }
    }

    fun navigateTo(screen: GameScreen) {
        audioEngine.playUiClick()
        _uiState.update { state ->
            val previewIdx = if (screen == GameScreen.GARAGE) {
                state.buses.indexOfFirst { it.id == state.selectedBusId }.coerceAtLeast(0)
            } else {
                state.previewBusIndex
            }
            state.copy(
                currentScreen = screen,
                previewBusIndex = previewIdx,
                activeModal = ActiveModal.NONE,
                statusToast = null
            )
        }
    }

    fun advanceFromSplash() {
        _uiState.update { state ->
            if (state.currentScreen == GameScreen.SPLASH) {
                state.copy(currentScreen = GameScreen.LOADING)
            } else state
        }
    }

    fun advanceFromLoading() {
        _uiState.update { state ->
            if (state.currentScreen == GameScreen.LOADING) {
                state.copy(currentScreen = GameScreen.MENU)
            } else state
        }
    }

    fun navigateBack() {
        audioEngine.playUiClick()
        _uiState.update { state ->
            if (state.activeModal != ActiveModal.NONE) {
                state.copy(activeModal = ActiveModal.NONE)
            } else {
                val target = when (state.currentScreen) {
                    GameScreen.MODES, GameScreen.GARAGE, GameScreen.GAMEPLAY -> GameScreen.MENU
                    GameScreen.LOADING -> GameScreen.MENU
                    else -> state.currentScreen
                }
                state.copy(currentScreen = target, statusToast = null)
            }
        }
    }

    fun openModal(modal: ActiveModal) {
        audioEngine.playUiClick()
        _uiState.update { it.copy(activeModal = modal, statusToast = null) }
    }

    fun closeModal() {
        audioEngine.playUiClick()
        _uiState.update { it.copy(activeModal = ActiveModal.NONE) }
    }

    fun cyclePreviewBus(delta: Int) {
        audioEngine.playUiClick()
        _uiState.update { state ->
            val size = state.buses.size
            val next = ((state.previewBusIndex + delta) % size + size) % size
            state.copy(previewBusIndex = next, statusToast = null)
        }
    }

    fun selectOrBuyPreviewBus() {
        val current = _uiState.value
        val bus = current.previewBus
        if (bus.id in current.unlockedBusIds) {
            audioEngine.playUiClick()
            _uiState.update { it.copy(selectedBusId = bus.id, statusToast = "${bus.name} ready!") }
            persistCurrentState()
        } else if (current.coins >= bus.price) {
            audioEngine.playCoinPickup()
            _uiState.update {
                it.copy(
                    coins = it.coins - bus.price,
                    unlockedBusIds = it.unlockedBusIds + bus.id,
                    selectedBusId = bus.id,
                    statusToast = "Unlocked ${bus.name}!"
                )
            }
            persistCurrentState()
        } else {
            audioEngine.playImpact()
            val needed = bus.price - current.coins
            _uiState.update { it.copy(statusToast = "Need $needed more coins") }
        }
    }

    fun upgradeCostFor(level: Int): Int = when (level) {
        0 -> 250
        1 -> 500
        2 -> 850
        else -> 0
    }

    fun purchaseUpgrade(type: UpgradeType) {
        val current = _uiState.value
        val bus = current.previewBus
        if (bus.id !in current.unlockedBusIds) {
            _uiState.update { it.copy(statusToast = "Unlock coach first") }
            return
        }
        val levels = current.upgradesFor(bus.id)
        val currentLevel = when (type) {
            UpgradeType.ENGINE -> levels.engine
            UpgradeType.BRAKES -> levels.brakes
            UpgradeType.HANDLING -> levels.handling
        }
        if (currentLevel >= 3) {
            _uiState.update { it.copy(statusToast = "Already MAX level") }
            return
        }
        val cost = upgradeCostFor(currentLevel)
        if (current.coins < cost) {
            audioEngine.playImpact()
            _uiState.update { it.copy(statusToast = "Need ${cost - current.coins} more coins") }
            return
        }

        val updatedLevels = when (type) {
            UpgradeType.ENGINE -> levels.copy(engine = levels.engine + 1)
            UpgradeType.BRAKES -> levels.copy(brakes = levels.brakes + 1)
            UpgradeType.HANDLING -> levels.copy(handling = levels.handling + 1)
        }
        audioEngine.playCoinPickup()
        _uiState.update {
            it.copy(
                coins = it.coins - cost,
                upgradesByBusId = it.upgradesByBusId + (bus.id to updatedLevels),
                statusToast = "${type.name.lowercase().replaceFirstChar(Char::uppercase)} Lv.${currentLevel + 1}!"
            )
        }
        persistCurrentState()
    }

    fun selectRouteAndStart(routeId: String) {
        audioEngine.playAirHorn()
        _uiState.update {
            it.copy(
                selectedRouteId = routeId,
                currentScreen = GameScreen.GAMEPLAY,
                activeModal = ActiveModal.NONE,
                statusToast = null
            )
        }
        persistCurrentState()
    }

    fun claimPiggyBank() {
        val current = _uiState.value
        if (current.piggyBankCoins <= 0) {
            _uiState.update { it.copy(statusToast = "Drive trips to fill Piggy Bank") }
            return
        }
        audioEngine.playCoinPickup()
        val reward = current.piggyBankCoins
        _uiState.update {
            it.copy(
                coins = it.coins + reward,
                piggyBankCoins = 0,
                activeModal = ActiveModal.NONE,
                statusToast = "Collected +$reward coins!"
            )
        }
        persistCurrentState()
    }

    fun claimRouteBonus(amount: Int) {
        audioEngine.playCoinPickup()
        _uiState.update {
            it.copy(
                coins = it.coins + amount,
                activeModal = ActiveModal.NONE,
                statusToast = "Depot bonus +$amount coins!"
            )
        }
        persistCurrentState()
    }

    fun toggleSound() {
        _uiState.update {
            val next = !it.soundEnabled
            audioEngine.soundEnabled = next
            it.copy(soundEnabled = next)
        }
        audioEngine.playUiClick()
        persistCurrentState()
    }

    fun toggleHaptics() {
        audioEngine.playUiClick()
        _uiState.update { it.copy(hapticsEnabled = !it.hapticsEnabled) }
        persistCurrentState()
    }

    fun setSteeringMode(mode: SteeringMode) {
        audioEngine.playUiClick()
        _uiState.update { it.copy(steeringMode = mode) }
        persistCurrentState()
    }

    fun clearToast() {
        _uiState.update { it.copy(statusToast = null) }
    }

    fun recordTripCompletion(
        victory: Boolean,
        distanceKm: Float,
        coinsCollected: Int,
        nearMisses: Int
    ): TripSummary {
        val current = _uiState.value
        val route = current.selectedRoute
        val completionBonus = if (victory) (200 * route.coinMultiplier).roundToInt() else 0
        val nearMissBonus = nearMisses * 25
        val totalEarned = ((coinsCollected + nearMissBonus) * route.coinMultiplier).roundToInt() + completionBonus
        val piggyAdd = (distanceKm * 18f).roundToInt().coerceAtLeast(20)
        val isNewBest = distanceKm > current.bestDistanceKm

        _uiState.update { state ->
            state.copy(
                coins = state.coins + totalEarned,
                piggyBankCoins = (state.piggyBankCoins + piggyAdd).coerceAtMost(state.piggyBankCapacity),
                bestDistanceKm = maxOf(state.bestDistanceKm, distanceKm),
                tripsCompleted = state.tripsCompleted + if (victory) 1 else 0
            )
        }
        persistCurrentState()

        return TripSummary(
            victory = victory,
            routeTitle = route.title,
            distanceKm = distanceKm,
            coinsEarned = totalEarned,
            nearMisses = nearMisses,
            piggyAdded = piggyAdd,
            newBestDistance = isNewBest
        )
    }

    private fun persistCurrentState() {
        val snapshot = _uiState.value
        viewModelScope.launch {
            repository.saveProgress(snapshot)
        }
    }

    class Factory(
        private val repository: GamePreferencesRepository,
        private val audioEngine: HighwayAudioEngine
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return GameViewModel(repository, audioEngine) as T
        }
    }
}
