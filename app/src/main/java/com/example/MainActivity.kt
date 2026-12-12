package com.example

import android.Manifest
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedContentTransitionScope
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Explore
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.Luggage
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.rounded.Explore
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.Luggage
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavDestination.Companion.hasRoute
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.toRoute
import com.example.data.model.LocationPromptState
import com.example.ui.components.LocationRationaleScreen
import com.example.ui.components.ManualLocationBottomSheet
import com.example.ui.components.NotificationsBottomSheet
import com.example.ui.navigation.AppRoute
import com.example.ui.screens.ExploreScreen
import com.example.ui.screens.PlaceDetailScreen
import com.example.ui.screens.ProfileScreen
import com.example.ui.screens.SavedScreen
import com.example.ui.screens.TripPlannerScreen
import com.example.ui.screens.TripsScreen
import com.example.ui.theme.CanvasBg
import com.example.ui.theme.CardSurface
import com.example.ui.theme.InkPrimary
import com.example.ui.theme.InkSecondary
import com.example.ui.theme.PerfectTravelTheme
import com.example.ui.theme.SoftChipBg
import com.example.ui.viewmodel.TravelViewModel
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
    enableEdgeToEdge()
    setContent {
      PerfectTravelTheme {
        PerfectTravelApp()
      }
    }
  }
}

private data class BottomTabItem(
  val route: AppRoute,
  val labelRes: Int,
  val selectedIcon: ImageVector,
  val unselectedIcon: ImageVector,
  val tag: String,
)

