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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AirplanemodeActive
import androidx.compose.material.icons.rounded.DirectionsCar
import androidx.compose.material.icons.rounded.DirectionsWalk
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.TwoWheeler
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.model.TravelMode
import com.example.ui.theme.CanvasBg
import com.example.ui.theme.CardSurface
import com.example.ui.theme.EmeraldAccent
import com.example.ui.theme.ErrorRed
import com.example.ui.theme.HairlineDivider
import com.example.ui.theme.InkPrimary
import com.example.ui.theme.InkSecondary
import com.example.ui.theme.SoftChipBg
import com.example.ui.viewmodel.ExploreUiState

@Composable
fun ProfileScreen(
  uiState: ExploreUiState,
  onSaveTravelerDefaults: (String, String, String) -> Unit,
  onTravelModeSelected: (TravelMode) -> Unit,
  onOpenLocationPicker: () -> Unit,
  onResetLocation: () -> Unit,
  onToggleLocalAlerts: (Boolean) -> Unit,
  onClearLocalData: () -> Unit,
  bottomContentPadding: Dp,
  modifier: Modifier = Modifier,
) {
  val prefs = uiState.prefs
  var firstName by remember(prefs?.defaultFirstName) { mutableStateOf(prefs?.defaultFirstName ?: "") }
  var lastName by remember(prefs?.defaultLastName) { mutableStateOf(prefs?.defaultLastName ?: "") }
  var email by remember(prefs?.defaultEmail) { mutableStateOf(prefs?.defaultEmail ?: "") }
  var savedToast by remember { mutableStateOf(false) }
  var confirmClearDialog by remember { mutableStateOf(false) }

  if (confirmClearDialog) {
    AlertDialog(
      onDismissRequest = { confirmClearDialog = false },
      containerColor = CardSurface,
      title = { Text("Clear saved places & trips?", color = InkPrimary) },
      text = {
        Text(
          "This permanently deletes your locally saved places and planned trips from this device.",
          color = InkSecondary,
        )
      },
      confirmButton = {
        TextButton(
          onClick = {
            onClearLocalData()
            confirmClearDialog = false
          },
        ) {
          Text("Clear All", color = ErrorRed, fontWeight = FontWeight.Bold)
        }
      },
      dismissButton = {
        TextButton(onClick = { confirmClearDialog = false }) {
          Text("Cancel", color = InkPrimary)
        }
      },
    )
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
      item(key = "profile_header") {
        Column(modifier = Modifier.padding(horizontal = 20.dp)) {
          Text(
            text = "Traveler\nProfile",
            style = MaterialTheme.typography.displaySmall,
            color = InkPrimary,
          )
          Spacer(modifier = Modifier.height(4.dp))
          Text(
            text = "Offline preferences & local device settings",
            style = MaterialTheme.typography.bodySmall,
            color = InkSecondary,
          )
        }
      }

      // Location Origin Card
      item(key = "origin_card") {
        Surface(
          modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp),
          shape = RoundedCornerShape(24.dp),
          color = CardSurface,
          shadowElevation = 2.dp,
        ) {
          Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
              Icon(Icons.Rounded.LocationOn, contentDescription = null, tint = InkPrimary)
              Text("Active Reference Location", style = MaterialTheme.typography.titleMedium, color = InkPrimary)
            }
            Text(
              text = "${uiState.origin.label} (${if (uiState.origin.isGps) "Device GPS" else "Manual City/Pincode"})",
              style = MaterialTheme.typography.bodyMedium,
              color = InkSecondary,
            )
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
              Button(
                onClick = onOpenLocationPicker,
                shape = RoundedCornerShape(50),
                colors = ButtonDefaults.buttonColors(containerColor = InkPrimary, contentColor = CardSurface),
                modifier = Modifier.weight(1f).testTag("profile_change_location"),
              ) {
                Text("City / Pincode")
              }
              OutlinedButton(
                onClick = onResetLocation,
                shape = RoundedCornerShape(50),
                modifier = Modifier.weight(1f).testTag("profile_reset_gps"),
              ) {
                Text("Reset Location", color = InkPrimary)
              }
            }
          }
        }
      }

      // Preferred Travel Mode
      item(key = "mode_card") {
        Surface(
          modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp),
          shape = RoundedCornerShape(24.dp),
          color = CardSurface,
          shadowElevation = 2.dp,
        ) {
          Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text("Default Travel Mode", style = MaterialTheme.typography.titleMedium, color = InkPrimary)
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
              TravelMode.entries.forEach { mode ->
                val selected = uiState.travelMode == mode
                val icon =
                  when (mode) {
                    TravelMode.WALK -> Icons.Rounded.DirectionsWalk
                    TravelMode.TWO_WHEELER -> Icons.Rounded.TwoWheeler
                    TravelMode.DRIVE -> Icons.Rounded.DirectionsCar
                  }
                Surface(
                  modifier = Modifier.weight(1f),
                  shape = RoundedCornerShape(16.dp),
                  color = if (selected) InkPrimary else SoftChipBg,
                  onClick = { onTravelModeSelected(mode) },
                ) {
                  Column(
                    modifier = Modifier.padding(vertical = 10.dp, horizontal = 6.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                  ) {
                    Icon(icon, contentDescription = mode.label, tint = if (selected) CardSurface else InkPrimary, modifier = Modifier.size(20.dp))
                    Text(mode.label, style = MaterialTheme.typography.labelSmall, color = if (selected) CardSurface else InkPrimary)
                  }
                }
              }
            }
          }
        }
      }

      // Local Traveler Defaults
      item(key = "traveler_defaults_card") {
        Surface(
          modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp),
          shape = RoundedCornerShape(24.dp),
          color = CardSurface,
          shadowElevation = 2.dp,
        ) {
          Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text("Default Traveler Info (Local Only)", style = MaterialTheme.typography.titleMedium, color = InkPrimary)
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
              OutlinedTextField(
                value = firstName,
                onValueChange = {
                  firstName = it
                  savedToast = false
                },
                label = { Text("First name") },
                singleLine = true,
                shape = RoundedCornerShape(16.dp),
                colors =
                  OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = SoftChipBg,
                    unfocusedContainerColor = SoftChipBg,
                    focusedBorderColor = InkPrimary,
                    unfocusedBorderColor = HairlineDivider,
                  ),
                modifier = Modifier.weight(1f),
              )
              OutlinedTextField(
                value = lastName,
                onValueChange = {
                  lastName = it
                  savedToast = false
                },
                label = { Text("Last name") },
                singleLine = true,
                shape = RoundedCornerShape(16.dp),
                colors =
                  OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = SoftChipBg,
                    unfocusedContainerColor = SoftChipBg,
                    focusedBorderColor = InkPrimary,
                    unfocusedBorderColor = HairlineDivider,
                  ),
                modifier = Modifier.weight(1f),
              )
            }
            OutlinedTextField(
              value = email,
              onValueChange = {
                email = it
                savedToast = false
              },
              label = { Text("Local email") },
              singleLine = true,
              shape = RoundedCornerShape(16.dp),
              colors =
                OutlinedTextFieldDefaults.colors(
                  focusedContainerColor = SoftChipBg,
                  unfocusedContainerColor = SoftChipBg,
                  focusedBorderColor = InkPrimary,
                  unfocusedBorderColor = HairlineDivider,
                ),
              modifier = Modifier.fillMaxWidth(),
            )
            Button(
              onClick = {
                onSaveTravelerDefaults(firstName, lastName, email)
                savedToast = true
              },
              shape = RoundedCornerShape(50),
              colors = ButtonDefaults.buttonColors(containerColor = InkPrimary, contentColor = CardSurface),
              modifier = Modifier.fillMaxWidth().height(46.dp),
            ) {
              Text(if (savedToast) "Saved Locally ✓" else "Save Traveler Info")
            }
          }
        }
      }

      // Settings & Curated Dataset Notice
      item(key = "settings_notice_card") {
        Surface(
          modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp),
          shape = RoundedCornerShape(24.dp),
          color = CardSurface,
          shadowElevation = 2.dp,
        ) {
          Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.SpaceBetween,
              verticalAlignment = Alignment.CenterVertically,
            ) {
              Column(modifier = Modifier.weight(1f)) {
                Text("Offline Trip Alerts", style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold), color = InkPrimary)
                Text("Show countdown reminders in bell drawer", style = MaterialTheme.typography.bodySmall, color = InkSecondary)
              }
              Switch(
                checked = prefs?.localAlertsEnabled ?: true,
                onCheckedChange = onToggleLocalAlerts,
                colors = SwitchDefaults.colors(checkedTrackColor = InkPrimary, checkedThumbColor = CardSurface),
              )
            }

            HorizontalDivider(color = HairlineDivider)

            Row(
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
              Icon(Icons.Rounded.AirplanemodeActive, contentDescription = null, tint = EmeraldAccent, modifier = Modifier.size(20.dp))
              Text(
                text = "100% Offline App • Zero network calls • Works in Airplane Mode",
                style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Medium),
                color = InkPrimary,
              )
            }

            Surface(
              shape = RoundedCornerShape(16.dp),
              color = SoftChipBg,
              modifier = Modifier.fillMaxWidth().testTag("sample_dataset_notice"),
            ) {
              Row(
                modifier = Modifier.padding(12.dp),
                verticalAlignment = Alignment.Top,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
              ) {
                Icon(Icons.Rounded.Info, contentDescription = null, tint = InkSecondary, modifier = Modifier.size(18.dp))
                Text(
                  text = stringResource(R.string.sample_dataset_notice),
                  style = MaterialTheme.typography.bodySmall,
                  color = InkSecondary,
                )
              }
            }

            OutlinedButton(
              onClick = { confirmClearDialog = true },
              shape = RoundedCornerShape(50),
              modifier = Modifier.fillMaxWidth(),
            ) {
              Text("Clear Saved Places & Trips", color = ErrorRed)
            }
          }
        }
      }
    }
  }
}
