package ru.renattele.taxist.core.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import ru.renattele.taxist.core.designsystem.theme.TTheme

@Composable
fun TSectionHeader(
  title: String,
  subtitle: String,
  icon: ImageVector,
  modifier: Modifier = Modifier,
  iconContainerColor: Color = TTheme.colorScheme.primaryContainer,
  iconTint: Color = TTheme.colorScheme.onPrimaryContainer,
  gradientColor: Color = TTheme.colorScheme.primary,
  iconSize: Dp = 48.dp
) {
  Row(
    modifier = modifier.fillMaxWidth(),
    verticalAlignment = Alignment.CenterVertically,
    horizontalArrangement = Arrangement.spacedBy(TTheme.spacing.md)
  ) {
    Surface(
      shape = CircleShape,
      color = iconContainerColor,
      tonalElevation = 2.dp,
      modifier = Modifier.size(iconSize)
    ) {
      Box(
        modifier = Modifier
          .fillMaxSize()
          .clip(CircleShape)
          .background(
            Brush.radialGradient(
              colors = listOf(
                gradientColor.copy(alpha = 0.2f),
                iconContainerColor
              )
            )
          ),
        contentAlignment = Alignment.Center
      ) {
        Icon(
          imageVector = icon,
          contentDescription = null,
          tint = iconTint,
          modifier = Modifier.size(iconSize / 2)
        )
      }
    }

    Column {
      Text(
        text = title,
        style = TTheme.typography.titleLarge,
        color = TTheme.colorScheme.onSurface
      )
      Text(
        text = subtitle,
        style = TTheme.typography.bodyMedium,
        color = TTheme.colorScheme.onSurfaceVariant
      )
    }
  }
}

@Composable
fun TSectionHeaderCompact(
  title: String,
  subtitle: String,
  icon: ImageVector,
  modifier: Modifier = Modifier,
  iconContainerColor: Color = TTheme.colorScheme.tertiaryContainer,
  iconTint: Color = TTheme.colorScheme.onTertiaryContainer,
  gradientColor: Color = TTheme.colorScheme.tertiary
) {
  TSectionHeader(
    title = title,
    subtitle = subtitle,
    icon = icon,
    modifier = modifier,
    iconContainerColor = iconContainerColor,
    iconTint = iconTint,
    gradientColor = gradientColor,
    iconSize = 40.dp
  )
}
