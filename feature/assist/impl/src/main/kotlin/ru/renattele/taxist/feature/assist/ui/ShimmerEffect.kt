package ru.renattele.taxist.feature.assist.ui

import androidx.compose.animation.core.EaseInOutCubic
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import ru.renattele.taxist.core.designsystem.theme.TTheme

/**
 * Full-screen animated glow effect that sweeps across the entire screen while AI is responding.
 * Creates an ambient, magical feel during response generation.
 */
@Composable
internal fun FullScreenGlow(
  modifier: Modifier = Modifier,
  isActive: Boolean = true
) {
  if (!isActive) return

  val infiniteTransition = rememberInfiniteTransition(label = "fullscreen_glow")

  val glowOffset by infiniteTransition.animateFloat(
    initialValue = -2000f,
    targetValue = 4000f,
    animationSpec = infiniteRepeatable(
      animation = tween(durationMillis = 3000, easing = EaseInOutCubic),
      repeatMode = RepeatMode.Restart
    ),
    label = "glow_offset"
  )

  val pulseAlpha by infiniteTransition.animateFloat(
    initialValue = 0.02f,
    targetValue = 0.06f,
    animationSpec = infiniteRepeatable(
      animation = tween(durationMillis = 1800, easing = EaseInOutCubic),
      repeatMode = RepeatMode.Reverse
    ),
    label = "pulse_alpha"
  )

  val colorScheme = TTheme.colorScheme

  val glowColors = listOf(
    Color.Transparent,
    colorScheme.primary.copy(alpha = pulseAlpha),
    colorScheme.tertiary.copy(alpha = pulseAlpha * 1.2f),
    colorScheme.secondary.copy(alpha = pulseAlpha),
    colorScheme.primary.copy(alpha = pulseAlpha * 0.7f),
    Color.Transparent
  )

  val glowBrush = Brush.linearGradient(
    colors = glowColors,
    start = Offset(glowOffset, glowOffset * 0.4f),
    end = Offset(glowOffset + 2500f, glowOffset * 0.4f + 2000f)
  )

  Box(
    modifier = modifier
      .fillMaxSize()
      .background(glowBrush)
  )
}

/**
 * Animated shimmer overlay for response card content.
 * Uses a smooth, sweeping gradient effect.
 */
@Composable
internal fun ShimmerOverlay(
  modifier: Modifier = Modifier,
  isActive: Boolean = true
) {
  if (!isActive) return

  val shimmerWidth = 1200f

  val infiniteTransition = rememberInfiniteTransition(label = "shimmer")
  val offset by infiniteTransition.animateFloat(
    initialValue = -shimmerWidth,
    targetValue = shimmerWidth * 2,
    animationSpec = infiniteRepeatable(
      animation = tween(durationMillis = 1800, easing = EaseInOutCubic),
      repeatMode = RepeatMode.Restart
    ),
    label = "shimmer_offset"
  )

  val colorScheme = TTheme.colorScheme
  val shimmerColors = listOf(
    Color.Transparent,
    colorScheme.primary.copy(alpha = 0.08f),
    colorScheme.primary.copy(alpha = 0.15f),
    colorScheme.primary.copy(alpha = 0.08f),
    Color.Transparent
  )

  val shimmerBrush = Brush.linearGradient(
    colors = shimmerColors,
    start = Offset(offset, 0f),
    end = Offset(offset + shimmerWidth, shimmerWidth * 0.6f)
  )

  Box(
    modifier = modifier
      .fillMaxWidth()
      .background(shimmerBrush)
  )
}

/**
 * Beautiful shimmer placeholder lines for loading state.
 * Uses rounded corners and smooth gradient animation.
 */
@Composable
internal fun ShimmerPlaceholder(
  lineCount: Int = 3,
  lineHeight: Dp = 16.dp,
  modifier: Modifier = Modifier
) {
  val infiniteTransition = rememberInfiniteTransition(label = "shimmer_placeholder")
  val offset by infiniteTransition.animateFloat(
    initialValue = 0f,
    targetValue = 1200f,
    animationSpec = infiniteRepeatable(
      animation = tween(durationMillis = 1500, easing = LinearEasing),
      repeatMode = RepeatMode.Restart
    ),
    label = "placeholder_offset"
  )

  val colorScheme = TTheme.colorScheme

  // Vibrant gradient colors matching M3 Expressive
  val shimmerColors = listOf(
    colorScheme.surfaceVariant.copy(alpha = 0.5f),
    colorScheme.primary.copy(alpha = 0.15f),
    colorScheme.surfaceVariant.copy(alpha = 0.5f)
  )

  Column(
    modifier = modifier,
    verticalArrangement = Arrangement.spacedBy(TTheme.spacing.sm)
  ) {
    repeat(lineCount) { index ->
      // Varying widths for natural appearance
      val widthFraction = when (index) {
        0 -> 0.95f
        lineCount - 1 -> 0.55f
        else -> 0.75f + (index * 0.05f).coerceAtMost(0.15f)
      }

      Box(
        modifier = Modifier
          .fillMaxWidth(widthFraction)
          .height(lineHeight)
          .clip(RoundedCornerShape(8.dp))
          .background(
            brush = Brush.linearGradient(
              colors = shimmerColors,
              start = Offset(offset - 600f, 0f),
              end = Offset(offset, 0f)
            )
          )
      )
    }
    }
}

/**
 * Pulsing shimmer effect for cards.
 * Creates a breathing animation effect.
 */
@Composable
internal fun PulsingShimmer(
  modifier: Modifier = Modifier,
  isActive: Boolean = true
) {
  if (!isActive) return

  val infiniteTransition = rememberInfiniteTransition(label = "pulsing_shimmer")
  val alpha by infiniteTransition.animateFloat(
    initialValue = 0.3f,
    targetValue = 0.7f,
    animationSpec = infiniteRepeatable(
      animation = tween(durationMillis = 1000, easing = EaseInOutCubic),
      repeatMode = RepeatMode.Reverse
    ),
    label = "pulse_alpha"
  )

  val colorScheme = TTheme.colorScheme

  Box(
    modifier = modifier
      .fillMaxSize()
      .background(colorScheme.surfaceVariant.copy(alpha = alpha))
  )
}
