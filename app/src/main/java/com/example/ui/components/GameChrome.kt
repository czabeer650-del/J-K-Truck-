package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.GenericShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.MonetizationOn
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.example.R
import com.example.data.BusLivery
import com.example.ui.theme.AlpineNavy
import com.example.ui.theme.CardGlassDark
import com.example.ui.theme.CrimsonBadge
import com.example.ui.theme.EmeraldCoinPlus
import com.example.ui.theme.EmeraldDeepShadow
import com.example.ui.theme.EmeraldStartBottom
import com.example.ui.theme.LimeStartTop
import com.example.ui.theme.MidnightAbyss
import com.example.ui.theme.SaffronGold
import com.example.ui.theme.SnowPeakWhite
import com.example.ui.theme.SteelTwilight

private val SkewedTagShape = GenericShape { size, _ ->
    val skew = size.height * 0.28f
    moveTo(skew, 0f)
    lineTo(size.width, 0f)
    lineTo(size.width - skew, size.height)
    lineTo(0f, size.height)
    close()
}

@Composable
fun TopTagBadge(
    text: String,
    modifier: Modifier = Modifier,
    showBackArrow: Boolean = false,
    onClick: (() -> Unit)? = null
) {
    val clickableMod = if (onClick != null) {
        Modifier
            .minimumInteractiveComponentSize()
            .clickable(onClick = onClick)
    } else {
        Modifier
    }
    Box(
        modifier = modifier
            .then(clickableMod)
            .shadow(6.dp, SkewedTagShape)
            .background(CrimsonBadge, SkewedTagShape)
            .testTag(if (showBackArrow) "back_badge_button" else "top_tag_badge")
    ) {
        Row(
            modifier = Modifier
                .border(
                    width = 2.dp,
                    color = Color.White.copy(alpha = 0.85f),
                    shape = SkewedTagShape
                )
                .padding(start = 14.dp, end = 18.dp, top = 8.dp, bottom = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            if (showBackArrow) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = stringResource(R.string.cd_back),
                    tint = Color.White,
                    modifier = Modifier.size(16.dp)
                )
            }
            Text(
                text = text,
                style = MaterialTheme.typography.labelLarge,
                color = Color.White,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
fun CoinPill(
    coins: Int,
    onAddClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .minimumInteractiveComponentSize()
            .clip(RoundedCornerShape(24.dp))
            .background(Color.Black.copy(alpha = 0.78f))
            .border(2.dp, SaffronGold, RoundedCornerShape(24.dp))
            .clickable(onClick = onAddClick)
            .padding(start = 10.dp, end = 6.dp, top = 4.dp, bottom = 4.dp)
            .testTag("coin_pill_button"),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Icon(
            imageVector = Icons.Default.MonetizationOn,
            contentDescription = null,
            tint = SaffronGold,
            modifier = Modifier.size(20.dp)
        )
        Text(
            text = "%,d".format(coins),
            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
            color = SnowPeakWhite
        )
        Box(
            modifier = Modifier
                .size(24.dp)
                .clip(CircleShape)
                .background(EmeraldCoinPlus),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Default.Add,
                contentDescription = stringResource(R.string.cd_coin_bonus),
                tint = MidnightAbyss,
                modifier = Modifier.size(16.dp)
            )
        }
    }
}

@Composable
fun StartCtaButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    height: Dp = 58.dp,
    fontSize: Int = 24
) {
    Box(
        modifier = modifier
            .height(height + 6.dp)
            .testTag("start_cta_button")
    ) {
        // Bottom 3D lip
        Box(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .height(height)
                .clip(RoundedCornerShape(12.dp))
                .background(EmeraldDeepShadow)
        )
        // Raised top surface
        Box(
            modifier = Modifier
                .align(Alignment.TopCenter)
                .fillMaxWidth()
                .height(height)
                .clip(RoundedCornerShape(12.dp))
                .background(
                    Brush.verticalGradient(
                        listOf(LimeStartTop, EmeraldStartBottom)
                    )
                )
                .border(3.dp, Color.White, RoundedCornerShape(12.dp))
                .clickable(onClick = onClick),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = text,
                style = MaterialTheme.typography.headlineLarge.copy(
                    fontSize = fontSize.sp,
                    fontStyle = FontStyle.Italic,
                    letterSpacing = 1.4.sp
                ),
                color = Color(0xFF071A09),
                maxLines = 1
            )
        }
    }
}

