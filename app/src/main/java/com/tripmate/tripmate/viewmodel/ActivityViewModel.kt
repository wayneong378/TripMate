package com.tripmate.tripmate.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.tripmate.tripmate.data.Activity
import com.tripmate.tripmate.data.ActivityRepository
import com.tripmate.tripmate.data.TripDatabase
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlin.math.round

data class ActivityFormUiState(
    val id: Int = 0,
    val tripId: Int = 1,
    val title: String = "",
    val date: String = "",
    val time: String = "",
    val estimatedCost: String = "",
    val notes: String = "",
    val titleError: String? = null,
    val dateError: String? = null,
    val timeError: String? = null,
    val costError: String? = null
)

class ActivityViewModel(application: Application) : AndroidViewModel(application) {
    private val repository: ActivityRepository

    val allActivities: StateFlow<List<Activity>>

    private val _formState = MutableStateFlow(ActivityFormUiState())
    val formState: StateFlow<ActivityFormUiState> = _formState.asStateFlow()

    private val _selectedActivity = MutableStateFlow<Activity?>(null)
    val selectedActivity: StateFlow<Activity?> = _selectedActivity.asStateFlow()

    init {
        val activityDao = TripDatabase.getDatabase(application).activityDao()
        repository = ActivityRepository(activityDao)
        allActivities = repository.allActivities.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )
    }

    fun onTripSelected(tripId: Int) {
        _formState.update { it.copy(tripId = tripId) }
    }

    fun onTitleChanged(newTitle: String) {
        _formState.update { it.copy(title = newTitle, titleError = null) }
    }

    fun onDateChanged(newDate: String) {
        _formState.update { it.copy(date = newDate, dateError = null) }
    }

    fun onTimeChanged(newTime: String) {
        _formState.update { it.copy(time = newTime, timeError = null) }
    }

    fun onCostChanged(newCost: String) {
        // Allow only valid numbers with up to 2 decimal places
        if (newCost.matches(Regex("^\\d*(\\.\\d{0,2})?$"))) {
            _formState.update { it.copy(estimatedCost = newCost, costError = null) }
        }
    }

    fun onNotesChanged(newNotes: String) {
        _formState.update { it.copy(notes = newNotes) }
    }

    fun resetForm(defaultTripId: Int = 1) {
        _formState.value = ActivityFormUiState(tripId = defaultTripId)
    }

    fun loadActivityForEdit(activityId: Int) {
        viewModelScope.launch {
            val activity = repository.getActivityById(activityId)
            if (activity != null) {
                val cents = round(activity.estimatedCost * 100).toLong()
                val formattedCost = "${cents / 100}.${(cents % 100).toString().padStart(2, '0')}"

                _formState.value = ActivityFormUiState(
                    id = activity.id,
                    tripId = activity.tripId,
                    title = activity.title,
                    date = activity.date,
                    time = activity.time,
                    estimatedCost = formattedCost,
                    notes = activity.notes
                )
            }
        }
    }

    fun loadActivityDetail(activityId: Int) {
        viewModelScope.launch {
            _selectedActivity.value = repository.getActivityById(activityId)
        }
    }

    fun saveActivity(onSuccess: () -> Unit) {
        val current = _formState.value
        val costValue = current.estimatedCost.toDoubleOrNull()

        val titleErr = if (current.title.isBlank()) "Activity title cannot be empty" else null
        val dateErr = if (current.date.isBlank()) "Date is required" else null
        val timeErr = if (current.time.isBlank()) "Time is required" else null
        val costErr = when {
            current.estimatedCost.isBlank() -> "Estimated cost is required"
            costValue == null || costValue < 0 -> "Enter a valid non-negative number"
            else -> null
        }

        if (titleErr != null || dateErr != null || timeErr != null || costErr != null) {
            _formState.update {
                it.copy(
                    titleError = titleErr,
                    dateError = dateErr,
                    timeError = timeErr,
                    costError = costErr
                )
            }
            return
        }

        val activityToSave = Activity(
            id = current.id,
            tripId = current.tripId,
            title = current.title.trim(),
            date = current.date.trim(),
            time = current.time.trim(),
            estimatedCost = costValue!!,
            notes = current.notes.trim()
        )

        viewModelScope.launch {
            if (current.id == 0) {
                repository.insert(activityToSave)
            } else {
                repository.update(activityToSave)
            }
            onSuccess()
        }
    }

    fun deleteActivity(activity: Activity, onDeleted: () -> Unit) {
        viewModelScope.launch {
            repository.delete(activity)
            onDeleted()
        }
    }
}


