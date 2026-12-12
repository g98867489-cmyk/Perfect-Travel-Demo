package com.example

import com.example.data.model.GeoUtils
import com.example.data.model.TravelMode
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate

class ExampleUnitTest {
  @Test
  fun haversine_and_road_distance_are_accurate() {
    // New Delhi to Taj Mahal Agra ~179 km straight-line
    val straight = GeoUtils.haversineKm(28.6139, 77.2090, 27.1751, 78.0421)
    assertTrue("Expected ~179 km, got $straight", straight in 170.0..190.0)
    val road = GeoUtils.roadDistanceKm(straight)
    assertEquals(straight * 1.35, road, 0.001)
  }

  @Test
  fun travel_time_and_distance_formatting_match_spec() {
    assertEquals("850 m", GeoUtils.formatDistance(0.85))
    assertEquals("18.0 km", GeoUtils.formatDistance(18.0))
    assertEquals("~32 min drive", GeoUtils.formatDuration(32, TravelMode.DRIVE))
    assertEquals("~1 hr 15 min walk", GeoUtils.formatDuration(75, TravelMode.WALK))
    assertEquals("₹1,200", GeoUtils.formatInr(1200))
    assertEquals("18/12/2026", GeoUtils.formatIndianDate(LocalDate.of(2026, 12, 18)))
  }

  @Test
  fun travel_modes_use_correct_speeds() {
    val roadKm = 30.0
    assertEquals(60, GeoUtils.travelMinutes(roadKm, TravelMode.DRIVE))
    assertEquals(69, GeoUtils.travelMinutes(roadKm, TravelMode.TWO_WHEELER))
    assertEquals(400, GeoUtils.travelMinutes(roadKm, TravelMode.WALK))
  }
}
