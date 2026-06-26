package com.kpit.cockpit.ui.cluster

import android.app.Activity
import android.os.Bundle
import androidx.activity.compose.setContent
import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.*
import androidx.compose.ui.graphics.drawscope.*
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.kpit.cockpit.data.model.DtcSeverity
import com.kpit.cockpit.data.model.VehicleState
import com.kpit.cockpit.ui.CockpitViewModel
import com.kpit.cockpit.ui.theme.ClusterTheme
import com.kpit.cockpit.ui.theme.CockpitColors
import dagger.hilt.android.AndroidEntryPoint
import kotlin.math.*

// ─────────────────────────────────────────────────────────────────────
//  ClusterActivity — launched INTO the cluster display by
//  CockpitClusterService. Must be in the same process as MainActivity
//  so the Hilt ViewModel is shared.
// ─────────────────────────────────────────────────────────────────────
@AndroidEntryPoint
class ClusterActivity : androidx.activity.ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // Fullscreen — no system bars on the cluster display
        window.addFlags(android.view.WindowManager.LayoutParams.FLAG_FULLSCREEN)
        setContent {
            ClusterTheme {
                InstrumentClusterScreen()
            }
        }
    }
}

// ─────────────────────────────────────────────────────────────────────
//  InstrumentClusterScreen
// ─────────────────────────────────────────────────────────────────────
@Composable
fun InstrumentClusterScreen(
    viewModel: CockpitViewModel = hiltViewModel()
) {
    val state by viewModel.vehicleState.collectAsStateWithLifecycle()

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(CockpitColors.ClusterBg),
        contentAlignment = Alignment.Center
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 40.dp),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Left panel — battery / range / DTC
            ClusterLeftPanel(state, Modifier.weight(1f))

            // Center — speedometer (main visual)
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier.weight(2f)
            ) {
                SpeedometerGauge(
                    speedKmh = state.speedKmh,
                    modifier = Modifier.size(260.dp)
                )
                // Overlaid text
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = "${state.speedKmh}",
                        fontSize = 60.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = Color.White
                    )
                    Text(
                        text = "km/h",
                        fontSize = 14.sp,
                        color = Color.White.copy(alpha = 0.5f),
                        letterSpacing = 2.sp
                    )
                    Spacer(Modifier.height(10.dp))
                    GearBadge(gear = state.gear.label)
                }
            }

            // Right panel — RPM / odometer / trip
            ClusterRightPanel(state, Modifier.weight(1f))
        }

        // Bottom warning strip for DTC alerts
        if (state.dtcAlerts.isNotEmpty()) {
            DtcWarningBar(
                alerts = state.dtcAlerts,
                modifier = Modifier.align(Alignment.BottomCenter)
            )
        }
    }
}

// ─────────────────────────────────────────────────────────────────────
//  Speedometer gauge — Canvas-drawn arc with animated needle
// ─────────────────────────────────────────────────────────────────────
@Composable
fun SpeedometerGauge(
    speedKmh: Int,
    maxSpeed: Int = 240,
    modifier: Modifier = Modifier
) {
    // Smooth animation for the arc
    val animatedSpeed by animateFloatAsState(
        targetValue = speedKmh.toFloat(),
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessLow
        ),
        label = "speedAnim"
    )

    Canvas(modifier = modifier) {
        val cx = size.width / 2f
        val cy = size.height / 2f
        val radius = size.minDimension / 2f * 0.82f
        val trackWidth = 22.dp.toPx()

        // ── Background track ────────────────────────────────────
        drawArc(
            color = Color(0xFF2A2A3A),
            startAngle = 150f,
            sweepAngle = 240f,
            useCenter = false,
            topLeft = Offset(cx - radius, cy - radius),
            size = Size(radius * 2, radius * 2),
            style = Stroke(width = trackWidth, cap = StrokeCap.Round)
        )

        // ── Speed arc with gradient color ───────────────────────
        val speedPct = (animatedSpeed / maxSpeed).coerceIn(0f, 1f)
        val arcColor = lerp(
            start = CockpitColors.SpeedGreen,
            stop  = CockpitColors.AlertRed,
            fraction = speedPct
        )
        if (speedPct > 0f) {
            drawArc(
                color = arcColor,
                startAngle = 150f,
                sweepAngle = 240f * speedPct,
                useCenter = false,
                topLeft = Offset(cx - radius, cy - radius),
                size = Size(radius * 2, radius * 2),
                style = Stroke(width = trackWidth, cap = StrokeCap.Round)
            )
        }

        // ── Tick marks (every 10 km/h, labeled every 40) ───────
        for (i in 0..24) {
            val angleDeg = 150.0 + i * 10.0
            val angleRad = Math.toRadians(angleDeg)
            val isMajor  = i % 4 == 0
            val tickLen  = if (isMajor) 22.dp.toPx() else 12.dp.toPx()
            val innerR   = radius - trackWidth / 2f - tickLen - 4.dp.toPx()
            val outerR   = radius - trackWidth / 2f - 4.dp.toPx()

            drawLine(
                color = Color.White.copy(alpha = if (isMajor) 0.6f else 0.25f),
                start = Offset(
                    cx + innerR * cos(angleRad).toFloat(),
                    cy + innerR * sin(angleRad).toFloat()
                ),
                end = Offset(
                    cx + outerR * cos(angleRad).toFloat(),
                    cy + outerR * sin(angleRad).toFloat()
                ),
                strokeWidth = if (isMajor) 3.dp.toPx() else 1.5.dp.toPx()
            )
        }

        // ── Center dot ──────────────────────────────────────────
        drawCircle(
            color = CockpitColors.KpitBlue,
            radius = 8.dp.toPx(),
            center = Offset(cx, cy)
        )
    }
}

