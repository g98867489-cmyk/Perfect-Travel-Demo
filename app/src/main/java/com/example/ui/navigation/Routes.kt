package com.example.ui.navigation

import kotlinx.serialization.Serializable

sealed interface AppRoute {
  @Serializable data object Explore : AppRoute
  @Serializable data object Saved : AppRoute
  @Serializable data object Trips : AppRoute
  @Serializable data object Profile : AppRoute
  @Serializable data class PlaceDetail(val placeId: String) : AppRoute
  @Serializable data class TripPlanner(val placeId: String) : AppRoute
}
