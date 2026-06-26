package com.kpit.cockpit.ui.passenger

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.SportsEsports
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.kpit.cockpit.ui.CockpitViewModel
import com.kpit.cockpit.ui.theme.CockpitColors

@Composable
fun PassengerScreen(viewModel: CockpitViewModel = hiltViewModel()) {
    val state by viewModel.vehicleState.collectAsStateWithLifecycle()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF0C0C1A))
            .padding(20.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        // Header
        Text(
            "Passenger Zone",
            fontSize = 16.sp,
            fontWeight = FontWeight.SemiBold,
            color = CockpitColors.TextSecondary,
            letterSpacing = 1.sp
        )

        // Speed mirror — passenger can always see current speed
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text("${state.speedKmh}", fontSize = 64.sp,
                fontWeight = FontWeight.ExtraBold, color = Color.White)
            Text("km/h", fontSize = 14.sp, color = CockpitColors.TextTertiary)
        }

        // Day 1: tile launcher (Day 2 will wire these to real content)
        Row(
            horizontalArrangement = Arrangement.spacedBy(16.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            PassengerTile(
                modifier = Modifier.weight(1f),
                icon = Icons.Default.MusicNote,
                label = "Media",
                color = CockpitColors.KpitBlue
            )
            PassengerTile(
                modifier = Modifier.weight(1f),
                icon = Icons.Default.SportsEsports,
                label = "Games",
                color = Color(0xFF7C3EAD)
            )
        }

        // Battery mirroring for passenger awareness
        Text(
            "Battery: ${state.batteryPct}%  •  Range: ${state.rangeKm} km",
            fontSize = 11.sp,
            color = CockpitColors.TextTertiary
        )
    }
}

@Composable
fun PassengerTile(
    modifier: Modifier = Modifier,
    icon: ImageVector,
    label: String,
    color: Color,
    onClick: () -> Unit = {}
) {
    Card(
        onClick = onClick,
        modifier = modifier.height(80.dp),
        colors = CardDefaults.cardColors(containerColor = color.copy(alpha = 0.15f)),
        shape = androidx.compose.foundation.shape.RoundedCornerShape(14.dp)
    ) {
        Column(
            modifier = Modifier.fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Icon(icon, null, tint = color, modifier = Modifier.size(28.dp))
            Spacer(Modifier.height(4.dp))
            Text(label, fontSize = 13.sp, fontWeight = FontWeight.SemiBold, color = color)
        }
    }
}
