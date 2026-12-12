package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface SavedPlaceDao {
  @Query("SELECT * FROM saved_places ORDER BY savedAtEpochMs DESC")
  fun observeAll(): Flow<List<SavedPlaceEntity>>

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun upsert(entity: SavedPlaceEntity)

  @Query("DELETE FROM saved_places WHERE placeId = :placeId")
  suspend fun deleteById(placeId: String)

  @Query("DELETE FROM saved_places")
  suspend fun clearAll()
}

@Dao
interface TripDao {
  @Query("SELECT * FROM trips ORDER BY startDateIso ASC, createdAtEpochMs DESC")
  fun observeAll(): Flow<List<TripEntity>>

  @Query("SELECT COUNT(*) FROM trips")
  suspend fun getCount(): Int

  @Query("SELECT * FROM trips WHERE id = :id LIMIT 1")
  suspend fun getById(id: Long): TripEntity?

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun insert(entity: TripEntity): Long

  @Query("DELETE FROM trips WHERE id = :id")
  suspend fun deleteById(id: Long)

  @Query("DELETE FROM trips")
  suspend fun clearAll()
}

@Dao
interface PlacePhotoDao {
  @Query("SELECT * FROM place_photos")
  fun observeAll(): Flow<List<PlacePhotoEntity>>

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun upsert(entity: PlacePhotoEntity)

  @Query("DELETE FROM place_photos WHERE placeId = :placeId")
  suspend fun deleteById(placeId: String)
}
