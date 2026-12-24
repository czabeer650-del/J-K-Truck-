package com.example.ui.screens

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
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.MonetizationOn
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.R
import com.example.data.GameUiState
import com.example.game.UpgradeType
import com.example.ui.components.BusShowcaseCanvas
import com.example.ui.components.CoinPill
import com.example.ui.components.SpecMeterRow
import com.example.ui.components.ToastBanner
import com.example.ui.components.TopTagBadge
import com.example.ui.theme.AlpineNavy
import com.example.ui.theme.CardGlassDark
import com.example.ui.theme.CrimsonBadge
import com.example.ui.theme.EmeraldCoinPlus
import com.example.ui.theme.HighwayBlue
import com.example.ui.theme.MidnightAbyss
import com.example.ui.theme.SaffronGold
import com.example.ui.theme.SkyBorderBlue
import com.example.ui.theme.SnowPeakWhite

@Composable
fun GarageScreen(
    uiState: GameUiState,
    upgradeCostProvider: (Int) -> Int,
    onBack: () -> Unit,
    onOpenBonus: () -> Unit,
    onCycleBus: (Int) -> Unit,
    onSelectOrBuy: () -> Unit,
    onUpgrade: (UpgradeType) -> Unit
) {
    val bus = uiState.previewBus
    val unlocked = bus.id in uiState.unlockedBusIds
    val equipped = bus.id == uiState.selectedBusId
    val upgrades = uiState.upgradesFor(bus.id)

    val previewPainter = if (LocalInspectionMode.current) {
        painterResource(R.drawable.img_jk_garage_backdrop)
    } else {
        null
    }

    Box(modifier = Modifier.fillMaxSize()) {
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
                        0.0f to AlpineNavy.copy(alpha = 0.78f),
                        0.5f to Color.Black.copy(alpha = 0.28f),
                        1.0f to MidnightAbyss.copy(alpha = 0.94f)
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
                // Header
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    TopTagBadge(
                        text = "COACH GARAGE",
                        showBackArrow = true,
                        onClick = onBack
                    )
                    CoinPill(coins = uiState.coins, onAddClick = onOpenBonus)
                }

                if (isWide) {
                    Row(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth()
                            .padding(vertical = 8.dp),
                        horizontalArrangement = Arrangement.spacedBy(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        SpecsPanel(
                            busName = bus.name,
                            origin = bus.originLabel,
                            destinationSign = bus.destinationSign,
                            speedBase = (bus.baseTopSpeedKmh / 195f).coerceIn(0f, 1f),
                            speedBonus = (upgrades.engineBonusKmh() / 195f),
                            brakingBase = bus.baseBraking,
                            brakingBonus = upgrades.brakingBonus(),
                            handlingBase = bus.baseHandling,
                            handlingBonus = upgrades.handlingBonus(),
                            climbBase = bus.baseClimb,
                            armor = bus.maxArmor,
                            modifier = Modifier.width(260.dp)
                        )
                        GarageStage(
                            uiState = uiState,
                            unlocked = unlocked,
                            onCycleBus = onCycleBus,
                            modifier = Modifier.weight(1f)
                        )
                    }
                } else {
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth()
                            .padding(vertical = 8.dp),
                        verticalArrangement = Arrangement.SpaceBetween
                    ) {
                        SpecsPanel(
                            busName = bus.name,
                            origin = bus.originLabel,
                            destinationSign = bus.destinationSign,
                            speedBase = (bus.baseTopSpeedKmh / 195f).coerceIn(0f, 1f),
                            speedBonus = (upgrades.engineBonusKmh() / 195f),
                            brakingBase = bus.baseBraking,
                            brakingBonus = upgrades.brakingBonus(),
                            handlingBase = bus.baseHandling,
                            handlingBonus = upgrades.handlingBonus(),
                            climbBase = bus.baseClimb,
                            armor = bus.maxArmor,
                            modifier = Modifier.fillMaxWidth()
                        )
                        GarageStage(
                            uiState = uiState,
                            unlocked = unlocked,
                            onCycleBus = onCycleBus,
                            modifier = Modifier
                                .fillMaxWidth()
                                .weight(1f)
                        )
                    }
                }

                // Bottom Upgrade + Equip/Unlock bar
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        UpgradeChip(
                            label = "ENGINE",
                            level = upgrades.engine,
                            cost = upgradeCostProvider(upgrades.engine),
                            enabled = unlocked && upgrades.engine < 3,
                            onClick = { onUpgrade(UpgradeType.ENGINE) },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("upgrade_engine_button")
                        )
                        UpgradeChip(
                            label = "BRAKES",
                            level = upgrades.brakes,
                            cost = upgradeCostProvider(upgrades.brakes),
                            enabled = unlocked && upgrades.brakes < 3,
                            onClick = { onUpgrade(UpgradeType.BRAKES) },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("upgrade_brakes_button")
                        )
                        UpgradeChip(
                            label = "GRIP",
                            level = upgrades.handling,
                            cost = upgradeCostProvider(upgrades.handling),
                            enabled = unlocked && upgrades.handling < 3,
                            onClick = { onUpgrade(UpgradeType.HANDLING) },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("upgrade_handling_button")
                        )
                    }

                    // Primary garage action button
                    val btnColor = when {
                        equipped -> EmeraldCoinPlus
                        unlocked -> HighwayBlue
                        else -> SaffronGold
                    }
                    val btnTextColor = if (unlocked && !equipped) Color.White else MidnightAbyss
                    val btnText = when {
                        equipped -> stringResource(R.string.btn_equipped)
                        unlocked -> stringResource(R.string.btn_select)
                        else -> "UNLOCK • %,d COINS".format(bus.price)
                    }
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(54.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(btnColor)
                            .border(2.dp, Color.White, RoundedCornerShape(12.dp))
                            .clickable(onClick = onSelectOrBuy)
                            .testTag("garage_primary_button"),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        Icon(
                            imageVector = when {
                                equipped -> Icons.Default.CheckCircle
                                unlocked -> Icons.Default.Build
                                else -> Icons.Default.MonetizationOn
                            },
                            contentDescription = null,
                            tint = btnTextColor,
                            modifier = Modifier.size(22.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = btnText,
                            style = MaterialTheme.typography.headlineMedium.copy(
                                fontStyle = FontStyle.Italic
                            ),
                            color = btnTextColor
                        )
                    }
                }
            }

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
private fun SpecsPanel(
    busName: String,
    origin: String,
    destinationSign: String,
    speedBase: Float,
    speedBonus: Float,
    brakingBase: Float,
    brakingBonus: Float,
    handlingBase: Float,
    handlingBonus: Float,
    climbBase: Float,
    armor: Int,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .clip(RoundedCornerShape(8.dp))
            .background(Color.Black.copy(alpha = 0.74f))
    ) {
        Box(
            modifier = Modifier
                .width(5.dp)
                .height(148.dp)
                .background(SaffronGold)
        )
        Column(
            modifier = Modifier
                .weight(1f)
                .padding(horizontal = 12.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = busName,
                    style = MaterialTheme.typography.titleLarge,
                    color = SaffronGold
                )
                Text(
                    text = "ARMOR $armor",
                    style = MaterialTheme.typography.labelSmall,
                    color = EmeraldCoinPlus
                )
            }
            Text(
                text = "$origin  •  SIGN: $destinationSign",
                style = MaterialTheme.typography.labelSmall,
                color = Color.White.copy(alpha = 0.72f)
            )
            Spacer(modifier = Modifier.height(2.dp))
            SpecMeterRow(label = "TOP SPEED", value = speedBase, bonusFraction = speedBonus)
            SpecMeterRow(label = "BRAKING", value = brakingBase, bonusFraction = brakingBonus)
            SpecMeterRow(label = "HANDLING", value = handlingBase, bonusFraction = handlingBonus)
            SpecMeterRow(label = "CLIMB", value = climbBase)
        }
    }
}

