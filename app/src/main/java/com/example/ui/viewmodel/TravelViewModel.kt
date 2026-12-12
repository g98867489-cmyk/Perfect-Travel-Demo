package com.example.ui.viewmodel

import android.app.Application
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.local.AppDatabase
import com.example.data.local.AssetDataSource
import com.example.data.local.PincodeMatch
import com.example.data.local.TravelRepository
import com.example.data.local.TripEntity
import com.example.data.local.UserPreferencesRepository
import com.example.data.local.UserPrefsState
import com.example.data.model.CityRecord
import com.example.data.model.GeoUtils
import com.example.data.model.LocationPromptState
import com.example.data.model.Place
import com.example.data.model.PlaceCategory
import com.example.data.model.PlaceWithMetrics
import com.example.data.model.SavedSortOption
import com.example.data.model.SortOption
import com.example.data.model.TravelMode
import com.example.data.model.UserOrigin
import com.example.location.OfflineLocationManager
import com.example.util.LocalImageHelper
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class ExploreUiState(
  val isLoading: Boolean = true,
  val locationPromptState: LocationPromptState = LocationPromptState.Ready,
  val isFetchingGps: Boolean = false,
  val gpsFallbackMessage: String? = null,
  val showManualLocationSheet: Boolean = false,
  val origin: UserOrigin = UserOrigin(28.6139, 77.2090, "New Delhi, Delhi", isGps = false, isConfigured = false),
  val searchQuery: String = "",
  val selectedCategory: PlaceCategory = PlaceCategory.ALL,
  val sortOption: SortOption = SortOption.RATING,
  val travelMode: TravelMode = TravelMode.DRIVE,
  val showAllIndia: Boolean = false,
  val radiusKm: Int? = 50,
  val widenedBeyond50Km: Boolean = false,
  val places: List<PlaceWithMetrics> = emptyList(),
  val allEnrichedPlaces: List<PlaceWithMetrics> = emptyList(),
  val cities: List<CityRecord> = emptyList(),
  val pincodeResult: PincodeMatch? = null,
  val pincodeError: String? = null,
  val savedSortOption: SavedSortOption = SavedSortOption.RECENT,
  val savedPlaces: List<PlaceWithMetrics> = emptyList(),
  val trips: List<TripEntity> = emptyList(),
  val prefs: UserPrefsState? = null,
)

class TravelViewModel(application: Application) : AndroidViewModel(application) {
  private val assetDataSource = AssetDataSource(application)
  private val database = AppDatabase.getInstance(application)
  private val prefsRepo = UserPreferencesRepository(application)
  private val repository = TravelRepository(assetDataSource, database, prefsRepo)
  val locationManager = OfflineLocationManager(application)

  private val rawPlacesFlow = MutableStateFlow<List<Place>>(emptyList())
  private val rawCitiesFlow = MutableStateFlow<List<CityRecord>>(emptyList())
  private val isAssetLoadingFlow = MutableStateFlow(true)
  private val isFetchingGpsFlow = MutableStateFlow(false)
  private val gpsFallbackMessageFlow = MutableStateFlow<String?>(null)
  private val showManualLocationSheetFlow = MutableStateFlow(false)

  private val searchQueryFlow = MutableStateFlow("")
  private val selectedCategoryFlow = MutableStateFlow(PlaceCategory.ALL)
  private val sortOptionFlow = MutableStateFlow(SortOption.RATING)
  private val showAllIndiaFlow = MutableStateFlow(false)
  private val savedSortOptionFlow = MutableStateFlow(SavedSortOption.RECENT)
  private val pincodeResultFlow = MutableStateFlow<PincodeMatch?>(null)
  private val pincodeErrorFlow = MutableStateFlow<String?>(null)

  private data class FilterState(
    val query: String,
    val category: PlaceCategory,
    val sort: SortOption,
    val showAllIndia: Boolean,
    val savedSort: SavedSortOption,
  )

  private data class LocationOverlayState(
    val isAssetLoading: Boolean,
    val isFetchingGps: Boolean,
    val gpsMessage: String?,
    val showManualSheet: Boolean,
    val pincodeMatch: PincodeMatch?,
    val pincodeError: String?,
  )

