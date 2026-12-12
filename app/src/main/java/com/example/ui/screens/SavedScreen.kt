package com.example.ui.screens

import androidx.compose.animation.animateColorAsState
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.SwipeToDismissBox
import androidx.compose.material3.SwipeToDismissBoxValue
import androidx.compose.material3.Text
import androidx.compose.material3.rememberSwipeToDismissBoxState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.data.model.GeoUtils
import com.example.data.model.PlaceWithMetrics
import com.example.data.model.SavedSortOption
import com.example.data.model.TravelMode
import com.example.ui.components.CategoryHeroBanner
import com.example.ui.theme.CanvasBg
import com.example.ui.theme.CardSurface
import com.example.ui.theme.ErrorRed
import com.example.ui.theme.GoldStar
import com.example.ui.theme.InkPrimary
import com.example.ui.theme.InkSecondary
import com.example.ui.theme.SoftChipBg
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SavedScreen(
  savedPlaces: List<PlaceWithMetrics>,
  sortOption: SavedSortOption,
  travelMode: TravelMode,
  onSortSelected: (SavedSortOption) -> Unit,
  onPlaceClick: (String) -> Unit,
  onRemoveSaved: (PlaceWithMetrics) -> Unit,
  onExploreClick: () -> Unit,
  bottomContentPadding: Dp,
  modifier: Modifier = Modifier,
) {
  Box(
    modifier = modifier.fillMaxSize().background(CanvasBg).statusBarsPadding(),
    contentAlignment = Alignment.TopCenter,
  ) {
    LazyColumn(
      modifier = Modifier.widthIn(max = 600.dp).fillMaxSize(),
      contentPadding = PaddingValues(top = 12.dp, bottom = bottomContentPadding + 20.dp),
      verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
      item(key = "saved_header") {
        Column(modifier = Modifier.padding(horizontal = 20.dp)) {
          Text(
            text = "Saved\nPlaces",
            style = MaterialTheme.typography.displaySmall,
            color = InkPrimary,
          )
          Spacer(modifier = Modifier.height(4.dp))
          Text(
            text =
              if (savedPlaces.isEmpty()) "Heart destinations to keep them handy offline"
              else "${savedPlaces.size} saved • Swipe left to remove",
            style = MaterialTheme.typography.bodySmall,
            color = InkSecondary,
          )
        }
      }

      if (savedPlaces.isNotEmpty()) {
        item(key = "saved_sort_row") {
          LazyRow(
            contentPadding = PaddingValues(horizontal = 20.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            items(SavedSortOption.entries, key = { it.name }) { opt ->
              val active = opt == sortOption
              Surface(
                shape = RoundedCornerShape(50),
                color = if (active) InkPrimary else CardSurface,
                shadowElevation = if (active) 2.dp else 0.dp,
                onClick = { onSortSelected(opt) },
                modifier = Modifier.testTag("saved_sort_${opt.name}"),
              ) {
                Text(
                  text = opt.label,
                  style = MaterialTheme.typography.labelMedium,
                  color = if (active) CardSurface else InkPrimary,
                  modifier = Modifier.padding(horizontal = 14.dp, vertical = 9.dp),
                )
              }
            }
          }
        }
      }

      if (savedPlaces.isEmpty()) {
        item(key = "saved_empty") {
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
                  imageVector = Icons.Outlined.FavoriteBorder,
                  contentDescription = null,
                  tint = InkPrimary,
                  modifier = Modifier.size(30.dp),
                )
              }
              Spacer(modifier = Modifier.height(14.dp))
              Text(
                text = "No saved places yet",
                style = MaterialTheme.typography.titleMedium,
                color = InkPrimary,
              )
              Spacer(modifier = Modifier.height(6.dp))
              Text(
                text = "Tap the heart on any destination in Explore to bookmark it offline.",
                style = MaterialTheme.typography.bodySmall,
                color = InkSecondary,
              )
              Spacer(modifier = Modifier.height(16.dp))
              Button(
                onClick = onExploreClick,
                shape = RoundedCornerShape(50),
                colors = ButtonDefaults.buttonColors(containerColor = InkPrimary, contentColor = CardSurface),
                modifier = Modifier.testTag("saved_explore_cta"),
              ) {
                Text("Explore Places")
              }
            }
          }
        }
      } else {
        items(savedPlaces, key = { it.place.id }) { item ->
          val dismissState =
            rememberSwipeToDismissBoxState(
              confirmValueChange = { value ->
                if (value == SwipeToDismissBoxValue.EndToStart) {
                  onRemoveSaved(item)
                  true
                } else {
                  false
                }
              },
            )

          SwipeToDismissBox(
            state = dismissState,
            enableDismissFromStartToEnd = false,
            modifier = Modifier.padding(horizontal = 20.dp),
            backgroundContent = {
              val bgColor by animateColorAsState(
                targetValue =
                  if (dismissState.targetValue == SwipeToDismissBoxValue.EndToStart) ErrorRed
                  else ErrorRed.copy(alpha = 0.75f),
                label = "swipe_bg",
              )
              Box(
                modifier =
                  Modifier
                    .fillMaxSize()
                    .clip(RoundedCornerShape(24.dp))
                    .background(bgColor)
                    .padding(end = 22.dp),
                contentAlignment = Alignment.CenterEnd,
              ) {
                Row(
                  verticalAlignment = Alignment.CenterVertically,
                  horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                  Icon(Icons.Rounded.DeleteOutline, contentDescription = "Remove", tint = Color.White)
                  Text("Remove", style = MaterialTheme.typography.labelLarge, color = Color.White)
                }
              }
            },
          ) {
            Surface(
              modifier = Modifier.fillMaxWidth().testTag("saved_card_${item.place.id}"),
              shape = RoundedCornerShape(24.dp),
              color = CardSurface,
              shadowElevation = 2.dp,
              onClick = { onPlaceClick(item.place.id) },
            ) {
              Row(
                modifier = Modifier.padding(12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(14.dp),
              ) {
                Box(
                  modifier = Modifier.size(84.dp).clip(RoundedCornerShape(16.dp)),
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
                  Text(
                    text = "${item.place.city}, ${item.place.state}",
                    style = MaterialTheme.typography.bodySmall,
                    color = InkSecondary,
                    maxLines = 1,
                  )
                  Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                  ) {
                    Icon(Icons.Rounded.Star, contentDescription = null, tint = GoldStar, modifier = Modifier.size(15.dp))
                    Text(
                      text = String.format(Locale.US, "%.1f", item.place.rating),
                      style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                      color = InkPrimary,
                    )
                    Text("•", color = InkSecondary)
                    Text(
                      text = "${GeoUtils.formatDistance(item.straightDistanceKm)} • ${GeoUtils.formatDuration(item.minutesFor(travelMode), travelMode)}",
                      style = MaterialTheme.typography.labelSmall,
                      color = InkSecondary,
                      maxLines = 1,
                      overflow = TextOverflow.Ellipsis,
                    )
                  }
                }

                Spacer(modifier = Modifier.width(2.dp))
              }
            }
          }
        }
      }
    }
  }
}
