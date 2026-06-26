package com.kpit.cockpit.data.repository

import android.content.Context
import com.kpit.cockpit.data.model.DtcAlert
import com.kpit.cockpit.data.model.DtcSeverity
import com.kpit.cockpit.data.model.VehicleState
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.*
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class VehicleDataRepository @Inject constructor(
    @ApplicationContext private val context: Context
) {
    fun speedMpsFlow(): Flow<Float> = flow {
        var speed = 0f
        while (true) {
            emit(speed)
            speed = (speed + 0.5f) % 40f
            delay(200)
        }
    }
    fun rpmFlow(): Flow<Float> = flow {
        var rpm = 800f
        while (true) {
            emit(rpm)
            rpm = 800f + (rpm - 800f + 50f) % 7000f
            delay(200)
        }
    }
    fun gearFlow(): Flow<Int> = flowOf(8)
    fun batteryLevelFlow(): Flow<Float> = flowOf(82f)
    fun chargeRateFlow(): Flow<Float> = flowOf(0f)
    fun hvacDriverTempFlow(): Flow<Float> = flowOf(22.0f)
    fun hvacPassengerTempFlow(): Flow<Float> = flowOf(22.0f)
    fun hvacAcFlow(): Flow<Boolean> = flowOf(false)
    fun hvacFanSpeedFlow(): Flow<Int> = flowOf(2)
    fun nightModeFlow(): Flow<Boolean> = flowOf(false)
    fun parkingBrakeFlow(): Flow<Boolean> = flowOf(false)
    fun odometerFlow(): Flow<Float> = flowOf(12345f)
    fun dtcAlertsFlow(): Flow<List<DtcAlert>> = flowOf(emptyList())

    fun setDriverTemp(temp: Float) {}
    fun setPassengerTemp(temp: Float) {}
    fun setAcOn(on: Boolean) {}
    fun setFanSpeed(speed: Int) {}
    fun release() {}
}
