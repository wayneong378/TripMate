package com.tripmate.tripmate.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.tripmate.tripmate.data.Trip
import com.tripmate.tripmate.data.TripDatabase
import com.tripmate.tripmate.data.TripRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class TripViewModel(application: Application) : AndroidViewModel(application) {
    private val repository: TripRepository
    val allTrips: StateFlow<List<Trip>>

    init {
        val tripDao = TripDatabase.getDatabase(application).tripDao()
        repository = TripRepository(tripDao)
        allTrips = repository.allTrips.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )
    }

    fun getTripById(id: Int): Flow<Trip?> = repository.getTripById(id)

    fun addTrip(
        title: String,
        destination: String,
        startDate: String,
        endDate: String,
        budget: Double,
        notes: String = ""
    ) {
        viewModelScope.launch {
            repository.insert(
                Trip(
                    title = title,
                    destination = destination,
                    startDate = startDate,
                    endDate = endDate,
                    budget = budget,
                    notes = notes
                )
            )
        }
    }

    fun updateTrip(trip: Trip) {
        viewModelScope.launch {
            repository.update(trip)
        }
    }

    fun deleteTrip(trip: Trip) {
        viewModelScope.launch {
            repository.delete(trip)
        }
    }
}