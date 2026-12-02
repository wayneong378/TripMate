package com.tripmate.tripmate.data

import kotlinx.coroutines.flow.Flow

class TripRepository(private val tripDao: TripDao) {
    val allTrips: Flow<List<Trip>> = tripDao.getAllTrips()

    fun getTripById(id: Int): Flow<Trip?> = tripDao.getTripById(id)

    suspend fun insert(trip: Trip) {
        tripDao.insertTrip(trip)
    }

    suspend fun update(trip: Trip) {
        tripDao.updateTrip(trip)
    }

    suspend fun delete(trip: Trip) {
        tripDao.deleteTrip(trip)
    }
}