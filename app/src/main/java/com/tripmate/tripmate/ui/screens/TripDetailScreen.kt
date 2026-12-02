package com.tripmate.tripmate.ui.screens

import androidx.compose.foundation.layout.*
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
import com.tripmate.tripmate.viewmodel.TripViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TripDetailScreen(
    tripId: Int,
    viewModel: TripViewModel,
    onNavigateBack: () -> Unit,
    onEditTripClick: (Int) -> Unit
) {
    val trip by viewModel.getTripById(tripId).collectAsState(initial = null)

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
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues)
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = currentTrip.destination,
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "Dates: ${currentTrip.startDate} to ${currentTrip.endDate}",
                    style = MaterialTheme.typography.bodyLarge
                )
                Text(
                    text = "Estimated Budget: RM ${String.format("%.2f", currentTrip.budget)}",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.primary
                )
                HorizontalDivider()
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
        }
    }
}