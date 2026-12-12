package com.example.ui.screens

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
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
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.rounded.AddAPhoto
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.ConfirmationNumber
import androidx.compose.material.icons.rounded.DirectionsCar
import androidx.compose.material.icons.rounded.DirectionsWalk
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.NearMe
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.TwoWheeler
import androidx.compose.material.icons.rounded.WbSunny
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.model.GeoUtils
import com.example.data.model.PlaceWithMetrics
import com.example.data.model.TravelMode
import com.example.ui.components.CategoryHeroBanner
import com.example.ui.components.EstimateTooltipDialog
import com.example.ui.theme.CanvasBg
import com.example.ui.theme.CardSurface
import com.example.ui.theme.GoldStar
import com.example.ui.theme.HeartRed
import com.example.ui.theme.InkPrimary
import com.example.ui.theme.InkSecondary
import com.example.ui.theme.SoftChipBg
import java.text.NumberFormat
import java.util.Locale

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun PlaceDetailScreen(
  item: PlaceWithMetrics,
  selectedTravelMode: TravelMode,
  onTravelModeSelected: (TravelMode) -> Unit,
  onBackClick: () -> Unit,
  onToggleSaved: () -> Unit,
  onAttachPhoto: (Uri) -> Unit,
  onRemovePhoto: () -> Unit,
  onPlanTripClick: () -> Unit,
  modifier: Modifier = Modifier,
) {
  var showEstimateTooltip by remember { mutableStateOf(false) }

  // Rating count-up animation on detail open
  var startRatingAnim by remember(item.place.id) { mutableStateOf(false) }
  LaunchedEffect(item.place.id) {
    startRatingAnim = true
  }
  val animatedRating by animateFloatAsState(
    targetValue = if (startRatingAnim) item.place.rating.toFloat() else 0f,
    animationSpec = tween(durationMillis = 650, easing = FastOutSlowInEasing),
    label = "rating_count_up",
  )

  val photoPickerLauncher =
    rememberLauncherForActivityResult(
      contract = ActivityResultContracts.PickVisualMedia(),
      onResult = { uri ->
        if (uri != null) onAttachPhoto(uri)
      },
    )

  if (showEstimateTooltip) {
    EstimateTooltipDialog(onDismiss = { showEstimateTooltip = false })
  }

  Scaffold(
    modifier = modifier.fillMaxSize(),
    containerColor = CanvasBg,
    bottomBar = {
      Surface(
        color = CardSurface,
        shadowElevation = 10.dp,
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
      ) {
        Row(
          modifier =
            Modifier
              .fillMaxWidth()
              .navigationBarsPadding()
              .padding(horizontal = 20.dp, vertical = 14.dp),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Column {
            Row(verticalAlignment = Alignment.Bottom) {
              Text(
                text = GeoUtils.formatInr(item.estimatedTripInr),
                style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold),
                color = InkPrimary,
              )
              Text(
                text = " /Trip",
                style = MaterialTheme.typography.bodySmall,
                color = InkSecondary,
                modifier = Modifier.padding(bottom = 2.dp),
              )
            }
            Text(
              text = "Guided local pass",
              style = MaterialTheme.typography.labelSmall,
              color = InkSecondary,
            )
          }

          Button(
            onClick = onPlanTripClick,
            shape = RoundedCornerShape(50),
            colors = ButtonDefaults.buttonColors(containerColor = InkPrimary, contentColor = CardSurface),
            contentPadding = PaddingValues(horizontal = 28.dp, vertical = 14.dp),
            modifier = Modifier.height(52.dp).testTag("plan_trip_button"),
          ) {
            Text(
              text = stringResource(R.string.plan_trip),
              style = MaterialTheme.typography.labelLarge,
            )
          }
        }
      }
    },
  ) { innerPadding ->
    Box(
      modifier = Modifier.fillMaxSize().padding(bottom = innerPadding.calculateBottomPadding()),
      contentAlignment = Alignment.TopCenter,
    ) {
      Column(
        modifier =
          Modifier
            .widthIn(max = 600.dp)
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .statusBarsPadding()
            .padding(horizontal = 16.dp)
            .padding(top = 8.dp, bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
      ) {
        // Top Navigation Bar
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Surface(
            modifier = Modifier.minimumInteractiveComponentSize().size(44.dp).testTag("detail_back_button"),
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
            text = "Place Detail",
            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
            color = InkPrimary,
          )

          Surface(
            modifier = Modifier.minimumInteractiveComponentSize().size(44.dp).testTag("detail_heart_button"),
            shape = CircleShape,
            color = CardSurface,
            shadowElevation = 2.dp,
            onClick = onToggleSaved,
          ) {
            Box(contentAlignment = Alignment.Center) {
              Icon(
                imageVector = if (item.isSaved) Icons.Rounded.Favorite else Icons.Outlined.FavoriteBorder,
                contentDescription = if (item.isSaved) "Remove from saved" else "Save place",
                tint = if (item.isSaved) HeartRed else InkPrimary,
              )
            }
          }
        }

        // Hero Banner + Android Photo Picker Button
        Box(
          modifier =
            Modifier
              .fillMaxWidth()
              .height(250.dp)
              .clip(RoundedCornerShape(24.dp)),
        ) {
          CategoryHeroBanner(
            category = item.place.category,
            customPhotoPath = item.customPhotoPath,
            iconSize = 68.dp,
            modifier = Modifier.fillMaxSize(),
          )

          Row(
            modifier = Modifier.align(Alignment.BottomEnd).padding(12.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically,
          ) {
            if (item.customPhotoPath != null) {
              Surface(
                shape = CircleShape,
                color = CardSurface.copy(alpha = 0.92f),
                shadowElevation = 3.dp,
                onClick = onRemovePhoto,
                modifier = Modifier.size(38.dp).testTag("remove_custom_photo_button"),
              ) {
                Box(contentAlignment = Alignment.Center) {
                  Icon(
                    imageVector = Icons.Rounded.Close,
                    contentDescription = "Remove custom photo",
                    tint = InkPrimary,
                    modifier = Modifier.size(18.dp),
                  )
                }
              }
            }

            Surface(
              shape = RoundedCornerShape(50),
              color = CardSurface.copy(alpha = 0.94f),
              shadowElevation = 3.dp,
              onClick = {
                photoPickerLauncher.launch(
                  PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly),
                )
              },
              modifier = Modifier.testTag("add_photo_button"),
            ) {
              Row(
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
              ) {
                Icon(
                  imageVector = Icons.Rounded.AddAPhoto,
                  contentDescription = null,
                  tint = InkPrimary,
                  modifier = Modifier.size(16.dp),
                )
                Text(
                  text = if (item.customPhotoPath != null) "Change photo" else stringResource(R.string.add_your_own_photo),
                  style = MaterialTheme.typography.labelMedium,
                  color = InkPrimary,
                )
              }
            }
          }
        }

        // Title, Animated Rating, Category Chip, City/State
        Column(
          modifier = Modifier.padding(horizontal = 4.dp),
          verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.Top,
          ) {
            Text(
              text = item.place.name,
              style = MaterialTheme.typography.headlineMedium,
              color = InkPrimary,
              modifier = Modifier.weight(1f).padding(end = 10.dp),
            )
            Surface(
              shape = RoundedCornerShape(50),
              color = SoftChipBg,
            ) {
              Text(
                text = item.place.category,
                style = MaterialTheme.typography.labelMedium,
                color = InkPrimary,
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
              )
            }
          }

          Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            Icon(
              imageVector = Icons.Rounded.Star,
              contentDescription = null,
              tint = GoldStar,
              modifier = Modifier.size(18.dp),
            )
            Text(
              text = String.format(Locale.US, "%.1f", animatedRating),
              style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
              color = InkPrimary,
            )
            Text(
              text = "(${NumberFormat.getNumberInstance(Locale("en", "IN")).format(item.place.reviewCount)} reviews)",
              style = MaterialTheme.typography.bodySmall,
              color = InkSecondary,
            )
            Text(text = "•", color = InkSecondary)
            Text(
              text = "${item.place.city}, ${item.place.state}",
              style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Medium),
              color = InkSecondary,
              maxLines = 1,
              overflow = TextOverflow.Ellipsis,
            )
          }
        }

        // 2x2 Info Grid (Distance, Best Time, Entry Fee, Best Season)
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
          ) {
            InfoMetricCard(
              icon = Icons.Rounded.NearMe,
              label = "Distance",
              value = GeoUtils.formatDistance(item.straightDistanceKm),
              trailingInfoClick = { showEstimateTooltip = true },
              modifier = Modifier.weight(1f),
            )
            InfoMetricCard(
              icon = Icons.Rounded.WbSunny,
              label = "Best Time",
              value = item.place.bestTimeOfDay,
              modifier = Modifier.weight(1f),
            )
          }
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
          ) {
            InfoMetricCard(
              icon = Icons.Rounded.ConfirmationNumber,
              label = "Entry Fee",
              value = item.place.entryFee,
              modifier = Modifier.weight(1f),
            )
            InfoMetricCard(
              icon = Icons.Rounded.CalendarMonth,
              label = "Best Season",
              value = item.place.bestSeason,
              modifier = Modifier.weight(1f),
            )
          }
        }

        // Travel Time Mode Row (Walk / Drive / Two-wheeler)
        Surface(
          shape = RoundedCornerShape(24.dp),
          color = CardSurface,
          shadowElevation = 2.dp,
          modifier = Modifier.fillMaxWidth(),
        ) {
          Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
          ) {
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.SpaceBetween,
              verticalAlignment = Alignment.CenterVertically,
            ) {
              Text(
                text = "Estimated Travel Time",
                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                color = InkPrimary,
              )
              Row(
                modifier =
                  Modifier
                    .clip(RoundedCornerShape(8.dp))
                    .clickable { showEstimateTooltip = true }
                    .padding(horizontal = 6.dp, vertical = 2.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp),
              ) {
                Icon(Icons.Outlined.Info, contentDescription = "Estimate info", tint = InkSecondary, modifier = Modifier.size(15.dp))
                Text("Road est.", style = MaterialTheme.typography.labelSmall, color = InkSecondary)
              }
            }

            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
              val modes = listOf(TravelMode.WALK, TravelMode.DRIVE, TravelMode.TWO_WHEELER)
              modes.forEach { mode ->
                val selected = selectedTravelMode == mode
                val icon =
                  when (mode) {
                    TravelMode.WALK -> Icons.Rounded.DirectionsWalk
                    TravelMode.DRIVE -> Icons.Rounded.DirectionsCar
                    TravelMode.TWO_WHEELER -> Icons.Rounded.TwoWheeler
                  }
                val mins = item.minutesFor(mode)
                val durationLabel = GeoUtils.formatDuration(mins)
                val roadKmLabel = GeoUtils.formatDistance(item.roadDistanceKm)

                Surface(
                  modifier = Modifier.weight(1f).testTag("detail_mode_${mode.name}"),
                  shape = RoundedCornerShape(18.dp),
                  color = if (selected) InkPrimary else SoftChipBg,
                  onClick = { onTravelModeSelected(mode) },
                ) {
                  Column(
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 12.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                  ) {
                    Icon(
                      imageVector = icon,
                      contentDescription = mode.label,
                      tint = if (selected) CardSurface else InkPrimary,
                      modifier = Modifier.size(20.dp),
                    )
                    Text(
                      text = mode.label,
                      style = MaterialTheme.typography.labelSmall,
                      color = if (selected) CardSurface.copy(alpha = 0.8f) else InkSecondary,
                      maxLines = 1,
                    )
                    Text(
                      text = durationLabel,
                      style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                      color = if (selected) CardSurface else InkPrimary,
                      maxLines = 1,
                      overflow = TextOverflow.Ellipsis,
                    )
                    Text(
                      text = "$roadKmLabel road",
                      style = MaterialTheme.typography.labelSmall,
                      color = if (selected) CardSurface.copy(alpha = 0.78f) else InkSecondary,
                      maxLines = 1,
                    )
                  }
                }
              }
            }

            Text(
              text = "~ Estimates based on straight-line distance × 1.35 road factor, not live traffic.",
              style = MaterialTheme.typography.bodySmall,
              color = InkSecondary,
            )
          }
        }

        // About + Avg Visit + Tags
        Surface(
          shape = RoundedCornerShape(24.dp),
          color = CardSurface,
          shadowElevation = 2.dp,
          modifier = Modifier.fillMaxWidth(),
        ) {
          Column(
            modifier = Modifier.padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
          ) {
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.SpaceBetween,
              verticalAlignment = Alignment.CenterVertically,
            ) {
              Text(
                text = stringResource(R.string.about_label),
                style = MaterialTheme.typography.titleMedium,
                color = InkPrimary,
              )
              Surface(shape = RoundedCornerShape(50), color = SoftChipBg) {
                Row(
                  modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                  verticalAlignment = Alignment.CenterVertically,
                  horizontalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                  Icon(Icons.Rounded.Schedule, contentDescription = null, tint = InkPrimary, modifier = Modifier.size(14.dp))
                  Text(
                    text = "Avg visit: ${item.place.avgVisitHours}",
                    style = MaterialTheme.typography.labelSmall,
                    color = InkPrimary,
                  )
                }
              }
            }

            Text(
              text = item.place.shortDescription,
              style = MaterialTheme.typography.bodyLarge,
              color = InkSecondary,
            )

            FlowRow(
              horizontalArrangement = Arrangement.spacedBy(8.dp),
              verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
              item.place.tags.forEach { tag ->
                Surface(shape = RoundedCornerShape(50), color = SoftChipBg) {
                  Text(
                    text = tag,
                    style = MaterialTheme.typography.labelMedium,
                    color = InkPrimary,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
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

@Composable
private fun InfoMetricCard(
  icon: ImageVector,
  label: String,
  value: String,
  modifier: Modifier = Modifier,
  trailingInfoClick: (() -> Unit)? = null,
) {
  Surface(
    modifier = modifier,
    shape = RoundedCornerShape(24.dp),
    color = CardSurface,
    shadowElevation = 2.dp,
  ) {
    Column(
      modifier = Modifier.padding(horizontal = 14.dp, vertical = 18.dp),
      horizontalAlignment = Alignment.CenterHorizontally,
      verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
      Icon(
        imageVector = icon,
        contentDescription = label,
        tint = InkPrimary,
        modifier = Modifier.size(22.dp),
      )
      Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp),
      ) {
        Text(
          text = label,
          style = MaterialTheme.typography.bodySmall,
          color = InkSecondary,
        )
        if (trailingInfoClick != null) {
          Icon(
            imageVector = Icons.Outlined.Info,
            contentDescription = "Estimate tooltip",
            tint = InkSecondary,
            modifier =
              Modifier
                .size(14.dp)
                .clickable(onClick = trailingInfoClick),
          )
        }
      }
      Text(
        text = value,
        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
        color = InkPrimary,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
      )
    }
  }
}