@Composable
fun GameModalDialog(
    title: String,
    badgeColor: Color = CrimsonBadge,
    onDismiss: () -> Unit,
    content: @Composable () -> Unit
) {
    Dialog(onDismissRequest = onDismiss) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 420.dp),
            shape = RoundedCornerShape(16.dp),
            color = CardGlassDark,
            border = BorderStroke(1.5.dp, Color.White.copy(alpha = 0.25f))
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
                    Text(
                        text = title,
                        style = MaterialTheme.typography.labelLarge,
                        color = Color.White
                    )
                }
                Spacer(modifier = Modifier.height(14.dp))
                content()
            }
        }
    }
}

/**
 * Stylized vector-rendered side-3/4 view of a J&K luxury mountain coach bus
 * for the Main Menu showcase and Garage turntable stage.
 */
@Composable
fun BusShowcaseCanvas(
    livery: BusLivery,
    modifier: Modifier = Modifier,
    wheelPhase: Float = 0f,
    headlightsOn: Boolean = true
) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        if (w <= 0f || h <= 0f) return@Canvas

        // Ground shadow ellipse
        drawOval(
            color = Color.Black.copy(alpha = 0.45f),
            topLeft = Offset(w * 0.08f, h * 0.78f),
            size = Size(w * 0.84f, h * 0.14f)
        )

        // Soft headlight beam glow on right/front
        if (headlightsOn) {
            val beam = Path().apply {
                moveTo(w * 0.88f, h * 0.65f)
                lineTo(w * 1.0f, h * 0.56f)
                lineTo(w * 1.0f, h * 0.82f)
                lineTo(w * 0.88f, h * 0.74f)
                close()
            }
            drawPath(
                path = beam,
                brush = Brush.horizontalGradient(
                    colors = listOf(Color(0x88FFF59D), Color.Transparent),
                    startX = w * 0.88f,
                    endX = w
                )
            )
        }

        // Main bus body silhouette
        val bodyLeft = w * 0.08f
        val bodyRight = w * 0.90f
        val bodyTop = h * 0.22f
        val bodyBottom = h * 0.76f

        val bodyPath = Path().apply {
            moveTo(bodyLeft + w * 0.02f, bodyTop)
            lineTo(bodyRight - w * 0.05f, bodyTop)
            quadraticTo(bodyRight, bodyTop, bodyRight + w * 0.01f, bodyTop + h * 0.12f)
            lineTo(bodyRight + w * 0.015f, bodyBottom - h * 0.05f)
            quadraticTo(bodyRight + w * 0.015f, bodyBottom, bodyRight - w * 0.03f, bodyBottom)
            lineTo(bodyLeft + w * 0.01f, bodyBottom)
            quadraticTo(bodyLeft - w * 0.01f, bodyBottom, bodyLeft, bodyBottom - h * 0.06f)
            lineTo(bodyLeft, bodyTop + h * 0.07f)
            quadraticTo(bodyLeft, bodyTop, bodyLeft + w * 0.02f, bodyTop)
            close()
        }
        drawPath(
            path = bodyPath,
            brush = Brush.verticalGradient(
                listOf(livery.roof, livery.primary, livery.primary.copy(alpha = 0.9f)),
                startY = bodyTop,
                endY = bodyBottom
            )
        )
        drawPath(
            path = bodyPath,
            color = Color.White.copy(alpha = 0.25f),
            style = Stroke(width = 2.5f)
        )

        // Roof AC pod
        drawRoundRect(
            color = livery.accent.copy(alpha = 0.92f),
            topLeft = Offset(w * 0.34f, bodyTop - h * 0.065f),
            size = Size(w * 0.32f, h * 0.075f),
            cornerRadius = CornerRadius(12f, 12f)
        )
        drawLine(
            color = Color(0xFF263238),
            start = Offset(w * 0.40f, bodyTop - h * 0.028f),
            end = Offset(w * 0.60f, bodyTop - h * 0.028f),
            strokeWidth = 3f
        )

        // Dynamic sweeping livery stripe
        val stripePath = Path().apply {
            moveTo(bodyLeft, h * 0.56f)
            lineTo(w * 0.52f, h * 0.56f)
            quadraticTo(w * 0.68f, h * 0.54f, w * 0.78f, h * 0.62f)
            lineTo(bodyRight + w * 0.01f, h * 0.63f)
            lineTo(bodyRight + w * 0.01f, h * 0.69f)
            lineTo(w * 0.76f, h * 0.68f)
            quadraticTo(w * 0.62f, h * 0.61f, bodyLeft, h * 0.62f)
            close()
        }
        drawPath(stripePath, color = livery.secondary)

        // Thin crisp accent pinstripe
        drawLine(
            color = livery.accent,
            start = Offset(bodyLeft + w * 0.01f, h * 0.53f),
            end = Offset(w * 0.74f, h * 0.53f),
            strokeWidth = 3f
        )

        // Panoramic passenger windows
        val winTop = h * 0.28f
        val winH = h * 0.21f
        val sideWindows = 5
        val winStart = w * 0.11f
        val winTotalW = w * 0.61f
        val gap = w * 0.012f
        val eachW = (winTotalW - gap * (sideWindows - 1)) / sideWindows

        for (i in 0 until sideWindows) {
            val wx = winStart + i * (eachW + gap)
            drawRoundRect(
                brush = Brush.verticalGradient(
                    listOf(Color(0xFF0E1D2F), Color(0xFF284B6E), Color(0xFF0B1420)),
                    startY = winTop,
                    endY = winTop + winH
                ),
                topLeft = Offset(wx, winTop),
                size = Size(eachW, winH),
                cornerRadius = CornerRadius(6f, 6f)
            )
            // Subtle sky reflection slash
            drawLine(
                color = Color.White.copy(alpha = 0.22f),
                start = Offset(wx + eachW * 0.18f, winTop + winH * 0.85f),
                end = Offset(wx + eachW * 0.58f, winTop + winH * 0.12f),
                strokeWidth = 2.5f
            )
        }

        // Front windshield wrap
        val frontWinPath = Path().apply {
            moveTo(w * 0.75f, winTop - h * 0.015f)
            lineTo(bodyRight - w * 0.025f, winTop - h * 0.015f)
            quadraticTo(bodyRight + w * 0.005f, winTop + h * 0.06f, bodyRight + w * 0.005f, h * 0.55f)
            lineTo(w * 0.75f, h * 0.54f)
            close()
        }
        drawPath(
            path = frontWinPath,
            brush = Brush.linearGradient(
                listOf(Color(0xFF1E3C5E), Color(0xFF0A1420))
            )
        )
        // LED destination marquee strip inside top of windshield
        drawRoundRect(
            color = Color(0xFF111827),
            topLeft = Offset(w * 0.76f, winTop - h * 0.002f),
            size = Size(w * 0.11f, h * 0.045f),
            cornerRadius = CornerRadius(4f, 4f)
        )
        drawLine(
            color = SaffronGold,
            start = Offset(w * 0.775f, winTop + h * 0.02f),
            end = Offset(w * 0.855f, winTop + h * 0.02f),
            strokeWidth = 3f
        )

        // Side luggage compartment seams
        for (i in 0..2) {
            val bx = w * (0.31f + i * 0.12f)
            drawRoundRect(
                color = Color.Black.copy(alpha = 0.25f),
                topLeft = Offset(bx, h * 0.65f),
                size = Size(w * 0.10f, h * 0.09f),
                cornerRadius = CornerRadius(4f, 4f),
                style = Stroke(width = 1.6f)
            )
        }

        // Front side mirror stalk
        drawRoundRect(
            color = Color(0xFF1A202C),
            topLeft = Offset(w * 0.885f, h * 0.30f),
            size = Size(w * 0.032f, h * 0.13f),
            cornerRadius = CornerRadius(6f, 6f)
        )

        // Headlight cluster
        drawRoundRect(
            color = if (headlightsOn) Color(0xFFFFFDE7) else Color(0xFFCFD8DC),
            topLeft = Offset(bodyRight - w * 0.05f, h * 0.665f),
            size = Size(w * 0.06f, h * 0.048f),
            cornerRadius = CornerRadius(8f, 8f)
        )
        // Rear tail light
        drawRoundRect(
            color = Color(0xFFFF1744),
            topLeft = Offset(bodyLeft, h * 0.64f),
            size = Size(w * 0.022f, h * 0.06f),
            cornerRadius = CornerRadius(4f, 4f)
        )

        // Front bumper
        drawRoundRect(
            color = Color(0xFF1E293B),
            topLeft = Offset(bodyRight - w * 0.06f, bodyBottom - h * 0.035f),
            size = Size(w * 0.075f, h * 0.045f),
            cornerRadius = CornerRadius(6f, 6f)
        )

        // Two heavy-duty mountain coach wheels
        val wheelY = bodyBottom + h * 0.005f
        val wheelRadius = h * 0.11f
        val wheelCenters = listOf(w * 0.23f, w * 0.72f)
        wheelCenters.forEach { cx ->
            // Wheel arch cutout
            drawCircle(
                color = Color(0xFF0A0F14),
                radius = wheelRadius * 1.18f,
                center = Offset(cx, wheelY - wheelRadius * 0.1f)
            )
            // Tire
            drawCircle(
                color = Color(0xFF1B2026),
                radius = wheelRadius,
                center = Offset(cx, wheelY)
            )
            // Rim
            drawCircle(
                color = Color(0xFFCBD5E1),
                radius = wheelRadius * 0.56f,
                center = Offset(cx, wheelY)
            )
            // Center lug hub tinted with livery accent
            drawCircle(
                color = livery.secondary,
                radius = wheelRadius * 0.24f,
                center = Offset(cx, wheelY)
            )
            // Spinning lug indicators
            for (k in 0..3) {
                val angle = wheelPhase + (k * Math.PI / 2.0)
                val lx = cx + kotlin.math.cos(angle).toFloat() * wheelRadius * 0.40f
                val ly = wheelY + kotlin.math.sin(angle).toFloat() * wheelRadius * 0.40f
                drawCircle(
                    color = Color(0xFF1E293B),
                    radius = wheelRadius * 0.09f,
                    center = Offset(lx, ly)
                )
            }
        }
    }
}

