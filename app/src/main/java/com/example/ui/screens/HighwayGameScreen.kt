package com.example.ui.screens

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.waitForUpOrCancellation
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.LightMode
import androidx.compose.material.icons.filled.MonetizationOn
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.VolumeUp
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.audio.HighwayAudioEngine
import com.example.data.BusLivery
import com.example.data.GameUiState
import com.example.data.RouteEnvironment
import com.example.data.SteeringMode
import com.example.data.TripSummary
import com.example.game.CoinEntity
import com.example.game.DriveInput
import com.example.game.HighwayWorld
import com.example.game.TrafficEntity
import com.example.game.TrafficKind
import com.example.ui.theme.CardGlassDark
import com.example.ui.theme.CrimsonBadge
import com.example.ui.theme.DangerOrange
import com.example.ui.theme.EmeraldCoinPlus
import com.example.ui.theme.EmeraldStartBottom
import com.example.ui.theme.HighwayBlue
import com.example.ui.theme.LimeStartTop
import com.example.ui.theme.MidnightAbyss
import com.example.ui.theme.SaffronGold
import com.example.ui.theme.SkyBorderBlue
import com.example.ui.theme.SnowPeakWhite
import com.example.ui.theme.SteelTwilight
import kotlin.math.PI
import kotlin.math.pow
import kotlin.math.sin

private data class RoutePalette(
    val skyTop: Color,
    val skyBottom: Color,
    val terrainLight: Color,
    val terrainDark: Color,
    val roadA: Color,
    val roadB: Color,
    val kerbA: Color,
    val kerbB: Color
)

