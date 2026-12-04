package com.tripmate.tripmate.ui.screens

import android.widget.Toast
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.PressInteraction
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TimePicker
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.material3.rememberTimePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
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

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(if (isEditing) "Edit Activity" else "Add Activity") },
                navigationIcon = {
                    TextButton(onClick = onNavigateBack) {
                        Text("← Back")
                    }
                }
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(16.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {

            Text(text = "Trip", style = MaterialTheme.typography.labelLarge)
            Box(modifier = Modifier.fillMaxWidth()) {
                OutlinedButton(
                    onClick = { if (trips.isNotEmpty()) tripMenuExpanded = true },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(text = selectedTripTitle, modifier = Modifier.weight(1f))
                    Text("▼")
                }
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
                label = { Text("Activity Title *") },
                placeholder = { Text("e.g., Visit Museum") },
                isError = formState.titleError != null,
                supportingText = {
                    formState.titleError?.let { Text(it, color = MaterialTheme.colorScheme.error) }
                },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )


            val dateInteractionSource = remember { MutableInteractionSource() }
            LaunchedEffect(dateInteractionSource) {
                dateInteractionSource.interactions.collect { interaction ->
                    if (interaction is PressInteraction.Release) {
                        showDatePicker = true
                    }
                }
            }

            OutlinedTextField(
                value = formState.date,
                onValueChange = {},
                readOnly = true,
                label = { Text("Date *") },
                placeholder = { Text("Tap to select date") },
                trailingIcon = { Text("📅", modifier = Modifier.padding(end = 12.dp)) },
                isError = formState.dateError != null,
                supportingText = {
                    formState.dateError?.let { Text(it, color = MaterialTheme.colorScheme.error) }
                },
                interactionSource = dateInteractionSource,
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )


            val timeInteractionSource = remember { MutableInteractionSource() }
            LaunchedEffect(timeInteractionSource) {
                timeInteractionSource.interactions.collect { interaction ->
                    if (interaction is PressInteraction.Release) {
                        showTimePicker = true
                    }
                }
            }

            OutlinedTextField(
                value = formState.time,
                onValueChange = {},
                readOnly = true,
                label = { Text("Time *") },
                placeholder = { Text("Tap to select time") },
                trailingIcon = { Text("🕒", modifier = Modifier.padding(end = 12.dp)) },
                isError = formState.timeError != null,
                supportingText = {
                    formState.timeError?.let { Text(it, color = MaterialTheme.colorScheme.error) }
                },
                interactionSource = timeInteractionSource,
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )


            OutlinedTextField(
                value = formState.estimatedCost,
                onValueChange = { viewModel.onCostChanged(it) },
                label = { Text("Estimated Cost *") },
                placeholder = { Text("e.g., 25.00") },
                prefix = { Text("$") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                isError = formState.costError != null,
                supportingText = {
                    formState.costError?.let { Text(it, color = MaterialTheme.colorScheme.error) }
                },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )


            OutlinedTextField(
                value = formState.notes,
                onValueChange = { viewModel.onNotesChanged(it) },
                label = { Text("Notes (Optional)") },
                placeholder = { Text("Booking details, address, etc.") },
                minLines = 3,
                modifier = Modifier.fillMaxWidth()
            )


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
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 8.dp)
            ) {
                Text(if (isEditing) "Update Activity" else "Save Activity")
            }
        }
    }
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
}



