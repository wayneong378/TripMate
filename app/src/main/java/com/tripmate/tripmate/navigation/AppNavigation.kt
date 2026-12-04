
package com.tripmate.tripmate.navigation

import androidx.compose.runtime.*
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.tripmate.tripmate.ui.dashboard.DashboardRoute
import com.tripmate.tripmate.ui.dashboard.DashboardTrip
import com.tripmate.tripmate.ui.itinerary.ItineraryScreen
import com.tripmate.tripmate.ui.screens.AddTripScreen
import com.tripmate.tripmate.ui.screens.EditTripScreen
import com.tripmate.tripmate.ui.screens.TripDetailScreen
import com.tripmate.tripmate.ui.screens.TripListScreen
import com.tripmate.tripmate.viewmodel.TripViewModel
import java.time.LocalDate

sealed class Screen(val route: String) {
    data object Dashboard : Screen("dashboard")

    data object Itinerary : Screen("itinerary")

    data object TripList : Screen("trip_list")

    data object AddTrip : Screen("add_trip")

    data object TripDetail : Screen("trip_detail/{tripId}") {
        fun createRoute(tripId: Int) = "trip_detail/$tripId"
    }

    data object EditTrip : Screen("edit_trip/{tripId}") {
        fun createRoute(tripId: Int) = "edit_trip/$tripId"
    }
}

@Composable
fun AppNavigation(tripViewModel: TripViewModel = viewModel()) {
    val navController = rememberNavController()

    NavHost(
        navController = navController,
        startDestination = Screen.Dashboard.route
    ) {
        composable(Screen.Dashboard.route) {
            DashboardRoute(
                viewModel = tripViewModel,
                onTripsClick = {
                    navController.navigate(Screen.TripList.route)
                },
                onItineraryClick = {
                    navController.navigate(Screen.Itinerary.route)
                }
            )
        }

        composable(Screen.Itinerary.route) {
            val trips by tripViewModel.allTrips.collectAsState()

            val itineraryTrips = remember(trips) {
                trips.map { trip ->
                    DashboardTrip(
                        id = trip.id,
                        name = trip.title,
                        destination = trip.destination,
                        startDay = runCatching {
                            LocalDate.parse(trip.startDate).toEpochDay()
                        }.getOrNull() ?: -1L,
                        totalBudget = trip.budget
                    )
                }
            }

            ItineraryScreen(
                trips = itineraryTrips,
                activities = emptyList(),
                onBack = {
                    navController.popBackStack()
                },
                activityDataAvailable = false
            )
        }

        composable(Screen.TripList.route) {
            TripListScreen(
                viewModel = tripViewModel,
                onNavigateBack = {
                    if (navController.previousBackStackEntry != null) {
                        navController.popBackStack()
                    }
                },
                onAddTripClick = {
                    navController.navigate(Screen.AddTrip.route)
                },
                onTripClick = { tripId ->
                    navController.navigate(
                        Screen.TripDetail.createRoute(tripId)
                    )
                }
            )
        }

        composable(Screen.AddTrip.route) {
            AddTripScreen(
                viewModel = tripViewModel,
                onNavigateBack = {
                    navController.popBackStack()
                }
            )
        }

        composable(
            route = Screen.TripDetail.route,
            arguments = listOf(
                navArgument("tripId") {
                    type = NavType.IntType
                }
            )
        ) { backStackEntry ->
            val tripId =
                backStackEntry.arguments?.getInt("tripId") ?: 0

            TripDetailScreen(
                tripId = tripId,
                viewModel = tripViewModel,
                onNavigateBack = {
                    navController.popBackStack()
                },
                onEditTripClick = { id ->
                    navController.navigate(
                        Screen.EditTrip.createRoute(id)
                    )
                }
            )
        }

        composable(
            route = Screen.EditTrip.route,
            arguments = listOf(
                navArgument("tripId") {
                    type = NavType.IntType
                }
            )
        ) { backStackEntry ->
            val tripId =
                backStackEntry.arguments?.getInt("tripId") ?: 0

            EditTripScreen(
                tripId = tripId,
                viewModel = tripViewModel,
                onNavigateBack = {
                    navController.popBackStack()
                }
            )
        }
    }
}