@Composable
fun HighwayGameScreen(
    uiState: GameUiState,
    audioEngine: HighwayAudioEngine,
    onTripFinished: (victory: Boolean, distanceKm: Float, coinsCollected: Int, nearMisses: Int) -> TripSummary,
    onExitToMenu: () -> Unit,
    onOpenRoutes: () -> Unit
) {
    val haptics = LocalHapticFeedback.current
    var runKey by remember { mutableIntStateOf(0) }
    val world = remember(runKey, uiState.selectedBusId, uiState.selectedRouteId) {
        HighwayWorld(
            bus = uiState.selectedBus,
            upgrades = uiState.upgradesFor(uiState.selectedBusId),
            route = uiState.selectedRoute
        )
    }

    var frameTick by remember { mutableIntStateOf(0) }
    var steerLeft by remember { mutableStateOf(false) }
    var steerRight by remember { mutableStateOf(false) }
    var steerSlider by remember { mutableStateOf(0f) }
    var accelerating by remember { mutableStateOf(false) }
    var braking by remember { mutableStateOf(false) }
    var paused by remember { mutableStateOf(false) }
    var summary by remember { mutableStateOf<TripSummary?>(null) }

    // 60fps simulation frame loop
    LaunchedEffect(world) {
        var lastNanos = 0L
        while (true) {
            withFrameNanos { nanos ->
                if (lastNanos == 0L) lastNanos = nanos
                val dt = ((nanos - lastNanos) / 1_000_000_000.0).toFloat()
                lastNanos = nanos

                world.paused = paused
                val input = DriveInput(
                    steerLeft = steerLeft,
                    steerRight = steerRight,
                    steerSlider = if (uiState.steeringMode == SteeringMode.SLIDER) steerSlider else null,
                    accelerating = accelerating,
                    braking = braking
                )
                val event = world.step(dt, input)
                if (event.coinPicked) audioEngine.playCoinPickup()
                if (event.nearMiss) audioEngine.playNearMiss()
                if (event.crashed) {
                    audioEngine.playImpact()
                    if (uiState.hapticsEnabled) {
                        haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                    }
                }
                if (world.ended && summary == null) {
                    summary = onTripFinished(
                        world.victory,
                        world.distanceKm,
                        world.coinsCollected,
                        world.nearMisses
                    )
                    if (world.victory) audioEngine.playAirHorn()
                }
                frameTick++
            }
        }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        // Pseudo-3D mountain highway canvas renderer
        Canvas(modifier = Modifier.fillMaxSize()) {
            // Read frameTick so Canvas invalidates at 60fps
            val _tick = frameTick
            drawHighwayScene(world, uiState.selectedBus.livery, _tick)
        }

        // Top HUD Strip (safe from status bar & notch)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .windowInsetsPadding(WindowInsets.statusBars)
                .padding(horizontal = 12.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.Top
        ) {
            // Left: Speedometer + Gear
            Row(
                modifier = Modifier
                    .clip(RoundedCornerShape(12.dp))
                    .background(Color.Black.copy(alpha = 0.72f))
                    .border(1.5.dp, SaffronGold.copy(alpha = 0.8f), RoundedCornerShape(12.dp))
                    .padding(horizontal = 12.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = world.speedKmh.toInt().toString(),
                        style = MaterialTheme.typography.headlineLarge.copy(fontSize = 28.sp),
                        color = SnowPeakWhite
                    )
                    Text(
                        text = "KM/H",
                        style = MaterialTheme.typography.labelSmall,
                        color = SaffronGold
                    )
                }
                Box(
                    modifier = Modifier
                        .size(30.dp)
                        .clip(CircleShape)
                        .background(CrimsonBadge),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = if (world.gear == 0) "N" else "G${world.gear}",
                        style = MaterialTheme.typography.labelLarge,
                        color = Color.White
                    )
                }
            }

            // Center: Route distance progress & armor
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier
                    .weight(1f)
                    .padding(horizontal = 10.dp)
            ) {
                val route = world.route
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(10.dp))
                        .background(Color.Black.copy(alpha = 0.68f))
                        .padding(horizontal = 10.dp, vertical = 4.dp)
                ) {
                    Text(
                        text = if (route.targetKm > 0f) {
                            "${route.title}  •  %.1f / %.0f KM".format(world.distanceKm, route.targetKm)
                        } else {
                            "${route.title}  •  %.1f KM".format(world.distanceKm)
                        },
                        style = MaterialTheme.typography.labelSmall,
                        color = SnowPeakWhite,
                        maxLines = 1
                    )
                }
                if (route.targetKm > 0f) {
                    Spacer(modifier = Modifier.height(4.dp))
                    Box(
                        modifier = Modifier
                            .fillMaxWidth(0.85f)
                            .height(6.dp)
                            .clip(RoundedCornerShape(4.dp))
                            .background(Color.White.copy(alpha = 0.25f))
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxHeight()
                                .fillMaxWidth((world.distanceKm / route.targetKm).coerceIn(0f, 1f))
                                .background(EmeraldCoinPlus)
                        )
                    }
                }
                Spacer(modifier = Modifier.height(5.dp))
                Row(
                    horizontalArrangement = Arrangement.spacedBy(3.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    repeat(world.bus.maxArmor) { idx ->
                        Icon(
                            imageVector = Icons.Default.Shield,
                            contentDescription = null,
                            tint = if (idx < world.armor) EmeraldCoinPlus else Color.White.copy(alpha = 0.25f),
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
            }

            // Right: Collected coins + Pause
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(16.dp))
                        .background(Color.Black.copy(alpha = 0.72f))
                        .border(1.5.dp, SaffronGold, RoundedCornerShape(16.dp))
                        .padding(horizontal = 8.dp, vertical = 5.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.MonetizationOn,
                        contentDescription = null,
                        tint = SaffronGold,
                        modifier = Modifier.size(16.dp)
                    )
                    Text(
                        text = world.coinsCollected.toString(),
                        style = MaterialTheme.typography.labelLarge,
                        color = SnowPeakWhite
                    )
                }
                IconButton(
                    onClick = {
                        audioEngine.playUiClick()
                        paused = !paused
                    },
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(Color.Black.copy(alpha = 0.72f))
                        .border(1.5.dp, Color.White.copy(alpha = 0.45f), CircleShape)
                        .testTag("game_pause_button")
                ) {
                    Icon(
                        imageVector = Icons.Default.Pause,
                        contentDescription = stringResource(R.string.cd_pause),
                        tint = Color.White,
                        modifier = Modifier.size(22.dp)
                    )
                }
            }
        }

        // Dynamic floating callout (+15 COIN / NEAR MISS / IMPACT!)
        world.callout?.let { callout ->
            Box(
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .padding(top = 108.dp)
                    .clip(RoundedCornerShape(20.dp))
                    .background(
                        if (callout.isPositive) Color.Black.copy(alpha = 0.78f)
                        else CrimsonBadge.copy(alpha = 0.92f)
                    )
                    .border(
                        1.5.dp,
                        if (callout.isPositive) SaffronGold else Color.White,
                        RoundedCornerShape(20.dp)
                    )
                    .padding(horizontal = 16.dp, vertical = 6.dp)
            ) {
                Text(
                    text = callout.text,
                    style = MaterialTheme.typography.titleLarge.copy(fontStyle = FontStyle.Italic),
                    color = if (callout.isPositive) SaffronGold else Color.White
                )
            }
        }

        // Bottom ergonomic driving controls (safe above system navigation bar)
        if (!paused && summary == null) {
            Row(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth()
                    .windowInsetsPadding(WindowInsets.navigationBars)
                    .padding(horizontal = 14.dp, vertical = 12.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Bottom
            ) {
                // Steering controls (Buttons or Slider per Settings)
                if (uiState.steeringMode == SteeringMode.BUTTONS) {
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        HoldControlPad(
                            label = null,
                            icon = Icons.AutoMirrored.Filled.KeyboardArrowLeft,
                            contentDesc = stringResource(R.string.cd_steer_left),
                            active = steerLeft,
                            onPressChange = { steerLeft = it },
                            modifier = Modifier
                                .size(70.dp)
                                .testTag("steer_left_button")
                        )
                        HoldControlPad(
                            label = null,
                            icon = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                            contentDesc = stringResource(R.string.cd_steer_right),
                            active = steerRight,
                            onPressChange = { steerRight = it },
                            modifier = Modifier
                                .size(70.dp)
                                .testTag("steer_right_button")
                        )
                    }
                } else {
                    Column(
                        modifier = Modifier
                            .widthIn(min = 145.dp, max = 200.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .background(Color.Black.copy(alpha = 0.62f))
                            .border(1.5.dp, Color.White.copy(alpha = 0.4f), RoundedCornerShape(14.dp))
                            .padding(horizontal = 10.dp, vertical = 4.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = "STEER",
                            style = MaterialTheme.typography.labelSmall,
                            color = SaffronGold
                        )
                        Slider(
                            value = steerSlider,
                            onValueChange = { steerSlider = it },
                            valueRange = -1f..1f,
                            onValueChangeFinished = { steerSlider = 0f },
                            colors = SliderDefaults.colors(
                                thumbColor = SaffronGold,
                                activeTrackColor = SkyBorderBlue
                            ),
                            modifier = Modifier.testTag("steer_slider")
                        )
                    }
                }

                // Center mini action buttons: Horn & Headlights
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(
                        onClick = {
                            if (world.triggerHorn()) {
                                audioEngine.playAirHorn()
                                if (uiState.hapticsEnabled) {
                                    haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                }
                            }
                        },
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(CrimsonBadge.copy(alpha = 0.9f))
                            .border(2.dp, SaffronGold, CircleShape)
                            .testTag("air_horn_button")
                    ) {
                        Icon(
                            imageVector = Icons.Default.VolumeUp,
                            contentDescription = stringResource(R.string.cd_horn),
                            tint = Color.White,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                    IconButton(
                        onClick = {
                            audioEngine.playUiClick()
                            world.toggleHeadlights()
                        },
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(
                                if (world.headlightsOn) SaffronGold.copy(alpha = 0.92f)
                                else Color.Black.copy(alpha = 0.72f)
                            )
                            .border(2.dp, Color.White.copy(alpha = 0.6f), CircleShape)
                            .testTag("headlights_button")
                    ) {
                        Icon(
                            imageVector = Icons.Default.LightMode,
                            contentDescription = stringResource(R.string.cd_headlights),
                            tint = if (world.headlightsOn) MidnightAbyss else Color.White,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                }

                // Right pedals: Brake + Gas
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    HoldPedal(
                        text = "BRAKE",
                        active = braking,
                        baseColor = CrimsonBadge,
                        activeColor = DangerOrange,
                        onPressChange = { braking = it },
                        modifier = Modifier
                            .size(width = 62.dp, height = 76.dp)
                            .testTag("brake_pedal")
                    )
                    HoldPedal(
                        text = "GAS",
                        active = accelerating,
                        baseColor = EmeraldStartBottom,
                        activeColor = LimeStartTop,
                        textColor = Color(0xFF071A09),
                        onPressChange = { accelerating = it },
                        modifier = Modifier
                            .size(width = 68.dp, height = 88.dp)
                            .testTag("gas_pedal")
                    )
                }
            }
        }

        // Pause Overlay
        if (paused && summary == null) {
            OverlayCard(
                title = "TRIP PAUSED",
                badgeColor = HighwayBlue,
                icon = Icons.Default.Pause,
                iconTint = SaffronGold
            ) {
                Text(
                    text = "Distance: %.1f KM  •  Coins: %d".format(world.distanceKm, world.coinsCollected),
                    style = MaterialTheme.typography.bodyLarge,
                    color = SnowPeakWhite
                )
                Spacer(modifier = Modifier.height(14.dp))
                Button(
                    onClick = { paused = false },
                    colors = ButtonDefaults.buttonColors(containerColor = EmeraldCoinPlus),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(Icons.Default.PlayArrow, contentDescription = null, tint = MidnightAbyss)
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(stringResource(R.string.btn_resume), color = MidnightAbyss, style = MaterialTheme.typography.labelLarge)
                }
                Spacer(modifier = Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Button(
                        onClick = {
                            paused = false
                            summary = null
                            runKey++
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = HighwayBlue),
                        modifier = Modifier.weight(1f)
                    ) {
                        Text("RESTART", color = Color.White, style = MaterialTheme.typography.labelLarge)
                    }
                    Button(
                        onClick = onExitToMenu,
                        colors = ButtonDefaults.buttonColors(containerColor = SteelTwilight),
                        modifier = Modifier.weight(1f)
                    ) {
                        Text("MENU", color = Color.White, style = MaterialTheme.typography.labelLarge)
                    }
                }
            }
        }

        // End of Trip Summary Overlay
        summary?.let { result ->
            OverlayCard(
                title = if (result.victory) "ROUTE COMPLETE!" else "COACH DAMAGED",
                badgeColor = if (result.victory) EmeraldStartBottom else CrimsonBadge,
                icon = if (result.victory) Icons.Default.EmojiEvents else Icons.Default.Warning,
                iconTint = if (result.victory) SaffronGold else DangerOrange
            ) {
                Text(
                    text = result.routeTitle,
                    style = MaterialTheme.typography.headlineMedium,
                    color = SaffronGold
                )
                if (result.newBestDistance) {
                    Text(
                        text = "NEW PERSONAL BEST!",
                        style = MaterialTheme.typography.labelMedium,
                        color = EmeraldCoinPlus
                    )
                }
                Spacer(modifier = Modifier.height(10.dp))
                SummaryRow("DISTANCE", "%.2f KM".format(result.distanceKm))
                SummaryRow("NEAR MISSES", "${result.nearMisses}")
                SummaryRow("PIGGY BANK", "+${result.piggyAdded}")
                SummaryRow("TOTAL EARNED", "+${result.coinsEarned} COINS", highlight = true)
                Spacer(modifier = Modifier.height(14.dp))
                Button(
                    onClick = {
                        summary = null
                        paused = false
                        runKey++
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = EmeraldCoinPlus),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("retry_trip_button")
                ) {
                    Icon(Icons.Default.Refresh, contentDescription = null, tint = MidnightAbyss)
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(stringResource(R.string.btn_retry), color = MidnightAbyss, style = MaterialTheme.typography.labelLarge)
                }
                Spacer(modifier = Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Button(
                        onClick = onOpenRoutes,
                        colors = ButtonDefaults.buttonColors(containerColor = HighwayBlue),
                        modifier = Modifier.weight(1f)
                    ) {
                        Text("ROUTES", color = Color.White, style = MaterialTheme.typography.labelLarge)
                    }
                    Button(
                        onClick = onExitToMenu,
                        colors = ButtonDefaults.buttonColors(containerColor = SteelTwilight),
                        modifier = Modifier.weight(1f)
                    ) {
                        Text("MENU", color = Color.White, style = MaterialTheme.typography.labelLarge)
                    }
                }
            }
        }
    }
}

@Composable
private fun HoldControlPad(
    label: String?,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    contentDesc: String,
    active: Boolean,
    onPressChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(16.dp))
            .background(if (active) HighwayBlue.copy(alpha = 0.92f) else Color.Black.copy(alpha = 0.62f))
            .border(
                width = 2.dp,
                color = if (active) SaffronGold else Color.White.copy(alpha = 0.55f),
                shape = RoundedCornerShape(16.dp)
            )
            .pointerInput(Unit) {
                awaitEachGesture {
                    awaitFirstDown(requireUnconsumed = false)
                    onPressChange(true)
                    waitForUpOrCancellation()
                    onPressChange(false)
                }
            },
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = contentDesc,
            tint = Color.White,
            modifier = Modifier.size(38.dp)
        )
        if (label != null) {
            Text(text = label, style = MaterialTheme.typography.labelSmall, color = Color.White)
        }
    }
}

