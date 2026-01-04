package ru.renattele.taxist.core.ui.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import ru.renattele.taxist.core.designsystem.theme.ExpressiveMotion
import ru.renattele.taxist.core.designsystem.theme.TTheme

@Composable
fun TExpressiveChip(
  selected: Boolean,
  onClick: () -> Unit,
  label: String,
  icon: ImageVector,
  modifier: Modifier = Modifier,
  enabled: Boolean = true
) {
  val colorScheme = TTheme.colorScheme

  val cornerRadius by animateDpAsState(
    targetValue = if (selected) 12.dp else 20.dp,
    animationSpec = spring(
      dampingRatio = Spring.DampingRatioMediumBouncy,
      stiffness = Spring.StiffnessMedium
    ),
    label = "chip_corner"
  )

  val scale by animateFloatAsState(
    targetValue = 1f,
    animationSpec = spring(
      dampingRatio = Spring.DampingRatioMediumBouncy,
      stiffness = Spring.StiffnessMedium
    ),
    label = "chip_scale"
  )

  val containerColor by animateColorAsState(
    targetValue = when {
      !enabled -> colorScheme.surfaceContainerHigh.copy(alpha = 0.38f)
      selected -> colorScheme.primaryContainer
      else -> colorScheme.surfaceContainerHigh
    },
    animationSpec = tween(
      ExpressiveMotion.DurationMedium2,
      easing = ExpressiveMotion.EasingStandard
    ),
    label = "chip_container"
  )

  val contentColor by animateColorAsState(
    targetValue = when {
      !enabled -> colorScheme.onSurfaceVariant.copy(alpha = 0.38f)
      selected -> colorScheme.onPrimaryContainer
      else -> colorScheme.onSurfaceVariant
    },
    animationSpec = tween(
      ExpressiveMotion.DurationMedium2,
      easing = ExpressiveMotion.EasingStandard
    ),
    label = "chip_content"
  )

  val elevation by animateDpAsState(
    targetValue = if (selected) 2.dp else 0.dp,
    animationSpec = spring(
      dampingRatio = Spring.DampingRatioNoBouncy,
      stiffness = Spring.StiffnessMedium
    ),
    label = "chip_elevation"
  )

  Surface(
    onClick = onClick,
    modifier = modifier
      .height(40.dp)
      .scale(scale),
    enabled = enabled,
    shape = RoundedCornerShape(cornerRadius),
    color = containerColor,
    shadowElevation = elevation,
    tonalElevation = if (selected) 4.dp else 0.dp
  ) {
    Row(
      modifier = Modifier.padding(horizontal = TTheme.spacing.md),
      horizontalArrangement = Arrangement.spacedBy(TTheme.spacing.sm),
      verticalAlignment = Alignment.CenterVertically
    ) {
      AnimatedContent(
        targetState = selected,
        transitionSpec = {
          (scaleIn(initialScale = 0.8f) + fadeIn()) togetherWith
            (scaleOut(targetScale = 0.8f) + fadeOut())
        },
        label = "chip_icon"
      ) { isSelected ->
        Icon(
          imageVector = if (isSelected) Icons.Rounded.Check else icon,
          contentDescription = null,
          modifier = Modifier.size(18.dp),
          tint = contentColor
        )
      }

      Text(
        text = label,
        style = TTheme.typography.labelLarge,
        color = contentColor
      )
    }
  }
}
