package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.fadeIn
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DirectionsCar
import androidx.compose.material.icons.rounded.DirectionsWalk
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.SearchOff
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material.icons.rounded.TwoWheeler
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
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
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.model.GeoUtils
import com.example.data.model.PlaceCategory
import com.example.data.model.PlaceWithMetrics
import com.example.data.model.SortOption
import com.example.data.model.TravelMode
import com.example.ui.components.CategoryHeroBanner
import com.example.ui.components.EstimateInfoChip
import com.example.ui.components.EstimateTooltipDialog
import com.example.ui.components.RatingPill
import com.example.ui.components.ShimmerPlaceCard
import com.example.ui.components.TopRatedBadge
import com.example.ui.theme.AmberBannerBg
import com.example.ui.theme.AmberBannerInk
import com.example.ui.theme.CanvasBg
import com.example.ui.theme.CardSurface
import com.example.ui.theme.HairlineDivider
import com.example.ui.theme.HeartRed
import com.example.ui.theme.InkPrimary
import com.example.ui.theme.InkSecondary
import com.example.ui.theme.SoftChipBg
import com.example.ui.viewmodel.ExploreUiState
import kotlinx.coroutines.delay

@Composable
fun ExploreScreen(
  uiState: ExploreUiState,
  onSearchQueryChange: (String) -> Unit,
  onCategorySelected: (PlaceCategory) -> Unit,
  onSortSelected: (SortOption) -> Unit,
  onTravelModeSelected: (TravelMode) -> Unit,
  onToggleSeeAll: () -> Unit,
  onPlaceClick: (String) -> Unit,
  onToggleSaved: (String, Boolean) -> Unit,
  onOpenLocationPicker: () -> Unit,
  onResetLocation: () -> Unit,
  onOpenNotifications: () -> Unit,
  bottomContentPadding: androidx.compose.ui.unit.Dp,
  modifier: Modifier = Modifier,
) {
  var showEstimateDialog by remember { mutableStateOf(false) }
  var showFilterMenu by remember { mutableStateOf(false) }

  if (showEstimateDialog) {
    EstimateTooltipDialog(onDismiss = { showEstimateDialog = false })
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
      // Top Title + Notification Bell
      item(key = "header") {
        Row(
          modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.Top,
        ) {
          Text(
            text = stringResource(R.string.explore_title),
            style = MaterialTheme.typography.displaySmall,
            color = InkPrimary,
          )
          Surface(
            modifier =
              Modifier
                .padding(top = 4.dp)
                .size(48.dp)
                .testTag("explore_notifications_button"),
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
                modifier = Modifier.size(22.dp),
              )
            }
          }
        }
      }

      // Active Location + Reset Location row
      item(key = "location_bar") {
        Row(
          modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Surface(
            shape = RoundedCornerShape(50),
            color = CardSurface,
            shadowElevation = 1.dp,
            onClick = onOpenLocationPicker,
            modifier = Modifier.weight(1f, fill = false).testTag("active_origin_pill"),
          ) {
            Row(
              modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
              Icon(
                imageVector = Icons.Rounded.LocationOn,
                contentDescription = null,
                tint = InkPrimary,
                modifier = Modifier.size(16.dp),
              )
              Text(
                text = uiState.origin.label,
                style = MaterialTheme.typography.labelMedium,
                color = InkPrimary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
              )
            }
          }
          Spacer(modifier = Modifier.width(8.dp))
          Row(
            modifier =
              Modifier
                .clip(RoundedCornerShape(50))
                .clickable(onClick = onResetLocation)
                .padding(horizontal = 10.dp, vertical = 8.dp)
                .testTag("reset_location_button"),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp),
          ) {
            Icon(
              imageVector = Icons.Rounded.Refresh,
              contentDescription = null,
              tint = InkSecondary,
              modifier = Modifier.size(15.dp),
            )
            Text(
              text = stringResource(R.string.reset_location),
              style = MaterialTheme.typography.labelMedium,
              color = InkSecondary,
            )
          }
        }
      }

      // Search Bar + Filter/Sort Icon
      item(key = "search_row") {
        Row(
          modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
          Surface(
            modifier = Modifier.weight(1f).height(52.dp),
            shape = RoundedCornerShape(50),
            color = CardSurface,
            shadowElevation = 2.dp,
          ) {
            Row(
              modifier = Modifier.fillMaxSize().padding(horizontal = 16.dp),
              verticalAlignment = Alignment.CenterVertically,
            ) {
              Icon(
                imageVector = Icons.Rounded.Search,
                contentDescription = null,
                tint = InkSecondary,
                modifier = Modifier.size(20.dp),
              )
              Spacer(modifier = Modifier.width(10.dp))
              Box(modifier = Modifier.weight(1f), contentAlignment = Alignment.CenterStart) {
                if (uiState.searchQuery.isEmpty()) {
                  Text(
                    text = stringResource(R.string.search_placeholder),
                    style = MaterialTheme.typography.bodyMedium,
                    color = InkSecondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                  )
                }
                BasicTextField(
                  value = uiState.searchQuery,
                  onValueChange = onSearchQueryChange,
                  singleLine = true,
                  textStyle = MaterialTheme.typography.bodyMedium.copy(color = InkPrimary),
                  cursorBrush = SolidColor(InkPrimary),
                  modifier = Modifier.fillMaxWidth().testTag("explore_search_input"),
                )
              }
              if (uiState.searchQuery.isNotEmpty()) {
                IconButton(
                  onClick = { onSearchQueryChange("") },
                  modifier = Modifier.size(32.dp).testTag("clear_search_button"),
                ) {
                  Icon(
                    imageVector = Icons.Rounded.Close,
                    contentDescription = "Clear search",
                    tint = InkSecondary,
                    modifier = Modifier.size(18.dp),
                  )
                }
              }
            }
          }

          Box {
            Surface(
              modifier = Modifier.size(52.dp).testTag("filter_sort_menu_button"),
              shape = CircleShape,
              color = CardSurface,
              shadowElevation = 2.dp,
              onClick = { showFilterMenu = true },
            ) {
              Box(contentAlignment = Alignment.Center) {
                Icon(
                  imageVector = Icons.Rounded.Tune,
                  contentDescription = "Sort and travel mode",
                  tint = InkPrimary,
                  modifier = Modifier.size(22.dp),
                )
              }
            }

            DropdownMenu(
              expanded = showFilterMenu,
              onDismissRequest = { showFilterMenu = false },
              containerColor = CardSurface,
            ) {
              Text(
                text = "Travel Mode",
                style = MaterialTheme.typography.labelSmall,
                color = InkSecondary,
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp),
              )
              TravelMode.entries.forEach { mode ->
                DropdownMenuItem(
                  text = {
                    Text(
                      text = "${mode.label} (${mode.speedKmH} km/h)",
                      fontWeight = if (uiState.travelMode == mode) FontWeight.Bold else FontWeight.Normal,
                    )
                  },
                  onClick = {
                    onTravelModeSelected(mode)
                    showFilterMenu = false
                  },
                )
              }
              HorizontalDivider(color = HairlineDivider)
              Text(
                text = "Sort Places By",
                style = MaterialTheme.typography.labelSmall,
                color = InkSecondary,
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp),
              )
              SortOption.entries.forEach { option ->
                DropdownMenuItem(
                  text = {
                    Text(
                      text = option.label,
                      fontWeight = if (uiState.sortOption == option) FontWeight.Bold else FontWeight.Normal,
                    )
                  },
                  onClick = {
                    onSortSelected(option)
                    showFilterMenu = false
                  },
                )
              }
            }
          }
        }
      }

      // Category Header + Chips
      item(key = "category_section") {
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
          Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Text(
              text = "Category",
              style = MaterialTheme.typography.titleMedium,
              color = InkPrimary,
            )
            Text(
              text = stringResource(R.string.see_all),
              style = MaterialTheme.typography.labelMedium,
              color = InkSecondary,
              modifier =
                Modifier
                  .clip(RoundedCornerShape(8.dp))
                  .clickable { onCategorySelected(PlaceCategory.ALL) }
                  .padding(horizontal = 6.dp, vertical = 4.dp),
            )
          }

          LazyRow(
            contentPadding = PaddingValues(horizontal = 20.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
          ) {
            items(PlaceCategory.entries, key = { it.name }) { category ->
              val selected = uiState.selectedCategory == category
              Surface(
                shape = RoundedCornerShape(50),
                color = if (selected) InkPrimary else CardSurface,
                shadowElevation = if (selected) 3.dp else 1.dp,
                onClick = { onCategorySelected(category) },
                modifier = Modifier.height(46.dp).testTag("category_chip_${category.name}"),
              ) {
                Row(
                  modifier = Modifier.padding(start = 6.dp, end = 16.dp),
                  verticalAlignment = Alignment.CenterVertically,
                  horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                  Box(
                    modifier =
                      Modifier
                        .size(34.dp)
                        .clip(CircleShape)
                        .background(if (selected) CardSurface else SoftChipBg),
                    contentAlignment = Alignment.Center,
                  ) {
                    Icon(
                      imageVector = GeoUtils.iconForCategory(category.label),
                      contentDescription = null,
                      tint = InkPrimary,
                      modifier = Modifier.size(18.dp),
                    )
                  }
                  Text(
                    text = category.label,
                    style = MaterialTheme.typography.labelLarge,
                    color = if (selected) CardSurface else InkPrimary,
                  )
                }
              }
            }
          }
        }
      }

      // Sort + Travel Mode Pills Row
      item(key = "sort_row") {
        LazyRow(
          contentPadding = PaddingValues(horizontal = 20.dp),
          horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          items(SortOption.entries, key = { it.name }) { sort ->
            val active = uiState.sortOption == sort
            Surface(
              shape = RoundedCornerShape(50),
              color = if (active) InkPrimary else SoftChipBg,
              onClick = { onSortSelected(sort) },
              modifier = Modifier.testTag("sort_chip_${sort.name}"),
            ) {
              Text(
                text = "Sort: ${sort.label}",
                style = MaterialTheme.typography.labelMedium,
                color = if (active) CardSurface else InkPrimary,
                modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
              )
            }
          }
          items(TravelMode.entries, key = { "mode_${it.name}" }) { mode ->
            val active = uiState.travelMode == mode
            val modeIcon =
              when (mode) {
                TravelMode.WALK -> Icons.Rounded.DirectionsWalk
                TravelMode.TWO_WHEELER -> Icons.Rounded.TwoWheeler
                TravelMode.DRIVE -> Icons.Rounded.DirectionsCar
              }
            Surface(
              shape = RoundedCornerShape(50),
              color = if (active) InkPrimary else CardSurface,
              shadowElevation = if (active) 2.dp else 0.dp,
              onClick = { onTravelModeSelected(mode) },
              modifier = Modifier.testTag("explore_mode_${mode.name}"),
            ) {
              Row(
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(5.dp),
              ) {
                Icon(
                  imageVector = modeIcon,
                  contentDescription = null,
                  tint = if (active) CardSurface else InkPrimary,
                  modifier = Modifier.size(15.dp),
                )
                Text(
                  text = mode.label,
                  style = MaterialTheme.typography.labelMedium,
                  color = if (active) CardSurface else InkPrimary,
                )
              }
            }
          }
        }
      }

      // Honest Widened Radius Banner
      if (uiState.widenedBeyond50Km && !uiState.isLoading) {
        item(key = "widened_banner") {
          Surface(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp),
            shape = RoundedCornerShape(18.dp),
            color = AmberBannerBg,
          ) {
            Row(
              modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
              Icon(
                imageVector = Icons.Rounded.WarningAmber,
                contentDescription = null,
                tint = AmberBannerInk,
                modifier = Modifier.size(20.dp),
              )
              Text(
                text = stringResource(R.string.widened_radius_banner),
                style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Medium),
                color = AmberBannerInk,
                modifier = Modifier.weight(1f),
              )
            }
          }
        }
      }

      // Nearby Header + Total Count + See All
      item(key = "nearby_header") {
        val count = uiState.places.size
        val countSubtitle =
          when {
            uiState.searchQuery.isNotBlank() -> "$count places matching \"${uiState.searchQuery.trim()}\""
            uiState.showAllIndia -> "$count places across India"
            uiState.radiusKm != null -> "$count places within ${uiState.radiusKm} km"
            else -> "$count nearest places across India"
          }

        Row(
          modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.Bottom,
        ) {
          Column {
            Text(
              text = if (uiState.showAllIndia || uiState.searchQuery.isNotBlank()) "Explore India" else stringResource(R.string.nearby_header),
              style = MaterialTheme.typography.titleLarge,
              color = InkPrimary,
            )
            Text(
              text = countSubtitle,
              style = MaterialTheme.typography.bodySmall,
              color = InkSecondary,
              modifier = Modifier.testTag("places_count_label"),
            )
          }
          Text(
            text = if (uiState.showAllIndia) "Show Nearby" else stringResource(R.string.see_all),
            style = MaterialTheme.typography.labelLarge,
            color = InkPrimary,
            modifier =
              Modifier
                .clip(RoundedCornerShape(8.dp))
                .clickable(onClick = onToggleSeeAll)
                .padding(horizontal = 8.dp, vertical = 6.dp)
                .testTag("nearby_see_all_button"),
          )
        }
      }

      // Loading Shimmer OR Empty State OR Place Cards
      if (uiState.isLoading) {
        items(3, key = { "shimmer_$it" }) {
          ShimmerPlaceCard(modifier = Modifier.padding(horizontal = 20.dp))
        }
      } else if (uiState.places.isEmpty()) {
        item(key = "empty_state") {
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
                  imageVector = Icons.Rounded.SearchOff,
                  contentDescription = null,
                  tint = InkSecondary,
                  modifier = Modifier.size(30.dp),
                )
              }
              Spacer(modifier = Modifier.height(14.dp))
              Text(
                text = "No matching places found",
                style = MaterialTheme.typography.titleMedium,
                color = InkPrimary,
              )
              Spacer(modifier = Modifier.height(6.dp))
              Text(
                text = "Try clearing your search, switching categories, or browsing all places across India.",
                style = MaterialTheme.typography.bodySmall,
                color = InkSecondary,
              )
              Spacer(modifier = Modifier.height(16.dp))
              Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedButton(
                  onClick = {
                    onSearchQueryChange("")
                    onCategorySelected(PlaceCategory.ALL)
                  },
                  shape = RoundedCornerShape(50),
                ) {
                  Text("Clear filters", color = InkPrimary)
                }
                if (!uiState.showAllIndia) {
                  Button(
                    onClick = onToggleSeeAll,
                    shape = RoundedCornerShape(50),
                    colors = ButtonDefaults.buttonColors(containerColor = InkPrimary, contentColor = CardSurface),
                  ) {
                    Text("See All India")
                  }
                }
              }
            }
          }
        }
      } else {
        itemsIndexed(
          items = uiState.places,
          key = { _, item -> item.place.id },
        ) { index, item ->
          val showTopRatedBadge = uiState.sortOption == SortOption.RATING && index == 0
          StaggeredPlaceCard(
            index = index,
            item = item,
            travelMode = uiState.travelMode,
            showTopRated = showTopRatedBadge,
            onCardClick = { onPlaceClick(item.place.id) },
            onToggleSaved = { onToggleSaved(item.place.id, item.isSaved) },
            onEstimateInfoClick = { showEstimateDialog = true },
            modifier = Modifier.padding(horizontal = 20.dp),
          )
        }
      }
    }
  }
}

