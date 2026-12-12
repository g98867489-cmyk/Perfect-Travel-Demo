package com.example.data.local

import android.content.Context
import com.example.data.model.CityRecord
import com.example.data.model.Place
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.Json

class AssetDataSource(private val context: Context) {
  private val json = Json { ignoreUnknownKeys = true }

  @Volatile
  private var cachedPlaces: List<Place>? = null

  @Volatile
  private var cachedCities: List<CityRecord>? = null

  suspend fun getPlaces(): List<Place> {
    cachedPlaces?.let { return it }
    return withContext(Dispatchers.IO) {
      val raw = context.assets.open("places.json").bufferedReader().use { it.readText() }
      val parsed = json.decodeFromString<List<Place>>(raw)
      cachedPlaces = parsed
      parsed
    }
  }

  suspend fun getCities(): List<CityRecord> {
    cachedCities?.let { return it }
    return withContext(Dispatchers.IO) {
      val raw = context.assets.open("cities.json").bufferedReader().use { it.readText() }
      val parsed = json.decodeFromString<List<CityRecord>>(raw)
      cachedCities = parsed
      parsed
    }
  }

  suspend fun lookupByPincode(rawPincode: String): PincodeMatch? {
    val clean = rawPincode.trim()
    if (clean.length != 6 || !clean.all { it.isDigit() }) return null
    val cities = getCities()

    // 1. Exact 6-digit pincode match
    cities.firstOrNull { clean in it.pincodes }?.let { city ->
      return PincodeMatch(city = city, isExact = true)
    }

    // 2. 3-digit postal sorting prefix match
    val prefix3 = clean.take(3)
    cities.firstOrNull { it.prefix == prefix3 }?.let { city ->
      return PincodeMatch(city = city, isExact = false)
    }

    // 3. 2-digit Indian postal circle match
    val prefix2 = clean.take(2)
    val circleCityName =
      when (prefix2) {
        "11" -> "New Delhi"
        "14", "15" -> "Amritsar"
        "16" -> "Chandigarh"
        "17" -> "Shimla"
        "18", "19" -> "Srinagar"
        "22" -> "Lucknow"
        "24", "26" -> "Dehradun"
        "28" -> "Agra"
        "30", "32", "34" -> "Jaipur"
        "31" -> "Udaipur"
        "38" -> "Ahmedabad"
        "39" -> "Vadodara"
        "40" -> "Mumbai"
        "41" -> "Pune"
        "43" -> "Aurangabad"
        "45" -> "Indore"
        "46" -> "Bhopal"
        "50" -> "Hyderabad"
        "51" -> "Tirupati"
        "53" -> "Visakhapatnam"
        "56" -> "Bengaluru"
        "57" -> "Mysuru"
        "60" -> "Chennai"
        "62" -> "Madurai"
        "68" -> "Kochi"
        "69" -> "Thiruvananthapuram"
        "70" -> "Kolkata"
        "73" -> "Darjeeling"
        "75" -> "Bhubaneswar"
        "78" -> "Guwahati"
        "79" -> "Shillong"
        else -> null
      }
    val circleCity = circleCityName?.let { name -> cities.firstOrNull { it.name == name } }
    return circleCity?.let { PincodeMatch(city = it, isExact = false) }
  }
}

data class PincodeMatch(
  val city: CityRecord,
  val isExact: Boolean,
)
