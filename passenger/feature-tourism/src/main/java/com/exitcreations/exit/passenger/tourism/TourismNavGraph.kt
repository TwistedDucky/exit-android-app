package com.exitcreations.exit.passenger.tourism

import androidx.navigation.NavController
import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable

fun NavGraphBuilder.tourismNavGraph(
    navController: NavController,
    onNavigateToRideHome: () -> Unit,
    onNavigateToRideTracking: (Long) -> Unit,
    onBookRideWithPreset: (Double, Double, String) -> Unit,
    onShowSnackbar: (String) -> Unit
) {
    composable<PassengerHomeRoute> {
        PassengerHomeRoute(
            onCategoryClick = { filter ->
                navController.navigate(ListingRoute(filter = filter))
            },
            onSearchClick = {
                navController.navigate(ListingRoute(filter = "ALL"))
            },
            onRideFabClick = { activeRideId ->
                if (activeRideId != null) {
                    onNavigateToRideTracking(activeRideId)
                } else {
                    onNavigateToRideHome()
                }
            }
        )
    }

    composable<ListingRoute> {
        ListingRoute(
            onBackClick = { navController.popBackStack() },
            onPlaceClick = { uuid ->
                navController.navigate(PlaceDetailRoute(uuid = uuid))
            }
        )
    }

    composable<PlaceDetailRoute> {
        PlaceDetailRoute(
            onBackClick = { navController.popBackStack() },
            onRateClick = { uuid, name ->
                navController.navigate(RatePlaceRoute(uuid = uuid, name = name))
            },
            onBookRideClick = { lat, lng, name ->
                onBookRideWithPreset(lat, lng, name)
            }
        )
    }

    composable<RatePlaceRoute> {
        RatePlaceRoute(
            onDismiss = { navController.popBackStack() },
            onSuccess = { msg ->
                onShowSnackbar(msg)
                navController.popBackStack()
            }
        )
    }

    composable<SavedRoute> {
        SavedRoute(
            onPlaceClick = { uuid ->
                navController.navigate(PlaceDetailRoute(uuid = uuid))
            }
        )
    }
}
