package com.kpit.cockpit.data.model

/**
 * Unified vehicle state — derived from live VHAL properties via CarPropertyManager.
 *
 * All UI screens (IVI, Cluster, Passenger) observe this single object.
 * The ViewModel combines multiple CarPropertyManager flows into this state.
 */
data class VehicleState(
    // ── Motion ───────────────────────────────────────────────────────
    val speedKmh: Int        = 0,       // km/h  (converted from m/s VHAL value)
    val speedMps: Float      = 0f,      // raw m/s from PERF_VEHICLE_SPEED
    val rpm: Int             = 0,       // ENGINE_RPM
    val gear: GearPosition   = GearPosition.PARK,

    // ── Powertrain / Energy ──────────────────────────────────────────
    val batteryPct: Int      = 100,     // EV_BATTERY_LEVEL (0-100)
    val rangeKm: Int         = 400,     // derived: batteryPct * 4 (linear demo model)
    val isCharging: Boolean  = false,   // EV_BATTERY_INSTANTANEOUS_CHARGE_RATE > 0
    val fuelLevelPct: Int    = 100,     // FUEL_LEVEL / FUEL_LEVEL_LOW for ICE

    // ── HVAC ─────────────────────────────────────────────────────────
    val hvacDriverTemp: Float   = 22.0f,   // HVAC_TEMPERATURE_SET driver zone
    val hvacPassengerTemp: Float = 22.0f,  // HVAC_TEMPERATURE_SET passenger zone
    val hvacFanSpeed: Int       = 2,       // HVAC_FAN_SPEED (0-6)
    val hvacAcOn: Boolean       = false,   // HVAC_AC_ON
    val hvacDefrosterOn: Boolean = false,  // HVAC_DEFROSTER

    // ── Driving context ──────────────────────────────────────────────
    val nightModeOn: Boolean    = false,   // NIGHT_MODE
    val parkingBrakeOn: Boolean = true,    // PARKING_BRAKE_ON
    val seatbeltDriver: Boolean = false,   // SEAT_BELT_BUCKLED

    // ── DTC / Warnings (simulated for demo) ──────────────────────────
    val dtcAlerts: List<DtcAlert> = emptyList(),

    // ── Trip ─────────────────────────────────────────────────────────
    val odometer: Float     = 0f,      // PERF_ODOMETER
    val tripDistance: Float = 0f,      // session-level counter
)

enum class GearPosition(val label: String) {
    PARK("P"),
    NEUTRAL("N"),
    REVERSE("R"),
    DRIVE("D"),
    FIRST("1"),
    SECOND("2"),
    THIRD("3"),
    FOURTH("4"),
    FIFTH("5"),
    SPORT("S"),
    LOW("L"),
    UNKNOWN("—");

    companion object {
        // Maps VehicleGear int constants → GearPosition
        fun from(vhalGear: Int): GearPosition = when (vhalGear) {
            4    -> PARK
            8    -> DRIVE
            16   -> NEUTRAL
            32   -> REVERSE
            64   -> FIRST
            128  -> SECOND
            256  -> THIRD
            512  -> FOURTH
            1024 -> FIFTH
            2048 -> LOW
            else -> UNKNOWN
        }
    }
}

data class DtcAlert(
    val code: String,          // e.g. "P0420"
    val description: String,   // e.g. "Catalyst System Efficiency Below Threshold"
    val severity: DtcSeverity = DtcSeverity.WARNING
)

enum class DtcSeverity { INFO, WARNING, CRITICAL }
