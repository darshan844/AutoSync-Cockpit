package com.kpit.cockpit.profile

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import javax.inject.Inject
import javax.inject.Singleton

enum class DriverProfile { FOCUSED, SPORT, COMFORT }
enum class PassengerProfile { ENTERTAINMENT, AMBIENT, SLEEP }

@Singleton
class ProfileManager @Inject constructor() {
    private val _driverProfile = MutableStateFlow(DriverProfile.FOCUSED)
    val driverProfile: StateFlow<DriverProfile> = _driverProfile

    private val _passengerProfile = MutableStateFlow(PassengerProfile.ENTERTAINMENT)
    val passengerProfile: StateFlow<PassengerProfile> = _passengerProfile

    fun setDriverProfile(profile: DriverProfile) {
        _driverProfile.value = profile
    }

    fun setPassengerProfile(profile: PassengerProfile) {
        _passengerProfile.value = profile
    }
}
