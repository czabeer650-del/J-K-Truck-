package com.example.ui.screens

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DirectionsBus
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material.icons.filled.VolumeUp
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.R
import com.example.ui.theme.AlpineNavy
import com.example.ui.theme.CardGlassDark
import com.example.ui.theme.CrimsonBadge
import com.example.ui.theme.EmeraldCoinPlus
import com.example.ui.theme.MidnightAbyss
import com.example.ui.theme.SaffronGold
import com.example.ui.theme.SnowPeakWhite
import kotlinx.coroutines.delay

@Composable
fun SplashScreen(onFinished: () -> Unit) {
    val scale = remember { Animatable(0.7f) }
    val alpha = remember { Animatable(0f) }

    LaunchedEffect(Unit) {
        scale.animateTo(1f, tween(480, easing = FastOutSlowInEasing))
        alpha.animateTo(1f, tween(360))
        delay(850)
        onFinished()
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF222428))
            .clickable { onFinished() },
        contentAlignment = Alignment.Center
    ) {
        Row(
            modifier = Modifier
                .scale(scale.value)
                .alpha(alpha.value),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(20.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(58.dp)
                    .rotate(45f)
                    .border(4.dp, Color.White, RoundedCornerShape(4.dp))
                    .background(CrimsonBadge),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "JK",
                    style = MaterialTheme.typography.headlineMedium,
                    color = SaffronGold,
                    modifier = Modifier.rotate(-45f)
                )
            }
            Column {
                Text(
                    text = "HIMALAYA PASS",
                    style = MaterialTheme.typography.displayMedium.copy(letterSpacing = 2.sp),
                    color = Color.White
                )
                Text(
                    text = "INTERACTIVE COACH SIM",
                    style = MaterialTheme.typography.labelMedium.copy(letterSpacing = 2.4.sp),
                    color = SaffronGold
                )
            }
        }
    }
}

@Composable
fun LoadingScreen(onLoaded: () -> Unit) {
    val progress = remember { Animatable(0f) }
    val stageLabel = when {
        progress.value < 0.35f -> "Loading NH44 mountain terrain..."
        progress.value < 0.72f -> "Preparing coach depot & livery..."
        progress.value < 0.96f -> "Checking Banihal weather..."
        else -> "Route clear — ready to depart!"
    }

    LaunchedEffect(Unit) {
        progress.animateTo(
            targetValue = 1f,
            animationSpec = tween(durationMillis = 1900, easing = FastOutSlowInEasing)
        )
        delay(220)
        onLoaded()
    }

    val previewPainter = if (LocalInspectionMode.current) {
        painterResource(R.drawable.img_jk_loading_hero)
    } else {
        null
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    listOf(Color(0xFF162436), AlpineNavy, MidnightAbyss)
                )
            )
            .clickable { onLoaded() }
    ) {
        // Full-bleed hero artwork
        AsyncImage(
            model = R.drawable.img_jk_loading_hero,
            contentDescription = stringResource(R.string.cd_hero_art),
            placeholder = previewPainter,
            error = previewPainter,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize()
        )

        // Atmospheric readability scrim
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        0.0f to Color.Black.copy(alpha = 0.55f),
                        0.40f to Color.Transparent,
                        0.72f to MidnightAbyss.copy(alpha = 0.72f),
                        1.0f to MidnightAbyss.copy(alpha = 0.96f)
                    )
                )
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .padding(horizontal = 20.dp, vertical = 18.dp),
            verticalArrangement = Arrangement.SpaceBetween,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Top title crest
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(4.dp))
                        .background(CrimsonBadge)
                        .border(1.5.dp, Color.White, RoundedCornerShape(4.dp))
                        .padding(horizontal = 14.dp, vertical = 4.dp)
                ) {
                    Text(
                        text = "NH44 • JAMMU TO SRINAGAR",
                        style = MaterialTheme.typography.labelLarge,
                        color = Color.White
                    )
                }
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = "J&K HIGHWAY",
                    style = MaterialTheme.typography.displayLarge.copy(
                        fontStyle = FontStyle.Italic,
                        fontSize = 48.sp
                    ),
                    color = SnowPeakWhite
                )
                Text(
                    text = "SIMULATOR",
                    style = MaterialTheme.typography.headlineLarge.copy(
                        letterSpacing = 5.sp
                    ),
                    color = SaffronGold
                )
            }

            // Bottom driver tips card + loading bar (mirrors HTML .opt-card & .load-bar-wrap)
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 520.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .background(CardGlassDark)
                        .border(1.dp, Color.White.copy(alpha = 0.24f), RoundedCornerShape(14.dp))
                        .padding(horizontal = 14.dp, vertical = 12.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(4.dp))
                            .background(CrimsonBadge)
                            .padding(horizontal = 16.dp, vertical = 3.dp)
                    ) {
                        Text(
                            text = "DRIVER TIPS",
                            style = MaterialTheme.typography.labelMedium,
                            color = Color.White
                        )
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        TipItem(
                            icon = Icons.Default.DirectionsBus,
                            label = "HOLD TO\nSTEER & GAS",
                            modifier = Modifier.weight(1f)
                        )
                        TipItem(
                            icon = Icons.Default.Speed,
                            label = "NEAR MISS\n+25 BONUS",
                            modifier = Modifier.weight(1f)
                        )
                        TipItem(
                            icon = Icons.Default.VolumeUp,
                            label = "AIR HORN\nCLEARS LANE",
                            modifier = Modifier.weight(1f)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = stageLabel,
                        style = MaterialTheme.typography.bodyMedium,
                        color = SnowPeakWhite
                    )
                    Text(
                        text = "${(progress.value * 100).toInt()}%",
                        style = MaterialTheme.typography.titleMedium,
                        color = EmeraldCoinPlus
                    )
                }
                Spacer(modifier = Modifier.height(6.dp))
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(12.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(Color.White.copy(alpha = 0.2f))
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxHeight()
                            .fillMaxWidth(progress.value.coerceIn(0f, 1f))
                            .clip(RoundedCornerShape(8.dp))
                            .background(
                                Brush.horizontalGradient(
                                    listOf(EmeraldCoinPlus, Color(0xFF76FF03))
                                )
                            )
                    )
                }
            }
        }
    }
}

@Composable
private fun TipItem(
    icon: ImageVector,
    label: String,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(8.dp))
            .background(Color.White.copy(alpha = 0.06f))
            .padding(vertical = 8.dp, horizontal = 4.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = SaffronGold,
            modifier = Modifier.size(22.dp)
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = SnowPeakWhite,
            textAlign = TextAlign.Center
        )
    }
}
