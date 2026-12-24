package com.example.ui.screens

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.CardGiftcard
import androidx.compose.material.icons.filled.DirectionsBus
import androidx.compose.material.icons.filled.Landscape
import androidx.compose.material.icons.filled.Map
import androidx.compose.material.icons.filled.MonetizationOn
import androidx.compose.material.icons.filled.Savings
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.VolumeOff
import androidx.compose.material.icons.filled.VolumeUp
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.R
import com.example.data.ActiveModal
import com.example.data.GameUiState
import com.example.data.RouteMode
import com.example.data.SteeringMode
import com.example.ui.components.BusShowcaseCanvas
import com.example.ui.components.CoinPill
import com.example.ui.components.GameModalDialog
import com.example.ui.components.StartCtaButton
import com.example.ui.components.StatBadgePill
import com.example.ui.components.ToastBanner
import com.example.ui.components.TopTagBadge
import com.example.ui.theme.AlpineNavy
import com.example.ui.theme.CrimsonBadge
import com.example.ui.theme.EmeraldCoinPlus
import com.example.ui.theme.HighwayBlue
import com.example.ui.theme.HighwayBlueDeep
import com.example.ui.theme.MidnightAbyss
import com.example.ui.theme.SaffronGold
import com.example.ui.theme.SkyBorderBlue
import com.example.ui.theme.SnowPeakWhite
import com.example.ui.theme.SteelTwilight

