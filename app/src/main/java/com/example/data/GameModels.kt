package com.example.data

import androidx.annotation.DrawableRes
import androidx.compose.ui.graphics.Color
import com.example.R

enum class GameScreen {
    SPLASH,
    LOADING,
    MENU,
    MODES,
    GARAGE,
    GAMEPLAY
}

enum class SteeringMode {
    BUTTONS,
    SLIDER
}

enum class RouteEnvironment {
    NH44_GOLDEN,
    ZOJILA_SNOW,
    BANIHAL_TUNNEL,
    VALLEY_CRUISE
}

data class BusLivery(
    val primary: Color,
    val secondary: Color,
    val accent: Color,
    val roof: Color
)

data class BusModel(
    val id: String,
    val name: String,
    val originLabel: String,
    val destinationSign: String,
    val price: Int,
    val baseTopSpeedKmh: Float,
    val baseBraking: Float,   // 0..1
    val baseHandling: Float,  // 0..1
    val baseClimb: Float,     // 0..1
    val maxArmor: Int,
    val livery: BusLivery
)

data class BusUpgradeLevels(
    val engine: Int = 0,
    val brakes: Int = 0,
    val handling: Int = 0
) {
    fun engineBonusKmh(): Float = engine * 12f
    fun brakingBonus(): Float = brakes * 0.08f
    fun handlingBonus(): Float = handling * 0.08f
}

data class RouteMode(
    val id: String,
    val title: String,
    val subtitle: String,
    val badge: String,
    val targetKm: Float, // 0f for endless Free Roam
    val coinMultiplier: Float,
    val trafficDensity: Float,
    val curveIntensity: Float,
    val environment: RouteEnvironment,
    @DrawableRes val imageRes: Int? = null,
    val cardGradientStart: Color,
    val cardGradientEnd: Color
)

data class GameCatalog(
    val buses: List<BusModel>,
    val routes: List<RouteMode>
) {
    companion object {
        val defaultBuses = listOf(
            BusModel(
                id = "jksrtc_express",
                name = "JKSRTC EXPRESS",
                originLabel = "JAMMU DEPOT",
                destinationSign = "SRINAGAR NH44",
                price = 0,
                baseTopSpeedKmh = 112f,
                baseBraking = 0.56f,
                baseHandling = 0.60f,
                baseClimb = 0.58f,
                maxArmor = 3,
                livery = BusLivery(
                    primary = Color(0xFFB71C1C),
                    secondary = Color(0xFFF1C40F),
                    accent = Color(0xFFF8FAFC),
                    roof = Color(0xFFD32F2F)
                )
            ),
            BusModel(
                id = "banihal_sleeper",
                name = "BANIHAL SLEEPER",
                originLabel = "RAMBAN SPECIAL",
                destinationSign = "QAZIGUND",
                price = 900,
                baseTopSpeedKmh = 124f,
                baseBraking = 0.66f,
                baseHandling = 0.64f,
                baseClimb = 0.72f,
                maxArmor = 4,
                livery = BusLivery(
                    primary = Color(0xFF1565C0),
                    secondary = Color(0xFFFFCA28),
                    accent = Color(0xFFE3F2FD),
                    roof = Color(0xFF1E88E5)
                )
            ),
            BusModel(
                id = "gulmarg_volvo",
                name = "GULMARG VOLVO",
                originLabel = "ALPINE LUXURY",
                destinationSign = "GULMARG",
                price = 1800,
                baseTopSpeedKmh = 136f,
                baseBraking = 0.74f,
                baseHandling = 0.78f,
                baseClimb = 0.75f,
                maxArmor = 4,
                livery = BusLivery(
                    primary = Color(0xFF00695C),
                    secondary = Color(0xFF76FF03),
                    accent = Color(0xFFFFFFFF),
                    roof = Color(0xFF00897B)
                )
            ),
            BusModel(
                id = "zojila_king",
                name = "ZOJILA KING",
                originLabel = "SNOW PASS RIG",
                destinationSign = "DRASS - LEH",
                price = 3000,
                baseTopSpeedKmh = 144f,
                baseBraking = 0.80f,
                baseHandling = 0.84f,
                baseClimb = 0.90f,
                maxArmor = 5,
                livery = BusLivery(
                    primary = Color(0xFF37474F),
                    secondary = Color(0xFFFF6D00),
                    accent = Color(0xFFECEFF1),
                    roof = Color(0xFF546E7A)
                )
            ),
            BusModel(
                id = "srinagar_royal",
                name = "SRINAGAR ROYAL",
                originLabel = "FLAGSHIP COACH",
                destinationSign = "DAL LAKE",
                price = 4800,
                baseTopSpeedKmh = 158f,
                baseBraking = 0.88f,
                baseHandling = 0.90f,
                baseClimb = 0.92f,
                maxArmor = 5,
                livery = BusLivery(
                    primary = Color(0xFF6A1B2E),
                    secondary = Color(0xFFFBC02D),
                    accent = Color(0xFFFFF8E1),
                    roof = Color(0xFF880E4F)
                )
            )
        )

        val defaultRoutes = listOf(
            RouteMode(
                id = "nh44_express",
                title = "NH44 EXPRESS",
                subtitle = "Jammu → Srinagar Pass",
                badge = "CAREER",
                targetKm = 12f,
                coinMultiplier = 1.25f,
                trafficDensity = 0.72f,
                curveIntensity = 0.75f,
                environment = RouteEnvironment.NH44_GOLDEN,
                imageRes = R.drawable.img_mode_nh44,
                cardGradientStart = Color(0xFF1F4068),
                cardGradientEnd = Color(0xFF0B121C)
            ),
            RouteMode(
                id = "zojila_snow",
                title = "ZOJILA PASS",
                subtitle = "Snow Banks & Ice Grip",
                badge = "EXTREME",
                targetKm = 10f,
                coinMultiplier = 1.6f,
                trafficDensity = 0.65f,
                curveIntensity = 0.95f,
                environment = RouteEnvironment.ZOJILA_SNOW,
                imageRes = R.drawable.img_mode_zojila,
                cardGradientStart = Color(0xFF2B5876),
                cardGradientEnd = Color(0xFF0F2027)
            ),
            RouteMode(
                id = "banihal_tunnel",
                title = "BANIHAL TUNNEL",
                subtitle = "Dusk High-Speed Rush",
                badge = "NIGHT",
                targetKm = 8f,
                coinMultiplier = 1.4f,
                trafficDensity = 0.88f,
                curveIntensity = 0.85f,
                environment = RouteEnvironment.BANIHAL_TUNNEL,
                imageRes = null,
                cardGradientStart = Color(0xFF7B1F1F),
                cardGradientEnd = Color(0xFF141824)
            ),
            RouteMode(
                id = "free_roam",
                title = "VALLEY CRUISE",
                subtitle = "Endless Coin Highway",
                badge = "ENDLESS",
                targetKm = 0f,
                coinMultiplier = 1.0f,
                trafficDensity = 0.55f,
                curveIntensity = 0.55f,
                environment = RouteEnvironment.VALLEY_CRUISE,
                imageRes = null,
                cardGradientStart = Color(0xFF1B5E20),
                cardGradientEnd = Color(0xFF0A1D12)
            )
        )
    }
}

