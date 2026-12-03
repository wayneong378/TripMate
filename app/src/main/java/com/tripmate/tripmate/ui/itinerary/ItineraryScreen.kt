
package com.tripmate.tripmate.ui.itinerary

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.tripmate.tripmate.ui.dashboard.DashboardActivity
import com.tripmate.tripmate.ui.dashboard.DashboardTrip
import com.tripmate.tripmate.ui.theme.TripMateTheme
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale

private fun displayDate(day: Long): String {
    return LocalDate.ofEpochDay(day).format(
        DateTimeFormatter.ofPattern("dd MMM yyyy", Locale.ENGLISH)
    )
}

private fun displayCost(cost: Double): String {
    return String.format(Locale.US, "RM %,.2f", cost)
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ItineraryScreen(
    trips: List<DashboardTrip>,
    activities: List<DashboardActivity>,
    onBack: () -> Unit,
    onActivityClick: ((Int) -> Unit)? = null,
    activityDataAvailable: Boolean = true
) {
    var selectedTripId by rememberSaveable {
        mutableStateOf<Int?>(null)
    }

    var startDay by rememberSaveable {
        mutableStateOf<Long?>(null)
    }

    var endDay by rememberSaveable {
        mutableStateOf<Long?>(null)
    }

    var tripMenuExpanded by remember {
        mutableStateOf(false)
    }

    var activeDateField by remember {
        mutableStateOf<String?>(null)
    }

    var dateError by rememberSaveable {
        mutableStateOf<String?>(null)
    }

    LaunchedEffect(trips) {
        if (selectedTripId != null &&
            trips.none { it.id == selectedTripId }
        ) {
            selectedTripId = null
        }
    }

    val tripNames = trips.associate {
        it.id to it.name
    }

    // Filter activities by trip and date range
    val filteredActivities = activities.filter { activity ->
        val matchesTrip =
            selectedTripId == null ||
                    activity.tripId == selectedTripId

        val matchesStart =
            startDay == null ||
                    activity.day >= startDay!!

        val matchesEnd =
            endDay == null ||
                    activity.day <= endDay!!

        matchesTrip &&
                matchesStart &&
                matchesEnd &&
                activity.tripId in tripNames
    }.sortedWith(
        compareBy<DashboardActivity> { it.day }
            .thenBy { it.time }
    )

    val groupedActivities = filteredActivities.groupBy {
        it.day
    }

    if (activeDateField != null) {
        val currentDay = if (activeDateField == "start") {
            startDay
        } else {
            endDay
        }

        val pickerState = rememberDatePickerState(
            initialSelectedDateMillis =
                currentDay?.times(86400000L)
        )

        DatePickerDialog(
            onDismissRequest = {
                activeDateField = null
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        pickerState.selectedDateMillis?.let {
                            val selectedDay = it / 86400000L

                            if (activeDateField == "start") {
                                if (endDay != null &&
                                    selectedDay > endDay!!
                                ) {
                                    dateError =
                                        "Start date cannot be after end date."
                                } else {
                                    startDay = selectedDay
                                    dateError = null
                                }
                            } else {
                                if (startDay != null &&
                                    selectedDay < startDay!!
                                ) {
                                    dateError =
                                        "End date cannot be before start date."
                                } else {
                                    endDay = selectedDay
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
                TextButton(
                    onClick = {
                        activeDateField = null
                    }
                ) {
                    Text("Cancel")
                }
            }
        ) {
            DatePicker(state = pickerState)
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = "Itinerary",
                        fontWeight = FontWeight.Bold
                    )
                },
                navigationIcon = {
                    TextButton(onClick = onBack) {
                        Text("Back")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor =
                        MaterialTheme.colorScheme.primaryContainer
                )
            )
        }
    ) { paddingValues ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Text(
                    text = "Plan your journey",
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold
                )

                Text(
                    text = "View your scheduled activities by trip and date.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            // Filter controls
            item {
                ElevatedCard(
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Text(
                            text = "Filters",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold
                        )

                        Box(
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            OutlinedButton(
                                onClick = {
                                    tripMenuExpanded = true
                                },
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(
                                    tripNames[selectedTripId]
                                        ?: "All Trips"
                                )
                            }

                            DropdownMenu(
                                expanded = tripMenuExpanded,
                                onDismissRequest = {
                                    tripMenuExpanded = false
                                }
                            ) {
                                DropdownMenuItem(
                                    text = { Text("All Trips") },
                                    onClick = {
                                        selectedTripId = null
                                        tripMenuExpanded = false
                                    }
                                )

                                trips.forEach { trip ->
                                    DropdownMenuItem(
                                        text = {
                                            Text(trip.name)
                                        },
                                        onClick = {
                                            selectedTripId = trip.id
                                            tripMenuExpanded = false
                                        }
                                    )
                                }
                            }
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement =
                                Arrangement.spacedBy(8.dp)
                        ) {
                            OutlinedButton(
                                onClick = {
                                    activeDateField = "start"
                                },
                                modifier = Modifier.weight(1f)
                            ) {
                                Text(
                                    startDay?.let {
                                        displayDate(it)
                                    } ?: "Start Date"
                                )
                            }

                            OutlinedButton(
                                onClick = {
                                    activeDateField = "end"
                                },
                                modifier = Modifier.weight(1f)
                            ) {
                                Text(
                                    endDay?.let {
                                        displayDate(it)
                                    } ?: "End Date"
                                )
                            }
                        }

                        dateError?.let { message ->
                            Text(
                                text = message,
                                color = MaterialTheme.colorScheme.error,
                                style = MaterialTheme.typography.bodySmall
                            )
                        }

                        TextButton(
                            onClick = {
                                selectedTripId = null
                                startDay = null
                                endDay = null
                                dateError = null
                            },
                            modifier = Modifier.align(Alignment.End)
                        ) {
                            Text("Clear Filters")
                        }
                    }
                }
            }

            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement =
                        Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = if (activityDataAvailable) {
                            "${filteredActivities.size} Activities"
                        } else {
                            "Activities"
                        },
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )

                    if (activityDataAvailable) {
                        Text(
                            text = displayCost(
                                filteredActivities.sumOf {
                                    it.estimatedCost
                                }
                            ),
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }
            }

            if (!activityDataAvailable) {
                item {
                    Card(
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = "Activity information is not yet available.",
                            modifier = Modifier.padding(24.dp)
                        )
                    }
                }
            } else if (filteredActivities.isEmpty()) {
                item {
                    Card(
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(24.dp),
                            horizontalAlignment =
                                Alignment.CenterHorizontally
                        ) {
                            Text(
                                text = "No activities found",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )

                            Spacer(
                                modifier = Modifier.height(8.dp)
                            )

                            Text(
                                text = "Add activities or adjust your filters.",
                                style = MaterialTheme.typography.bodyMedium
                            )
                        }
                    }
                }
            }

            if (activityDataAvailable) {
                groupedActivities.forEach { (day, dayActivities) ->
                    item {
                        Text(
                            text = displayDate(day),
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }

                    items(
                        items = dayActivities,
                        key = { it.id }
                    ) { activity ->
                        ItineraryActivityCard(
                            activity = activity,
                            tripName = tripNames[activity.tripId]
                                ?: "Unknown Trip",
                            onClick = onActivityClick?.let { callback ->
                                { callback(activity.id) }
                            }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ItineraryActivityCard(
    activity: DashboardActivity,
    tripName: String,
    onClick: (() -> Unit)?
) {
    ElevatedCard(
        modifier = Modifier
            .fillMaxWidth()
            .then(
                if (onClick != null) {
                    Modifier.clickable { onClick() }
                } else {
                    Modifier
                }
            )
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            horizontalArrangement = Arrangement.spacedBy(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = activity.time,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary
            )

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    text = activity.title,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Medium
                )

                Text(
                    text = tripName,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                Text(
                    text = displayCost(activity.estimatedCost),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.primary
                )
            }

            if (onClick != null) {
                Text("›")
            }
        }
    }
}

@Preview(
    name = "Itinerary",
    showBackground = true,
    widthDp = 390,
    heightDp = 844
)
@Composable
fun ItineraryPreview() {
    val today = LocalDate.now().toEpochDay()

    val trips = listOf(
        DashboardTrip(
            1, "Penang Holiday", "Penang",
            today + 12, 1000.0
        ),
        DashboardTrip(
            2, "Langkawi Getaway", "Langkawi",
            today + 23, 1500.0
        )
    )

    val activities = listOf(
        DashboardActivity(
            1, 1, "Visit George Town",
            today + 12, "09:00", 50.0
        ),
        DashboardActivity(
            2, 1, "Penang Hill",
            today + 12, "14:00", 100.0
        ),
        DashboardActivity(
            3, 1, "Batu Ferringhi",
            today + 13, "10:00", 80.0
        ),
        DashboardActivity(
            4, 1, "Food Tour",
            today + 13, "18:00", 120.0
        ),
        DashboardActivity(
            5, 2, "Island Hopping",
            today + 23, "09:00", 250.0
        ),
        DashboardActivity(
            6, 2, "Cable Car",
            today + 24, "11:00", 150.0
        ),
        DashboardActivity(
            7, 2, "Underwater World",
            today + 24, "15:00", 100.0
        ),
        DashboardActivity(
            8, 2, "Sunset Cruise",
            today + 25, "17:00", 200.0
        )
    )

    TripMateTheme {
        ItineraryScreen(
            trips = trips,
            activities = activities,
            onBack = {}
        )
    }
}