@Composable
private fun StaggeredPlaceCard(
  index: Int,
  item: PlaceWithMetrics,
  travelMode: TravelMode,
  showTopRated: Boolean,
  onCardClick: () -> Unit,
  onToggleSaved: () -> Unit,
  onEstimateInfoClick: () -> Unit,
  modifier: Modifier = Modifier,
) {
  var visible by remember(item.place.id) { mutableStateOf(false) }
  LaunchedEffect(item.place.id) {
    delay((index.coerceAtMost(8) * 35L))
    visible = true
  }

  AnimatedVisibility(
    visible = visible,
    enter =
      fadeIn(animationSpec = spring(stiffness = Spring.StiffnessMediumLow)) +
        slideInVertically(
          initialOffsetY = { it / 6 },
          animationSpec = spring(dampingRatio = Spring.DampingRatioLowBouncy, stiffness = Spring.StiffnessMediumLow),
        ),
    modifier = modifier,
  ) {
    val straightFmt = GeoUtils.formatDistance(item.straightDistanceKm)
    val durationFmt = GeoUtils.formatDuration(item.minutesFor(travelMode), travelMode)

    Surface(
      modifier = Modifier.fillMaxWidth().testTag("place_card_${item.place.id}"),
      shape = RoundedCornerShape(24.dp),
      color = CardSurface,
      shadowElevation = 3.dp,
      onClick = onCardClick,
    ) {
      Column(modifier = Modifier.padding(12.dp)) {
        Box(
          modifier =
            Modifier
              .fillMaxWidth()
              .height(176.dp)
              .clip(RoundedCornerShape(18.dp)),
        ) {
          CategoryHeroBanner(
            category = item.place.category,
            customPhotoPath = item.customPhotoPath,
            modifier = Modifier.fillMaxSize(),
          )

          Row(
            modifier =
              Modifier
                .fillMaxWidth()
                .padding(12.dp)
                .align(Alignment.TopStart),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Row(
              horizontalArrangement = Arrangement.spacedBy(8.dp),
              verticalAlignment = Alignment.CenterVertically,
            ) {
              RatingPill(rating = item.place.rating)
              if (showTopRated) {
                TopRatedBadge()
              }
            }

            Surface(
              shape = CircleShape,
              color = CardSurface.copy(alpha = 0.94f),
              shadowElevation = 2.dp,
              onClick = onToggleSaved,
              modifier = Modifier.minimumInteractiveComponentSize().size(40.dp).testTag("heart_button_${item.place.id}"),
            ) {
              Box(contentAlignment = Alignment.Center) {
                Icon(
                  imageVector = if (item.isSaved) Icons.Rounded.Favorite else Icons.Outlined.FavoriteBorder,
                  contentDescription = if (item.isSaved) "Remove from saved" else "Save place",
                  tint = if (item.isSaved) HeartRed else InkPrimary,
                  modifier = Modifier.size(20.dp),
                )
              }
            }
          }

          Surface(
            shape = RoundedCornerShape(50),
            color = InkPrimary.copy(alpha = 0.72f),
            modifier = Modifier.align(Alignment.BottomStart).padding(12.dp),
          ) {
            Text(
              text = "${item.place.city}, ${item.place.state}",
              style = MaterialTheme.typography.labelSmall,
              color = CardSurface,
              modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
            )
          }
        }

        Spacer(modifier = Modifier.height(12.dp))

        Row(
          modifier = Modifier.fillMaxWidth().padding(horizontal = 4.dp),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Column(modifier = Modifier.weight(1f).padding(end = 10.dp)) {
            Text(
              text = item.place.name,
              style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
              color = InkPrimary,
              maxLines = 1,
              overflow = TextOverflow.Ellipsis,
            )
            Spacer(modifier = Modifier.height(3.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
              Text(
                text = "$straightFmt • $durationFmt",
                style = MaterialTheme.typography.bodySmall,
                color = InkSecondary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
              )
              Spacer(modifier = Modifier.width(4.dp))
              EstimateInfoChip(onClick = onEstimateInfoClick)
            }
            Text(
              text = "${item.place.category} • ${item.place.entryFee}",
              style = MaterialTheme.typography.labelSmall,
              color = InkSecondary,
            )
          }

          Button(
            onClick = onCardClick,
            shape = RoundedCornerShape(50),
            colors = ButtonDefaults.buttonColors(containerColor = InkPrimary, contentColor = CardSurface),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
            modifier = Modifier.height(42.dp).testTag("view_details_${item.place.id}"),
          ) {
            Text(
              text = stringResource(R.string.view_details),
              style = MaterialTheme.typography.labelMedium,
            )
          }
        }
      }
    }
  }
}
