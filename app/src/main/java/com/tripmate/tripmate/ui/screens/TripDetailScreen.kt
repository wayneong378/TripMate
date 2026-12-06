package com.tripmate.tripmate.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.tripmate.tripmate.data.Activity
import com.tripmate.tripmate.viewmodel.TripViewModel
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TripDetailScreen(
    tripId: Int,
    viewModel: TripViewModel,
    activities: List<Activity> = emptyList(),
    onNavigateBack: () -> Unit,
    onEditTripClick: (Int) -> Unit,
    onAddActivityClick: (Int) -> Unit = {},
    onActivityClick: (Int) -> Unit = {}
) {
    val trip by viewModel.getTripById(tripId).collectAsState(initial = null)
    val tripActivities = activities.filter { it.tripId == tripId }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(trip?.title ?: "Trip Details") },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
                actions = {
                    if (trip != null) {
                        IconButton(onClick = { onEditTripClick(tripId) }) {
                            Icon(Icons.Default.Edit, contentDescription = "Edit Trip")
                        }
                    }
                }
            )
        }
    ) { paddingValues ->
        trip?.let { currentTrip ->
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues)
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                item {
                    Text(
                        text = currentTrip.destination,
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold
                    )
                }
                item {
                    Text(
                        text = "Dates: ${currentTrip.startDate} to ${currentTrip.endDate}",
                        style = MaterialTheme.typography.bodyLarge
                    )
                }
                item {
                    Text(
                        text = "Estimated Budget: RM ${String.format(Locale.US, "%.2f", currentTrip.budget)}",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
                item {
                    HorizontalDivider()
                }
                item {
                    Text(
                        text = "Notes:",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.SemiBold
                    )
                    Text(
                        text = currentTrip.notes.ifBlank { "No additional notes." },
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
                item {
                    Spacer(modifier = Modifier.height(8.dp))
                    Button(
                        onClick = { onAddActivityClick(currentTrip.id) },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("+ Add Activity to This Trip")
                    }
                }
                item {
                    HorizontalDivider()
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "Planned Activities (${tripActivities.size})",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                }
                if (tripActivities.isEmpty()) {
                    item {
                        Text(
                            text = "No activities planned yet. Tap '+ Add Activity to This Trip' above.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                } else {
                    items(tripActivities) { activity ->
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { onActivityClick(activity.id) }
                        ) {
                            Column(
                                modifier = Modifier.padding(12.dp),
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Text(
                                    text = activity.title,
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.SemiBold
                                )
                                Text(
                                    text = "${activity.date} at ${activity.time} • RM ${String.format(Locale.US, "%.2f", activity.estimatedCost)}",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
