package com.example.data.local

import com.example.data.model.CityRecord
import com.example.data.model.GeoUtils
import com.example.data.model.Place
import com.example.data.model.PlaceWithMetrics
import com.example.data.model.RadiusResolution
import com.example.data.model.TravelMode
import com.example.data.model.UserOrigin
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class TravelRepository(
  private val assetDataSource: AssetDataSource,
  private val database: AppDatabase,
  val preferences: UserPreferencesRepository,
) {
  private val savedDao = database.savedPlaceDao()
  private val tripDao = database.tripDao()
  private val photoDao = database.placePhotoDao()

  val savedPlaceIdsFlow: Flow<Set<String>> =
    savedDao.observeAll().map { list -> list.map { it.placeId }.toSet() }

  val savedPlaceTimestampsFlow: Flow<Map<String, Long>> =
    savedDao.observeAll().map { list -> list.associate { it.placeId to it.savedAtEpochMs } }

  val tripsFlow: Flow<List<TripEntity>> = tripDao.observeAll()

  val placePhotosFlow: Flow<Map<String, String>> =
    photoDao.observeAll().map { list -> list.associate { it.placeId to it.localFilePath } }

  suspend fun loadAllPlaces(): List<Place> = assetDataSource.getPlaces()

  suspend fun loadAllCities(): List<CityRecord> = assetDataSource.getCities()

  suspend fun lookupPincode(pincode: String): PincodeMatch? = assetDataSource.lookupByPincode(pincode)

  suspend fun toggleSaved(placeId: String, currentlySaved: Boolean) {
    if (currentlySaved) {
      savedDao.deleteById(placeId)
    } else {
      savedDao.upsert(SavedPlaceEntity(placeId = placeId))
    }
  }

  suspend fun savePlacePhoto(placeId: String, localPath: String) {
    photoDao.upsert(PlacePhotoEntity(placeId = placeId, localFilePath = localPath))
  }

  suspend fun removePlacePhoto(placeId: String) {
    photoDao.deleteById(placeId)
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
    val existingCount = tripDao.getCount()
    val refCode = GeoUtils.generateReferenceCode(existingCount)
    val entity =
      TripEntity(
        referenceCode = refCode,
        placeId = place.place.id,
        placeName = place.place.name,
        placeCity = place.place.city,
        placeState = place.place.state,
        placeCategory = place.place.category,
        placeRating = place.place.rating,
        firstName = firstName.trim(),
        lastName = lastName.trim(),
        email = email.trim(),
        startDateIso = startDateIso,
        endDateIso = endDateIso,
        daysCount = daysCount,
        totalCostInr = place.estimatedTripInr,
      )
    val rowId = tripDao.insert(entity)
    preferences.saveTravelerProfile(firstName, lastName, email)
    return entity.copy(id = rowId)
  }

  suspend fun restoreTrip(trip: TripEntity) {
    tripDao.insert(trip)
  }

  suspend fun deleteTrip(tripId: Long) {
    tripDao.deleteById(tripId)
  }

  suspend fun getTripById(tripId: Long): TripEntity? = tripDao.getById(tripId)

  suspend fun clearSavedAndTrips() {
    savedDao.clearAll()
    tripDao.clearAll()
  }

  fun enrichPlaces(
    places: List<Place>,
    origin: UserOrigin,
    savedIds: Set<String>,
    photoMap: Map<String, String>,
  ): List<PlaceWithMetrics> {
    return places.map { place ->
      val straight = GeoUtils.haversineKm(origin.latitude, origin.longitude, place.latitude, place.longitude)
      val road = GeoUtils.roadDistanceKm(straight)
      PlaceWithMetrics(
        place = place,
        straightDistanceKm = straight,
        roadDistanceKm = road,
        walkMinutes = GeoUtils.travelMinutes(road, TravelMode.WALK),
        twoWheelerMinutes = GeoUtils.travelMinutes(road, TravelMode.TWO_WHEELER),
        driveMinutes = GeoUtils.travelMinutes(road, TravelMode.DRIVE),
        estimatedTripInr = GeoUtils.estimateTripCostInr(place),
        isSaved = place.id in savedIds,
        customPhotoPath = photoMap[place.id],
      )
    }
  }

  fun resolveNearbyRadius(sortedByDistance: List<PlaceWithMetrics>): RadiusResolution {
    if (sortedByDistance.isEmpty()) {
      return RadiusResolution(places = emptyList(), radiusKm = 50, widenedBeyond50Km = false)
    }
    val within50 = sortedByDistance.filter { it.straightDistanceKm <= 50.0 }
    if (within50.isNotEmpty()) {
      return RadiusResolution(places = within50, radiusKm = 50, widenedBeyond50Km = false)
    }
    val within150 = sortedByDistance.filter { it.straightDistanceKm <= 150.0 }
    if (within150.isNotEmpty()) {
      return RadiusResolution(places = within150, radiusKm = 150, widenedBeyond50Km = true)
    }
    val within500 = sortedByDistance.filter { it.straightDistanceKm <= 500.0 }
    if (within500.isNotEmpty()) {
      return RadiusResolution(places = within500, radiusKm = 500, widenedBeyond50Km = true)
    }
    return RadiusResolution(
      places = sortedByDistance.take(15),
      radiusKm = null,
      widenedBeyond50Km = true,
    )
  }
}