@Composable
fun MainMenuScreen(
    uiState: GameUiState,
    onStartClick: () -> Unit,
    onGarageClick: () -> Unit,
    onModesClick: () -> Unit,
    onOpenModal: (ActiveModal) -> Unit
) {
    val infinite = rememberInfiniteTransition(label = "menu_bus_idle")
    val hoverY by infinite.animateFloat(
        initialValue = -3f,
        targetValue = 3f,
        animationSpec = infiniteRepeatable(
            animation = tween(1600, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "hover"
    )
    val wheelPhase by infinite.animateFloat(
        initialValue = 0f,
        targetValue = (Math.PI * 2).toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(4200, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "wheel"
    )

    val previewPainter = if (LocalInspectionMode.current) {
        painterResource(R.drawable.img_jk_garage_backdrop)
    } else {
        null
    }

    Box(modifier = Modifier.fillMaxSize()) {
        // Floodlit mountain garage backdrop
        AsyncImage(
            model = R.drawable.img_jk_garage_backdrop,
            contentDescription = stringResource(R.string.cd_garage_bg),
            placeholder = previewPainter,
            error = previewPainter,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize()
        )
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        0.0f to AlpineNavy.copy(alpha = 0.72f),
                        0.45f to Color.Black.copy(alpha = 0.25f),
                        1.0f to MidnightAbyss.copy(alpha = 0.88f)
                    )
                )
        )

        BoxWithConstraints(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .padding(horizontal = 16.dp, vertical = 12.dp)
        ) {
            val isWide = maxWidth >= 600.dp

            Column(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                // Top HUD Header
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    TopTagBadge(text = "J&K NH44 • SIM")
                    CoinPill(
                        coins = uiState.coins,
                        onAddClick = { onOpenModal(ActiveModal.COIN_BONUS) }
                    )
                }

                if (isWide) {
                    // Tablet / Landscape layout mirrors the original HTML 3-column menu-center
                    Row(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth()
                            .padding(vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        // Left column: quick square tiles + stats
                        Column(
                            modifier = Modifier.width(170.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            MenuStatsCard(uiState)
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                MenuSquareButton(
                                    icon = Icons.Default.Build,
                                    label = stringResource(R.string.btn_garage),
                                    onClick = onGarageClick,
                                    modifier = Modifier
                                        .weight(1f)
                                        .testTag("menu_garage_button")
                                )
                                MenuSquareButton(
                                    icon = Icons.Default.Map,
                                    label = stringResource(R.string.btn_modes),
                                    onClick = onModesClick,
                                    modifier = Modifier
                                        .weight(1f)
                                        .testTag("menu_modes_button")
                                )
                            }
                            MenuSquareButton(
                                icon = Icons.Default.Settings,
                                label = stringResource(R.string.btn_settings),
                                onClick = { onOpenModal(ActiveModal.SETTINGS) },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("menu_settings_button")
                            )
                        }

                        // Center bus showcase
                        MenuBusShowcase(
                            uiState = uiState,
                            hoverY = hoverY,
                            wheelPhase = wheelPhase,
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxHeight()
                        )

                        // Right column: Piggy bank + big green START CTA
                        Column(
                            modifier = Modifier.width(184.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp),
                            horizontalAlignment = Alignment.End
                        ) {
                            PiggyBankCard(
                                current = uiState.piggyBankCoins,
                                capacity = uiState.piggyBankCapacity,
                                onClick = { onOpenModal(ActiveModal.PIGGY_BANK) },
                                modifier = Modifier.fillMaxWidth()
                            )
                            StartCtaButton(
                                text = stringResource(R.string.btn_start),
                                onClick = onStartClick,
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                    }
                } else {
                    // Compact Portrait layout
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth()
                            .padding(vertical = 8.dp),
                        verticalArrangement = Arrangement.SpaceBetween,
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(
                                text = "J&K HIGHWAY",
                                style = MaterialTheme.typography.displayLarge.copy(
                                    fontStyle = FontStyle.Italic,
                                    fontSize = 40.sp
                                ),
                                color = SnowPeakWhite
                            )
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                StatBadgePill(
                                    label = "TRIPS",
                                    value = uiState.tripsCompleted.toString()
                                )
                                StatBadgePill(
                                    label = "BEST",
                                    value = "%.1f KM".format(uiState.bestDistanceKm)
                                )
                            }
                        }

                        MenuBusShowcase(
                            uiState = uiState,
                            hoverY = hoverY,
                            wheelPhase = wheelPhase,
                            modifier = Modifier
                                .fillMaxWidth()
                                .weight(1f)
                                .padding(vertical = 4.dp)
                        )

                        // Quick action tiles row
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            MenuSquareButton(
                                icon = Icons.Default.Build,
                                label = stringResource(R.string.btn_garage),
                                onClick = onGarageClick,
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("menu_garage_button")
                            )
                            MenuSquareButton(
                                icon = Icons.Default.Map,
                                label = stringResource(R.string.btn_modes),
                                onClick = onModesClick,
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("menu_modes_button")
                            )
                            MenuSquareButton(
                                icon = Icons.Default.Savings,
                                label = "BANK ${uiState.piggyBankCoins}",
                                onClick = { onOpenModal(ActiveModal.PIGGY_BANK) },
                                accent = CrimsonBadge,
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("menu_piggy_button")
                            )
                            MenuSquareButton(
                                icon = Icons.Default.Settings,
                                label = stringResource(R.string.btn_settings),
                                onClick = { onOpenModal(ActiveModal.SETTINGS) },
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("menu_settings_button")
                            )
                        }

                        Spacer(modifier = Modifier.height(12.dp))

                        StartCtaButton(
                            text = "${stringResource(R.string.btn_start)} • ${uiState.selectedRoute.title}",
                            onClick = onStartClick,
                            fontSize = 20,
                            modifier = Modifier
                                .fillMaxWidth()
                                .widthIn(max = 420.dp)
                        )
                    }
                }
            }

            // Toast notification if present
            uiState.statusToast?.let { toast ->
                ToastBanner(
                    message = toast,
                    modifier = Modifier
                        .align(Alignment.TopCenter)
                        .padding(top = 56.dp)
                )
            }
        }
    }
}

@Composable
private fun MenuBusShowcase(
    uiState: GameUiState,
    hoverY: Float,
    wheelPhase: Float,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Box(
            modifier = Modifier
                .clip(RoundedCornerShape(8.dp))
                .background(Color(0xD90E131B))
                .border(1.5.dp, SaffronGold.copy(alpha = 0.7f), RoundedCornerShape(8.dp))
                .padding(horizontal = 16.dp, vertical = 5.dp)
        ) {
            Text(
                text = uiState.selectedBus.name,
                style = MaterialTheme.typography.titleLarge.copy(letterSpacing = 1.5.sp),
                color = SaffronGold,
                maxLines = 1
            )
        }
        Spacer(modifier = Modifier.height(2.dp))
        Text(
            text = "ROUTE: ${uiState.selectedRoute.destinationLabel()}",
            style = MaterialTheme.typography.labelSmall,
            color = Color.White.copy(alpha = 0.85f)
        )
        BusShowcaseCanvas(
            livery = uiState.selectedBus.livery,
            wheelPhase = wheelPhase,
            headlightsOn = true,
            modifier = Modifier
                .fillMaxWidth()
                .height(190.dp)
                .offset(y = hoverY.dp)
        )
    }
}

private fun RouteMode.destinationLabel(): String = when {
    targetKm <= 0f -> "$title (ENDLESS)"
    else -> "$title • ${targetKm.toInt()} KM"
}

