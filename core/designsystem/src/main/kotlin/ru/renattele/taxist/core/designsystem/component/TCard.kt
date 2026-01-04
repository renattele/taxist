package ru.renattele.taxist.core.designsystem.component

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import ru.renattele.taxist.core.designsystem.theme.TTheme

@Stable
enum class TCardStyle {
  DEFAULT,
  SELECTABLE,
  SUBTLE
}

@Composable
fun TCard(
  modifier: Modifier = Modifier,
  style: TCardStyle = TCardStyle.DEFAULT,
  isSelected: Boolean = false,
  onClick: (() -> Unit)? = null,
  content: @Composable () -> Unit
) {
  val borderColor by animateColorAsState(
    targetValue = when {
      isSelected -> TTheme.colorScheme.primary
      style == TCardStyle.SUBTLE -> TTheme.colorScheme.outlineVariant.copy(alpha = 0.3f)
      else -> TTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)
    },
    animationSpec = spring(stiffness = Spring.StiffnessLow),
    label = "borderColor"
  )

  val containerColor by animateColorAsState(
    targetValue = when {
      isSelected -> TTheme.colorScheme.primaryContainer.copy(alpha = 0.3f)
      style == TCardStyle.SUBTLE -> TTheme.colorScheme.surfaceContainerLowest
      else -> TTheme.colorScheme.surfaceContainerLow
    },
    animationSpec = spring(stiffness = Spring.StiffnessLow),
    label = "containerColor"
  )

  Card(
    modifier = modifier
      .fillMaxWidth()
      .let { mod ->
        if (onClick != null) mod.clickable(onClick = onClick) else mod
      },
    shape = TTheme.shapes.large,
    colors = CardDefaults.cardColors(containerColor = containerColor),
    border = BorderStroke(
      width = if (isSelected) 2.dp else 1.dp,
      color = borderColor
    )
  ) {
    content()
  }
}
