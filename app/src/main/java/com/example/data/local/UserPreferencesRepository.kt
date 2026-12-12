package com.example.data.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.doublePreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.data.model.TravelMode
import com.example.data.model.UserOrigin
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "perfect_travel_prefs")

data class UserPrefsState(
  val origin: UserOrigin,
  val rationaleHandled: Boolean,
  val preferredTravelMode: TravelMode,
  val defaultFirstName: String,
  val defaultLastName: String,
  val defaultEmail: String,
  val localAlertsEnabled: Boolean,
)

class UserPreferencesRepository(private val context: Context) {

  private object Keys {
    val ORIGIN_LAT = doublePreferencesKey("origin_lat")
    val ORIGIN_LON = doublePreferencesKey("origin_lon")
    val ORIGIN_LABEL = stringPreferencesKey("origin_label")
    val ORIGIN_IS_GPS = booleanPreferencesKey("origin_is_gps")
    val ORIGIN_CONFIGURED = booleanPreferencesKey("origin_configured")
    val RATIONALE_HANDLED = booleanPreferencesKey("rationale_handled")
    val TRAVEL_MODE = stringPreferencesKey("travel_mode")
    val FIRST_NAME = stringPreferencesKey("first_name")
    val LAST_NAME = stringPreferencesKey("last_name")
    val EMAIL = stringPreferencesKey("email")
    val LOCAL_ALERTS = booleanPreferencesKey("local_alerts")
  }

  val prefsFlow: Flow<UserPrefsState> =
    context.dataStore.data.map { prefs ->
      val configured = prefs[Keys.ORIGIN_CONFIGURED] ?: false
      val origin =
        UserOrigin(
          latitude = prefs[Keys.ORIGIN_LAT] ?: 28.6139,
          longitude = prefs[Keys.ORIGIN_LON] ?: 77.2090,
          label = prefs[Keys.ORIGIN_LABEL] ?: "New Delhi, Delhi",
          isGps = prefs[Keys.ORIGIN_IS_GPS] ?: false,
          isConfigured = configured,
        )
      val modeName = prefs[Keys.TRAVEL_MODE] ?: TravelMode.DRIVE.name
      val mode = TravelMode.entries.firstOrNull { it.name == modeName } ?: TravelMode.DRIVE
      UserPrefsState(
        origin = origin,
        rationaleHandled = prefs[Keys.RATIONALE_HANDLED] ?: false,
        preferredTravelMode = mode,
        defaultFirstName = prefs[Keys.FIRST_NAME] ?: "",
        defaultLastName = prefs[Keys.LAST_NAME] ?: "",
        defaultEmail = prefs[Keys.EMAIL] ?: "",
        localAlertsEnabled = prefs[Keys.LOCAL_ALERTS] ?: true,
      )
    }

  suspend fun saveOrigin(latitude: Double, longitude: Double, label: String, isGps: Boolean) {
    context.dataStore.edit { prefs ->
      prefs[Keys.ORIGIN_LAT] = latitude
      prefs[Keys.ORIGIN_LON] = longitude
      prefs[Keys.ORIGIN_LABEL] = label
      prefs[Keys.ORIGIN_IS_GPS] = isGps
      prefs[Keys.ORIGIN_CONFIGURED] = true
      prefs[Keys.RATIONALE_HANDLED] = true
    }
  }

  suspend fun setRationaleHandled(handled: Boolean) {
    context.dataStore.edit { prefs ->
      prefs[Keys.RATIONALE_HANDLED] = handled
    }
  }

  suspend fun resetLocation() {
    context.dataStore.edit { prefs ->
      prefs[Keys.ORIGIN_CONFIGURED] = false
      prefs[Keys.ORIGIN_IS_GPS] = false
      prefs[Keys.RATIONALE_HANDLED] = false
    }
  }

  suspend fun setPreferredTravelMode(mode: TravelMode) {
    context.dataStore.edit { prefs ->
      prefs[Keys.TRAVEL_MODE] = mode.name
    }
  }

  suspend fun saveTravelerProfile(firstName: String, lastName: String, email: String) {
    context.dataStore.edit { prefs ->
      prefs[Keys.FIRST_NAME] = firstName.trim()
      prefs[Keys.LAST_NAME] = lastName.trim()
      prefs[Keys.EMAIL] = email.trim()
    }
  }

  suspend fun setLocalAlertsEnabled(enabled: Boolean) {
    context.dataStore.edit { prefs ->
      prefs[Keys.LOCAL_ALERTS] = enabled
    }
  }
}
