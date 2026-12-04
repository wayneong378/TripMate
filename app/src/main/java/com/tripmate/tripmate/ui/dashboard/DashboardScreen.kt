
package com.tripmate.tripmate.ui.dashboard

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.tripmate.tripmate.ui.theme.TripMateTheme
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import java.util.TimeZone

data class DashboardTrip(
    val id: Int,
    val name: String,
    val destination: String,
    val startDay: Long,
    val totalBudget: Double
)

data class DashboardActivity(
    val id: Int,
    val tripId: Int,
    val title: String,
    val day: Long,
    val time: String,
    val estimatedCost: Double
)

private fun todayDay(): Long {
    val local = Calendar.getInstance()
    val utc = Calendar.getInstance(TimeZone.getTimeZone("UTC"))

    utc.clear()
    utc.set(
        local.get(Calendar.YEAR),
        local.get(Calendar.MONTH),
        local.get(Calendar.DAY_OF_MONTH)
    )

    return utc.timeInMillis / 86400000L
}

private fun formatMoney(amount: Double): String {
    return String.format(Locale.US, "RM %,.2f", amount)
}

private fun formatDate(day: Long): String {
    if (day == -1L) return "TBD"

    val formatter = SimpleDateFormat("dd MMM yyyy", Locale.ENGLISH)
    formatter.timeZone = TimeZone.getTimeZone("UTC")
    return formatter.format(Date(day * 86400000L))
}

@Composable
fun DashboardScreen(
    trips: List<DashboardTrip>,
    activities: List<DashboardActivity>,
    modifier: Modifier = Modifier,
    activityDataAvailable: Boolean = true
) {
    val today = todayDay()
    val tripIds = trips.map { it.id }.toSet()

    val validActivities = activities.filter {
        it.tripId in tripIds
    }

    val nextTrip = trips
        .filter { it.startDay >= today }
        .minByOrNull { it.startDay }

    // Budget calculations
    val totalBudget = trips.sumOf { it.totalBudget }
    val totalSpent = validActivities.sumOf { it.estimatedCost }
    val remainingBudget = totalBudget - totalSpent
    val budgetExceeded = totalSpent > totalBudget

    val budgetProgress = if (totalBudget > 0) {
        (totalSpent / totalBudget).toFloat().coerceIn(0f, 1f)
    } else {
        0f
    }

    val upcomingActivities = validActivities
        .filter { it.day >= today }
        .sortedWith(
            compareBy<DashboardActivity> { it.day }
                .thenBy { it.time }
        )

    Surface(
        modifier = modifier.fillMaxSize(),
        color = MaterialTheme.colorScheme.background
    ) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item {
                Text(
                    text = "TripMate",
                    style = MaterialTheme.typography.headlineLarge,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )

                Spacer(modifier = Modifier.height(4.dp))

                Text(
                    text = "Your travel dashboard",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            // Upcoming trip countdown
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.primaryContainer
                    )
                ) {
                    Column(
                        modifier = Modifier.padding(20.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = "Next Trip",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Medium
                        )

                        if (nextTrip != null) {
                            val daysRemaining = nextTrip.startDay - today

                            Text(
                                text = when (daysRemaining) {
                                    0L -> "Today!"
                                    1L -> "1 day"
                                    else -> "$daysRemaining days"
                                },
                                style = MaterialTheme.typography.headlineLarge,
                                fontWeight = FontWeight.Bold
                            )

                            Text(
                                text = nextTrip.name,
                                style = MaterialTheme.typography.titleMedium
                            )

                            Text(
                                text = "${nextTrip.destination} | " +
                                        formatDate(nextTrip.startDay),
                                style = MaterialTheme.typography.bodyMedium
                            )
                        } else {
                            Text(
                                text = "No upcoming trips",
                                style = MaterialTheme.typography.titleLarge
                            )
                        }
                    }
                }
            }

            // Trip and activity totals
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    SummaryCard(
                        title = "Planned Activities",
                        value = if (activityDataAvailable) {
                            validActivities.size.toString()
                        } else {
                            "—"
                        },
                        modifier = Modifier.weight(1f)
                    )

                    SummaryCard(
                        title = "Total Trips",
                        value = trips.size.toString(),
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            // Budget summary
            if (!activityDataAvailable) {
                item {
                    ElevatedCard(
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(20.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                text = "Budget Summary",
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold
                            )

                            Text(
                                text = formatMoney(totalBudget),
                                style = MaterialTheme.typography.headlineMedium,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary
                            )

                            Text(
                                text = "Total trip budget",
                                style = MaterialTheme.typography.bodyMedium
                            )

                            HorizontalDivider()

                            Text(
                                text = "Estimated spending unavailable",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            } else {
                item {
                    ElevatedCard(
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(20.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Text(
                                text = "Budget Summary",
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold
                            )

                            Text(
                                text = formatMoney(totalSpent),
                                style = MaterialTheme.typography.headlineMedium,
                                fontWeight = FontWeight.Bold,
                                color = if (budgetExceeded) {
                                    MaterialTheme.colorScheme.error
                                } else {
                                    MaterialTheme.colorScheme.primary
                                }
                            )

                            Text(
                                text = "Estimated spending of " +
                                        formatMoney(totalBudget),
                                style = MaterialTheme.typography.bodyMedium
                            )

                            LinearProgressIndicator(
                                progress = { budgetProgress },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(8.dp),
                                color = if (budgetExceeded) {
                                    MaterialTheme.colorScheme.error
                                } else {
                                    MaterialTheme.colorScheme.primary
                                }
                            )

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = if (totalBudget > 0) {
                                        String.format(
                                            Locale.US,
                                            "%.0f%% allocated",
                                            totalSpent / totalBudget * 100
                                        )
                                    } else {
                                        "No budget set"
                                    },
                                    style = MaterialTheme.typography.bodySmall
                                )

                                Text(
                                    text = if (budgetExceeded) {
                                        "Over budget"
                                    } else {
                                        "Within budget"
                                    },
                                    style = MaterialTheme.typography.bodySmall,
                                    fontWeight = FontWeight.Medium,
                                    color = if (budgetExceeded) {
                                        MaterialTheme.colorScheme.error
                                    } else {
                                        MaterialTheme.colorScheme.primary
                                    }
                                )
                            }

                            HorizontalDivider()

                            Text(
                                text = if (budgetExceeded) {
                                    "Over budget by: " +
                                            formatMoney(-remainingBudget)
                                } else {
                                    "Remaining: " +
                                            formatMoney(remainingBudget)
                                },
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = if (budgetExceeded) {
                                    MaterialTheme.colorScheme.error
                                } else {
                                    MaterialTheme.colorScheme.onSurface
                                }
                            )
                        }
                    }
                }
            }

            item {
                Text(
                    text = "Your Trips",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold
                )
            }

            if (trips.isEmpty()) {
                item {
                    Card(
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = "No trips have been added yet.",
                            modifier = Modifier.padding(20.dp),
                            style = MaterialTheme.typography.bodyMedium
                        )
                    }
                }
            }

            // Trip list with upcoming activities
            items(
                items = trips.sortedBy {
                    if (it.startDay == -1L) Long.MAX_VALUE
                    else it.startDay
                },
                key = { it.id }
            ) { trip ->
                val tripActivities = validActivities.filter {
                    it.tripId == trip.id
                }

                val nextActivity = upcomingActivities.firstOrNull {
                    it.tripId == trip.id
                }

                TripSummaryCard(
                    trip = trip,
                    nextActivity = nextActivity,
                    activityCount = tripActivities.size,
                    tripSpending = tripActivities.sumOf {
                        it.estimatedCost
                    },
                    activityDataAvailable = activityDataAvailable
                )
            }
        }
    }
}

