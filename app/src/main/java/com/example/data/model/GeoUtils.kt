package com.example.data.model

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AccountBalance
import androidx.compose.material.icons.rounded.BeachAccess
import androidx.compose.material.icons.rounded.Castle
import androidx.compose.material.icons.rounded.Forest
import androidx.compose.material.icons.rounded.Landscape
import androidx.compose.material.icons.rounded.Museum
import androidx.compose.material.icons.rounded.Pets
import androidx.compose.material.icons.rounded.Place
import androidx.compose.material.icons.rounded.TempleHindu
import androidx.compose.material.icons.rounded.Terrain
import androidx.compose.material.icons.rounded.Water
import androidx.compose.material.icons.rounded.WaterDrop
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import java.text.NumberFormat
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.time.temporal.ChronoUnit
import java.util.Locale
import kotlin.math.asin
import kotlin.math.cos
import kotlin.math.pow
import kotlin.math.roundToInt
import kotlin.math.sin
import kotlin.math.sqrt

object GeoUtils {
  private const val EARTH_RADIUS_KM = 6371.0
  const val ROAD_FACTOR = 1.35
  val IST_ZONE: ZoneId = ZoneId.of("Asia/Kolkata")
  val INDIAN_DATE_FORMATTER: DateTimeFormatter = DateTimeFormatter.ofPattern("dd/MM/yyyy", Locale.ENGLISH)
  val CHIP_DATE_FORMATTER: DateTimeFormatter = DateTimeFormatter.ofPattern("EEE, d MMM yyyy", Locale.ENGLISH)

  fun haversineKm(lat1: Double, lon1: Double, lat2: Double, lon2: Double): Double {
    val dLat = Math.toRadians(lat2 - lat1)
    val dLon = Math.toRadians(lon2 - lon1)
    val rLat1 = Math.toRadians(lat1)
    val rLat2 = Math.toRadians(lat2)

    val a = sin(dLat / 2).pow(2) + cos(rLat1) * cos(rLat2) * sin(dLon / 2).pow(2)
    val c = 2 * asin(sqrt(a.coerceIn(0.0, 1.0)))
    return EARTH_RADIUS_KM * c
  }

  fun roadDistanceKm(straightKm: Double): Double = straightKm * ROAD_FACTOR

  fun travelMinutes(roadKm: Double, mode: TravelMode): Int {
    if (roadKm <= 0.0) return 1
    return ((roadKm / mode.speedKmH) * 60.0).roundToInt().coerceAtLeast(1)
  }

  fun formatDistance(distanceKm: Double): String {
    return if (distanceKm < 1.0) {
      val metres = (distanceKm * 1000.0).roundToInt().coerceAtLeast(10)
      "$metres m"
    } else {
      String.format(Locale.US, "%.1f km", distanceKm)
    }
  }

  fun formatDuration(minutes: Int, mode: TravelMode? = null): String {
    val durationText =
      if (minutes < 60) {
        "$minutes min"
      } else {
        val hrs = minutes / 60
        val rem = minutes % 60
        if (rem == 0) "${hrs} hr" else "${hrs} hr ${rem} min"
      }
    return if (mode != null) {
      "~$durationText ${mode.shortUnit}"
    } else {
      "~$durationText"
    }
  }

  fun formatInr(amount: Int): String {
    val nf = NumberFormat.getNumberInstance(Locale("en", "IN"))
    return "₹${nf.format(amount)}"
  }

  fun estimateTripCostInr(place: Place): Int {
    val entryAmount = place.entryFee.filter { it.isDigit() }.toIntOrNull() ?: 0
    val baseGuidedPass =
      when (place.category.lowercase(Locale.ENGLISH)) {
        "wildlife" -> 1600
        "hill station" -> 1350
        "lake" -> 1200
        "historic", "monument", "fort" -> 1050
        "waterfall", "nature" -> 950
        "beach" -> 900
        "museum", "temple" -> 850
        else -> 1100
      }
    return baseGuidedPass + entryAmount
  }

  fun todayIst(): LocalDate = LocalDate.now(IST_ZONE)

  fun defaultWeekendRangeIst(): Pair<LocalDate, LocalDate> {
    val today = todayIst()
    // Find Friday of this week (or upcoming Friday if Saturday/Sunday already passed? Keep Fri-Sun of current week if Fri/Sat/Sun, or upcoming Fri-Sun)
    val dayOfWeek = today.dayOfWeek.value // 1=Mon .. 7=Sun
    val friday =
      when {
        dayOfWeek <= 5 -> today.plusDays((5 - dayOfWeek).toLong())
        dayOfWeek == 6 -> today.plusDays(6) // next Fri so it's never a past start date
        else -> today.plusDays(5)
      }
    val sunday = friday.plusDays(2)
    return friday to sunday
  }

  fun parseIsoDate(iso: String): LocalDate = LocalDate.parse(iso)

  fun formatIndianDate(date: LocalDate): String = date.format(INDIAN_DATE_FORMATTER)

  fun formatChipDate(date: LocalDate): String = date.format(CHIP_DATE_FORMATTER)

  fun epochMillisToIstDate(millis: Long): LocalDate =
    Instant.ofEpochMilli(millis).atZone(IST_ZONE).toLocalDate()

