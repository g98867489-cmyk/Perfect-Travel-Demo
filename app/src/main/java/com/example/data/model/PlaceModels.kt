package com.example.data.model

import androidx.compose.ui.graphics.Color
import kotlinx.serialization.Serializable

@Serializable
data class Place(
  val id: String,
  val name: String,
  val city: String,
  val state: String,
  val category: String,
  val latitude: Double,
  val longitude: Double,
  val rating: Double,
  val reviewCount: Int,
  val entryFee: String,
  val bestSeason: String,
  val bestTimeOfDay: String,
  val avgVisitHours: String,
  val shortDescription: String,
  val tags: List<String>,
)

@Serializable
data class CityRecord(
  val name: String,
  val state: String,
  val latitude: Double,
  val longitude: Double,
  val pincodes: List<String> = emptyList(),
  val prefix: String = "",
)

enum class PlaceCategory(val label: String) {
  ALL("All Places"),
  MONUMENT("Monument"),
  HISTORIC("Historic"),
  NATURE("Nature"),
  TEMPLE("Temple"),
  BEACH("Beach"),
  WATERFALL("Waterfall"),
  LAKE("Lake"),
  WILDLIFE("Wildlife"),
  HILL_STATION("Hill Station"),
  FORT("Fort"),
  MUSEUM("Museum"),
  ;

  companion object {
    fun fromLabel(raw: String): PlaceCategory =
      entries.firstOrNull { it.label.equals(raw, ignoreCase = true) } ?: MONUMENT
  }
}

data class CategoryPalette(
  val startColor: Color,
  val midColor: Color,
  val endColor: Color,
  val accentColor: Color,
)

enum class TravelMode(
  val label: String,
  val shortUnit: String,
  val speedKmH: Double,
) {
  WALK("Walk", "walk", 4.5),
  TWO_WHEELER("Two-wheeler", "ride", 26.0),
  DRIVE("Drive", "drive", 30.0),
}

enum class SortOption(val label: String) {
  RATING("Rating"),
  DISTANCE("Distance"),
  TRAVEL_TIME("Travel time"),
}

enum class SavedSortOption(val label: String) {
  RECENT("Recently Saved"),
  RATING("Top Rated"),
  DISTANCE("Nearest"),
}

data class UserOrigin(
  val latitude: Double,
  val longitude: Double,
  val label: String,
  val isGps: Boolean,
  val isConfigured: Boolean,
)

data class PlaceWithMetrics(
  val place: Place,
  val straightDistanceKm: Double,
  val roadDistanceKm: Double,
  val walkMinutes: Int,
  val twoWheelerMinutes: Int,
  val driveMinutes: Int,
  val estimatedTripInr: Int,
  val isSaved: Boolean = false,
  val customPhotoPath: String? = null,
) {
  fun minutesFor(mode: TravelMode): Int =
    when (mode) {
      TravelMode.WALK -> walkMinutes
      TravelMode.TWO_WHEELER -> twoWheelerMinutes
      TravelMode.DRIVE -> driveMinutes
    }
}

sealed interface LocationPromptState {
  data object NeedsRationale : LocationPromptState
  data object Loading : LocationPromptState
  data object Ready : LocationPromptState
}

data class RadiusResolution(
  val places: List<PlaceWithMetrics>,
  val radiusKm: Int?,
  val widenedBeyond50Km: Boolean,
)