@Composable
private fun HoldPedal(
    text: String,
    active: Boolean,
    baseColor: Color,
    activeColor: Color,
    textColor: Color = Color.White,
    onPressChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(14.dp))
            .background(if (active) activeColor else baseColor.copy(alpha = 0.88f))
            .border(
                width = 2.dp,
                color = if (active) Color.White else Color.White.copy(alpha = 0.65f),
                shape = RoundedCornerShape(14.dp)
            )
            .pointerInput(Unit) {
                awaitEachGesture {
                    awaitFirstDown(requireUnconsumed = false)
                    onPressChange(true)
                    waitForUpOrCancellation()
                    onPressChange(false)
                }
            },
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.titleLarge.copy(fontStyle = FontStyle.Italic),
            color = if (active) MidnightAbyss else textColor
        )
    }
}

@Composable
private fun OverlayCard(
    title: String,
    badgeColor: Color,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    iconTint: Color,
    content: @Composable () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.62f))
            .clickable(enabled = false) {},
        contentAlignment = Alignment.Center
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth(0.88f)
                .widthIn(max = 380.dp),
            shape = RoundedCornerShape(18.dp),
            color = CardGlassDark,
            border = androidx.compose.foundation.BorderStroke(2.dp, Color.White.copy(alpha = 0.25f))
        ) {
            Column(
                modifier = Modifier.padding(20.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(6.dp))
                        .background(badgeColor)
                        .padding(horizontal = 16.dp, vertical = 4.dp)
                ) {
                    Text(title, style = MaterialTheme.typography.labelLarge, color = Color.White)
                }
                Spacer(modifier = Modifier.height(10.dp))
                Icon(icon, contentDescription = null, tint = iconTint, modifier = Modifier.size(44.dp))
                Spacer(modifier = Modifier.height(8.dp))
                content()
            }
        }
    }
}