// ─────────────────────────────────────────────────────────────────────
//  Gear badge
// ─────────────────────────────────────────────────────────────────────
@Composable
fun GearBadge(gear: String) {
    val color = when (gear) {
        "R" -> CockpitColors.AlertRed
        "P" -> CockpitColors.TextTertiary
        else -> CockpitColors.KpitBlue
    }
    Box(
        modifier = Modifier
            .size(40.dp)
            .clip(CircleShape)
            .background(color),
        contentAlignment = Alignment.Center
    ) {
        Text(gear, fontSize = 18.sp, fontWeight = FontWeight.ExtraBold, color = Color.White)
    }
}

// ─────────────────────────────────────────────────────────────────────
//  Left panel — battery / range
// ─────────────────────────────────────────────────────────────────────
@Composable
fun ClusterLeftPanel(state: VehicleState, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        ClusterMetric(
            value = "${state.batteryPct}%",
            label = "BATTERY",
            color = when {
                state.batteryPct < 20 -> CockpitColors.AlertRed
                state.batteryPct < 40 -> CockpitColors.WarnAmber
                else -> CockpitColors.SpeedGreen
            }
        )
        ClusterMetric(
            value = "${state.rangeKm} km",
            label = "RANGE",
            color = CockpitColors.TextSecondary
        )
        if (state.isCharging) {
            Text(
                "⚡ CHARGING",
                fontSize = 11.sp,
                color = CockpitColors.SpeedGreen,
                letterSpacing = 1.sp
            )
        }
    }
}

// ─────────────────────────────────────────────────────────────────────
//  Right panel — RPM / trip / odometer
// ─────────────────────────────────────────────────────────────────────
@Composable
fun ClusterRightPanel(state: VehicleState, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // RPM bar
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                "${state.rpm}",
                fontSize = 28.sp, fontWeight = FontWeight.Bold,
                color = if (state.rpm > 6000) CockpitColors.AlertRed else CockpitColors.KpitBlue
            )
            Text("RPM", fontSize = 11.sp, color = CockpitColors.TextTertiary, letterSpacing = 1.5.sp)
            Spacer(Modifier.height(4.dp))
            LinearProgressIndicator(
                progress = { (state.rpm / 8000f).coerceIn(0f, 1f) },
                modifier = Modifier.width(80.dp).height(5.dp).clip(RoundedCornerShape(3.dp)),
                color = if (state.rpm > 6500) CockpitColors.AlertRed else CockpitColors.KpitBlue,
                trackColor = Color.White.copy(alpha = 0.1f)
            )
        }
        ClusterMetric(
            value = "${"%.1f".format(state.tripDistance)} km",
            label = "TRIP",
            color = CockpitColors.TextSecondary
        )
        ClusterMetric(
            value = "${state.odometer.toInt()}",
            label = "ODO",
            color = CockpitColors.TextTertiary
        )
    }
}

@Composable
fun ClusterMetric(value: String, label: String, color: Color) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(value, fontSize = 22.sp, fontWeight = FontWeight.SemiBold, color = color)
        Text(label, fontSize = 11.sp, color = CockpitColors.TextTertiary, letterSpacing = 1.5.sp)
    }
}

// ─────────────────────────────────────────────────────────────────────
//  DTC warning bar
// ─────────────────────────────────────────────────────────────────────
@Composable
fun DtcWarningBar(
    alerts: List<com.kpit.cockpit.data.model.DtcAlert>,
    modifier: Modifier = Modifier
) {
    val worst = alerts.maxByOrNull { it.severity.ordinal }
    val bgColor = when (worst?.severity) {
        DtcSeverity.CRITICAL -> CockpitColors.AlertRed.copy(alpha = 0.9f)
        DtcSeverity.WARNING  -> CockpitColors.WarnAmber.copy(alpha = 0.9f)
        else                 -> CockpitColors.KpitBlue.copy(alpha = 0.7f)
    }
    Row(
        modifier = modifier
            .fillMaxWidth()
            .background(bgColor)
            .padding(horizontal = 16.dp, vertical = 6.dp),
        horizontalArrangement = Arrangement.Center
    ) {
        Text(
            text = "⚠ ${worst?.code} — ${worst?.description}",
            color = Color.White,
            fontSize = 12.sp,
            fontWeight = FontWeight.SemiBold
        )
    }
}