@Composable
private fun SummaryCard(
    title: String,
    value: String,
    modifier: Modifier = Modifier
) {
    ElevatedCard(
        modifier = modifier
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.bodyMedium
            )

            Text(
                text = value,
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary
            )
        }
    }
}

@Composable
private fun TripSummaryCard(
    trip: DashboardTrip,
    nextActivity: DashboardActivity?,
    activityCount: Int,
    tripSpending: Double,
    activityDataAvailable: Boolean
) {
    ElevatedCard(
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                text = trip.name,
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold
            )

            Text(
                text = trip.destination,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Text(
                text = "Trip date: ${formatDate(trip.startDay)}",
                style = MaterialTheme.typography.bodyMedium
            )

            HorizontalDivider()

            Text(
                text = "Next Activity",
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.primary
            )

            if (!activityDataAvailable) {
                Text(
                    text = "Activity information unavailable",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            } else if (nextActivity != null) {
                Text(
                    text = nextActivity.title,
                    fontWeight = FontWeight.Medium,
                    style = MaterialTheme.typography.bodyLarge
                )

                Text(
                    text = "${formatDate(nextActivity.day)} | " +
                            nextActivity.time,
                    style = MaterialTheme.typography.bodySmall
                )
            } else {
                Text(
                    text = "No upcoming activities",
                    style = MaterialTheme.typography.bodyMedium
                )
            }

            HorizontalDivider()

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = if (activityDataAvailable) {
                        "$activityCount activities"
                    } else {
                        "Activities unavailable"
                    },
                    modifier = Modifier.weight(1f),
                    style = MaterialTheme.typography.bodySmall
                )

                Text(
                    text = if (activityDataAvailable) {
                        "${formatMoney(tripSpending)} / " +
                                formatMoney(trip.totalBudget)
                    } else {
                        formatMoney(trip.totalBudget)
                    },
                    style = MaterialTheme.typography.bodySmall,
                    fontWeight = FontWeight.Medium
                )
            }
        }
    }
}

// Preview data
@Preview(
    name = "TripMate Dashboard",
    showBackground = true,
    widthDp = 390,
    heightDp = 844
)
@Composable
fun DashboardPreview() {
    val today = todayDay()

    val sampleTrips = listOf(
        DashboardTrip(
            id = 1,
            name = "Penang Holiday",
            destination = "Penang, Malaysia",
            startDay = today + 12,
            totalBudget = 1000.0
        ),
        DashboardTrip(
            id = 2,
            name = "Langkawi Getaway",
            destination = "Langkawi, Malaysia",
            startDay = today + 23,
            totalBudget = 1500.0
        )
    )

    val sampleActivities = listOf(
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
        DashboardScreen(
            trips = sampleTrips,
            activities = sampleActivities
        )
    }
}

@Preview(
    name = "Empty Dashboard",
    showBackground = true,
    widthDp = 390,
    heightDp = 844
)
@Composable
fun EmptyDashboardPreview() {
    TripMateTheme {
        DashboardScreen(
            trips = emptyList(),
            activities = emptyList()
        )
    }
}