@Composable
private fun SummaryRow(label: String, value: String, highlight: Boolean = false) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 3.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = Color.White.copy(alpha = 0.72f)
        )
        Text(
            text = value,
            style = if (highlight) MaterialTheme.typography.titleLarge else MaterialTheme.typography.titleMedium,
            color = if (highlight) SaffronGold else SnowPeakWhite
        )
    }
}

private fun DrawScope.drawHighwayScene(
    world: HighwayWorld,
    playerLivery: BusLivery,
    frameTick: Int
) {
    val w = size.width
    val h = size.height
    val horizonY = h * 0.43f

    // Subtle screen shake offset on crash
    val shakeX = if (world.shakeSec > 0f) sin(frameTick * 1.9f) * 14f * world.shakeSec else 0f
    val shakeY = if (world.shakeSec > 0f) sin(frameTick * 2.7f) * 10f * world.shakeSec else 0f

    // 1. Environment Sky Palette
    val palette = when (world.route.environment) {
        RouteEnvironment.NH44_GOLDEN -> RoutePalette(
            skyTop = Color(0xFF1F4068), skyBottom = Color(0xFFF39C6B),
            terrainLight = Color(0xFF2E5939), terrainDark = Color(0xFF24472D),
            roadA = Color(0xFF333B44), roadB = Color(0xFF2C333B),
            kerbA = Color(0xFFD32F2F), kerbB = Color(0xFFF8FAFC)
        )
        RouteEnvironment.ZOJILA_SNOW -> RoutePalette(
            skyTop = Color(0xFF1B4F72), skyBottom = Color(0xFFAED6F1),
            terrainLight = Color(0xFFD6EAF8), terrainDark = Color(0xFFB3D3EB),
            roadA = Color(0xFF2E3A47), roadB = Color(0xFF26303B),
            kerbA = Color(0xFF0288D1), kerbB = Color(0xFFFFFFFF)
        )
        RouteEnvironment.BANIHAL_TUNNEL -> RoutePalette(
            skyTop = Color(0xFF0B132B), skyBottom = Color(0xFF3A506B),
            terrainLight = Color(0xFF1B263B), terrainDark = Color(0xFF121A28),
            roadA = Color(0xFF222831), roadB = Color(0xFF1B2028),
            kerbA = Color(0xFFFBC02D), kerbB = Color(0xFF1C1F24)
        )
        RouteEnvironment.VALLEY_CRUISE -> RoutePalette(
            skyTop = Color(0xFF1D6FA5), skyBottom = Color(0xFFB8E2F2),
            terrainLight = Color(0xFF3B7A4A), terrainDark = Color(0xFF2E633A),
            roadA = Color(0xFF3A414A), roadB = Color(0xFF30363E),
            kerbA = Color(0xFFE53935), kerbB = Color(0xFFF8FAFC)
        )
    }
    val skyTop = palette.skyTop
    val skyBottom = palette.skyBottom
    val terrainLight = palette.terrainLight
    val terrainDark = palette.terrainDark
    val roadA = palette.roadA
    val roadB = palette.roadB
    val kerbA = palette.kerbA
    val kerbB = palette.kerbB

    drawRect(
        brush = Brush.verticalGradient(listOf(skyTop, skyBottom), startY = 0f, endY = horizonY),
        size = Size(w, horizonY + 8f)
    )

    // Sun / alpine moon disc
    val sunX = w * 0.68f - world.currentCurve * w * 0.08f
    val sunY = horizonY * 0.48f
    drawCircle(
        color = Color.White.copy(alpha = 0.2f),
        radius = w * 0.09f,
        center = Offset(sunX, sunY)
    )
    drawCircle(
        color = if (world.route.environment == RouteEnvironment.BANIHAL_TUNNEL) Color(0xFFE3F2FD) else Color(0xFFFFF3C4),
        radius = w * 0.042f,
        center = Offset(sunX, sunY)
    )

    // 2. Parallax snow-capped Himalayan mountain range
    val mountainShift = -world.currentCurve * w * 0.14f - world.playerX * w * 0.03f
    val farPeaks = Path().apply {
        moveTo(-w * 0.3f, horizonY + 4f)
        val peakCount = 9
        for (i in 0..peakCount) {
            val px = -w * 0.3f + (w * 1.6f * i / peakCount) + mountainShift * 0.6f
            val py = horizonY - (h * (0.10f + ((i * 37) % 10) * 0.015f))
            lineTo(px, py)
        }
        lineTo(w * 1.3f, horizonY + 4f)
        close()
    }
    drawPath(
        path = farPeaks,
        brush = Brush.verticalGradient(
            colors = listOf(Color(0xFFF1F5F9), Color(0xFF64748B), Color(0xFF334155)),
            startY = horizonY - h * 0.24f,
            endY = horizonY
        )
    )

    // Closer pine-forested foothills
    val midPeaks = Path().apply {
        moveTo(-w * 0.3f, horizonY + 6f)
        val count = 11
        for (i in 0..count) {
            val px = -w * 0.3f + (w * 1.6f * i / count) + mountainShift
            val py = horizonY - (h * (0.04f + ((i * 53) % 7) * 0.011f))
            lineTo(px, py)
        }
        lineTo(w * 1.3f, horizonY + 6f)
        close()
    }
    drawPath(midPeaks, color = terrainDark.copy(alpha = 0.92f))

    // 3. Pseudo-3D Curved Asphalt Road Segments
    val segments = 36
    val roadHeight = h - horizonY
    val roadBottomHalfW = w * 0.48f
    val roadTopHalfW = w * 0.045f

    for (i in segments downTo 1) {
        val t0 = ((i - 1).toFloat() / segments).pow(1.65f)
        val t1 = (i.toFloat() / segments).pow(1.65f)

        val y0 = horizonY + t0 * roadHeight + shakeY
        val y1 = horizonY + t1 * roadHeight + shakeY

        val curve0 = world.currentCurve * (1f - t0).pow(2f) * w * 0.26f
        val curve1 = world.currentCurve * (1f - t1).pow(2f) * w * 0.26f

        val cx0 = w * 0.5f + curve0 - world.playerX * w * 0.22f * t0 + shakeX
        val cx1 = w * 0.5f + curve1 - world.playerX * w * 0.22f * t1 + shakeX

        val hw0 = roadTopHalfW + (roadBottomHalfW - roadTopHalfW) * t0
        val hw1 = roadTopHalfW + (roadBottomHalfW - roadTopHalfW) * t1

        val stripe = ((world.roadScroll + (segments - i) * 0.72f).toInt() % 2 == 0)

        // Roadside mountain grass / snow bank
        drawRect(
            color = if (stripe) terrainLight else terrainDark,
            topLeft = Offset(0f, y0),
            size = Size(w, (y1 - y0) + 1.5f)
        )

        // Rumble shoulder kerbs
        val kerbScale = 1.09f
        val kerbPath = Path().apply {
            moveTo(cx0 - hw0 * kerbScale, y0)
            lineTo(cx0 + hw0 * kerbScale, y0)
            lineTo(cx1 + hw1 * kerbScale, y1 + 1f)
            lineTo(cx1 - hw1 * kerbScale, y1 + 1f)
            close()
        }
        drawPath(kerbPath, color = if (stripe) kerbA else kerbB)

        // Main asphalt road bed
        val roadPath = Path().apply {
            moveTo(cx0 - hw0, y0)
            lineTo(cx0 + hw0, y0)
            lineTo(cx1 + hw1, y1 + 1f)
            lineTo(cx1 - hw1, y1 + 1f)
            close()
        }
        drawPath(roadPath, color = if (stripe) roadA else roadB)

        // Dashed lane dividers for 3 lanes
        if (stripe) {
            for (laneSign in listOf(-0.33f, 0.33f)) {
                val dashW = (hw0 + hw1) * 0.015f
                val lx0 = cx0 + hw0 * laneSign
                val lx1 = cx1 + hw1 * laneSign
                drawLine(
                    color = SaffronGold.copy(alpha = 0.85f),
                    start = Offset(lx0, y0),
                    end = Offset(lx1, y1),
                    strokeWidth = dashW.coerceAtLeast(1.5f)
                )
            }
        }

        // Roadside deodar pine trees & steel guardrail posts every few segments
        val segIndex = (world.roadScroll * 0.55f + (segments - i)).toInt()
        if (i % 3 == 0) {
            val sideOffset0 = hw0 * 1.38f
            val treeH = (26f + 130f * t0).coerceAtLeast(16f)
            val treeW = treeH * 0.52f
            drawPineTree(
                cx = cx0 - sideOffset0,
                baseY = y0 + 2f,
                width = treeW,
                height = treeH,
                snowy = world.route.environment == RouteEnvironment.ZOJILA_SNOW
            )
            drawPineTree(
                cx = cx0 + sideOffset0,
                baseY = y0 + 2f,
                width = treeW,
                height = treeH,
                snowy = world.route.environment == RouteEnvironment.ZOJILA_SNOW
            )
            // Occasional NH44 yellow chevron sign on sharp curves
            if (kotlin.math.abs(world.currentCurve) > 0.35f && segIndex % 2 == 0) {
                val signX = if (world.currentCurve > 0) cx0 - hw0 * 1.18f else cx0 + hw0 * 1.18f
                val signSize = (8f + 22f * t0)
                drawRect(
                    color = SaffronGold,
                    topLeft = Offset(signX - signSize * 0.5f, y0 - signSize * 1.4f),
                    size = Size(signSize, signSize)
                )
            }
        }
    }

    // Helper projection from world (laneX, z in 1..100) to screen coords
    fun project(laneX: Float, z: Float): Triple<Float, Float, Float> {
        val norm = (1f - (z / 100f)).coerceIn(0f, 1f)
        val t = norm.pow(1.65f)
        val y = horizonY + t * roadHeight + shakeY
        val curve = world.currentCurve * (1f - t).pow(2f) * w * 0.26f
        val cx = w * 0.5f + curve - world.playerX * w * 0.22f * t + shakeX
        val hw = roadTopHalfW + (roadBottomHalfW - roadTopHalfW) * t
        return Triple(cx + laneX * hw, y, t.coerceAtLeast(0.08f))
    }

    // 4. Draw depth-sorted gold coins
    world.coins.sortedByDescending { it.z }.forEach { coin ->
        drawHighwayCoin(coin, frameTick, ::project)
    }

    // 5. Draw depth-sorted traffic vehicles
    world.traffic.sortedByDescending { it.z }.forEach { veh ->
        drawTrafficVehicle(veh, world.headlightsOn, ::project)
    }

    // 6. Optional Banihal Tunnel stone arch overlay during dusk tunnel segments
    if (world.tunnelIntensity > 0.08f) {
        val tunnelAlpha = (world.tunnelIntensity * 0.62f).coerceIn(0f, 0.62f)
        drawRect(color = Color(0xFF0A0E17).copy(alpha = tunnelAlpha), size = Size(w, h))
        // Glowing overhead amber tunnel lamps sweeping back
        for (k in 0..3) {
            val zLamp = ((100f - (world.roadScroll * 18f + k * 25f) % 100f)).coerceIn(5f, 95f)
            val (_, ly, scale) = project(0f, zLamp)
            drawCircle(
                color = Color(0xFFFFD54F).copy(alpha = 0.65f * world.tunnelIntensity),
                radius = 5f + 16f * scale,
                center = Offset(w * 0.5f + shakeX, (ly - h * 0.34f * scale).coerceAtLeast(18f))
            )
        }
    }

    // 7. Player Headlight Beams
    val busCenterX = w * 0.5f + shakeX
    val busBaseY = h * 0.87f + shakeY
    if (world.headlightsOn) {
        val beamPath = Path().apply {
            moveTo(busCenterX - w * 0.09f, busBaseY - h * 0.06f)
            lineTo(busCenterX - w * 0.25f, horizonY + roadHeight * 0.15f)
            lineTo(busCenterX + w * 0.25f, horizonY + roadHeight * 0.15f)
            lineTo(busCenterX + w * 0.09f, busBaseY - h * 0.06f)
            close()
        }
        drawPath(
            path = beamPath,
            brush = Brush.verticalGradient(
                colors = listOf(Color.Transparent, Color(0x44FFF59D)),
                startY = horizonY + roadHeight * 0.15f,
                endY = busBaseY
            )
        )
    }

    // 8. Expanding Air Horn soundwave ring
    if (world.hornWaveSec > 0f) {
        val progress = 1f - (world.hornWaveSec / 0.75f)
        drawCircle(
            color = SaffronGold.copy(alpha = (1f - progress) * 0.7f),
            radius = w * (0.08f + progress * 0.38f),
            center = Offset(busCenterX, busBaseY - h * 0.09f),
            style = Stroke(width = 6f * (1f - progress) + 2f)
        )
    }

    // 9. Player J&K Coach (rear-3/4 chase perspective with steering lean!)
    val blinkSkip = world.invulnerableSec > 0f && (frameTick % 6 < 3)
    if (!blinkSkip) {
        drawPlayerCoachRear(
            cx = busCenterX,
            bottomY = busBaseY,
            busW = w * 0.27f.coerceAtMost(0.29f),
            busH = h * 0.175f,
            leanDegrees = world.steerVisual * 6.5f,
            livery = playerLivery,
            braking = world.speedKmh < 12f || world.shakeSec > 0.1f,
            bumpY = sin(world.roadScroll * 2.1f) * 2.2f
        )
    }

    // 10. Zojila Pass Snowflakes
    if (world.route.environment == RouteEnvironment.ZOJILA_SNOW) {
        for (flake in world.snowflakes) {
            drawCircle(
                color = Color.White.copy(alpha = 0.85f),
                radius = flake.size,
                center = Offset(flake.x * w, flake.y * h)
            )
        }
    }
}

