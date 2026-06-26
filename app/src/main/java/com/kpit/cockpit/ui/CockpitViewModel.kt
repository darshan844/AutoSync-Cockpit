package com.kpit.cockpit.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.kpit.cockpit.data.model.GearPosition
import com.kpit.cockpit.data.model.VehicleState
import com.kpit.cockpit.data.repository.VehicleDataRepository
import com.kpit.cockpit.context.ContextState
import com.kpit.cockpit.context.DrivingContext
import com.kpit.cockpit.profile.DriverProfile
import com.kpit.cockpit.profile.PassengerProfile
import com.kpit.cockpit.profile.ProfileManager
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import timber.log.Timber
import javax.inject.Inject

/**
 * CockpitViewModel
 *
 * Single ViewModel shared across all 3 displays via Hilt.
 * Combines 10+ individual VHAL property flows into one VehicleState
 * using kotlinx.coroutines combine{}.
 *
 * Screens observe [vehicleState] — they never touch CarPropertyManager directly.
 */
@HiltViewModel
class CockpitViewModel @Inject constructor(
    private val repo: VehicleDataRepository,
    private val profileManager: ProfileManager
) : ViewModel() {

    // ── Trip distance counter (accumulated from speed samples) ────────
    private val _tripDistance = MutableStateFlow(0f)

    init {
        // Accumulate trip distance from speed
        viewModelScope.launch {
            var lastMs = System.currentTimeMillis()
            repo.speedMpsFlow().collect { speedMps ->
                val now = System.currentTimeMillis()
                val dtSec = (now - lastMs) / 1000f
                lastMs = now
                _tripDistance.value += speedMps * dtSec / 1000f  // meters → km
            }
        }
        Timber.d("CockpitViewModel init — VHAL flows starting")
    }

    // ── Main state flow ───────────────────────────────────────────────
    val vehicleState: StateFlow<VehicleState> = combine(
        repo.speedMpsFlow(),
        repo.rpmFlow(),
        repo.gearFlow(),
        repo.batteryLevelFlow(),
        repo.chargeRateFlow(),
    ) { speedMps, rpm, gearInt, battery, chargeRate ->
        Tuple5(speedMps, rpm, gearInt, battery, chargeRate)
    }.combine(
        combine(
            repo.hvacDriverTempFlow(),
            repo.hvacPassengerTempFlow(),
            repo.hvacAcFlow(),
            repo.hvacFanSpeedFlow(),
        ) { driverTemp, passTemp, ac, fan -> Tuple4(driverTemp, passTemp, ac, fan) }
    ) { motion, hvac -> Pair(motion, hvac) }
    .combine(
        combine(
            repo.nightModeFlow(),
            repo.parkingBrakeFlow(),
            repo.odometerFlow(),
            repo.dtcAlertsFlow(),
            _tripDistance
        ) { night, parking, odo, dtc, trip -> Tuple5(night, parking, odo, dtc, trip) }
    ) { (motion, hvac), context ->
        VehicleState(
            // Motion
            speedKmh     = (motion.a * 3.6f).toInt().coerceAtLeast(0),
            speedMps     = motion.a,
            rpm          = motion.b.toInt().coerceAtLeast(0),
            gear         = GearPosition.from(motion.c),
            // Energy
            batteryPct   = motion.d.toInt().coerceIn(0, 100),
            rangeKm      = (motion.d * 4f).toInt(),
            isCharging   = motion.e > 0f,
            // HVAC
            hvacDriverTemp    = hvac.a,
            hvacPassengerTemp = hvac.b,
            hvacAcOn          = hvac.c,
            hvacFanSpeed      = hvac.d,
            // Context
            nightModeOn      = context.a,
            parkingBrakeOn   = context.b,
            odometer         = context.c,
            dtcAlerts        = context.d,
            tripDistance     = context.e,
        )
    }
    .catch { e -> Timber.e(e, "VehicleState flow error") }
    .stateIn(
        scope          = viewModelScope,
        started        = SharingStarted.WhileSubscribed(5_000),
        initialValue   = VehicleState()
    )

    // ── Profile state flows ───────────────────────────────────────────
    val driverProfile: StateFlow<DriverProfile> = profileManager.driverProfile
    val passengerProfile: StateFlow<PassengerProfile> = profileManager.passengerProfile

    fun setDriverProfile(profile: DriverProfile) = profileManager.setDriverProfile(profile)
    fun setPassengerProfile(profile: PassengerProfile) = profileManager.setPassengerProfile(profile)


    // ── Context Engine ────────────────────────────────────────────────
    val contextState: StateFlow<ContextState> =
        vehicleState
            .map { state ->
                when {
                    state.batteryPct < 20f ->
                        ContextState(DrivingContext.LOW_BATTERY)

                    state.speedKmh > 30f ->
                        ContextState(DrivingContext.HIGHWAY)

                    state.speedKmh < 5f ->
                        ContextState(DrivingContext.PARKING)

                    else ->
                        ContextState(DrivingContext.CITY)
                }
            }
            .stateIn(
                viewModelScope,
                SharingStarted.Eagerly,
                ContextState()
            )

    // ── HVAC write actions (called from ClimateTab) ───────────────────
    fun setDriverTemp(temp: Float)    = repo.setDriverTemp(temp)
    fun setPassengerTemp(temp: Float) = repo.setPassengerTemp(temp)
    fun setAcOn(on: Boolean)          = repo.setAcOn(on)
    fun setFanSpeed(speed: Int)       = repo.setFanSpeed(speed)

    override fun onCleared() {
        repo.release()
        super.onCleared()
    }
}

// ── Minimal tuple helpers (replace with data classes in Day 2) ───────
private data class Tuple4<A, B, C, D>(val a: A, val b: B, val c: C, val d: D)
private data class Tuple5<A, B, C, D, E>(val a: A, val b: B, val c: C, val d: D, val e: E)
