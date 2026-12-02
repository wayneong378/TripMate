package com.tripmate.tripmate.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.tripmate.tripmate.data.Trip
import com.tripmate.tripmate.viewmodel.TripViewModel
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneOffset
import java.time.format.DateTimeFormatter

private fun parseDateSafe(dateStr: String): LocalDate? {
    return try {
        LocalDate.parse(dateStr, DateTimeFormatter.ISO_LOCAL_DATE)
    } catch (_: Exception) {
        null
    }
}

private fun parseDateToMillis(dateStr: String): Long? {
    return parseDateSafe(dateStr)
        ?.atStartOfDay(ZoneOffset.UTC)
        ?.toInstant()
        ?.toEpochMilli()
}

private fun sanitizeBudgetInput(input: String): String {
    val filtered = input.filter { it.isDigit() || it == '.' }
    val firstDotIndex = filtered.indexOf('.')
    if (firstDotIndex == -1) return filtered

    val integerPart = filtered.substring(0, firstDotIndex + 1)
    val decimalPart = filtered.substring(firstDotIndex + 1)
        .replace(".", "")
        .take(2)
    return integerPart + decimalPart
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EditTripScreen(
    tripId: Int,
    viewModel: TripViewModel,
    onNavigateBack: () -> Unit
) {
    val trip by viewModel.getTripById(tripId).collectAsState(initial = null)

    var title by remember { mutableStateOf("") }
    var destination by remember { mutableStateOf("") }
    var startDate by remember { mutableStateOf("") }
    var endDate by remember { mutableStateOf("") }
    var budgetText by remember { mutableStateOf("") }
    var notes by remember { mutableStateOf("") }
    var isInitialized by remember { mutableStateOf(false) }

    var activeDateField by remember { mutableStateOf<String?>(null) }
    var dateError by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(trip) {
        val currentTrip = trip
        if (currentTrip != null && !isInitialized) {
            title = currentTrip.title
            destination = currentTrip.destination
            startDate = if (currentTrip.startDate == "TBD") "" else currentTrip.startDate
            endDate = if (currentTrip.endDate == "TBD") "" else currentTrip.endDate
            budgetText = if (currentTrip.budget == 0.0) "" else currentTrip.budget.toString()
            notes = currentTrip.notes
            isInitialized = true
        }
    }

    if (activeDateField != null) {
        val initialMillis = if (activeDateField == "start") {
            parseDateToMillis(startDate)
        } else {
            parseDateToMillis(endDate)
        }
        val datePickerState = rememberDatePickerState(initialSelectedDateMillis = initialMillis)

        DatePickerDialog(
            onDismissRequest = { activeDateField = null },
            confirmButton = {
                TextButton(
                    onClick = {
                        datePickerState.selectedDateMillis?.let { millis ->
                            val selectedLocalDate = Instant.ofEpochMilli(millis)
                                .atZone(ZoneOffset.UTC)
                                .toLocalDate()
                            val formatted = selectedLocalDate.format(DateTimeFormatter.ISO_LOCAL_DATE)

                            if (activeDateField == "start") {
                                val parsedEnd = parseDateSafe(endDate)
                                if (parsedEnd != null && selectedLocalDate.isAfter(parsedEnd)) {
                                    dateError = "Start date cannot be after end date."
                                } else {
                                    startDate = formatted
                                    dateError = null
                                }
                            } else if (activeDateField == "end") {
                                val parsedStart = parseDateSafe(startDate)
                                if (parsedStart != null && selectedLocalDate.isBefore(parsedStart)) {
                                    dateError = "End date cannot be before start date."
                                } else {
                                    endDate = formatted
                                    dateError = null
                                }
                            }
                        }
                        activeDateField = null
                    }
                ) {
                    Text("OK")
                }
            },
            dismissButton = {
                TextButton(onClick = { activeDateField = null }) {
                    Text("Cancel")
                }
            }
        ) {
            DatePicker(state = datePickerState)
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Edit Trip") },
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
            OutlinedTextField(
                value = title,
                onValueChange = { title = it },
                label = { Text("Trip Title") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )
            OutlinedTextField(
                value = destination,
                onValueChange = { destination = it },
                label = { Text("Destination") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )
            Box(modifier = Modifier.fillMaxWidth()) {
                OutlinedTextField(
                    value = startDate,
                    onValueChange = {},
                    readOnly = true,
                    isError = dateError != null,
                    label = { Text("Start Date") },
                    placeholder = { Text("Select from calendar") },
                    trailingIcon = {
                        Icon(Icons.Default.DateRange, contentDescription = "Pick Start Date")
                    },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )
                Box(
                    modifier = Modifier
                        .matchParentSize()
                        .clickable { activeDateField = "start" }
                )
            }
            Box(modifier = Modifier.fillMaxWidth()) {
                OutlinedTextField(
                    value = endDate,
                    onValueChange = {},
                    readOnly = true,
                    isError = dateError != null,
                    label = { Text("End Date") },
                    placeholder = { Text("Select from calendar") },
                    trailingIcon = {
                        Icon(Icons.Default.DateRange, contentDescription = "Pick End Date")
                    },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )
                Box(
                    modifier = Modifier
                        .matchParentSize()
                        .clickable { activeDateField = "end" }
                )
            }
            dateError?.let { errorMsg ->
                Text(
                    text = errorMsg,
                    color = MaterialTheme.colorScheme.error,
                    style = MaterialTheme.typography.bodySmall
                )
            }
            OutlinedTextField(
                value = budgetText,
                onValueChange = { budgetText = sanitizeBudgetInput(it) },
                label = { Text("Budget (RM)") },
                placeholder = { Text("0.00") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )
            OutlinedTextField(
                value = notes,
                onValueChange = { notes = it },
                label = { Text("Notes (Optional)") },
                modifier = Modifier.fillMaxWidth(),
                minLines = 3
            )
            Spacer(modifier = Modifier.height(8.dp))
            Button(
                onClick = {
                    val parsedStart = parseDateSafe(startDate)
                    val parsedEnd = parseDateSafe(endDate)
                    if (parsedStart != null && parsedEnd != null && parsedStart.isAfter(parsedEnd)) {
                        dateError = "Start date cannot be after end date."
                        return@Button
                    }

                    val originalTrip = trip
                    if (originalTrip != null && title.isNotBlank() && destination.isNotBlank()) {
                        viewModel.updateTrip(
                            Trip(
                                id = originalTrip.id,
                                title = title.trim(),
                                destination = destination.trim(),
                                startDate = startDate.ifBlank { "TBD" },
                                endDate = endDate.ifBlank { "TBD" },
                                budget = budgetText.toDoubleOrNull() ?: 0.0,
                                notes = notes.trim()
                            )
                        )
                        onNavigateBack()
                    }
                },
                modifier = Modifier.fillMaxWidth(),
                enabled = trip != null && title.isNotBlank() && destination.isNotBlank() && dateError == null
            ) {
                Text("Update Trip")
            }
        }
    }
}