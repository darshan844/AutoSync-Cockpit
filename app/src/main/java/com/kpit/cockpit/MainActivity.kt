package com.kpit.cockpit

import android.app.Presentation
import android.content.Context
import android.hardware.display.DisplayManager
import android.os.Bundle
import android.view.Display
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.ComposeView
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.kpit.cockpit.ui.CockpitViewModel
import com.kpit.cockpit.ui.ivi.IviScreen
import com.kpit.cockpit.ui.passenger.PassengerScreen
import com.kpit.cockpit.ui.theme.CockpitColors
import com.kpit.cockpit.ui.theme.CockpitTheme
import dagger.hilt.android.AndroidEntryPoint
import timber.log.Timber

@AndroidEntryPoint
class MainActivity : ComponentActivity() {

    private var passengerPresentation: PassengerPresentation? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        // Launch passenger content on secondary display if available
        setupPassengerDisplay()

        // IVI head unit content on the primary (default) display
        setContent {
            CockpitTheme {
                IviScreen()
            }
        }
    }

    /**
     * Finds the first non-default display connected to the device and
     * shows a Presentation (PassengerScreen) on it.
     *
     * On the AAOS emulator with multi-display AVD config, Display.DEFAULT_DISPLAY
     * is the IVI head unit and displayId==1 is the secondary display.
     *
     * On a real vehicle, CarOccupantZoneManager gives you the exact display
     * per zone — see the Day 2 guide for that wiring.
     */
    private fun setupPassengerDisplay() {
        val displayManager = getSystemService(DISPLAY_SERVICE) as DisplayManager
        val secondaryDisplay = displayManager.displays.firstOrNull {
            it.displayId != Display.DEFAULT_DISPLAY &&
            it.state == Display.STATE_ON
        }

        if (secondaryDisplay != null) {
            Timber.i("Secondary display found: ${secondaryDisplay.displayId} — launching passenger UI")
            passengerPresentation = PassengerPresentation(this, secondaryDisplay)
            passengerPresentation?.show()
        } else {
            Timber.w("No secondary display found — passenger UI will not be shown")
            Timber.w("Check your AVD config.ini: hw.display1.width/height must be set")
        }
    }

    override fun onDestroy() {
        passengerPresentation?.dismiss()
        passengerPresentation = null
        super.onDestroy()
    }
}

// ─────────────────────────────────────────────────────────────────────
//  PassengerPresentation
//  A Presentation is a Dialog targeted at a specific Display.
//  It has its own window, layout inflation, and ComposeView.
// ─────────────────────────────────────────────────────────────────────
class PassengerPresentation(
    context: Context,
    display: Display
) : Presentation(context, display) {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(
            ComposeView(context).apply {
                setContent {
                    CockpitTheme {
                        PassengerScreen()
                    }
                }
            }
        )
    }
}