private fun DrawScope.drawPineTree(
    cx: Float,
    baseY: Float,
    width: Float,
    height: Float,
    snowy: Boolean
) {
    // Trunk
    drawRect(
        color = Color(0xFF4E342E),
        topLeft = Offset(cx - width * 0.09f, baseY - height * 0.22f),
        size = Size(width * 0.18f, height * 0.22f)
    )
    // Layered triangular foliage
    val leafColor = if (snowy) Color(0xFF2F5E5B) else Color(0xFF1B4332)
    val tiers = 3
    for (t in 0 until tiers) {
        val tierBottom = baseY - height * (0.18f + t * 0.24f)
        val tierTop = tierBottom - height * 0.36f
        val tierHalfW = width * (0.58f - t * 0.12f)
        val path = Path().apply {
            moveTo(cx, tierTop)
            lineTo(cx + tierHalfW, tierBottom)
            lineTo(cx - tierHalfW, tierBottom)
            close()
        }
        drawPath(path, color = leafColor)
        if (snowy) {
            val snowCap = Path().apply {
                moveTo(cx, tierTop)
                lineTo(cx + tierHalfW * 0.55f, tierTop + (tierBottom - tierTop) * 0.45f)
                lineTo(cx - tierHalfW * 0.55f, tierTop + (tierBottom - tierTop) * 0.45f)
                close()
            }
            drawPath(snowCap, color = Color.White.copy(alpha = 0.88f))
        }
    }
}

