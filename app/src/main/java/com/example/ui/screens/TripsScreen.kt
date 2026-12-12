package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Luggage
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.data.local.TripEntity
import com.example.data.model.GeoUtils
import com.example.ui.components.CategoryHeroBanner
import com.example.ui.theme.CanvasBg
import com.example.ui.theme.CardSurface
import com.example.ui.theme.EmeraldAccent
import com.example.ui.theme.ErrorRed
import com.example.ui.theme.HairlineDivider
import com.example.ui.theme.InkPrimary
import com.example.ui.theme.InkSecondary
import com.example.ui.theme.SoftChipBg

private enum class TripFilter(val label: String) {
  ALL("All"),
  UPCOMING("Upcoming"),
  PAST("Past"),
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TripsScreen(
  trips: List<TripEntity>,
  onOpenPlaceDetail: (String) -> Unit,
  onReplanTrip: (String) -> Unit,
  onDeleteTrip: (TripEntity) -> Unit,
  onExploreClick: () -> Unit,
  bottomContentPadding: Dp,
  modifier: Modifier = Modifier,
) {
  var filter by remember { mutableStateOf(TripFilter.ALL) }
  var inspectedTrip by remember { mutableStateOf<TripEntity?>(null) }

  val upcoming = remember(trips) { trips.filter { GeoUtils.isUpcomingOrOngoing(it.endDateIso) } }
  val past = remember(trips) { trips.filter { !GeoUtils.isUpcomingOrOngoing(it.endDateIso) } }
  val visibleTrips =
    when (filter) {
      TripFilter.ALL -> upcoming + past.sortedByDescending { it.startDateIso }
      TripFilter.UPCOMING -> upcoming
      TripFilter.PAST -> past.sortedByDescending { it.startDateIso }
    }

  if (inspectedTrip != null) {
    val trip = inspectedTrip!!
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    ModalBottomSheet(
      onDismissRequest = { inspectedTrip = null },
      sheetState = sheetState,
      containerColor = CardSurface,
      shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
    ) {
      Column(
        modifier =
          Modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .padding(horizontal = 22.dp)
            .padding(bottom = 26.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
      ) {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Surface(shape = RoundedCornerShape(50), color = SoftChipBg) {
            Text(
              text = trip.referenceCode,
              style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
              color = InkPrimary,
              modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
            )
          }
          Surface(
            shape = RoundedCornerShape(50),
            color = if (GeoUtils.isUpcomingOrOngoing(trip.endDateIso)) InkPrimary else SoftChipBg,
          ) {
            Text(
              text = GeoUtils.countdownLabel(trip.startDateIso, trip.endDateIso),
              style = MaterialTheme.typography.labelMedium,
              color = if (GeoUtils.isUpcomingOrOngoing(trip.endDateIso)) CardSurface else InkSecondary,
              modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
            )
          }
        }

        Text(trip.placeName, style = MaterialTheme.typography.headlineSmall, color = InkPrimary)
        Text(
          text = "${trip.placeCity}, ${trip.placeState} • ${trip.placeCategory}",
          style = MaterialTheme.typography.bodyMedium,
          color = InkSecondary,
        )

        Surface(shape = RoundedCornerShape(20.dp), color = SoftChipBg, modifier = Modifier.fillMaxWidth()) {
          Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text(
              text = "Traveler: ${trip.firstName} ${trip.lastName}",
              style = MaterialTheme.typography.bodyMedium,
              color = InkPrimary,
            )
            Text(
              text = "Local Email: ${trip.email}",
              style = MaterialTheme.typography.bodySmall,
              color = InkSecondary,
            )
            HorizontalDivider(color = HairlineDivider, modifier = Modifier.padding(vertical = 4.dp))
            Text(
              text = "Dates: ${GeoUtils.formatIndianDate(GeoUtils.parseIsoDate(trip.startDateIso))} – ${GeoUtils.formatIndianDate(GeoUtils.parseIsoDate(trip.endDateIso))} (${trip.daysCount} Days)",
              style = MaterialTheme.typography.bodyMedium,
              color = InkPrimary,
            )
            Text(
              text = "Guided Pass Estimate: ${GeoUtils.formatInr(trip.totalCostInr)}",
              style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
              color = InkPrimary,
            )
          }
        }

        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
          OutlinedButton(
            onClick = {
              inspectedTrip = null
              onOpenPlaceDetail(trip.placeId)
            },
            modifier = Modifier.weight(1f).height(48.dp),
            shape = RoundedCornerShape(50),
          ) {
            Text("Place Info", color = InkPrimary)
          }
          Button(
            onClick = {
              inspectedTrip = null
              onReplanTrip(trip.placeId)
            },
            modifier = Modifier.weight(1f).height(48.dp),
            shape = RoundedCornerShape(50),
            colors = ButtonDefaults.buttonColors(containerColor = InkPrimary, contentColor = CardSurface),
          ) {
            Text("Plan Again")
          }
        }
      }
    }
  }

  Box(
    modifier = modifier.fillMaxSize().background(CanvasBg).statusBarsPadding(),
    contentAlignment = Alignment.TopCenter,
  ) {
    LazyColumn(
      modifier = Modifier.widthIn(max = 600.dp).fillMaxSize(),
      contentPadding = PaddingValues(top = 12.dp, bottom = bottomContentPadding + 20.dp),
      verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
      item(key = "trips_header") {
        Column(modifier = Modifier.padding(horizontal = 20.dp)) {
          Text(
            text = "Your\nTrips",
            style = MaterialTheme.typography.displaySmall,
            color = InkPrimary,
          )
          Spacer(modifier = Modifier.height(4.dp))
          Text(
            text =
              if (trips.isEmpty()) "All planned trips are stored locally on your device"
              else "${upcoming.size} upcoming • ${past.size} past",
            style = MaterialTheme.typography.bodySmall,
            color = InkSecondary,
          )
        }
      }

      if (trips.isNotEmpty()) {
        item(key = "trips_filter_row") {
          Row(
            modifier = Modifier.padding(horizontal = 20.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            TripFilter.entries.forEach { tab ->
              val active = filter == tab
              Surface(
                shape = RoundedCornerShape(50),
                color = if (active) InkPrimary else CardSurface,
                shadowElevation = if (active) 2.dp else 0.dp,
                onClick = { filter = tab },
                modifier = Modifier.testTag("trips_filter_${tab.name}"),
              ) {
                Text(
                  text = tab.label,
                  style = MaterialTheme.typography.labelMedium,
                  color = if (active) CardSurface else InkPrimary,
                  modifier = Modifier.padding(horizontal = 16.dp, vertical = 9.dp),
                )
              }
            }
          }
        }
      }

      if (visibleTrips.isEmpty()) {
        item(key = "trips_empty") {
          Surface(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp),
            shape = RoundedCornerShape(24.dp),
            color = CardSurface,
            shadowElevation = 2.dp,
          ) {
            Column(
              modifier = Modifier.padding(28.dp),
              horizontalAlignment = Alignment.CenterHorizontally,
            ) {
              Box(
                modifier = Modifier.size(64.dp).clip(CircleShape).background(SoftChipBg),
                contentAlignment = Alignment.Center,
              ) {
                Icon(
                  imageVector = Icons.Rounded.Luggage,
                  contentDescription = null,
                  tint = InkPrimary,
                  modifier = Modifier.size(30.dp),
                )
              }
              Spacer(modifier = Modifier.height(14.dp))
              Text(
                text = if (trips.isEmpty()) "No planned trips yet" else "No ${filter.label.lowercase()} trips",
                style = MaterialTheme.typography.titleMedium,
                color = InkPrimary,
              )
              Spacer(modifier = Modifier.height(6.dp))
              Text(
                text = "Open any place and tap Plan Trip to build an offline itinerary.",
                style = MaterialTheme.typography.bodySmall,
                color = InkSecondary,
              )
              Spacer(modifier = Modifier.height(16.dp))
              Button(
                onClick = onExploreClick,
                shape = RoundedCornerShape(50),
                colors = ButtonDefaults.buttonColors(containerColor = InkPrimary, contentColor = CardSurface),
                modifier = Modifier.testTag("trips_explore_cta"),
              ) {
                Text("Find a Destination")
              }
            }
          }
        }
      } else {
        items(visibleTrips, key = { it.id }) { trip ->
          val countdown = GeoUtils.countdownLabel(trip.startDateIso, trip.endDateIso)
          val isUpcoming = GeoUtils.isUpcomingOrOngoing(trip.endDateIso)
          Surface(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp).testTag("trip_card_${trip.id}"),
            shape = RoundedCornerShape(24.dp),
            color = CardSurface,
            shadowElevation = 2.dp,
            onClick = { inspectedTrip = trip },
          ) {
            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
              Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
              ) {
                Box(modifier = Modifier.size(64.dp).clip(RoundedCornerShape(16.dp))) {
                  CategoryHeroBanner(
                    category = trip.placeCategory,
                    iconSize = 26.dp,
                    modifier = Modifier.fillMaxSize(),
                  )
                }

                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                  Text(
                    text = trip.placeName,
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = InkPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                  )
                  Text(
                    text = "${trip.placeCity}, ${trip.placeState}",
                    style = MaterialTheme.typography.bodySmall,
                    color = InkSecondary,
                  )
                  Text(
                    text = "${trip.referenceCode} • ${GeoUtils.formatInr(trip.totalCostInr)}",
                    style = MaterialTheme.typography.labelSmall,
                    color = InkPrimary,
                  )
                }

                Surface(
                  shape = RoundedCornerShape(50),
                  color = if (isUpcoming) EmeraldAccent.copy(alpha = 0.14f) else SoftChipBg,
                ) {
                  Text(
                    text = countdown,
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                    color = if (isUpcoming) EmeraldAccent else InkSecondary,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                  )
                }
              }

              HorizontalDivider(color = HairlineDivider.copy(alpha = 0.7f))

              Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
              ) {
                Row(
                  verticalAlignment = Alignment.CenterVertically,
                  horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                  Icon(Icons.Rounded.CalendarMonth, contentDescription = null, tint = InkSecondary, modifier = Modifier.size(16.dp))
                  Text(
                    text = "${GeoUtils.formatIndianDate(GeoUtils.parseIsoDate(trip.startDateIso))} – ${GeoUtils.formatIndianDate(GeoUtils.parseIsoDate(trip.endDateIso))} (${trip.daysCount}d)",
                    style = MaterialTheme.typography.bodySmall,
                    color = InkSecondary,
                  )
                }

                IconButton(
                  onClick = { onDeleteTrip(trip) },
                  modifier = Modifier.size(36.dp).testTag("delete_trip_${trip.id}"),
                ) {
                  Icon(
                    imageVector = Icons.Rounded.DeleteOutline,
                    contentDescription = "Delete trip",
                    tint = ErrorRed,
                    modifier = Modifier.size(20.dp),
                  )
                }
              }
            }
          }
        }
      }
    }
  }
}