@Composable
private fun MenuStatsCard(uiState: GameUiState) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(10.dp))
            .background(CrimsonBadge.copy(alpha = 0.92f))
            .border(2.dp, Color.White, RoundedCornerShape(10.dp))
            .padding(10.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = "HIGHWAY PASS",
            style = MaterialTheme.typography.labelLarge,
            color = Color.White
        )
        Text(
            text = "TRIPS: ${uiState.tripsCompleted}  •  %.1f KM".format(uiState.bestDistanceKm),
            style = MaterialTheme.typography.labelSmall,
            color = SaffronGold
        )
    }
}

@Composable
private fun PiggyBankCard(
    current: Int,
    capacity: Int,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val fill = (current.toFloat() / capacity.toFloat()).coerceIn(0f, 1f)
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .background(HighwayBlueDeep)
            .border(2.dp, Color.White, RoundedCornerShape(12.dp))
            .clickable(onClick = onClick)
            .padding(10.dp)
            .testTag("piggy_bank_card"),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Icon(
                imageVector = Icons.Default.Savings,
                contentDescription = null,
                tint = SaffronGold,
                modifier = Modifier.size(20.dp)
            )
            Text(
                text = stringResource(R.string.btn_piggy_bank),
                style = MaterialTheme.typography.labelLarge,
                color = Color.White
            )
        }
        Text(
            text = "$current / $capacity",
            style = MaterialTheme.typography.titleMedium,
            color = SaffronGold
        )
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(8.dp)
                .clip(RoundedCornerShape(4.dp))
                .background(Color.Black.copy(alpha = 0.4f))
        ) {
            Box(
                modifier = Modifier
                    .fillMaxHeight()
                    .fillMaxWidth(fill)
                    .background(EmeraldCoinPlus)
            )
        }
    }
}

@Composable
private fun MenuSquareButton(
    icon: ImageVector,
    label: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    accent: Color = HighwayBlue
) {
    Column(
        modifier = modifier
            .minimumInteractiveComponentSize()
            .clip(RoundedCornerShape(10.dp))
            .background(accent.copy(alpha = 0.92f))
            .border(2.dp, SkyBorderBlue, RoundedCornerShape(10.dp))
            .clickable(onClick = onClick)
            .padding(vertical = 10.dp, horizontal = 4.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = Color.White,
            modifier = Modifier.size(22.dp)
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = Color.White,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            textAlign = TextAlign.Center
        )
    }
}