enum class ActiveModal {
    NONE,
    PIGGY_BANK,
    COIN_BONUS,
    SETTINGS
}

data class TripSummary(
    val victory: Boolean,
    val routeTitle: String,
    val distanceKm: Float,
    val coinsEarned: Int,
    val nearMisses: Int,
    val piggyAdded: Int,
    val newBestDistance: Boolean
)

data class GameUiState(
    val currentScreen: GameScreen = GameScreen.SPLASH,
    val coins: Int = 750,
    val piggyBankCoins: Int = 180,
    val piggyBankCapacity: Int = 500,
    val selectedBusId: String = "jksrtc_express",
    val previewBusIndex: Int = 0,
    val unlockedBusIds: Set<String> = setOf("jksrtc_express"),
    val upgradesByBusId: Map<String, BusUpgradeLevels> = emptyMap(),
    val selectedRouteId: String = "nh44_express",
    val bestDistanceKm: Float = 0f,
    val tripsCompleted: Int = 0,
    val soundEnabled: Boolean = true,
    val hapticsEnabled: Boolean = true,
    val steeringMode: SteeringMode = SteeringMode.BUTTONS,
    val activeModal: ActiveModal = ActiveModal.NONE,
    val statusToast: String? = null,
    val buses: List<BusModel> = GameCatalog.defaultBuses,
    val routes: List<RouteMode> = GameCatalog.defaultRoutes
) {
    val selectedBus: BusModel
        get() = buses.firstOrNull { it.id == selectedBusId } ?: buses.first()

    val previewBus: BusModel
        get() = buses.getOrElse(previewBusIndex) { buses.first() }

    val selectedRoute: RouteMode
        get() = routes.firstOrNull { it.id == selectedRouteId } ?: routes.first()

    fun upgradesFor(busId: String): BusUpgradeLevels = upgradesByBusId[busId] ?: BusUpgradeLevels()
}