@Composable
fun SpecMeterRow(
    label: String,
    value: Float,
    bonusFraction: Float = 0f,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = Color.White.copy(alpha = 0.85f),
            modifier = Modifier.width(68.dp),
            maxLines = 1
        )
        Box(
            modifier = Modifier
                .weight(1f)
                .height(8.dp)
                .clip(RoundedCornerShape(4.dp))
                .background(Color(0xFF263238))
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth((value + bonusFraction).coerceIn(0.08f, 1f))
                    .height(8.dp)
                    .background(EmeraldCoinPlus)
            )
            Box(
                modifier = Modifier
                    .fillMaxWidth(value.coerceIn(0.08f, 1f))
                    .height(8.dp)
                    .background(SaffronGold)
            )
        }
    }
}

@Composable
fun ToastBanner(
    message: String,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .offset(y = 0.dp)
            .clip(RoundedCornerShape(20.dp))
            .background(SteelTwilight.copy(alpha = 0.94f))
            .border(1.5.dp, SaffronGold, RoundedCornerShape(20.dp))
            .padding(horizontal = 16.dp, vertical = 8.dp)
    ) {
        Text(
            text = message,
            style = MaterialTheme.typography.labelLarge,
            color = SaffronGold
        )
    }
}

@Composable
fun StatBadgePill(
    label: String,
    value: String,
    accentColor: Color = AlpineNavy,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .clip(RoundedCornerShape(8.dp))
            .background(accentColor.copy(alpha = 0.88f))
            .border(1.dp, Color.White.copy(alpha = 0.25f), RoundedCornerShape(8.dp))
            .padding(horizontal = 10.dp, vertical = 5.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = Color.White.copy(alpha = 0.72f)
        )
        Text(
            text = value,
            style = MaterialTheme.typography.labelLarge,
            color = SaffronGold
        )
    }
}
