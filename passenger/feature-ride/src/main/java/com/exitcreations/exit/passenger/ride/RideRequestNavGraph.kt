package com.exitcreations.exit.passenger.ride

import androidx.compose.runtime.remember
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable
import androidx.navigation.navigation
import androidx.navigation.toRoute

fun NavGraphBuilder.rideRequestNavGraph(
    navController: NavController,
    onYourRidesClick: () -> Unit
) {
    navigation<RideRequestGraph>(startDestination = RideHomeRoute) {
        composable<RideHomeRoute> { navBackStackEntry ->
            val parentEntry = remember(navBackStackEntry) {
                navController.getBackStackEntry<RideRequestGraph>()
            }
            val viewModel: RideRequestViewModel = hiltViewModel(parentEntry)

            RideHomeRoute(
                onChooseDestinationClick = {
                    navController.navigate(ChooseDestinationRoute())
                },
                onYourRidesClick = onYourRidesClick,
                onNavigateToTracking = { rideId ->
                    navController.navigate(RideTrackingRoute(rideId)) {
                        popUpTo(RideHomeRoute) { inclusive = false }
                    }
                },
                viewModel = viewModel
            )
        }

        composable<ChooseDestinationRoute> { navBackStackEntry ->
            val route: ChooseDestinationRoute = navBackStackEntry.toRoute()
            val parentEntry = remember(navBackStackEntry) {
                navController.getBackStackEntry<RideRequestGraph>()
            }
            val viewModel: RideRequestViewModel = hiltViewModel(parentEntry)

            ChooseDestinationRoute(
                presetLat = route.presetLat,
                presetLng = route.presetLng,
                presetName = route.presetName,
                onBackClick = { navController.popBackStack() },
                onSeePriceClick = {
                    navController.navigate(EstimateRoute)
                },
                viewModel = viewModel
            )
        }

        composable<EstimateRoute> { navBackStackEntry ->
            val parentEntry = remember(navBackStackEntry) {
                navController.getBackStackEntry<RideRequestGraph>()
            }
            val viewModel: RideRequestViewModel = hiltViewModel(parentEntry)

            EstimateRoute(
                onBackClick = { navController.popBackStack() },
                onNavigateToTracking = { rideId ->
                    navController.navigate(RideTrackingRoute(rideId)) {
                        popUpTo(RideHomeRoute) { inclusive = false }
                    }
                },
                viewModel = viewModel
            )
        }

        composable<RideTrackingRoute> { navBackStackEntry ->
            val route: RideTrackingRoute = navBackStackEntry.toRoute()

            RideTrackingRoute(
                rideId = route.rideId,
                onNavigateToHome = {
                    val popped = navController.popBackStack(RideHomeRoute, inclusive = false)
                    if (!popped) {
                        navController.navigate(RideHomeRoute) {
                            popUpTo(RideHomeRoute) {
                                inclusive = false
                                saveState = false
                            }
                        }
                    }
                },
                onNavigateToEstimate = {
                    navController.navigate(EstimateRoute) {
                        popUpTo(RideHomeRoute) { inclusive = false }
                    }
                }
            )
        }
    }
}