  private val filterFlow =
    combine(
      searchQueryFlow,
      selectedCategoryFlow,
      sortOptionFlow,
      showAllIndiaFlow,
      savedSortOptionFlow,
    ) { q, cat, sort, allIndia, savedSort ->
      FilterState(q, cat, sort, allIndia, savedSort)
    }

  private val locationOverlayFlow =
    combine(
      isAssetLoadingFlow,
      isFetchingGpsFlow,
      gpsFallbackMessageFlow,
      showManualLocationSheetFlow,
      pincodeResultFlow,
      pincodeErrorFlow,
    ) { arr ->
      LocationOverlayState(
        isAssetLoading = arr[0] as Boolean,
        isFetchingGps = arr[1] as Boolean,
        gpsMessage = arr[2] as String?,
        showManualSheet = arr[3] as Boolean,
        pincodeMatch = arr[4] as PincodeMatch?,
        pincodeError = arr[5] as String?,
      )
    }

  val uiState: StateFlow<ExploreUiState> =
    combine(
      rawPlacesFlow,
      rawCitiesFlow,
      prefsRepo.prefsFlow,
      repository.savedPlaceIdsFlow,
      repository.savedPlaceTimestampsFlow,
      repository.tripsFlow,
      repository.placePhotosFlow,
      filterFlow,
      locationOverlayFlow,
    ) { values ->
      @Suppress("UNCHECKED_CAST")
      val places = values[0] as List<Place>
      @Suppress("UNCHECKED_CAST")
      val cities = values[1] as List<CityRecord>
      val prefs = values[2] as UserPrefsState
      @Suppress("UNCHECKED_CAST")
      val savedIds = values[3] as Set<String>
      @Suppress("UNCHECKED_CAST")
      val savedTimestamps = values[4] as Map<String, Long>
      @Suppress("UNCHECKED_CAST")
      val trips = values[5] as List<TripEntity>
      @Suppress("UNCHECKED_CAST")
      val photoMap = values[6] as Map<String, String>
      val filters = values[7] as FilterState
      val overlay = values[8] as LocationOverlayState

      val enriched = repository.enrichPlaces(places, prefs.origin, savedIds, photoMap)
      val byDistance = enriched.sortedBy { it.straightDistanceKm }

      val promptState =
        when {
          overlay.isFetchingGps -> LocationPromptState.Loading
          !prefs.origin.isConfigured && !prefs.rationaleHandled -> LocationPromptState.NeedsRationale
          else -> LocationPromptState.Ready
        }

      val isSearching = filters.query.isNotBlank()
      val nearbyResolution = repository.resolveNearbyRadius(byDistance)

      val basePool =
        if (isSearching || filters.showAllIndia) {
          enriched
        } else {
          nearbyResolution.places
        }

      val q = filters.query.trim().lowercase()
      val filteredPool =
        basePool.filter { item ->
          val matchesCategory =
            filters.category == PlaceCategory.ALL ||
              item.place.category.equals(filters.category.label, ignoreCase = true)
          val matchesQuery =
            q.isEmpty() ||
              item.place.name.lowercase().contains(q) ||
              item.place.city.lowercase().contains(q) ||
              item.place.state.lowercase().contains(q) ||
              item.place.category.lowercase().contains(q) ||
              item.place.tags.any { it.lowercase().contains(q) }
          matchesCategory && matchesQuery
        }

      val sortedExplore = sortPlaces(filteredPool, filters.sort, prefs.preferredTravelMode)

      val savedFiltered = enriched.filter { it.isSaved }
      val sortedSaved =
        when (filters.savedSort) {
          SavedSortOption.RECENT -> savedFiltered.sortedByDescending { savedTimestamps[it.place.id] ?: 0L }
          SavedSortOption.RATING -> savedFiltered.sortedByDescending { it.place.rating }
          SavedSortOption.DISTANCE -> savedFiltered.sortedBy { it.straightDistanceKm }
        }

      ExploreUiState(
        isLoading = overlay.isAssetLoading || overlay.isFetchingGps,
        locationPromptState = promptState,
        isFetchingGps = overlay.isFetchingGps,
        gpsFallbackMessage = overlay.gpsMessage,
        showManualLocationSheet = overlay.showManualSheet,
        origin = prefs.origin,
        searchQuery = filters.query,
        selectedCategory = filters.category,
        sortOption = filters.sort,
        travelMode = prefs.preferredTravelMode,
        showAllIndia = filters.showAllIndia,
        radiusKm = if (isSearching || filters.showAllIndia) null else nearbyResolution.radiusKm,
        widenedBeyond50Km = !isSearching && !filters.showAllIndia && nearbyResolution.widenedBeyond50Km,
        places = sortedExplore,
        allEnrichedPlaces = enriched,
        cities = cities,
        pincodeResult = overlay.pincodeMatch,
        pincodeError = overlay.pincodeError,
        savedSortOption = filters.savedSort,
        savedPlaces = sortedSaved,
        trips = trips,
        prefs = prefs,
      )
    }.stateIn(
      scope = viewModelScope,
      started = SharingStarted.WhileSubscribed(5000),
      initialValue = ExploreUiState(),
    )

