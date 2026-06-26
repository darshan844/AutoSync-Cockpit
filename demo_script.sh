#!/usr/bin/env bash
# ─────────────────────────────────────────────────────────────────────
#  KPITCockpit — Day 1 Demo Script
#  Injects VHAL vehicle data into the AAOS emulator via ADB.
#
#  Run AFTER the emulator is booted and the app is installed:
#    adb install -r app/build/outputs/apk/debug/app-debug.apk
#    bash demo_script.sh
#
#  VHAL property IDs (hex):
#    0x11600207 = PERF_VEHICLE_SPEED  (float, m/s)
#    0x11600305 = ENGINE_RPM          (float)
#    0x11400400 = GEAR_SELECTION      (int32)
#    0x11600309 = EV_BATTERY_LEVEL    (float, 0-100)
#    0x12600501 = HVAC_TEMPERATURE_SET (float, °C)
#    0x11200340 = NIGHT_MODE          (boolean int: 1=on)
#    0x11200341 = PARKING_BRAKE_ON    (boolean int: 1=on)
#
#  VehicleGear values:
#    4=PARK  8=DRIVE  16=NEUTRAL  32=REVERSE
# ─────────────────────────────────────────────────────────────────────

set -e
ADB="adb shell cmd car_service inject-vhal-event"

echo "╔══════════════════════════════════════╗"
echo "║   KPIT Cockpit — Live Demo Script    ║"
echo "╚══════════════════════════════════════╝"
echo ""

# ── 1. Parked, engine off ─────────────────────────────────────────────
echo "▶ Scene 1: Parked, engine initializing..."
$ADB 0x11400400 4            # GEAR = PARK
$ADB 0x11200341 1            # parking brake ON
$ADB 0x11600207 0            # speed = 0
$ADB 0x11600305 0            # RPM = 0
$ADB 0x11600309 82.0         # battery 82%
$ADB 0x12600501 20.0         # HVAC driver = 20°C
sleep 2

# ── 2. Engine start ───────────────────────────────────────────────────
echo "▶ Scene 2: Engine start — idle RPM..."
$ADB 0x11600305 850          # RPM = 850 (idle)
$ADB 0x12600501 22.0         # HVAC driver = 22°C
sleep 1.5

# ── 3. Shift to Drive ─────────────────────────────────────────────────
echo "▶ Scene 3: Shift to Drive..."
$ADB 0x11400400 16           # NEUTRAL (shift pause)
sleep 0.5
$ADB 0x11400400 8            # DRIVE
$ADB 0x11200341 0            # parking brake OFF
sleep 1

# ── 4. Gradual acceleration 0 → 80 km/h ──────────────────────────────
echo "▶ Scene 4: Accelerating 0 → 80 km/h..."
# speed in m/s:  0, 2.8, 5.6, 8.3, 11.1, 13.9, 16.7, 19.4, 22.2
speeds_mps=(0 2.8 5.6 8.3 11.1 13.9 16.7 19.4 22.2)
rpms=(850 1400 1900 2400 2900 2600 2400 2200 2100)

for i in "${!speeds_mps[@]}"; do
    $ADB 0x11600207 "${speeds_mps[$i]}"
    $ADB 0x11600305 "${rpms[$i]}"
    sleep 0.5
done
echo "   → Cruising at 80 km/h"
sleep 3

# ── 5. HVAC adjustment ───────────────────────────────────────────────
echo "▶ Scene 5: Adjusting HVAC temperature..."
$ADB 0x12600501 24.5         # driver temp up to 24.5°C
sleep 1.5

# ── 6. Hard acceleration 80 → 140 km/h ───────────────────────────────
echo "▶ Scene 6: Hard acceleration — watch RPM rise..."
fast_speeds=(22.2 25.0 27.8 30.6 33.3 36.1 38.9)
fast_rpms=(2100 3200 4100 5000 5800 6400 7200)

for i in "${!fast_speeds[@]}"; do
    $ADB 0x11600207 "${fast_speeds[$i]}"
    $ADB 0x11600305 "${fast_rpms[$i]}"
    sleep 0.4
done
echo "   → 140 km/h — RPM in red zone!"
sleep 2

# ── 7. Decelerate and stop ────────────────────────────────────────────
echo "▶ Scene 7: Braking to stop..."
brake_speeds=(38.9 33.3 27.8 22.2 16.7 11.1 5.6 2.8 0)
brake_rpms=(7200 4000 3000 2500 2000 1500 1100 900 800)

for i in "${!brake_speeds[@]}"; do
    $ADB 0x11600207 "${brake_speeds[$i]}"
    $ADB 0x11600305 "${brake_rpms[$i]}"
    sleep 0.35
done

# ── 8. Park ───────────────────────────────────────────────────────────
echo "▶ Scene 8: Parking..."
$ADB 0x11600207 0
$ADB 0x11600305 0
$ADB 0x11400400 4            # PARK
$ADB 0x11200341 1            # parking brake ON
sleep 1

# ── 9. Simulate low battery DTC alert ────────────────────────────────
echo "▶ Scene 9: Simulating low battery warning..."
$ADB 0x11600309 18.0         # battery drops to 18% → triggers DTC
sleep 2

# ── 10. Night mode ────────────────────────────────────────────────────
echo "▶ Scene 10: Night mode (dims the cluster)..."
$ADB 0x11200340 1            # NIGHT_MODE = ON
sleep 2
$ADB 0x11200340 0            # NIGHT_MODE = OFF
sleep 1

# ── Reset to clean state ──────────────────────────────────────────────
echo ""
echo "▶ Resetting to clean demo state..."
$ADB 0x11600207 0
$ADB 0x11600305 0
$ADB 0x11400400 4
$ADB 0x11200341 1
$ADB 0x11600309 80.0
$ADB 0x12600501 22.0
$ADB 0x11200340 0

echo ""
echo "✓ Demo complete! All VHAL properties reset."
echo ""
echo "Quick commands for manual testing:"
echo "  Speed 60:   adb shell cmd car_service inject-vhal-event 0x11600207 16.7"
echo "  Speed 100:  adb shell cmd car_service inject-vhal-event 0x11600207 27.8"
echo "  Battery 15: adb shell cmd car_service inject-vhal-event 0x11600309 15.0"
echo "  Reverse:    adb shell cmd car_service inject-vhal-event 0x11400400 32"