private fun DrawScope.drawHighwayCoin(
    coin: CoinEntity,
    frameTick: Int,
    project: (Float, Float) -> Triple<Float, Float, Float>
) {
    val (x, y, scale) = project(coin.laneX, coin.z)
    val radius = (6f + 22f * scale)
    val spinWidth = (radius * (0.45f + 0.55f * kotlin.math.abs(sin((frameTick + coin.id) * 0.14f))))
    val bob = sin((frameTick + coin.id * 3) * 0.16f) * 6f * scale

    drawOval(
        color = SaffronGold,
        topLeft = Offset(x - spinWidth, y - radius * 1.4f + bob),
        size = Size(spinWidth * 2f, radius * 2f)
    )
    drawOval(
        color = Color(0xFFFFF59D),
        topLeft = Offset(x - spinWidth * 0.55f, y - radius * 1.05f + bob),
        size = Size(spinWidth * 1.1f, radius * 1.3f)
    )
}

private fun DrawScope.drawTrafficVehicle(
    veh: TrafficEntity,
    nightMode: Boolean,
    project: (Float, Float) -> Triple<Float, Float, Float>
) {
    val (cx, bottomY, scale) = project(veh.laneX, veh.z)
    val vw = when (veh.kind) {
        TrafficKind.CARGO_TRUCK -> (26f + 132f * scale)
        TrafficKind.MOUNTAIN_SUV -> (24f + 112f * scale)
        TrafficKind.HILL_TAXI -> (22f + 98f * scale)
    }
    val vh = when (veh.kind) {
        TrafficKind.CARGO_TRUCK -> vw * 0.92f
        TrafficKind.MOUNTAIN_SUV -> vw * 0.66f
        TrafficKind.HILL_TAXI -> vw * 0.54f
    }

    val left = cx - vw * 0.5f
    val top = bottomY - vh

    // Ground shadow
    drawOval(
        color = Color.Black.copy(alpha = 0.42f),
        topLeft = Offset(left - vw * 0.06f, bottomY - vh * 0.1f),
        size = Size(vw * 1.12f, vh * 0.18f)
    )
    // Tires
    drawRoundRect(
        color = Color(0xFF14181D),
        topLeft = Offset(left + vw * 0.06f, bottomY - vh * 0.18f),
        size = Size(vw * 0.18f, vh * 0.22f),
        cornerRadius = CornerRadius(4f, 4f)
    )
    drawRoundRect(
        color = Color(0xFF14181D),
        topLeft = Offset(left + vw * 0.76f, bottomY - vh * 0.18f),
        size = Size(vw * 0.18f, vh * 0.22f),
        cornerRadius = CornerRadius(4f, 4f)
    )
    // Vehicle body
    drawRoundRect(
        color = Color(veh.bodyColorHex),
        topLeft = Offset(left, top),
        size = Size(vw, vh * 0.88f),
        cornerRadius = CornerRadius(10f * scale, 10f * scale)
    )
    // Rear window / truck tarp stripe
    if (veh.kind == TrafficKind.CARGO_TRUCK) {
        drawRect(
            color = SaffronGold,
            topLeft = Offset(left + vw * 0.08f, top + vh * 0.58f),
            size = Size(vw * 0.84f, vh * 0.12f)
        )
        drawRect(
            color = Color.Black.copy(alpha = 0.22f),
            topLeft = Offset(left + vw * 0.08f, top + vh * 0.12f),
            size = Size(vw * 0.84f, vh * 0.40f)
        )
    } else {
        drawRoundRect(
            color = Color(0xFF102030),
            topLeft = Offset(left + vw * 0.13f, top + vh * 0.14f),
            size = Size(vw * 0.74f, vh * 0.30f),
            cornerRadius = CornerRadius(6f * scale, 6f * scale)
        )
    }
    // Tail lights
    val tailAlpha = if (nightMode) 1f else 0.88f
    drawRoundRect(
        color = Color(0xFFFF1744).copy(alpha = tailAlpha),
        topLeft = Offset(left + vw * 0.07f, bottomY - vh * 0.34f),
        size = Size(vw * 0.16f, vh * 0.12f),
        cornerRadius = CornerRadius(3f, 3f)
    )
    drawRoundRect(
        color = Color(0xFFFF1744).copy(alpha = tailAlpha),
        topLeft = Offset(left + vw * 0.77f, bottomY - vh * 0.34f),
        size = Size(vw * 0.16f, vh * 0.12f),
        cornerRadius = CornerRadius(3f, 3f)
    )
}