  init {
    viewModelScope.launch {
      val places = repository.loadAllPlaces()
      val cities = repository.loadAllCities()
      // Brief intentional tick so shimmer preview is smooth on first frame
      delay(180)
      rawPlacesFlow.value = places
      rawCitiesFlow.value = cities
      isAssetLoadingFlow.value = false
    }
  }

  private fun sortPlaces(
    list: List<PlaceWithMetrics>,
    sortOption: SortOption,
    mode: TravelMode,
  ): List<PlaceWithMetrics> =
    when (sortOption) {
      SortOption.RATING -> list.sortedWith(compareByDescending<PlaceWithMetrics> { it.place.rating }.thenBy { it.straightDistanceKm })
      SortOption.DISTANCE -> list.sortedBy { it.straightDistanceKm }
      SortOption.TRAVEL_TIME -> list.sortedWith(compareBy<PlaceWithMetrics> { it.minutesFor(mode) }.thenByDescending { it.place.rating })
    }

  fun onSearchQueryChange(query: String) {
    searchQueryFlow.value = query
  }

  fun onCategorySelected(category: PlaceCategory) {
    selectedCategoryFlow.value = category
  }

  fun onSortOptionSelected(option: SortOption) {
    sortOptionFlow.value = option
  }

  fun onToggleShowAllIndia() {
    showAllIndiaFlow.update { !it }
  }

  fun onTravelModeSelected(mode: TravelMode) {
    viewModelScope.launch {
      repository.preferences.setPreferredTravelMode(mode)
    }
  }

  fun onSavedSortSelected(option: SavedSortOption) {
    savedSortOptionFlow.value = option
  }

  fun fetchGpsLocation() {
    viewModelScope.launch {
      isFetchingGpsFlow.value = true
      gpsFallbackMessageFlow.value = null
      val loc = locationManager.fetchDeviceLocation()
      val cities = rawCitiesFlow.value.ifEmpty { repository.loadAllCities() }
      if (loc != null) {
        val label = locationManager.nearestCityLabel(loc.latitude, loc.longitude, cities)
        repository.preferences.saveOrigin(
          latitude = loc.latitude,
          longitude = loc.longitude,
          label = label,
          isGps = true,
        )
        showManualLocationSheetFlow.value = false
      } else {
        repository.preferences.setRationaleHandled(true)
        gpsFallbackMessageFlow.value = "GPS fix unavailable right now — pick a city or pincode below."
        showManualLocationSheetFlow.value = true
      }
      isFetchingGpsFlow.value = false
    }
  }

  fun onRationaleDeclined() {
    viewModelScope.launch {
      repository.preferences.setRationaleHandled(true)
      gpsFallbackMessageFlow.value = null
      showManualLocationSheetFlow.value = true
    }
  }

  fun openManualLocationSheet() {
    gpsFallbackMessageFlow.value = null
    pincodeErrorFlow.value = null
    pincodeResultFlow.value = null
    showManualLocationSheetFlow.value = true
  }