@Composable
private fun GarageStage(
    uiState: GameUiState,
    unlocked: Boolean,
    onCycleBus: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val bus = uiState.previewBus
    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        IconButton(
            onClick = { onCycleBus(-1) },
            modifier = Modifier
                .clip(CircleShape)
                .background(CardGlassDark)
                .border(1.5.dp, SkyBorderBlue, CircleShape)
                .testTag("garage_prev_bus")
        ) {
            Icon(
                imageVector = Icons.AutoMirrored.Filled.KeyboardArrowLeft,
                contentDescription = stringResource(R.string.cd_prev_bus),
                tint = Color.White,
                modifier = Modifier.size(30.dp)
            )
        }

        Box(
            modifier = Modifier
                .weight(1f)
                .padding(horizontal = 4.dp),
            contentAlignment = Alignment.Center
        ) {
            BusShowcaseCanvas(
                livery = bus.livery,
                headlightsOn = unlocked,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(190.dp)
            )
            if (!unlocked) {
                Row(
                    modifier = Modifier
                        .align(Alignment.TopCenter)
                        .clip(RoundedCornerShape(16.dp))
                        .background(CrimsonBadge.copy(alpha = 0.92f))
                        .border(1.dp, Color.White, RoundedCornerShape(16.dp))
                        .padding(horizontal = 12.dp, vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Lock,
                        contentDescription = null,
                        tint = SaffronGold,
                        modifier = Modifier.size(14.dp)
                    )
                    Text(
                        text = "LOCKED • %,d".format(bus.price),
                        style = MaterialTheme.typography.labelSmall,
                        color = Color.White
                    )
                }
            }
            Text(
                text = "${uiState.previewBusIndex + 1} / ${uiState.buses.size}",
                style = MaterialTheme.typography.labelMedium,
                color = Color.White.copy(alpha = 0.78f),
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(bottom = 2.dp)
            )
        }

        IconButton(
            onClick = { onCycleBus(1) },
            modifier = Modifier
                .clip(CircleShape)
                .background(CardGlassDark)
                .border(1.5.dp, SkyBorderBlue, CircleShape)
                .testTag("garage_next_bus")
        ) {
            Icon(
                imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                contentDescription = stringResource(R.string.cd_next_bus),
                tint = Color.White,
                modifier = Modifier.size(30.dp)
            )
        }
    }
}

