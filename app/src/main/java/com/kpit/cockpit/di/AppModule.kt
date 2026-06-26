package com.kpit.cockpit.di

import android.car.Car
import android.car.CarOccupantZoneManager
import android.car.hardware.property.CarPropertyManager
import android.content.Context
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object AppModule {

    /**
     * Car — the AAOS entry point. Singleton so all managers share one connection.
     * Will return a mock/stub on non-automotive devices (useful for emulator).
     */
    @Provides
    @Singleton
    fun provideCar(@ApplicationContext context: Context): Car =
        Car.createCar(context)

    /**
     * CarPropertyManager — gateway to VHAL (speed, RPM, battery, HVAC…)
     */
    @Provides
    @Singleton
    fun provideCarPropertyManager(car: Car): CarPropertyManager =
        car.getCarManager(Car.PROPERTY_SERVICE) as CarPropertyManager

    /**
     * CarOccupantZoneManager — maps displays to occupant zones
     * (driver, front passenger, rear left, rear right)
     */
    @Provides
    @Singleton
    fun provideOccupantZoneManager(car: Car): CarOccupantZoneManager =
        car.getCarManager(Car.CAR_OCCUPANT_ZONE_SERVICE) as CarOccupantZoneManager
}
