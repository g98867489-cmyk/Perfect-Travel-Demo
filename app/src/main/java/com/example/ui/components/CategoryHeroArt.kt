package com.example.ui.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.model.GeoUtils
import com.example.ui.theme.CardSurface
import com.example.ui.theme.GoldBadgeBg
import com.example.ui.theme.GoldBadgeInk
import com.example.ui.theme.GoldStar
import com.example.ui.theme.InkPrimary
import com.example.ui.theme.InkSecondary
import com.example.util.LocalImageHelper
import java.util.Locale

@Composable
fun CategoryHeroBanner(
  category: String,
  customPhotoPath: String? = null,
  modifier: Modifier = Modifier,
  iconSize: Dp = 54.dp,
  showCenterIcon: Boolean = true,
) {
  val palette = GeoUtils.paletteForCategory(category)
  val icon = GeoUtils.iconForCategory(category)

  val localBitmap by produceState<ImageBitmap?>(initialValue = null, customPhotoPath) {
    value = LocalImageHelper.decodeLocalImageBitmap(customPhotoPath)
  }

  Box(modifier = modifier) {
    if (localBitmap != null) {
      Image(
        bitmap = localBitmap!!,
        contentDescription = "$category photo",
        contentScale = ContentScale.Crop,
        modifier = Modifier.fillMaxSize(),
      )
      // Subtle top/bottom gradient scrim so overlaid pills remain readable
      Box(
        modifier =
          Modifier
            .fillMaxSize()
            .background(
              Brush.verticalGradient(
                colors = listOf(Color(0x33000000), Color.Transparent, Color(0x44000000)),
              ),
            ),
      )
    } else {
      Box(
        modifier =
          Modifier
            .fillMaxSize()
            .background(
              Brush.linearGradient(
                colors = listOf(palette.startColor, palette.midColor, palette.endColor),
                start = Offset.Zero,
                end = Offset(900f, 700f),
              ),
            ),
      ) {
        // Organic geometric atmosphere drawn on Canvas
        Canvas(modifier = Modifier.fillMaxSize()) {
          val w = size.width
          val h = size.height

          drawCircle(
            color = Color.White.copy(alpha = 0.08f),
            radius = w * 0.34f,
            center = Offset(w * 0.86f, h * 0.18f),
          )
          drawCircle(
            color = Color.White.copy(alpha = 0.05f),
            radius = w * 0.22f,
            center = Offset(w * 0.14f, h * 0.85f),
          )

          val ridge1 =
            Path().apply {
              moveTo(0f, h)
              lineTo(0f, h * 0.68f)
              cubicTo(w * 0.25f, h * 0.50f, w * 0.52f, h * 0.82f, w * 0.78f, h * 0.58f)
              quadraticTo(w * 0.90f, h * 0.48f, w, h * 0.62f)
              lineTo(w, h)
              close()
            }
          drawPath(ridge1, color = Color.Black.copy(alpha = 0.14f))

          val ridge2 =
            Path().apply {
              moveTo(0f, h)
              lineTo(0f, h * 0.80f)
              cubicTo(w * 0.30f, h * 0.92f, w * 0.65f, h * 0.64f, w, h * 0.78f)
              lineTo(w, h)
              close()
            }
          drawPath(ridge2, color = Color.White.copy(alpha = 0.10f))
        }

        if (showCenterIcon) {
          Box(
            modifier =
              Modifier
                .align(Alignment.Center)
                .size(iconSize + 24.dp)
                .clip(CircleShape)
                .background(Color.White.copy(alpha = 0.16f)),
            contentAlignment = Alignment.Center,
          ) {
            Icon(
              imageVector = icon,
              contentDescription = null,
              tint = Color.White.copy(alpha = 0.92f),
              modifier = Modifier.size(iconSize),
            )
          }
        }
      }
    }
  }
}

@Composable
fun RatingPill(
  rating: Double,
  modifier: Modifier = Modifier,
) {
  Surface(
    modifier = modifier,
    shape = RoundedCornerShape(50),
    color = CardSurface,
    shadowElevation = 3.dp,
  ) {
    Row(
      modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(4.dp),
    ) {
      Icon(
        imageVector = Icons.Rounded.Star,
        contentDescription = null,
        tint = GoldStar,
        modifier = Modifier.size(15.dp),
      )
      Text(
        text = String.format(Locale.US, "%.1f", rating),
        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
        color = InkPrimary,
      )
    }
  }
}