@Composable
fun ModesScreen(
    uiState: GameUiState,
    onBack: () -> Unit,
    onSelectRoute: (String) -> Unit,
    onOpenBonus: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.linearGradient(
                    listOf(Color(0xFF162436), AlpineNavy, Color(0xFF1D2D44))
                )
            )
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .padding(horizontal = 16.dp, vertical = 12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                TopTagBadge(
                    text = "HIGHWAY ROUTES",
                    showBackArrow = true,
                    onClick = onBack
                )
                CoinPill(coins = uiState.coins, onAddClick = onOpenBonus)
            }

            Spacer(modifier = Modifier.height(14.dp))

            BoxWithConstraints(modifier = Modifier.weight(1f)) {
                val isWide = maxWidth >= 600.dp
                if (isWide) {
                    Column(
                        modifier = Modifier.fillMaxSize(),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            modifier = Modifier.weight(1.15f),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            ModeCard(
                                route = uiState.routes[0],
                                selected = uiState.selectedRouteId == uiState.routes[0].id,
                                onClick = { onSelectRoute(uiState.routes[0].id) },
                                modifier = Modifier
                                    .weight(1f)
                                    .fillMaxHeight()
                            )
                            ModeCard(
                                route = uiState.routes[1],
                                selected = uiState.selectedRouteId == uiState.routes[1].id,
                                onClick = { onSelectRoute(uiState.routes[1].id) },
                                modifier = Modifier
                                    .weight(1f)
                                    .fillMaxHeight()
                            )
                        }
                        Row(
                            modifier = Modifier.weight(0.85f),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            ModeCard(
                                route = uiState.routes[2],
                                selected = uiState.selectedRouteId == uiState.routes[2].id,
                                onClick = { onSelectRoute(uiState.routes[2].id) },
                                modifier = Modifier
                                    .weight(1f)
                                    .fillMaxHeight()
                            )
                            ModeCard(
                                route = uiState.routes[3],
                                selected = uiState.selectedRouteId == uiState.routes[3].id,
                                onClick = { onSelectRoute(uiState.routes[3].id) },
                                modifier = Modifier
                                    .weight(1f)
                                    .fillMaxHeight()
                            )
                        }
                    }
                } else {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .verticalScroll(rememberScrollState()),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        uiState.routes.forEach { route ->
                            ModeCard(
                                route = route,
                                selected = uiState.selectedRouteId == route.id,
                                onClick = { onSelectRoute(route.id) },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(if (route.imageRes != null) 148.dp else 118.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ModeCard(
    route: RouteMode,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val borderColor = if (selected) SaffronGold else Color.White.copy(alpha = 0.32f)
    val previewPainter = if (LocalInspectionMode.current && route.imageRes != null) {
        painterResource(route.imageRes)
    } else {
        null
    }

    Box(
        modifier = modifier
            .clip(RoundedCornerShape(14.dp))
            .background(
                Brush.linearGradient(
                    listOf(route.cardGradientStart, route.cardGradientEnd)
                )
            )
            .border(if (selected) 3.dp else 1.5.dp, borderColor, RoundedCornerShape(14.dp))
            .clickable(onClick = onClick)
            .testTag("mode_card_${route.id}")
    ) {
        if (route.imageRes != null) {
            AsyncImage(
                model = route.imageRes,
                contentDescription = route.title,
                placeholder = previewPainter,
                error = previewPainter,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            0.0f to Color.Black.copy(alpha = 0.25f),
                            0.55f to Color.Black.copy(alpha = 0.48f),
                            1.0f to Color.Black.copy(alpha = 0.86f)
                        )
                    )
            )
        } else {
            Icon(
                imageVector = if (route.id == "banihal_tunnel") Icons.Default.DirectionsBus else Icons.Default.Landscape,
                contentDescription = null,
                tint = Color.White.copy(alpha = 0.14f),
                modifier = Modifier
                    .size(120.dp)
                    .align(Alignment.BottomEnd)
                    .offset(x = 16.dp, y = 16.dp)
            )
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(14.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(4.dp))
                        .background(CrimsonBadge)
                        .padding(horizontal = 8.dp, vertical = 3.dp)
                ) {
                    Text(
                        text = route.badge,
                        style = MaterialTheme.typography.labelSmall,
                        color = Color.White
                    )
                }
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(6.dp))
                        .background(Color.Black.copy(alpha = 0.65f))
                        .border(1.dp, SaffronGold.copy(alpha = 0.7f), RoundedCornerShape(6.dp))
                        .padding(horizontal = 8.dp, vertical = 3.dp)
                ) {
                    Text(
                        text = "${route.coinMultiplier}x COINS",
                        style = MaterialTheme.typography.labelSmall,
                        color = SaffronGold
                    )
                }
            }

            Column {
                Text(
                    text = route.title,
                    style = MaterialTheme.typography.headlineLarge.copy(fontStyle = FontStyle.Italic),
                    color = SnowPeakWhite
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = route.subtitle,
                        style = MaterialTheme.typography.bodyMedium,
                        color = Color.White.copy(alpha = 0.85f)
                    )
                    Text(
                        text = if (route.targetKm > 0f) "${route.targetKm.toInt()} KM" else "ENDLESS",
                        style = MaterialTheme.typography.labelLarge,
                        color = EmeraldCoinPlus
                    )
                }
            }
        }
    }
}

