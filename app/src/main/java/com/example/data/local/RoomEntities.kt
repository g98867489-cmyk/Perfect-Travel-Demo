package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "saved_places")
data class SavedPlaceEntity(
  @PrimaryKey val placeId: String,
  val savedAtEpochMs: Long = System.currentTimeMillis(),
)

@Entity(tableName = "trips")
data class TripEntity(
  @PrimaryKey(autoGenerate = true) val id: Long = 0L,
  val referenceCode: String,
  val placeId: String,
  val placeName: String,
  val placeCity: String,
  val placeState: String,
  val placeCategory: String,
  val placeRating: Double,
  val firstName: String,
  val lastName: String,
  val email: String,
  val startDateIso: String,
  val endDateIso: String,
  val daysCount: Int,
  val totalCostInr: Int,
  val createdAtEpochMs: Long = System.currentTimeMillis(),
)

@Entity(tableName = "place_photos")
data class PlacePhotoEntity(
  @PrimaryKey val placeId: String,
  val localFilePath: String,
  val updatedAtEpochMs: Long = System.currentTimeMillis(),
)