@Composable
fun TopRatedBadge(
  modifier: Modifier = Modifier,
) {
  Surface(
    modifier = modifier,
    shape = RoundedCornerShape(50),
    color = GoldBadgeBg,
    shadowElevation = 2.dp,
  ) {
    Row(
      modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(4.dp),
    ) {
      Icon(
        imageVector = Icons.Rounded.Star,
        contentDescription = null,
        tint = GoldBadgeInk,
        modifier = Modifier.size(13.dp),
      )
      Text(
        text = stringResource(R.string.top_rated),
        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
        color = GoldBadgeInk,
      )
    }
  }
}

@Composable
fun EstimateInfoChip(
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
) {
  Row(
    modifier =
      modifier
        .clip(RoundedCornerShape(50))
        .clickable(onClick = onClick)
        .padding(horizontal = 4.dp, vertical = 2.dp),
    verticalAlignment = Alignment.CenterVertically,
    horizontalArrangement = Arrangement.spacedBy(3.dp),
  ) {
    Icon(
      imageVector = Icons.Outlined.Info,
      contentDescription = "Distance estimate details",
      tint = InkSecondary,
      modifier = Modifier.size(14.dp),
    )
    Text(
      text = "Est.",
      style = MaterialTheme.typography.labelSmall,
      color = InkSecondary,
    )
  }
}

@Composable
fun EstimateTooltipDialog(onDismiss: () -> Unit) {
  AlertDialog(
    onDismissRequest = onDismiss,
    containerColor = CardSurface,
    title = {
      Text(
        text = "Distance & Travel Time Estimate",
        style = MaterialTheme.typography.titleMedium,
        color = InkPrimary,
      )
    },
    text = {
      Text(
        text =
          "Because Perfect Travel works 100% offline with zero network calls, distances are computed on-device using Haversine straight-line math multiplied by a 1.35× road factor.\n\nTravel times (~) use average speeds (Walk 4.5 km/h, Two-wheeler 26 km/h, Drive 30 km/h) and do not reflect live traffic or road closures.",
        style = MaterialTheme.typography.bodyMedium,
        color = InkSecondary,
      )
    },
    confirmButton = {
      TextButton(
        onClick = onDismiss,
        modifier = Modifier.testTag("dismiss_estimate_tooltip"),
      ) {
        Text("Got it", color = InkPrimary, fontWeight = FontWeight.SemiBold)
      }
    },
  )
}

@Composable
fun ShimmerPlaceCard(modifier: Modifier = Modifier) {
  val transition = rememberInfiniteTransition(label = "shimmer")
  val shift by transition.animateFloat(
    initialValue = 0f,
    targetValue = 1000f,
    animationSpec = infiniteRepeatable(
      animation = tween(durationMillis = 1100, easing = LinearEasing),
      repeatMode = RepeatMode.Restart,
    ),
    label = "shimmer_shift",
  )

  val shimmerBrush =
    Brush.linearGradient(
      colors = listOf(Color(0xFFECEEF1), Color(0xFFF8F9FA), Color(0xFFECEEF1)),
      start = Offset(shift - 300f, 0f),
      end = Offset(shift, 300f),
    )

  Surface(
    modifier = modifier.fillMaxWidth(),
    shape = RoundedCornerShape(24.dp),
    color = CardSurface,
    shadowElevation = 2.dp,
  ) {
    Column(modifier = Modifier.padding(12.dp)) {
      Box(
        modifier =
          Modifier
            .fillMaxWidth()
            .height(170.dp)
            .clip(RoundedCornerShape(18.dp))
            .background(shimmerBrush),
      )
      Spacer(modifier = Modifier.height(12.dp))
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
          Box(
            modifier =
              Modifier
                .width(160.dp)
                .height(18.dp)
                .clip(RoundedCornerShape(6.dp))
                .background(shimmerBrush),
          )
          Box(
            modifier =
              Modifier
                .width(120.dp)
                .height(14.dp)
                .clip(RoundedCornerShape(6.dp))
                .background(shimmerBrush),
          )
        }
        Box(
          modifier =
            Modifier
              .width(104.dp)
              .height(40.dp)
              .clip(RoundedCornerShape(50))
              .background(shimmerBrush),
        )
      }
    }
  }
}