  fun closeManualLocationSheet() {
    viewModelScope.launch {
      showManualLocationSheetFlow.value = false
      if (!uiState.value.origin.isConfigured) {
        // Default gracefully to New Delhi so the app never blocks
        repository.preferences.saveOrigin(28.6139, 77.2090, "New Delhi, Delhi", isGps = false)
      }
    }
  }

  fun selectCity(city: CityRecord) {
    viewModelScope.launch {
      repository.preferences.saveOrigin(
        latitude = city.latitude,
        longitude = city.longitude,
        label = "${city.name}, ${city.state}",
        isGps = false,
      )
      showAllIndiaFlow.value = false
      showManualLocationSheetFlow.value = false
    }
  }

  fun lookupAndApplyPincode(pincode: String) {
    viewModelScope.launch {
      val clean = pincode.trim()
      if (clean.length != 6 || !clean.all { it.isDigit() }) {
        pincodeErrorFlow.value = "Enter a valid 6-digit Indian pincode"
        pincodeResultFlow.value = null
        return@launch
      }
      val match = repository.lookupPincode(clean)
      if (match == null) {
        pincodeErrorFlow.value = "Pincode not found in bundled directory — try picking a city"
        pincodeResultFlow.value = null
      } else {
        pincodeErrorFlow.value = null
        pincodeResultFlow.value = match
        val label =
          if (match.isExact) "${match.city.name} ($clean)"
          else "${match.city.name} area ($clean)"
        repository.preferences.saveOrigin(
          latitude = match.city.latitude,
          longitude = match.city.longitude,
          label = label,
          isGps = false,
        )
        showAllIndiaFlow.value = false
        showManualLocationSheetFlow.value = false
      }
    }
  }

  fun resetLocation() {
    viewModelScope.launch {
      showAllIndiaFlow.value = false
      searchQueryFlow.value = ""
      selectedCategoryFlow.value = PlaceCategory.ALL
      repository.preferences.resetLocation()
    }
  }

  fun toggleSaved(placeId: String, currentlySaved: Boolean) {
    viewModelScope.launch {
      repository.toggleSaved(placeId, currentlySaved)
    }
  }

  fun attachCustomPhoto(placeId: String, uri: Uri) {
    viewModelScope.launch {
      val path = LocalImageHelper.copyPickerPhotoToLocal(getApplication(), placeId, uri)
      if (path != null) {
        repository.savePlacePhoto(placeId, path)
      }
    }
  }

  fun removeCustomPhoto(placeId: String, currentPath: String?) {
    viewModelScope.launch {
      LocalImageHelper.deleteLocalPhoto(currentPath)
      repository.removePlacePhoto(placeId)
    }
  }

  suspend fun createTrip(
    place: PlaceWithMetrics,
    firstName: String,
    lastName: String,
    email: String,
    startDateIso: String,
    endDateIso: String,
    daysCount: Int,
  ): TripEntity {
    return repository.createTrip(
      place = place,
      firstName = firstName,
      lastName = lastName,
      email = email,
      startDateIso = startDateIso,
      endDateIso = endDateIso,
      daysCount = daysCount,
    )
  }

  fun deleteTrip(tripId: Long) {
    viewModelScope.launch {
      repository.deleteTrip(tripId)
    }
  }

  fun restoreTrip(trip: TripEntity) {
    viewModelScope.launch {
      repository.restoreTrip(trip)
    }
  }

  fun saveTravelerDefaults(firstName: String, lastName: String, email: String) {
    viewModelScope.launch {
      repository.preferences.saveTravelerProfile(firstName, lastName, email)
    }
  }

  fun setLocalAlertsEnabled(enabled: Boolean) {
    viewModelScope.launch {
      repository.preferences.setLocalAlertsEnabled(enabled)
    }
  }

  fun clearLocalSavedAndTrips() {
    viewModelScope.launch {
      repository.clearSavedAndTrips()
    }
  }

  fun findPlaceById(placeId: String): PlaceWithMetrics? =
    uiState.value.allEnrichedPlaces.firstOrNull { it.place.id == placeId }
}
