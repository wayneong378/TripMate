package com.tripmate.tripmate.ui.screens

import android.widget.Toast
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.AccessTime
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.tripmate.tripmate.data.Trip
import com.tripmate.tripmate.viewmodel.ActivityViewModel
import java.time.Instant
import java.time.ZoneOffset
import java.time.format.DateTimeFormatter
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddEditActivityScreen(
    viewModel: ActivityViewModel,
    trips: List<Trip>,
    activityId: Int? = null,
    defaultTripId: Int? = null,
    onNavigateBack: () -> Unit
) {
    val formState by viewModel.formState.collectAsState()
    val context = LocalContext.current
    val isEditing = activityId != null && activityId > 0

    var tripMenuExpanded by remember { mutableStateOf(false) }
    var showDatePicker by remember { mutableStateOf(false) }
    var showTimePicker by remember { mutableStateOf(false) }

    LaunchedEffect(activityId, defaultTripId) {
        if (isEditing) {
            viewModel.loadActivityForEdit(activityId)
        } else {
            val initialTripId = defaultTripId ?: trips.firstOrNull()?.id ?: 1
            viewModel.resetForm(initialTripId)
        }
    }

    val selectedTripTitle = trips.find { it.id == formState.tripId }?.title
        ?: if (trips.isEmpty()) "No Trips Created Yet" else "Select a Trip"

    if (showDatePicker) {
        val datePickerState = rememberDatePickerState()
        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            confirmButton = {
                TextButton(
                    onClick = {
                        datePickerState.selectedDateMillis?.let { millis ->
                            val formattedDate = Instant.ofEpochMilli(millis)
                                .atZone(ZoneOffset.UTC)
                                .toLocalDate()
                                .format(DateTimeFormatter.ISO_LOCAL_DATE)
                            viewModel.onDateChanged(formattedDate)
                        }
                        showDatePicker = false
                    }
                ) {
                    Text("OK")
                }
            },
            dismissButton = {
                TextButton(onClick = { showDatePicker = false }) {
                    Text("Cancel")
                }
            }
        ) {
            DatePicker(state = datePickerState)
        }
    }

    if (showTimePicker) {
        val timePickerState = rememberTimePickerState(is24Hour = true)
        AlertDialog(
            onDismissRequest = { showTimePicker = false },
            title = { Text("Select Time") },
            text = { TimePicker(state = timePickerState) },
            confirmButton = {
                TextButton(
                    onClick = {
                        val formattedTime = String.format(
                            Locale.US,
                            "%02d:%02d",
                            timePickerState.hour,
                            timePickerState.minute
                        )
                        viewModel.onTimeChanged(formattedTime)
                        showTimePicker = false
                    }
                ) {
                    Text("OK")
                }
            },
            dismissButton = {
                TextButton(onClick = { showTimePicker = false }) {
                    Text("Cancel")
                }
            }
        )
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(if (isEditing) "Edit Activity" else "Add New Activity") },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(16.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {

            Box(modifier = Modifier.fillMaxWidth()) {
                OutlinedTextField(
                    value = selectedTripTitle,
                    onValueChange = {},
                    readOnly = true,
                    label = { Text("Trip") },
                    trailingIcon = {
                        Icon(Icons.Default.ArrowDropDown, contentDescription = "Select Trip")
                    },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )
                Box(
                    modifier = Modifier
                        .matchParentSize()
                        .clickable { if (trips.isNotEmpty()) tripMenuExpanded = true }
                )
                DropdownMenu(
                    expanded = tripMenuExpanded,
                    onDismissRequest = { tripMenuExpanded = false }
                ) {
                    trips.forEach { trip ->
                        DropdownMenuItem(
                            text = { Text(trip.title) },
                            onClick = {
                                viewModel.onTripSelected(trip.id)
                                tripMenuExpanded = false
                            }
                        )
                    }
                }
            }


            OutlinedTextField(
                value = formState.title,
                onValueChange = { viewModel.onTitleChanged(it) },
                label = { Text("Activity Title (e.g. Visit Museum)") },
                isError = formState.titleError != null,
                supportingText = formState.titleError?.let { error ->
                    { Text(error, color = MaterialTheme.colorScheme.error) }
                },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )


            Box(modifier = Modifier.fillMaxWidth()) {
                OutlinedTextField(
                    value = formState.date,
                    onValueChange = {},
                    readOnly = true,
                    isError = formState.dateError != null,
                    label = { Text("Date") },
                    placeholder = { Text("Select from calendar") },
                    trailingIcon = {
                        Icon(Icons.Default.DateRange, contentDescription = "Pick Date")
                    },
                    supportingText = formState.dateError?.let { error ->
                        { Text(error, color = MaterialTheme.colorScheme.error) }
                    },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )
                Box(
                    modifier = Modifier
                        .matchParentSize()
                        .clickable { showDatePicker = true }
                )
            }


            Box(modifier = Modifier.fillMaxWidth()) {
                OutlinedTextField(
                    value = formState.time,
                    onValueChange = {},
                    readOnly = true,
                    isError = formState.timeError != null,
                    label = { Text("Time") },
                    placeholder = { Text("Select from clock") },
                    trailingIcon = {
                        Icon(Icons.Default.AccessTime, contentDescription = "Pick Time")
                    },
                    supportingText = formState.timeError?.let { error ->
                        { Text(error, color = MaterialTheme.colorScheme.error) }
                    },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )
                Box(
                    modifier = Modifier
                        .matchParentSize()
                        .clickable { showTimePicker = true }
                )
            }


            OutlinedTextField(
                value = formState.estimatedCost,
                onValueChange = { viewModel.onCostChanged(it) },
                label = { Text("Estimated Cost (RM)") },
                placeholder = { Text("0.00") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                isError = formState.costError != null,
                supportingText = formState.costError?.let { error ->
                    { Text(error, color = MaterialTheme.colorScheme.error) }
                },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )


            OutlinedTextField(
                value = formState.notes,
                onValueChange = { viewModel.onNotesChanged(it) },
                label = { Text("Notes (Optional)") },
                modifier = Modifier.fillMaxWidth(),
                minLines = 3
            )
            Spacer(modifier = Modifier.height(8.dp))

            Button(
                onClick = {
                    if (trips.isEmpty()) {
                        Toast.makeText(
                            context,
                            "Please create a Trip first before adding an activity!",
                            Toast.LENGTH_SHORT
                        ).show()
                    } else {
                        viewModel.saveActivity {
                            Toast.makeText(
                                context,
                                if (isEditing) "Activity updated!" else "Activity saved!",
                                Toast.LENGTH_SHORT
                            ).show()
                            onNavigateBack()
                        }
                    }
                },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(if (isEditing) "Update Activity" else "Save Activity")
            }
        }
    }
}