@Composable
private fun UpgradeChip(
    label: String,
    level: Int,
    cost: Int,
    enabled: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .minimumInteractiveComponentSize()
            .clip(RoundedCornerShape(10.dp))
            .background(if (enabled) CardGlassDark else Color.Black.copy(alpha = 0.45f))
            .border(
                width = 1.5.dp,
                color = if (level >= 3) EmeraldCoinPlus else if (enabled) SkyBorderBlue else Color.White.copy(alpha = 0.18f),
                shape = RoundedCornerShape(10.dp)
            )
            .clickable(enabled = enabled, onClick = onClick)
            .padding(vertical = 8.dp, horizontal = 6.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(3.dp)
    ) {
        Text(
            text = "$label LV.$level",
            style = MaterialTheme.typography.labelSmall,
            color = SnowPeakWhite
        )
        Row(horizontalArrangement = Arrangement.spacedBy(3.dp)) {
            repeat(3) { idx ->
                Box(
                    modifier = Modifier
                        .size(width = 16.dp, height = 5.dp)
                        .clip(RoundedCornerShape(2.dp))
                        .background(if (idx < level) SaffronGold else Color.White.copy(alpha = 0.2f))
                )
            }
        }
        Text(
            text = if (level >= 3) "MAXED" else "%,d".format(cost),
            style = MaterialTheme.typography.labelSmall,
            color = if (level >= 3) EmeraldCoinPlus else SaffronGold
        )
    }
}