@Composable
fun PerfectTravelApp(
  viewModel: TravelViewModel = viewModel(),
) {
  val uiState by viewModel.uiState.collectAsStateWithLifecycle()
  val navController = rememberNavController()
  val navBackStackEntry by navController.currentBackStackEntryAsState()
  val currentDestination = navBackStackEntry?.destination
  val snackbarHostState = remember { SnackbarHostState() }
  val scope = rememberCoroutineScope()
  var showNotificationsSheet by remember { mutableStateOf(false) }

  // Request coarse first, then fine location sequentially
  val fineLocationLauncher =
    rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { _ ->
      // Proceed whether fine is granted or user stayed on coarse
      viewModel.fetchGpsLocation()
    }

  val coarseLocationLauncher =
    rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { coarseGranted ->
      if (coarseGranted) {
        fineLocationLauncher.launch(Manifest.permission.ACCESS_FINE_LOCATION)
      } else {
        viewModel.onRationaleDeclined()
      }
    }

  val startLocationPermissionFlow: () -> Unit = {
    when {
      viewModel.locationManager.hasFinePermission() -> viewModel.fetchGpsLocation()
      viewModel.locationManager.hasCoarsePermission() ->
        fineLocationLauncher.launch(Manifest.permission.ACCESS_FINE_LOCATION)
      else -> coarseLocationLauncher.launch(Manifest.permission.ACCESS_COARSE_LOCATION)
    }
  }

  val tabs =
    remember {
      listOf(
        BottomTabItem(AppRoute.Explore, R.string.nav_explore, Icons.Rounded.Explore, Icons.Outlined.Explore, "nav_explore"),
        BottomTabItem(AppRoute.Saved, R.string.nav_saved, Icons.Rounded.Favorite, Icons.Outlined.FavoriteBorder, "nav_saved"),
        BottomTabItem(AppRoute.Trips, R.string.nav_trips, Icons.Rounded.Luggage, Icons.Outlined.Luggage, "nav_trips"),
        BottomTabItem(AppRoute.Profile, R.string.nav_profile, Icons.Rounded.Person, Icons.Outlined.Person, "nav_profile"),
      )
    }

  val showBottomOrRailNav =
    currentDestination?.let { dest ->
      dest.hasRoute<AppRoute.Explore>() ||
        dest.hasRoute<AppRoute.Saved>() ||
        dest.hasRoute<AppRoute.Trips>() ||
        dest.hasRoute<AppRoute.Profile>()
    } ?: true

  val isWideLayout = LocalConfiguration.current.screenWidthDp >= 600

  if (showNotificationsSheet) {
    NotificationsBottomSheet(
      trips = uiState.trips,
      onTripClick = { placeId ->
        navController.navigate(AppRoute.PlaceDetail(placeId))
      },
      onDismiss = { showNotificationsSheet = false },
    )
  }

  if (uiState.showManualLocationSheet) {
    ManualLocationBottomSheet(
      cities = uiState.cities,
      fallbackMessage = uiState.gpsFallbackMessage,
      pincodeError = uiState.pincodeError,
      onSelectCity = { viewModel.selectCity(it) },
      onSubmitPincode = { viewModel.lookupAndApplyPincode(it) },
      onTryGpsAgain = startLocationPermissionFlow,
      onDismiss = { viewModel.closeManualLocationSheet() },
    )
  }

  if (uiState.locationPromptState == LocationPromptState.NeedsRationale) {
    LocationRationaleScreen(
      onAllowClick = startLocationPermissionFlow,
      onNotNowClick = { viewModel.onRationaleDeclined() },
    )
    return
  }

  val navigateToTab: (AppRoute) -> Unit = { route ->
    navController.navigate(route) {
      popUpTo(navController.graph.findStartDestination().id) {
        saveState = true
      }
      launchSingleTop = true
      restoreState = true
    }
  }

  Scaffold(
    modifier = Modifier.fillMaxSize(),
    containerColor = CanvasBg,
    contentWindowInsets = WindowInsets(0, 0, 0, 0),
    snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
    bottomBar = {
      if (showBottomOrRailNav && !isWideLayout) {
        Surface(
          color = CardSurface,
          shadowElevation = 10.dp,
          shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp),
        ) {
          NavigationBar(
            containerColor = CardSurface,
            windowInsets = WindowInsets.navigationBars,
            tonalElevation = 0.dp,
          ) {
            tabs.forEach { tab ->
              val selected =
                when (tab.route) {
                  AppRoute.Explore -> currentDestination?.hasRoute<AppRoute.Explore>() == true
                  AppRoute.Saved -> currentDestination?.hasRoute<AppRoute.Saved>() == true
                  AppRoute.Trips -> currentDestination?.hasRoute<AppRoute.Trips>() == true
                  AppRoute.Profile -> currentDestination?.hasRoute<AppRoute.Profile>() == true
                  else -> false
                }
              NavigationBarItem(
                selected = selected,
                onClick = { navigateToTab(tab.route) },
                modifier = Modifier.testTag(tab.tag),
                icon = {
                  Icon(
                    imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                    contentDescription = stringResource(tab.labelRes),
                  )
                },
                label = {
                  Text(
                    text = stringResource(tab.labelRes),
                    style = MaterialTheme.typography.labelSmall.copy(
                      fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                    ),
                  )
                },
                colors =
                  NavigationBarItemDefaults.colors(
                    selectedIconColor = InkPrimary,
                    selectedTextColor = InkPrimary,
                    indicatorColor = SoftChipBg,
                    unselectedIconColor = InkSecondary,
                    unselectedTextColor = InkSecondary,
                  ),
              )
            }
          }
        }
      }
    },
  ) { innerPadding ->
    Row(modifier = Modifier.fillMaxSize()) {
      if (showBottomOrRailNav && isWideLayout) {
        NavigationRail(
          containerColor = CardSurface,
          modifier = Modifier.fillMaxHeight().statusBarsPadding(),
        ) {
          Spacer(modifier = Modifier.weight(1f))
          tabs.forEach { tab ->
            val selected =
              when (tab.route) {
                AppRoute.Explore -> currentDestination?.hasRoute<AppRoute.Explore>() == true
                AppRoute.Saved -> currentDestination?.hasRoute<AppRoute.Saved>() == true
                AppRoute.Trips -> currentDestination?.hasRoute<AppRoute.Trips>() == true
                AppRoute.Profile -> currentDestination?.hasRoute<AppRoute.Profile>() == true
                else -> false
              }
            NavigationRailItem(
              selected = selected,
              onClick = { navigateToTab(tab.route) },
              icon = {
                Icon(
                  imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                  contentDescription = stringResource(tab.labelRes),
                )
              },
              label = { Text(stringResource(tab.labelRes)) },
              colors =
                NavigationRailItemDefaults.colors(
                  selectedIconColor = InkPrimary,
                  selectedTextColor = InkPrimary,
                  indicatorColor = SoftChipBg,
                  unselectedIconColor = InkSecondary,
                  unselectedTextColor = InkSecondary,
                ),
            )
          }
          Spacer(modifier = Modifier.weight(1f))
        }
      }

      Box(modifier = Modifier.weight(1f).fillMaxSize()) {
        NavHost(
          navController = navController,
          startDestination = AppRoute.Explore,
          enterTransition = {
            fadeIn(animationSpec = tween(220)) +
              slideIntoContainer(AnimatedContentTransitionScope.SlideDirection.Left, tween(240))
          },
          exitTransition = { fadeOut(animationSpec = tween(180)) },
          popEnterTransition = {
            fadeIn(animationSpec = tween(220)) +
              slideIntoContainer(AnimatedContentTransitionScope.SlideDirection.Right, tween(240))
          },
          popExitTransition = { fadeOut(animationSpec = tween(180)) },
        ) {
          composable<AppRoute.Explore> {
            ExploreScreen(
              uiState = uiState,
              onSearchQueryChange = viewModel::onSearchQueryChange,
              onCategorySelected = viewModel::onCategorySelected,
              onSortSelected = viewModel::onSortOptionSelected,
              onTravelModeSelected = viewModel::onTravelModeSelected,
              onToggleSeeAll = viewModel::onToggleShowAllIndia,
              onPlaceClick = { placeId -> navController.navigate(AppRoute.PlaceDetail(placeId)) },
              onToggleSaved = viewModel::toggleSaved,
              onOpenLocationPicker = viewModel::openManualLocationSheet,
              onResetLocation = viewModel::resetLocation,
              onOpenNotifications = { showNotificationsSheet = true },
              bottomContentPadding = innerPadding.calculateBottomPadding(),
            )
          }

          composable<AppRoute.Saved> {
            SavedScreen(
              savedPlaces = uiState.savedPlaces,
              sortOption = uiState.savedSortOption,
              travelMode = uiState.travelMode,
              onSortSelected = viewModel::onSavedSortSelected,
              onPlaceClick = { placeId -> navController.navigate(AppRoute.PlaceDetail(placeId)) },
              onRemoveSaved = { item ->
                viewModel.toggleSaved(item.place.id, currentlySaved = true)
                scope.launch {
                  snackbarHostState.currentSnackbarData?.dismiss()
                  val res =
                    snackbarHostState.showSnackbar(
                      message = "Removed ${item.place.name} from Saved",
                      actionLabel = "Undo",
                      duration = SnackbarDuration.Short,
                    )
                  if (res == SnackbarResult.ActionPerformed) {
                    viewModel.toggleSaved(item.place.id, currentlySaved = false)
                  }
                }
              },
              onExploreClick = { navigateToTab(AppRoute.Explore) },
              bottomContentPadding = innerPadding.calculateBottomPadding(),
            )
          }

          composable<AppRoute.Trips> {
            TripsScreen(
              trips = uiState.trips,
              onOpenPlaceDetail = { placeId -> navController.navigate(AppRoute.PlaceDetail(placeId)) },
              onReplanTrip = { placeId -> navController.navigate(AppRoute.TripPlanner(placeId)) },
              onDeleteTrip = { trip ->
                viewModel.deleteTrip(trip.id)
                scope.launch {
                  snackbarHostState.currentSnackbarData?.dismiss()
                  val res =
                    snackbarHostState.showSnackbar(
                      message = "Deleted trip ${trip.referenceCode}",
                      actionLabel = "Undo",
                      duration = SnackbarDuration.Short,
                    )
                  if (res == SnackbarResult.ActionPerformed) {
                    viewModel.restoreTrip(trip)
                  }
                }
              },
              onExploreClick = { navigateToTab(AppRoute.Explore) },
              bottomContentPadding = innerPadding.calculateBottomPadding(),
            )
          }

          composable<AppRoute.Profile> {
            ProfileScreen(
              uiState = uiState,
              onSaveTravelerDefaults = viewModel::saveTravelerDefaults,
              onTravelModeSelected = viewModel::onTravelModeSelected,
              onOpenLocationPicker = viewModel::openManualLocationSheet,
              onResetLocation = viewModel::resetLocation,
              onToggleLocalAlerts = viewModel::setLocalAlertsEnabled,
              onClearLocalData = viewModel::clearLocalSavedAndTrips,
              bottomContentPadding = innerPadding.calculateBottomPadding(),
            )
          }

          composable<AppRoute.PlaceDetail> { backStackEntry ->
            val route = backStackEntry.toRoute<AppRoute.PlaceDetail>()
            val placeItem = viewModel.findPlaceById(route.placeId)
            if (placeItem != null) {
              PlaceDetailScreen(
                item = placeItem,
                selectedTravelMode = uiState.travelMode,
                onTravelModeSelected = viewModel::onTravelModeSelected,
                onBackClick = { navController.popBackStack() },
                onToggleSaved = { viewModel.toggleSaved(placeItem.place.id, placeItem.isSaved) },
                onAttachPhoto = { uri -> viewModel.attachCustomPhoto(placeItem.place.id, uri) },
                onRemovePhoto = { viewModel.removeCustomPhoto(placeItem.place.id, placeItem.customPhotoPath) },
                onPlanTripClick = { navController.navigate(AppRoute.TripPlanner(placeItem.place.id)) },
              )
            } else {
              Box(modifier = Modifier.fillMaxSize().background(CanvasBg), contentAlignment = Alignment.Center) {
                Text("Place not found", style = MaterialTheme.typography.titleMedium, color = InkPrimary)
              }
            }
          }

          composable<AppRoute.TripPlanner> { backStackEntry ->
            val route = backStackEntry.toRoute<AppRoute.TripPlanner>()
            val placeItem = viewModel.findPlaceById(route.placeId)
            if (placeItem != null) {
              TripPlannerScreen(
                item = placeItem,
                initialFirstName = uiState.prefs?.defaultFirstName ?: "",
                initialLastName = uiState.prefs?.defaultLastName ?: "",
                initialEmail = uiState.prefs?.defaultEmail ?: "",
                onBackClick = { navController.popBackStack() },
                onOpenNotifications = { showNotificationsSheet = true },
                onSubmitTrip = { first, last, mail, startIso, endIso, days ->
                  viewModel.createTrip(placeItem, first, last, mail, startIso, endIso, days)
                },
                onViewMyTrips = {
                  navController.navigate(AppRoute.Trips) {
                    popUpTo(navController.graph.findStartDestination().id) {
                      saveState = true
                    }
                    launchSingleTop = true
                    restoreState = true
                  }
                },
              )
            } else {
              Box(modifier = Modifier.fillMaxSize().background(CanvasBg), contentAlignment = Alignment.Center) {
                Text("Place not found", style = MaterialTheme.typography.titleMedium, color = InkPrimary)
              }
            }
          }
        }
      }
    }
  }
}
