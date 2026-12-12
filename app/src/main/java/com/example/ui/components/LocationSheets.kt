package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.LocationOn
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material.icons.rounded.AirplanemodeActive
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.LocationCity
import androidx.compose.material.icons.rounded.MyLocation
import androidx.compose.material.icons.rounded.PinDrop
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.TabRowDefaults.SecondaryIndicator
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.local.TripEntity
import com.example.data.model.CityRecord
import com.example.data.model.GeoUtils
import com.example.ui.theme.AmberBannerBg
import com.example.ui.theme.AmberBannerInk
import com.example.ui.theme.CanvasBg
import com.example.ui.theme.CardSurface
import com.example.ui.theme.EmeraldAccent
import com.example.ui.theme.ErrorRed
import com.example.ui.theme.HairlineDivider
import com.example.ui.theme.InkPrimary
import com.example.ui.theme.InkSecondary
import com.example.ui.theme.SoftChipBg

@Composable
fun LocationRationaleScreen(
  onAllowClick: () -> Unit,
  onNotNowClick: () -> Unit,
  modifier: Modifier = Modifier,
) {
  Box(
    modifier =
      modifier
        .fillMaxSize()
        .background(CanvasBg)
        .statusBarsPadding()
        .navigationBarsPadding()
        .padding(24.dp),
    contentAlignment = Alignment.Center,
  ) {
    Surface(
      modifier = Modifier.widthIn(max = 460.dp).fillMaxWidth(),
      shape = RoundedCornerShape(28.dp),
      color = CardSurface,
      shadowElevation = 6.dp,
    ) {
      Column(
        modifier = Modifier.padding(28.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
      ) {
        Box(
          modifier =
            Modifier
              .size(72.dp)
              .clip(CircleShape)
              .background(SoftChipBg),
          contentAlignment = Alignment.Center,
        ) {
          Icon(
            imageVector = Icons.Rounded.MyLocation,
            contentDescription = null,
            tint = InkPrimary,
            modifier = Modifier.size(34.dp),
          )
        }

        Spacer(modifier = Modifier.height(20.dp))

        Text(
          text = stringResource(R.string.location_rationale_title),
          style = MaterialTheme.typography.headlineMedium,
          color = InkPrimary,
          textAlign = TextAlign.Center,
        )

        Spacer(modifier = Modifier.height(12.dp))

        Text(
          text = stringResource(R.string.location_rationale_subtitle),
          style = MaterialTheme.typography.bodyMedium,
          color = InkSecondary,
          textAlign = TextAlign.Center,
        )

        Spacer(modifier = Modifier.height(16.dp))

        Surface(
          shape = RoundedCornerShape(16.dp),
          color = SoftChipBg,
          modifier = Modifier.fillMaxWidth(),
        ) {
          Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
          ) {
            Icon(
              imageVector = Icons.Rounded.AirplanemodeActive,
              contentDescription = null,
              tint = EmeraldAccent,
              modifier = Modifier.size(18.dp),
            )
            Text(
              text = "100% offline • Works in Airplane Mode • No data leaves your phone",
              style = MaterialTheme.typography.bodySmall,
              color = InkPrimary,
            )
          }
        }

        Spacer(modifier = Modifier.height(24.dp))

        Button(
          onClick = onAllowClick,
          modifier =
            Modifier
              .fillMaxWidth()
              .height(54.dp)
              .testTag("rationale_allow_button"),
          shape = RoundedCornerShape(50),
          colors = ButtonDefaults.buttonColors(containerColor = InkPrimary, contentColor = CardSurface),
        ) {
          Text(
            text = stringResource(R.string.allow),
            style = MaterialTheme.typography.labelLarge,
          )
        }

        Spacer(modifier = Modifier.height(10.dp))

        OutlinedButton(
          onClick = onNotNowClick,
          modifier =
            Modifier
              .fillMaxWidth()
              .height(52.dp)
              .testTag("rationale_not_now_button"),
          shape = RoundedCornerShape(50),
          colors = ButtonDefaults.outlinedButtonColors(contentColor = InkPrimary),
        ) {
          Text(
            text = "${stringResource(R.string.not_now)} — Pick City / Pincode",
            style = MaterialTheme.typography.labelLarge,
          )
        }
      }
    }
  }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun ManualLocationBottomSheet(
  cities: List<CityRecord>,
  fallbackMessage: String?,
  pincodeError: String?,
  onSelectCity: (CityRecord) -> Unit,
  onSubmitPincode: (String) -> Unit,
  onTryGpsAgain: () -> Unit,
  onDismiss: () -> Unit,
) {
  val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
  var selectedTab by remember { mutableIntStateOf(0) }
  var cityFilter by remember { mutableStateOf("") }
  var pincodeInput by remember { mutableStateOf("") }

  val filteredCities =
    remember(cities, cityFilter) {
      val q = cityFilter.trim().lowercase()
      if (q.isEmpty()) cities
      else cities.filter { it.name.lowercase().contains(q) || it.state.lowercase().contains(q) }
    }

  val samplePincodes =
    remember {
      listOf(
        "110001" to "New Delhi",
        "400001" to "Mumbai",
        "560001" to "Bengaluru",
        "263001" to "Nainital",
        "302001" to "Jaipur",
        "682001" to "Kochi",
      )
    }

  ModalBottomSheet(
    onDismissRequest = onDismiss,
    sheetState = sheetState,
    containerColor = CardSurface,
    shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
  ) {
    Column(
      modifier =
        Modifier
          .fillMaxWidth()
          .navigationBarsPadding()
          .padding(horizontal = 20.dp)
          .padding(bottom = 20.dp),
    ) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Column(modifier = Modifier.weight(1f)) {
          Text(
            text = "Choose Your Location",
            style = MaterialTheme.typography.headlineSmall,
            color = InkPrimary,
          )
          Text(
            text = "Pick from 40 Indian cities or enter a 6-digit pincode",
            style = MaterialTheme.typography.bodySmall,
            color = InkSecondary,
          )
        }
        IconButton(
          onClick = onDismiss,
          modifier = Modifier.testTag("close_manual_location"),
        ) {
          Icon(Icons.Rounded.Close, contentDescription = "Close", tint = InkPrimary)
        }
      }

      if (!fallbackMessage.isNullOrBlank()) {
        Spacer(modifier = Modifier.height(10.dp))
        Surface(
          shape = RoundedCornerShape(14.dp),
          color = AmberBannerBg,
          modifier = Modifier.fillMaxWidth(),
        ) {
          Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
          ) {
            Text(
              text = fallbackMessage,
              style = MaterialTheme.typography.bodySmall,
              color = AmberBannerInk,
              modifier = Modifier.weight(1f),
            )
            Text(
              text = "Retry GPS",
              style = MaterialTheme.typography.labelMedium,
              color = InkPrimary,
              modifier =
                Modifier
                  .clip(RoundedCornerShape(8.dp))
                  .clickable(onClick = onTryGpsAgain)
                  .padding(horizontal = 8.dp, vertical = 4.dp),
            )
          }
        }
      }

      Spacer(modifier = Modifier.height(12.dp))

      TabRow(
        selectedTabIndex = selectedTab,
        containerColor = CardSurface,
        contentColor = InkPrimary,
        indicator = { tabPositions ->
          SecondaryIndicator(
            modifier = Modifier.tabIndicatorOffset(tabPositions[selectedTab]),
            color = InkPrimary,
          )
        },
      ) {
        Tab(
          selected = selectedTab == 0,
          onClick = { selectedTab = 0 },
          modifier = Modifier.testTag("tab_city_picker"),
          text = { Text("Cities (${cities.size})") },
        )
        Tab(
          selected = selectedTab == 1,
          onClick = { selectedTab = 1 },
          modifier = Modifier.testTag("tab_pincode_picker"),
          text = { Text("Pincode") },
        )
      }

      Spacer(modifier = Modifier.height(14.dp))

      if (selectedTab == 0) {
        OutlinedTextField(
          value = cityFilter,
          onValueChange = { cityFilter = it },
          placeholder = { Text("Filter 40 Indian cities…") },
          leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null, tint = InkSecondary) },
          singleLine = true,
          shape = RoundedCornerShape(50),
          colors =
            OutlinedTextFieldDefaults.colors(
              focusedContainerColor = SoftChipBg,
              unfocusedContainerColor = SoftChipBg,
              focusedBorderColor = InkPrimary,
              unfocusedBorderColor = HairlineDivider,
            ),
          modifier = Modifier.fillMaxWidth().testTag("city_filter_input"),
        )

        Spacer(modifier = Modifier.height(10.dp))

        LazyColumn(
          modifier = Modifier.fillMaxWidth().heightIn(min = 220.dp, max = 360.dp),
          contentPadding = PaddingValues(vertical = 4.dp),
        ) {
          items(filteredCities, key = { "${it.name}_${it.state}" }) { city ->
            Row(
              modifier =
                Modifier
                  .fillMaxWidth()
                  .clip(RoundedCornerShape(14.dp))
                  .clickable { onSelectCity(city) }
                  .padding(horizontal = 12.dp, vertical = 12.dp)
                  .testTag("city_row_${city.name}"),
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.SpaceBetween,
            ) {
              Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
              ) {
                Box(
                  modifier = Modifier.size(36.dp).clip(CircleShape).background(SoftChipBg),
                  contentAlignment = Alignment.Center,
                ) {
                  Icon(
                    imageVector = Icons.Rounded.LocationCity,
                    contentDescription = null,
                    tint = InkPrimary,
                    modifier = Modifier.size(18.dp),
                  )
                }
                Column {
                  Text(
                    text = city.name,
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                    color = InkPrimary,
                  )
                  Text(
                    text = city.state,
                    style = MaterialTheme.typography.bodySmall,
                    color = InkSecondary,
                  )
                }
              }
              Text(
                text = city.pincodes.firstOrNull() ?: "",
                style = MaterialTheme.typography.labelSmall,
                color = InkSecondary,
              )
            }
            HorizontalDivider(color = HairlineDivider.copy(alpha = 0.6f))
          }
        }
      } else {
        OutlinedTextField(
          value = pincodeInput,
          onValueChange = { raw ->
            val digits = raw.filter { it.isDigit() }.take(6)
            pincodeInput = digits
          },
          label = { Text("6-digit Indian Pincode") },
          placeholder = { Text("e.g. 263001") },
          leadingIcon = { Icon(Icons.Rounded.PinDrop, contentDescription = null, tint = InkSecondary) },
          isError = pincodeError != null,
          supportingText = pincodeError?.let { err -> { Text(err, color = ErrorRed) } },
          singleLine = true,
          keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number, imeAction = ImeAction.Done),
          keyboardActions = KeyboardActions(onDone = { onSubmitPincode(pincodeInput) }),
          shape = RoundedCornerShape(18.dp),
          colors =
            OutlinedTextFieldDefaults.colors(
              focusedContainerColor = SoftChipBg,
              unfocusedContainerColor = SoftChipBg,
              focusedBorderColor = InkPrimary,
              unfocusedBorderColor = HairlineDivider,
            ),
          modifier = Modifier.fillMaxWidth().testTag("pincode_input"),
        )

        Spacer(modifier = Modifier.height(12.dp))

        Button(
          onClick = { onSubmitPincode(pincodeInput) },
          modifier = Modifier.fillMaxWidth().height(50.dp).testTag("apply_pincode_button"),
          shape = RoundedCornerShape(50),
          colors = ButtonDefaults.buttonColors(containerColor = InkPrimary, contentColor = CardSurface),
        ) {
          Text("Use Pincode Location", style = MaterialTheme.typography.labelLarge)
        }

        Spacer(modifier = Modifier.height(16.dp))

        Text(
          text = "Popular Pincodes",
          style = MaterialTheme.typography.labelMedium,
          color = InkSecondary,
        )
        Spacer(modifier = Modifier.height(8.dp))
        FlowRow(
          horizontalArrangement = Arrangement.spacedBy(8.dp),
          verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          samplePincodes.forEach { (pin, city) ->
            Surface(
              shape = RoundedCornerShape(50),
              color = SoftChipBg,
              modifier =
                Modifier
                  .clip(RoundedCornerShape(50))
                  .clickable { onSubmitPincode(pin) },
            ) {
              Text(
                text = "$pin • $city",
                style = MaterialTheme.typography.labelMedium,
                color = InkPrimary,
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
              )
            }
          }
        }
      }
    }
  }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NotificationsBottomSheet(
  trips: List<TripEntity>,
  onTripClick: (String) -> Unit,
  onDismiss: () -> Unit,
) {
  val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
  val upcomingTrips = remember(trips) { trips.filter { GeoUtils.isUpcomingOrOngoing(it.endDateIso) } }

  ModalBottomSheet(
    onDismissRequest = onDismiss,
    sheetState = sheetState,
    containerColor = CardSurface,
    shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
  ) {
    Column(
      modifier =
        Modifier
          .fillMaxWidth()
          .navigationBarsPadding()
          .padding(horizontal = 20.dp)
          .padding(bottom = 24.dp),
    ) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Row(
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
          Box(
            modifier = Modifier.size(40.dp).clip(CircleShape).background(SoftChipBg),
            contentAlignment = Alignment.Center,
          ) {
            Icon(Icons.Outlined.Notifications, contentDescription = null, tint = InkPrimary)
          }
          Column {
            Text("Offline Trip Alerts", style = MaterialTheme.typography.titleMedium, color = InkPrimary)
            Text("Local itinerary reminders stored on device", style = MaterialTheme.typography.bodySmall, color = InkSecondary)
          }
        }
        IconButton(onClick = onDismiss) {
          Icon(Icons.Rounded.Close, contentDescription = "Close", tint = InkPrimary)
        }
      }

      Spacer(modifier = Modifier.height(16.dp))

      if (upcomingTrips.isEmpty()) {
        Surface(
          shape = RoundedCornerShape(20.dp),
          color = SoftChipBg,
          modifier = Modifier.fillMaxWidth(),
        ) {
          Column(
            modifier = Modifier.padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
          ) {
            Icon(Icons.Outlined.LocationOn, contentDescription = null, tint = InkSecondary, modifier = Modifier.size(28.dp))
            Spacer(modifier = Modifier.height(8.dp))
            Text("No upcoming trips yet", style = MaterialTheme.typography.titleSmall, color = InkPrimary)
            Text(
              text = "Plan a weekend trip from any destination to track countdowns offline.",
              style = MaterialTheme.typography.bodySmall,
              color = InkSecondary,
              textAlign = TextAlign.Center,
            )
          }
        }
      } else {
        upcomingTrips.forEach { trip ->
          val countdown = GeoUtils.countdownLabel(trip.startDateIso, trip.endDateIso)
          Surface(
            shape = RoundedCornerShape(18.dp),
            color = SoftChipBg,
            modifier =
              Modifier
                .fillMaxWidth()
                .padding(vertical = 4.dp)
                .clip(RoundedCornerShape(18.dp))
                .clickable {
                  onDismiss()
                  onTripClick(trip.placeId)
                },
          ) {
            Row(
              modifier = Modifier.padding(14.dp),
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
              Icon(Icons.Rounded.CheckCircle, contentDescription = null, tint = EmeraldAccent, modifier = Modifier.size(22.dp))
              Column(modifier = Modifier.weight(1f)) {
                Text(trip.placeName, style = MaterialTheme.typography.titleSmall, color = InkPrimary)
                Text(
                  text = "${trip.referenceCode} • ${GeoUtils.formatIndianDate(GeoUtils.parseIsoDate(trip.startDateIso))}",
                  style = MaterialTheme.typography.bodySmall,
                  color = InkSecondary,
                )
              }
              Surface(shape = RoundedCornerShape(50), color = InkPrimary) {
                Text(
                  text = countdown,
                  style = MaterialTheme.typography.labelSmall,
                  color = CardSurface,
                  modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                )
              }
            }
          }
        }
      }
    }
  }
}
