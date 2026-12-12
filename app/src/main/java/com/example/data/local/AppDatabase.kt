package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
  entities = [SavedPlaceEntity::class, TripEntity::class, PlacePhotoEntity::class],
  version = 1,
  exportSchema = false,
)
abstract class AppDatabase : RoomDatabase() {
  abstract fun savedPlaceDao(): SavedPlaceDao
  abstract fun tripDao(): TripDao
  abstract fun placePhotoDao(): PlacePhotoDao

  companion object {
    @Volatile
    private var INSTANCE: AppDatabase? = null

    fun getInstance(context: Context): AppDatabase {
      return INSTANCE ?: synchronized(this) {
        INSTANCE ?: Room.databaseBuilder(
          context.applicationContext,
          AppDatabase::class.java,
          "perfect_travel.db",
        ).build().also { INSTANCE = it }
      }
    }
  }
}