private fun DrawScope.drawPlayerCoachRear(
    cx: Float,
    bottomY: Float,
    busW: Float,
    busH: Float,
    leanDegrees: Float,
    livery: BusLivery,
    braking: Boolean,
    bumpY: Float
) {
    // Contact shadow stays planted on road
    drawOval(
        color = Color.Black.copy(alpha = 0.52f),
        topLeft = Offset(cx - busW * 0.58f, bottomY - busH * 0.08f),
        size = Size(busW * 1.16f, busH * 0.16f)
    )

    rotate(degrees = leanDegrees, pivot = Offset(cx, bottomY)) {
        val left = cx - busW * 0.5f
        val top = bottomY - busH + bumpY

        // Heavy twin rear wheels
        drawRoundRect(
            color = Color(0xFF14181D),
            topLeft = Offset(left + busW * 0.05f, bottomY - busH * 0.17f + bumpY),
            size = Size(busW * 0.18f, busH * 0.20f),
            cornerRadius = CornerRadius(8f, 8f)
        )
        drawRoundRect(
            color = Color(0xFF14181D),
            topLeft = Offset(left + busW * 0.77f, bottomY - busH * 0.17f + bumpY),
            size = Size(busW * 0.18f, busH * 0.20f),
            cornerRadius = CornerRadius(8f, 8f)
        )

        // Coach rear shell
        drawRoundRect(
            brush = Brush.verticalGradient(
                listOf(livery.roof, livery.primary, livery.primary.copy(alpha = 0.9f)),
                startY = top,
                endY = bottomY + bumpY
            ),
            topLeft = Offset(left, top),
            size = Size(busW, busH * 0.92f),
            cornerRadius = CornerRadius(22f, 22f)
        )
        drawRoundRect(
            color = Color.White.copy(alpha = 0.35f),
            topLeft = Offset(left, top),
            size = Size(busW, busH * 0.92f),
            cornerRadius = CornerRadius(22f, 22f),
            style = Stroke(width = 3f)
        )

        // Roof AC unit
        drawRoundRect(
            color = livery.accent.copy(alpha = 0.9f),
            topLeft = Offset(cx - busW * 0.26f, top - busH * 0.06f),
            size = Size(busW * 0.52f, busH * 0.09f),
            cornerRadius = CornerRadius(10f, 10f)
        )

        // Rear panoramic tinted glass
        drawRoundRect(
            brush = Brush.verticalGradient(
                listOf(Color(0xFF0E1D2F), Color(0xFF284B6E)),
                startY = top + busH * 0.12f,
                endY = top + busH * 0.44f
            ),
            topLeft = Offset(left + busW * 0.10f, top + busH * 0.12f),
            size = Size(busW * 0.80f, busH * 0.30f),
            cornerRadius = CornerRadius(12f, 12f)
        )

        // LED Route Glow Bar
        drawRoundRect(
            color = SaffronGold,
            topLeft = Offset(cx - busW * 0.24f, top + busH * 0.16f),
            size = Size(busW * 0.48f, busH * 0.055f),
            cornerRadius = CornerRadius(4f, 4f)
        )

        // Signature diagonal livery stripe
        drawRect(
            color = livery.secondary,
            topLeft = Offset(left + busW * 0.02f, top + busH * 0.52f),
            size = Size(busW * 0.96f, busH * 0.11f)
        )
        drawRect(
            color = livery.accent,
            topLeft = Offset(left + busW * 0.02f, top + busH * 0.63f),
            size = Size(busW * 0.96f, busH * 0.03f)
        )

        // Rear engine vent grille + bumper
        drawRoundRect(
            color = Color(0xFF1A202C),
            topLeft = Offset(cx - busW * 0.30f, top + busH * 0.72f),
            size = Size(busW * 0.60f, busH * 0.12f),
            cornerRadius = CornerRadius(6f, 6f)
        )
        // Yellow J&K license plate
        drawRoundRect(
            color = SaffronGold,
            topLeft = Offset(cx - busW * 0.14f, top + busH * 0.75f),
            size = Size(busW * 0.28f, busH * 0.07f),
            cornerRadius = CornerRadius(3f, 3f)
        )

        // Bright rear brake light clusters
        val tailColor = if (braking) Color(0xFFFF1744) else Color(0xFFC62828)
        if (braking) {
            drawCircle(
                color = Color(0x88FF1744),
                radius = busW * 0.12f,
                center = Offset(left + busW * 0.11f, top + busH * 0.74f)
            )
            drawCircle(
                color = Color(0x88FF1744),
                radius = busW * 0.12f,
                center = Offset(left + busW * 0.89f, top + busH * 0.74f)
            )
        }
        drawRoundRect(
            color = tailColor,
            topLeft = Offset(left + busW * 0.05f, top + busH * 0.69f),
            size = Size(busW * 0.14f, busH * 0.10f),
            cornerRadius = CornerRadius(5f, 5f)
        )
        drawRoundRect(
            color = tailColor,
            topLeft = Offset(left + busW * 0.81f, top + busH * 0.69f),
            size = Size(busW * 0.14f, busH * 0.10f),
            cornerRadius = CornerRadius(5f, 5f)
        )
    }
}
