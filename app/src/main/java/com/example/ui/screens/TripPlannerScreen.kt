package com.example.ui.screens

import android.util.Patterns
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material.icons.rounded.CalendarToday
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.DateRangePicker
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.rememberDateRangePickerState
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.local.TripEntity
import com.example.data.model.GeoUtils
import com.example.data.model.PlaceWithMetrics
import com.example.ui.components.CategoryHeroBanner
import com.example.ui.theme.CanvasBg
import com.example.ui.theme.CardSurface
import com.example.ui.theme.EmeraldAccent
import com.example.ui.theme.ErrorRed
import com.example.ui.theme.GoldStar
import com.example.ui.theme.HairlineDivider
import com.example.ui.theme.InkPrimary
import com.example.ui.theme.InkSecondary
import com.example.ui.theme.SoftChipBg
import kotlinx.coroutines.launch
import java.time.temporal.ChronoUnit
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TripPlannerScreen(
  item: PlaceWithMetrics,
  initialFirstName: String,
  initialLastName: String,
  initialEmail: String,
  onBackClick: () -> Unit,
  onOpenNotifications: () -> Unit,
  onSubmitTrip: suspend (
    firstName: String,
    lastName: String,
    email: String,
    startDateIso: String,
    endDateIso: String,
    daysCount: Int,
  ) -> TripEntity,
  onViewMyTrips: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val defaultDates = remember { GeoUtils.defaultWeekendRangeIst() }
  var startDate by remember { mutableStateOf(defaultDates.first) }
  var endDate by remember { mutableStateOf(defaultDates.second) }

  var firstName by remember(initialFirstName) { mutableStateOf(initialFirstName) }
  var lastName by remember(initialLastName) { mutableStateOf(initialLastName) }
  var email by remember(initialEmail) { mutableStateOf(initialEmail) }

  var firstNameError by remember { mutableStateOf<String?>(null) }
  var lastNameError by remember { mutableStateOf<String?>(null) }
  var emailError by remember { mutableStateOf<String?>(null) }
  var dateError by remember { mutableStateOf<String?>(null) }

  var showDatePicker by remember { mutableStateOf(false) }
  var confirmedTrip by remember { mutableStateOf<TripEntity?>(null) }
  var isSubmitting by remember { mutableStateOf(false) }
  val coroutineScope = rememberCoroutineScope()

  val daysCount =
    remember(startDate, endDate) {
      (ChronoUnit.DAYS.between(startDate, endDate).toInt() + 1).coerceAtLeast(1)
    }

  if (showDatePicker) {
    val pickerState =
      rememberDateRangePickerState(
        initialSelectedStartDateMillis = GeoUtils.istDateToEpochMillis(startDate),
        initialSelectedEndDateMillis = GeoUtils.istDateToEpochMillis(endDate),
      )
    DatePickerDialog(
      onDismissRequest = { showDatePicker = false },
      confirmButton = {
        TextButton(
          onClick = {
            val sMillis = pickerState.selectedStartDateMillis
            val eMillis = pickerState.selectedEndDateMillis ?: sMillis
            if (sMillis != null && eMillis != null) {
              val s = GeoUtils.epochMillisToIstDate(sMillis)
              val e = GeoUtils.epochMillisToIstDate(eMillis)
              startDate = s
              endDate = if (e.isBefore(s)) s else e
              dateError =
                if (startDate.isBefore(GeoUtils.todayIst())) {
                  "Start date cannot be in the past"
                } else {
                  null
                }
            }
            showDatePicker = false
          },
          modifier = Modifier.testTag("confirm_date_range_button"),
        ) {
          Text("Apply", color = InkPrimary, fontWeight = FontWeight.Bold)
        }
      },
      dismissButton = {
        TextButton(onClick = { showDatePicker = false }) {
          Text("Cancel", color = InkSecondary)
        }
      },
    ) {
      DateRangePicker(
        state = pickerState,
        title = {
          Text(
            text = "Select Trip Dates (dd/mm/yyyy)",
            style = MaterialTheme.typography.titleMedium,
            modifier = Modifier.padding(start = 24.dp, top = 16.dp),
          )
        },
        modifier = Modifier.height(440.dp),
      )
    }
  }

  if (confirmedTrip != null) {
    val trip = confirmedTrip!!
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    ModalBottomSheet(
      onDismissRequest = {
        confirmedTrip = null
        onViewMyTrips()
      },
      sheetState = sheetState,
      containerColor = CardSurface,
      shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
    ) {
      Column(
        modifier =
          Modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .padding(horizontal = 24.dp)
            .padding(bottom = 28.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
      ) {
        Box(
          modifier = Modifier.size(64.dp).clip(CircleShape).background(SoftChipBg),
          contentAlignment = Alignment.Center,
        ) {
          Icon(
            imageVector = Icons.Rounded.CheckCircle,
            contentDescription = null,
            tint = EmeraldAccent,
            modifier = Modifier.size(38.dp),
          )
        }
        Spacer(modifier = Modifier.height(14.dp))
        Text(
          text = "Trip Planned Offline!",
          style = MaterialTheme.typography.headlineSmall,
          color = InkPrimary,
        )
        Spacer(modifier = Modifier.height(6.dp))
        Surface(
          shape = RoundedCornerShape(50),
          color = SoftChipBg,
          modifier = Modifier.testTag("trip_reference_badge"),
        ) {
          Text(
            text = "Ref: ${trip.referenceCode}",
            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
            color = InkPrimary,
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
          )
        }
        Spacer(modifier = Modifier.height(16.dp))
        Surface(
          shape = RoundedCornerShape(20.dp),
          color = SoftChipBg,
          modifier = Modifier.fillMaxWidth(),
        ) {
          Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
          ) {
            Text(trip.placeName, style = MaterialTheme.typography.titleMedium, color = InkPrimary)
            Text(
              text = "${trip.placeCity}, ${trip.placeState}",
              style = MaterialTheme.typography.bodySmall,
              color = InkSecondary,
            )
            HorizontalDivider(color = HairlineDivider, modifier = Modifier.padding(vertical = 4.dp))
            Text(
              text = "Traveler: ${trip.firstName} ${trip.lastName}",
              style = MaterialTheme.typography.bodyMedium,
              color = InkPrimary,
            )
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
        Spacer(modifier = Modifier.height(10.dp))
        Text(
          text = "Saved locally on this device — works in airplane mode.",
          style = MaterialTheme.typography.bodySmall,
          color = InkSecondary,
        )
        Spacer(modifier = Modifier.height(18.dp))
        Button(
          onClick = {
            confirmedTrip = null
            onViewMyTrips()
          },
          modifier = Modifier.fillMaxWidth().height(52.dp).testTag("view_my_trips_button"),
          shape = RoundedCornerShape(50),
          colors = ButtonDefaults.buttonColors(containerColor = InkPrimary, contentColor = CardSurface),
        ) {
          Text("View My Trips", style = MaterialTheme.typography.labelLarge)
        }
        Spacer(modifier = Modifier.height(8.dp))
        OutlinedButton(
          onClick = {
            confirmedTrip = null
            onBackClick()
          },
          modifier = Modifier.fillMaxWidth().height(48.dp),
          shape = RoundedCornerShape(50),
        ) {
          Text("Back to Place", color = InkPrimary)
        }
      }
    }
  }

  Box(
    modifier = modifier.fillMaxSize().background(CanvasBg).statusBarsPadding().navigationBarsPadding(),
    contentAlignment = Alignment.TopCenter,
  ) {
    Column(
      modifier =
        Modifier
          .widthIn(max = 600.dp)
          .fillMaxSize()
          .verticalScroll(rememberScrollState())
          .padding(horizontal = 20.dp, vertical = 12.dp),
      verticalArrangement = Arrangement.spacedBy(18.dp),
    ) {
      // Top App Bar
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Surface(
          modifier = Modifier.minimumInteractiveComponentSize().size(46.dp).testTag("planner_back_button"),
          shape = CircleShape,
          color = CardSurface,
          shadowElevation = 2.dp,
          onClick = onBackClick,
        ) {
          Box(contentAlignment = Alignment.Center) {
            Icon(
              imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
              contentDescription = "Back",
              tint = InkPrimary,
            )
          }
        }

        Text(
          text = stringResource(R.string.trip_planner_title),
          style = MaterialTheme.typography.titleLarge,
          color = InkPrimary,
        )

        Surface(
          modifier = Modifier.minimumInteractiveComponentSize().size(46.dp),
          shape = CircleShape,
          color = CardSurface,
          shadowElevation = 2.dp,
          onClick = onOpenNotifications,
        ) {
          Box(contentAlignment = Alignment.Center) {
            Icon(
              imageVector = Icons.Outlined.Notifications,
              contentDescription = "Trip reminders",
              tint = InkPrimary,
              modifier = Modifier.size(20.dp),
            )
          }
        }
      }

      // Compact Place Card
      Surface(
        shape = RoundedCornerShape(24.dp),
        color = CardSurface,
        shadowElevation = 3.dp,
        modifier = Modifier.fillMaxWidth(),
      ) {
        Row(
          modifier = Modifier.padding(14.dp),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(14.dp),
        ) {
          Box(
            modifier = Modifier.size(80.dp).clip(RoundedCornerShape(16.dp)),
          ) {
            CategoryHeroBanner(
              category = item.place.category,
              customPhotoPath = item.customPhotoPath,
              iconSize = 30.dp,
              modifier = Modifier.fillMaxSize(),
            )
          }
          Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(4.dp),
          ) {
            Text(
              text = item.place.name,
              style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
              color = InkPrimary,
              maxLines = 1,
              overflow = TextOverflow.Ellipsis,
            )
            Row(
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(4.dp),
            ) {
              Icon(Icons.Rounded.Star, contentDescription = null, tint = GoldStar, modifier = Modifier.size(16.dp))
              Text(
                text = String.format(Locale.US, "%.1f", item.place.rating),
                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                color = InkPrimary,
              )
            }
            Text(
              text = "${if (item.straightDistanceKm <= 80.0) "Near You" else item.place.city} • ${item.place.state}",
              style = MaterialTheme.typography.bodySmall,
              color = InkSecondary,
              maxLines = 1,
              overflow = TextOverflow.Ellipsis,
            )
            Text(
              text = "$daysCount ${if (daysCount == 1) "Day" else "Days"} • Guided Pass",
              style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
              color = InkPrimary,
            )
          }
        }
      }

      // Traveler Details Section
      Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text(
          text = stringResource(R.string.traveler_details),
          style = MaterialTheme.typography.titleLarge,
          color = InkPrimary,
        )

        Text(
          text = "Name",
          style = MaterialTheme.typography.labelLarge,
          color = InkPrimary,
        )

        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
          OutlinedTextField(
            value = firstName,
            onValueChange = {
              firstName = it
              if (firstNameError != null) firstNameError = null
            },
            placeholder = { Text("First name") },
            isError = firstNameError != null,
            supportingText = firstNameError?.let { err -> { Text(err, color = ErrorRed) } },
            singleLine = true,
            keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Words, imeAction = ImeAction.Next),
            shape = RoundedCornerShape(18.dp),
            colors =
              OutlinedTextFieldDefaults.colors(
                focusedContainerColor = CardSurface,
                unfocusedContainerColor = CardSurface,
                focusedBorderColor = InkPrimary,
                unfocusedBorderColor = HairlineDivider,
              ),
            modifier = Modifier.weight(1f).testTag("first_name_input"),
          )

          OutlinedTextField(
            value = lastName,
            onValueChange = {
              lastName = it
              if (lastNameError != null) lastNameError = null
            },
            placeholder = { Text("Last name") },
            isError = lastNameError != null,
            supportingText = lastNameError?.let { err -> { Text(err, color = ErrorRed) } },
            singleLine = true,
            keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Words, imeAction = ImeAction.Next),
            shape = RoundedCornerShape(18.dp),
            colors =
              OutlinedTextFieldDefaults.colors(
                focusedContainerColor = CardSurface,
                unfocusedContainerColor = CardSurface,
                focusedBorderColor = InkPrimary,
                unfocusedBorderColor = HairlineDivider,
              ),
            modifier = Modifier.weight(1f).testTag("last_name_input"),
          )
        }

        Text(
          text = "Email",
          style = MaterialTheme.typography.labelLarge,
          color = InkPrimary,
        )

        OutlinedTextField(
          value = email,
          onValueChange = {
            email = it
            if (emailError != null) emailError = null
          },
          placeholder = { Text("Enter email") },
          isError = emailError != null,
          supportingText = {
            if (emailError != null) {
              Text(emailError!!, color = ErrorRed)
            } else {
              Text("Stays strictly on your device — no email is ever sent.", color = InkSecondary)
            }
          },
          singleLine = true,
          keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email, imeAction = ImeAction.Done),
          shape = RoundedCornerShape(18.dp),
          colors =
            OutlinedTextFieldDefaults.colors(
              focusedContainerColor = CardSurface,
              unfocusedContainerColor = CardSurface,
              focusedBorderColor = InkPrimary,
              unfocusedBorderColor = HairlineDivider,
            ),
          modifier = Modifier.fillMaxWidth().testTag("email_input"),
        )
      }

      // Date Range Picker Trigger (dd/mm/yyyy)
      Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Text(
          text = "Trip Dates",
          style = MaterialTheme.typography.labelLarge,
          color = InkPrimary,
        )
        Surface(
          shape = RoundedCornerShape(20.dp),
          color = CardSurface,
          shadowElevation = 2.dp,
          onClick = { showDatePicker = true },
          modifier = Modifier.fillMaxWidth().testTag("date_range_button"),
        ) {
          Row(
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
          ) {
            Column(modifier = Modifier.weight(1f)) {
              Text(
                text = "${GeoUtils.formatChipDate(startDate)} – ${GeoUtils.formatChipDate(endDate)}",
                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                color = InkPrimary,
              )
              Spacer(modifier = Modifier.height(2.dp))
              Text(
                text = "${GeoUtils.formatIndianDate(startDate)} to ${GeoUtils.formatIndianDate(endDate)} • $daysCount Days (IST)",
                style = MaterialTheme.typography.bodySmall,
                color = InkSecondary,
              )
            }
            Spacer(modifier = Modifier.width(10.dp))
            Icon(
              imageVector = Icons.Rounded.CalendarToday,
              contentDescription = "Choose dates",
              tint = InkPrimary,
              modifier = Modifier.size(20.dp),
            )
          }
        }
        if (dateError != null) {
          Text(
            text = dateError!!,
            style = MaterialTheme.typography.bodySmall,
            color = ErrorRed,
            modifier = Modifier.padding(start = 8.dp),
          )
        }
      }

      Spacer(modifier = Modifier.height(4.dp))

      // Full-width Continue Pill
      Button(
        onClick = {
          val fClean = firstName.trim()
          val lClean = lastName.trim()
          val eClean = email.trim()
          val today = GeoUtils.todayIst()

          var valid = true
          if (fClean.isEmpty()) {
            firstNameError = "Required"
            valid = false
          }
          if (lClean.isEmpty()) {
            lastNameError = "Required"
            valid = false
          }
          if (eClean.isEmpty() || !Patterns.EMAIL_ADDRESS.matcher(eClean).matches()) {
            emailError = "Enter a valid email address"
            valid = false
          }
          if (startDate.isBefore(today) || endDate.isBefore(startDate)) {
            dateError = "Please select today or future dates"
            valid = false
          }

          if (valid && !isSubmitting) {
            isSubmitting = true
            coroutineScope.launch {
              val created =
                onSubmitTrip(
                  fClean,
                  lClean,
                  eClean,
                  startDate.toString(),
                  endDate.toString(),
                  daysCount,
                )
              isSubmitting = false
              confirmedTrip = created
            }
          }
        },
        enabled = !isSubmitting,
        shape = RoundedCornerShape(50),
        colors = ButtonDefaults.buttonColors(containerColor = InkPrimary, contentColor = CardSurface),
        modifier = Modifier.fillMaxWidth().height(56.dp).testTag("planner_continue_button"),
      ) {
        Text(
          text = if (isSubmitting) "Saving Trip…" else stringResource(R.string.continue_cta),
          style = MaterialTheme.typography.labelLarge,
        )
      }

      Spacer(modifier = Modifier.height(12.dp))
    }
  }
}