@Composable
fun GameModalsHost(
    uiState: GameUiState,
    onClose: () -> Unit,
    onClaimPiggy: () -> Unit,
    onClaimBonus: (Int) -> Unit,
    onToggleSound: () -> Unit,
    onToggleHaptics: () -> Unit,
    onSetSteeringMode: (SteeringMode) -> Unit
) {
    when (uiState.activeModal) {
        ActiveModal.PIGGY_BANK -> {
            GameModalDialog(
                title = "HIGHWAY PIGGY BANK",
                badgeColor = HighwayBlueDeep,
                onDismiss = onClose
            ) {
                Icon(
                    imageVector = Icons.Default.Savings,
                    contentDescription = null,
                    tint = SaffronGold,
                    modifier = Modifier.size(54.dp)
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "%,d / %,d COINS".format(uiState.piggyBankCoins, uiState.piggyBankCapacity),
                    style = MaterialTheme.typography.headlineMedium,
                    color = SaffronGold
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = "Every kilometer driven across J&K highways fills your coach savings vault.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = Color.White.copy(alpha = 0.8f),
                    textAlign = TextAlign.Center
                )
                Spacer(modifier = Modifier.height(16.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    Button(
                        onClick = onClose,
                        colors = ButtonDefaults.buttonColors(containerColor = SteelTwilight),
                        modifier = Modifier.weight(1f)
                    ) {
                        Text("CLOSE", style = MaterialTheme.typography.labelLarge, color = Color.White)
                    }
                    Button(
                        onClick = onClaimPiggy,
                        enabled = uiState.piggyBankCoins > 0,
                        colors = ButtonDefaults.buttonColors(containerColor = EmeraldCoinPlus),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("claim_piggy_button")
                    ) {
                        Text("CLAIM", style = MaterialTheme.typography.labelLarge, color = MidnightAbyss)
                    }
                }
            }
        }

        ActiveModal.COIN_BONUS -> {
            GameModalDialog(
                title = "DEPOT BONUS",
                badgeColor = CrimsonBadge,
                onDismiss = onClose
            ) {
                Icon(
                    imageVector = Icons.Default.CardGiftcard,
                    contentDescription = null,
                    tint = SaffronGold,
                    modifier = Modifier.size(52.dp)
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "Claim fuel & toll allowance for your next mountain trip!",
                    style = MaterialTheme.typography.bodyMedium,
                    color = Color.White.copy(alpha = 0.85f),
                    textAlign = TextAlign.Center
                )
                Spacer(modifier = Modifier.height(14.dp))
                Button(
                    onClick = { onClaimBonus(300) },
                    colors = ButtonDefaults.buttonColors(containerColor = SaffronGold),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp)
                        .testTag("claim_bonus_button")
                ) {
                    Icon(
                        imageVector = Icons.Default.MonetizationOn,
                        contentDescription = null,
                        tint = MidnightAbyss
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "COLLECT +300 COINS",
                        style = MaterialTheme.typography.labelLarge,
                        color = MidnightAbyss
                    )
                }
            }
        }

        ActiveModal.SETTINGS -> {
            GameModalDialog(
                title = "DRIVER SETTINGS",
                badgeColor = HighwayBlue,
                onDismiss = onClose
            ) {
                SettingToggleRow(
                    icon = if (uiState.soundEnabled) Icons.Default.VolumeUp else Icons.Default.VolumeOff,
                    title = "Sound & Air Horn",
                    checked = uiState.soundEnabled,
                    onCheckedChange = { onToggleSound() }
                )
                Spacer(modifier = Modifier.height(8.dp))
                SettingToggleRow(
                    icon = Icons.Default.DirectionsBus,
                    title = "Vibration Feedback",
                    checked = uiState.hapticsEnabled,
                    onCheckedChange = { onToggleHaptics() }
                )
                Spacer(modifier = Modifier.height(12.dp))
                Text(
                    text = "STEERING STYLE",
                    style = MaterialTheme.typography.labelMedium,
                    color = SaffronGold,
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(6.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    SteeringMode.entries.forEach { mode ->
                        val active = uiState.steeringMode == mode
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .minimumInteractiveComponentSize()
                                .clip(RoundedCornerShape(8.dp))
                                .background(if (active) HighwayBlue else Color.White.copy(alpha = 0.08f))
                                .border(
                                    width = 1.5.dp,
                                    color = if (active) SaffronGold else Color.White.copy(alpha = 0.25f),
                                    shape = RoundedCornerShape(8.dp)
                                )
                                .clickable { onSetSteeringMode(mode) }
                                .padding(vertical = 10.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = mode.name,
                                style = MaterialTheme.typography.labelLarge,
                                color = Color.White
                            )
                        }
                    }
                }
                Spacer(modifier = Modifier.height(16.dp))
                Button(
                    onClick = onClose,
                    colors = ButtonDefaults.buttonColors(containerColor = EmeraldCoinPlus),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("DONE", style = MaterialTheme.typography.labelLarge, color = MidnightAbyss)
                }
            }
        }

        ActiveModal.NONE -> Unit
    }
}

@Composable
private fun SettingToggleRow(
    icon: ImageVector,
    title: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(10.dp))
            .background(Color.White.copy(alpha = 0.06f))
            .padding(horizontal = 12.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Icon(icon, contentDescription = null, tint = SaffronGold, modifier = Modifier.size(20.dp))
            Text(title, style = MaterialTheme.typography.bodyLarge, color = SnowPeakWhite)
        }
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(
                checkedThumbColor = MidnightAbyss,
                checkedTrackColor = EmeraldCoinPlus
            )
        )
    }
}
