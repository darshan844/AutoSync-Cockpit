package com.kpit.cockpit.context

enum class DrivingContext {
    CITY,
    HIGHWAY,
    LOW_BATTERY,
    PARKING,
    NIGHT
}

data class ContextState(
    val context: DrivingContext = DrivingContext.CITY
)
