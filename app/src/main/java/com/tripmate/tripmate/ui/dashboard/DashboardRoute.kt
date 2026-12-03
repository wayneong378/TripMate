
package com.tripmate.tripmate.ui.dashboard

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.tripmate.tripmate.viewmodel.TripViewModel
import java.time.LocalDate

@Composable
fun DashboardRoute(
    viewModel: TripViewModel,
    onTripsClick: () -> Unit,
    onItineraryClick: () -> Unit,
    activities: List<DashboardActivity>? = null
) {
    val trips by viewModel.allTrips.collectAsState()

    val dashboardTrips = remember(trips) {
        trips.map { trip ->
            val startDay = runCatching {
                LocalDate.parse(trip.startDate).toEpochDay()
            }.getOrNull() ?: -1L

            DashboardTrip(
                id = trip.id,
                name = trip.title,
                destination = trip.destination,
                startDay = startDay,
                totalBudget = trip.budget
            )
        }
    }

    Scaffold(
        bottomBar = {
            NavigationBar {
                NavigationBarItem(
                    selected = true,
                    onClick = {},
                    icon = { Text("Home") },
                    label = { Text("Dashboard") }
                )

                NavigationBarItem(
                    selected = false,
                    onClick = onTripsClick,
                    icon = { Text("Trips") },
                    label = { Text("Manage") }
                )

                NavigationBarItem(
                    selected = false,
                    onClick = onItineraryClick,
                    icon = { Text("Plan") },
                    label = { Text("Itinerary") }
                )
            }
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
            if (activities == null) {
                Text(
                    text = "Activity information is not yet available.",
                    modifier = Modifier.padding(
                        horizontal = 20.dp,
                        vertical = 8.dp
                    ),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            DashboardScreen(
                trips = dashboardTrips,
                activities = activities.orEmpty(),
                modifier = Modifier.weight(1f),
                activityDataAvailable = activities != null
            )
        }
    }
}
