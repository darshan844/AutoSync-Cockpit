package com.kpit.cockpit.ui.ivi

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.kpit.cockpit.data.model.DtcSeverity
import com.kpit.cockpit.data.model.VehicleState
import com.kpit.cockpit.ui.CockpitViewModel
import com.kpit.cockpit.ui.theme.CockpitColors
import java.time.LocalTime
import java.time.format.DateTimeFormatter

@Composable
fun IviScreen(viewModel: CockpitViewModel = hiltViewModel()) {
    val state by viewModel.vehicleState.collectAsStateWithLifecycle()
    val contextState by viewModel.contextState.collectAsStateWithLifecycle()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(CockpitColors.IviBg)
    ) {
        IviStatusBar(state)
        ContextBanner(contextState.context.name)
        IviMetricsDashboard(
            state = state,
            onDriverTempUp   = { viewModel.setDriverTemp(state.hvacDriverTemp + 0.5f) },
            onDriverTempDown = { viewModel.setDriverTemp(state.hvacDriverTemp - 0.5f) },
            onAcToggle       = { viewModel.setAcOn(!state.hvacAcOn) }
        )
    }
}

@Composable
fun IviStatusBar(state: VehicleState) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(Color(0xFF07070F))
            .padding(horizontal = 24.dp, vertical = 10.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            "AutoSync Cockpit",
            color = CockpitColors.KpitBlue,
            fontWeight = FontWeight.Bold,
            fontSize = 15.sp,
            letterSpacing = 0.5.sp
        )
        Row(
            horizontalArrangement = Arrangement.spacedBy(20.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            StatusItem(value = "${state.speedKmh}", unit = "km/h", color = Color.White)
            StatusItem(value = state.gear.label, unit = "GEAR", color = CockpitColors.KpitBlue)
            StatusItem(value = "${state.batteryPct}%", unit = "BAT",
                color = when {
                    state.batteryPct < 20 -> CockpitColors.AlertRed
                    state.batteryPct < 40 -> CockpitColors.WarnAmber
                    else -> CockpitColors.SpeedGreen
                }
            )
            StatusItem(value = "${state.hvacDriverTemp}°", unit = "HVAC", color = Color.White)
        }
        Row(
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (state.dtcAlerts.isNotEmpty()) {
                Box(
                    modifier = Modifier
                        .size(8.dp)
                        .clip(androidx.compose.foundation.shape.CircleShape)
                        .background(
                            if (state.dtcAlerts.any { it.severity == DtcSeverity.CRITICAL })
                                CockpitColors.AlertRed
                            else CockpitColors.WarnAmber
                        )
                )
            }
            Text(
                LocalTime.now().format(DateTimeFormatter.ofPattern("HH:mm")),
                color = CockpitColors.TextSecondary,
                fontSize = 14.sp
            )
        }
    }
}

@Composable
private fun StatusItem(value: String, unit: String, color: Color) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(value, fontSize = 16.sp, fontWeight = FontWeight.Bold, color = color)
        Text(unit, fontSize = 9.sp, color = CockpitColors.TextTertiary, letterSpacing = 1.sp)
    }
}

@Composable
fun IviMetricsDashboard(
    state: VehicleState,
    onDriverTempUp: () -> Unit,
    onDriverTempDown: () -> Unit,
    onAcToggle: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().weight(1f),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            MetricCard(
                modifier = Modifier.weight(1f).fillMaxHeight(),
                icon = Icons.Default.Speed,
                title = "SPEED",
                value = "${state.speedKmh}",
                unit = "km/h",
                accentColor = CockpitColors.KpitBlue,
                subtitle = "RPM: ${state.rpm}"
            )
            MetricCard(
                modifier = Modifier.weight(1f).fillMaxHeight(),
                icon = Icons.Default.BatteryChargingFull,
                title = "BATTERY",
                value = "${state.batteryPct}%",
                unit = "${state.rangeKm} km range",
                accentColor = when {
                    state.batteryPct < 20 -> CockpitColors.AlertRed
                    state.batteryPct < 40 -> CockpitColors.WarnAmber
                    else -> CockpitColors.SpeedGreen
                },
                subtitle = if (state.isCharging) "⚡ Charging" else "On battery"
            )
        }
        Row(
            modifier = Modifier.fillMaxWidth().weight(1f),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            HvacCard(
                modifier = Modifier.weight(1.5f).fillMaxHeight(),
                state = state,
                onTempUp = onDriverTempUp,
                onTempDown = onDriverTempDown,
                onAcToggle = onAcToggle
            )
            MetricCard(
                modifier = Modifier.weight(1f).fillMaxHeight(),
                icon = Icons.Default.DirectionsCar,
                title = "GEAR",
                value = state.gear.label,
                unit = "position",
                accentColor = CockpitColors.KpitBlue,
                subtitle = if (state.parkingBrakeOn) "Parking brake ON" else "Parking brake off"
            )
        }
    }
}

