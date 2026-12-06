package com.tripmate.tripmate.navigation

import androidx.compose.runtime.*
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.tripmate.tripmate.ui.dashboard.DashboardActivity
import com.tripmate.tripmate.ui.dashboard.DashboardRoute
import com.tripmate.tripmate.ui.dashboard.DashboardTrip
import com.tripmate.tripmate.ui.itinerary.ItineraryScreen
import com.tripmate.tripmate.ui.screens.ActivityDetailScreen
import com.tripmate.tripmate.ui.screens.AddEditActivityScreen
import com.tripmate.tripmate.ui.screens.AddTripScreen
import com.tripmate.tripmate.ui.screens.EditTripScreen
import com.tripmate.tripmate.ui.screens.TripDetailScreen
import com.tripmate.tripmate.ui.screens.TripListScreen
import com.tripmate.tripmate.viewmodel.ActivityViewModel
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


    data object AddActivity : Screen("add_activity?tripId={tripId}") {
        fun createRoute(tripId: Int? = null) =
            if (tripId != null) "add_activity?tripId=$tripId" else "add_activity"
    }
    data object EditActivity : Screen("edit_activity/{activityId}") {
        fun createRoute(activityId: Int) = "edit_activity/$activityId"
    }
    data object ActivityDetail : Screen("activity_detail/{activityId}") {
        fun createRoute(activityId: Int) = "activity_detail/$activityId"
    }
}

@Composable
fun AppNavigation(
    tripViewModel: TripViewModel = viewModel(),
    activityViewModel: ActivityViewModel = viewModel()
) {
    val navController = rememberNavController()
    val allTrips by tripViewModel.allTrips.collectAsState()
    val allActivities by activityViewModel.allActivities.collectAsState()

    val dashboardActivities = remember(allActivities) {
        allActivities.map { activity ->
            DashboardActivity(
                id = activity.id,
                tripId = activity.tripId,
                title = activity.title,
                day = runCatching {
                    LocalDate.parse(activity.date).toEpochDay()
                }.getOrNull() ?: -1L,
                time = activity.time,
                estimatedCost = activity.estimatedCost
            )
        }
    }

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
                },
                activities = dashboardActivities
            )
        }

        composable(Screen.Itinerary.route) {
            val itineraryTrips = remember(allTrips) {
                allTrips.map { trip ->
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
                activities = dashboardActivities,
                onBack = {
                    navController.popBackStack()
                },
                onActivityClick = { activityId ->
                    navController.navigate(Screen.ActivityDetail.createRoute(activityId))
                },
                activityDataAvailable = true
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
                activities = allActivities,
                onNavigateBack = {
                    navController.popBackStack()
                },
                onEditTripClick = { id ->
                    navController.navigate(
                        Screen.EditTrip.createRoute(id)
                    )
                },
                onAddActivityClick = { id ->
                    navController.navigate(
                        Screen.AddActivity.createRoute(id)
                    )
                },
                onActivityClick = { activityId ->
                    navController.navigate(
                        Screen.ActivityDetail.createRoute(activityId)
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


        composable(
            route = Screen.AddActivity.route,
            arguments = listOf(
                navArgument("tripId") {
                    type = NavType.IntType
                    defaultValue = -1
                }
            )
        ) { backStackEntry ->
            val passedTripId = backStackEntry.arguments?.getInt("tripId") ?: -1
            AddEditActivityScreen(
                viewModel = activityViewModel,
                trips = allTrips,
                activityId = null,
                defaultTripId = if (passedTripId > 0) passedTripId else null,
                onNavigateBack = { navController.popBackStack() }
            )
        }

        composable(
            route = Screen.EditActivity.route,
            arguments = listOf(navArgument("activityId") { type = NavType.IntType })
        ) { backStackEntry ->
            val activityId = backStackEntry.arguments?.getInt("activityId") ?: 0
            AddEditActivityScreen(
                viewModel = activityViewModel,
                trips = allTrips,
                activityId = activityId,
                onNavigateBack = { navController.popBackStack() }
            )
        }

        composable(
            route = Screen.ActivityDetail.route,
            arguments = listOf(navArgument("activityId") { type = NavType.IntType })
        ) { backStackEntry ->
            val activityId = backStackEntry.arguments?.getInt("activityId") ?: 0
            ActivityDetailScreen(
                viewModel = activityViewModel,
                activityId = activityId,
                trips = allTrips,
                onEditClick = { id ->
                    navController.navigate(Screen.EditActivity.createRoute(id))
                },
                onNavigateBack = { navController.popBackStack() }
            )
        }
    }
}