  fun istDateToEpochMillis(date: LocalDate): Long =
    date.atStartOfDay(IST_ZONE).toInstant().toEpochMilli()

  fun countdownLabel(startIso: String, endIso: String): String {
    val today = todayIst()
    val start = parseIsoDate(startIso)
    val end = parseIsoDate(endIso)
    return when {
      today.isAfter(end) -> {
        val daysAgo = ChronoUnit.DAYS.between(end, today)
        if (daysAgo == 1L) "ended yesterday" else "ended $daysAgo days ago"
      }
      !today.isBefore(start) && !today.isAfter(end) -> "Ongoing now"
      else -> {
        val daysUntil = ChronoUnit.DAYS.between(today, start)
        when (daysUntil) {
          0L -> "Today"
          1L -> "in 1 day"
          else -> "in $daysUntil days"
        }
      }
    }
  }

  fun isUpcomingOrOngoing(endIso: String): Boolean {
    val today = todayIst()
    val end = parseIsoDate(endIso)
    return !today.isAfter(end)
  }

  fun generateReferenceCode(existingCount: Int): String {
    val now = todayIst()
    val yy = (now.year % 100).toString().padStart(2, '0')
    val mm = now.monthValue.toString().padStart(2, '0')
    val seq = (existingCount + 14).toString().padStart(3, '0')
    return "PT-$yy$mm-$seq"
  }

  fun paletteForCategory(category: String): CategoryPalette =
    when (category.lowercase(Locale.ENGLISH)) {
      "monument" -> CategoryPalette(
        startColor = Color(0xFF4A3B32),
        midColor = Color(0xFF8E6D57),
        endColor = Color(0xFFD2B49A),
        accentColor = Color(0xFFF6E7D7),
      )
      "historic" -> CategoryPalette(
        startColor = Color(0xFF5D3A29),
        midColor = Color(0xFFA06344),
        endColor = Color(0xFFD9A685),
        accentColor = Color(0xFFF8EAE0),
      )
      "nature" -> CategoryPalette(
        startColor = Color(0xFF1A4331),
        midColor = Color(0xFF2D6A4F),
        endColor = Color(0xFF74A88E),
        accentColor = Color(0xFFE3F2EA),
      )
      "temple" -> CategoryPalette(
        startColor = Color(0xFF6B3219),
        midColor = Color(0xFFB55D2B),
        endColor = Color(0xFFE29D5C),
        accentColor = Color(0xFFFFEFE0),
      )
      "beach" -> CategoryPalette(
        startColor = Color(0xFF0E4D64),
        midColor = Color(0xFF26819E),
        endColor = Color(0xFF7AC2D4),
        accentColor = Color(0xFFE0F6FA),
      )
      "waterfall" -> CategoryPalette(
        startColor = Color(0xFF154354),
        midColor = Color(0xFF2A7385),
        endColor = Color(0xFF6BB2BF),
        accentColor = Color(0xFFE2F5F7),
      )
      "lake" -> CategoryPalette(
        startColor = Color(0xFF1E3F5A),
        midColor = Color(0xFF3E708F),
        endColor = Color(0xFF83B0C7),
        accentColor = Color(0xFFE4F1F7),
      )
      "wildlife" -> CategoryPalette(
        startColor = Color(0xFF2C3E1F),
        midColor = Color(0xFF4E6B31),
        endColor = Color(0xFF8DA662),
        accentColor = Color(0xFFEEF4E2),
      )
      "hill station" -> CategoryPalette(
        startColor = Color(0xFF253B47),
        midColor = Color(0xFF4B6D7E),
        endColor = Color(0xFF8FAEC0),
        accentColor = Color(0xFFEAF2F7),
      )
      "fort" -> CategoryPalette(
        startColor = Color(0xFF5A3727),
        midColor = Color(0xFF935A3D),
        endColor = Color(0xFFC98E6B),
        accentColor = Color(0xFFF9ECE2),
      )
      "museum" -> CategoryPalette(
        startColor = Color(0xFF333645),
        midColor = Color(0xFF585E75),
        endColor = Color(0xFF959CB3),
        accentColor = Color(0xFFECEEF5),
      )
      else -> CategoryPalette(
        startColor = Color(0xFF233742),
        midColor = Color(0xFF47697D),
        endColor = Color(0xFF85A5B8),
        accentColor = Color(0xFFE8F1F5),
      )
    }

  fun iconForCategory(category: String): ImageVector =
    when (category.lowercase(Locale.ENGLISH)) {
      "monument" -> Icons.Rounded.AccountBalance
      "historic" -> Icons.Rounded.AccountBalance
      "nature" -> Icons.Rounded.Forest
      "temple" -> Icons.Rounded.TempleHindu
      "beach" -> Icons.Rounded.BeachAccess
      "waterfall" -> Icons.Rounded.WaterDrop
      "lake" -> Icons.Rounded.Water
      "wildlife" -> Icons.Rounded.Pets
      "hill station" -> Icons.Rounded.Terrain
      "fort" -> Icons.Rounded.Castle
      "museum" -> Icons.Rounded.Museum
      "all places" -> Icons.Rounded.Landscape
      else -> Icons.Rounded.Place
    }
}