@Composable
fun MetricCard(
    modifier: Modifier = Modifier,
    icon: ImageVector,
    title: String,
    value: String,
    unit: String,
    accentColor: Color,
    subtitle: String = ""
) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = CockpitColors.CardBg)
    ) {
        Column(
            modifier = Modifier.padding(16.dp).fillMaxSize(),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(icon, null, tint = accentColor, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(6.dp))
                Text(title, style = MaterialTheme.typography.labelMedium,
                    color = CockpitColors.TextTertiary, letterSpacing = 1.sp)
            }
            Column {
                Text(value, fontSize = 40.sp, fontWeight = FontWeight.ExtraBold, color = accentColor,
                    lineHeight = 42.sp)
                Text(unit, style = MaterialTheme.typography.labelSmall,
                    color = CockpitColors.TextSecondary)
            }
            if (subtitle.isNotBlank()) {
                Text(subtitle, style = MaterialTheme.typography.bodySmall,
                    color = CockpitColors.TextTertiary)
            }
        }
    }
}

@Composable
fun HvacCard(
    modifier: Modifier = Modifier,
    state: VehicleState,
    onTempUp: () -> Unit,
    onTempDown: () -> Unit,
    onAcToggle: () -> Unit
) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = CockpitColors.CardBg)
    ) {
        Column(modifier = Modifier.padding(16.dp).fillMaxSize(),
            verticalArrangement = Arrangement.SpaceBetween) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.AcUnit, null, tint = CockpitColors.KpitBlue, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(6.dp))
                Text("CLIMATE", style = MaterialTheme.typography.labelMedium,
                    color = CockpitColors.TextTertiary, letterSpacing = 1.sp)
            }
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceEvenly,
                modifier = Modifier.fillMaxWidth()
            ) {
                IconButton(onClick = onTempDown) {
                    Icon(Icons.Default.Remove, null, tint = CockpitColors.KpitBlue)
                }
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        "${"%.1f".format(state.hvacDriverTemp)}°C",
                        fontSize = 32.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                    Text("Driver", style = MaterialTheme.typography.labelSmall,
                        color = CockpitColors.TextTertiary)
                }
                IconButton(onClick = onTempUp) {
                    Icon(Icons.Default.Add, null, tint = CockpitColors.KpitBlue)
                }
            }
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("A/C", style = MaterialTheme.typography.labelMedium,
                    color = CockpitColors.TextSecondary)
                Switch(
                    checked = state.hvacAcOn,
                    onCheckedChange = { onAcToggle() },
                    colors = SwitchDefaults.colors(
                        checkedThumbColor = Color.White,
                        checkedTrackColor = CockpitColors.KpitBlue
                    )
                )
            }
        }
    }
}

@Composable
private fun ContextBanner(context: String) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 6.dp),
        color = Color(0xFF1A1F2E),
        shape = RoundedCornerShape(12.dp)
    ) {
        Text(
            text = when (context) {
                "HIGHWAY" -> "🛣 HIGHWAY MODE"
                "LOW_BATTERY" -> "🔋 LOW BATTERY MODE"
                "PARKING" -> "🅿️ PARKING MODE"
                else -> "🚗 CITY MODE"
            },
            modifier = Modifier.padding(12.dp),
            color = Color.White,
            fontWeight = FontWeight.Bold
        )
    }
}
