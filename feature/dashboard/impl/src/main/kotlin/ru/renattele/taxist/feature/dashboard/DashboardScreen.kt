package ru.renattele.taxist.feature.dashboard

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Chat
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.arkivanov.decompose.extensions.compose.subscribeAsState
import kotlinx.coroutines.delay
import ru.renattele.taxist.core.designsystem.theme.ExpressiveMotion
import ru.renattele.taxist.core.designsystem.theme.ExpressiveShapeTokens
import ru.renattele.taxist.core.designsystem.theme.TTheme
import ru.renattele.taxist.feature.dashboard.api.DashboardComponent
import ru.renattele.taxist.feature.dashboard.impl.R

@Composable
fun DashboardScreen(component: DashboardComponent) {
  val state by component.state.subscribeAsState()

  var showIcon by remember { mutableStateOf(false) }
  var showGreeting by remember { mutableStateOf(false) }
  var showSubtitle by remember { mutableStateOf(false) }
  var showFeatures by remember { mutableStateOf(false) }

  val iconAlpha by animateFloatAsState(
    targetValue = if (showIcon) 1f else 0f,
    animationSpec = spring(
      dampingRatio = Spring.DampingRatioMediumBouncy,
      stiffness = Spring.StiffnessLow
    ),
    label = "icon_alpha"
  )
  val iconScale by animateFloatAsState(
    targetValue = if (showIcon) 1f else 0.5f,
    animationSpec = spring(
      dampingRatio = Spring.DampingRatioMediumBouncy,
      stiffness = Spring.StiffnessLow
    ),
    label = "icon_scale"
  )

  val greetingAlpha by animateFloatAsState(
    targetValue = if (showGreeting) 1f else 0f,
    animationSpec = spring(
      dampingRatio = Spring.DampingRatioLowBouncy,
      stiffness = Spring.StiffnessLow
    ),
    label = "greeting_alpha"
  )
  val greetingOffset by animateFloatAsState(
    targetValue = if (showGreeting) 0f else 50f,
    animationSpec = spring(
      dampingRatio = Spring.DampingRatioLowBouncy,
      stiffness = Spring.StiffnessLow
    ),
    label = "greeting_offset"
  )

  val subtitleAlpha by animateFloatAsState(
    targetValue = if (showSubtitle) 1f else 0f,
    animationSpec = spring(
      dampingRatio = Spring.DampingRatioLowBouncy,
      stiffness = Spring.StiffnessLow
    ),
    label = "subtitle_alpha"
  )
  val subtitleOffset by animateFloatAsState(
    targetValue = if (showSubtitle) 0f else 50f,
    animationSpec = spring(
      dampingRatio = Spring.DampingRatioLowBouncy,
      stiffness = Spring.StiffnessLow
    ),
    label = "subtitle_offset"
  )

  val featuresAlpha by animateFloatAsState(
    targetValue = if (showFeatures) 1f else 0f,
    animationSpec = spring(
      dampingRatio = Spring.DampingRatioLowBouncy,
      stiffness = Spring.StiffnessLow
    ),
    label = "features_alpha"
  )
  val featuresOffset by animateFloatAsState(
    targetValue = if (showFeatures) 0f else 80f,
    animationSpec = spring(
      dampingRatio = Spring.DampingRatioLowBouncy,
      stiffness = Spring.StiffnessLow
    ),
    label = "features_offset"
  )

  LaunchedEffect(Unit) {
    delay(100)
    showIcon = true
    delay(200)
    showGreeting = true
    delay(150)
    showSubtitle = true
    delay(150)
    showFeatures = true
  }

  val patternWidth = 1200f

  val infiniteTransition = rememberInfiniteTransition(label = "dashboard_anim")

  val gradientOffset by infiniteTransition.animateFloat(
    initialValue = 0f,
    targetValue = patternWidth,
    animationSpec = infiniteRepeatable(
      animation = tween(6000, easing = LinearEasing),
      repeatMode = RepeatMode.Restart
    ),
    label = "gradient_offset"
  )

  val floatOffset by infiniteTransition.animateFloat(
    initialValue = 0f,
    targetValue = 16f,
    animationSpec = infiniteRepeatable(
      animation = tween(3000, easing = ExpressiveMotion.EasingStandard),
      repeatMode = RepeatMode.Reverse
    ),
    label = "float_offset"
  )

  val iconRotation by infiniteTransition.animateFloat(
    initialValue = -3f,
    targetValue = 3f,
    animationSpec = infiniteRepeatable(
      animation = tween(4000, easing = ExpressiveMotion.EasingStandard),
      repeatMode = RepeatMode.Reverse
    ),
    label = "icon_rotation"
  )

  val glowScale by infiniteTransition.animateFloat(
    initialValue = 1f,
    targetValue = 1.15f,
    animationSpec = infiniteRepeatable(
      animation = tween(2500, easing = ExpressiveMotion.EasingStandard),
      repeatMode = RepeatMode.Reverse
    ),
    label = "glow_scale"
  )

  val colorScheme = TTheme.colorScheme

  val gradientBrush = remember(gradientOffset) {
    Brush.linearGradient(
      colorStops = arrayOf(
        0.0f to colorScheme.primary,
        0.25f to colorScheme.tertiary,
        0.5f to colorScheme.secondary,
        0.75f to colorScheme.tertiary,
        1.0f to colorScheme.primary
      ),
      start = Offset(-gradientOffset, 0f),
      end = Offset(-gradientOffset + patternWidth, 0f)
    )
  }

  val backgroundGradient = Brush.verticalGradient(
    colors = listOf(
      colorScheme.surface,
      colorScheme.surfaceContainerLow,
      colorScheme.surfaceContainer.copy(alpha = 0.5f)
    )
  )

  Scaffold(
    containerColor = colorScheme.surface,
    contentWindowInsets = WindowInsets(0, 0, 0, 0),
    floatingActionButton = {
      ExtendedFloatingActionButton(
        onClick = { component.onEvent(DashboardComponent.Event.SettingsClicked) },
        modifier = Modifier.navigationBarsPadding(),
        containerColor = colorScheme.primaryContainer,
        contentColor = colorScheme.onPrimaryContainer,
        shape = ExpressiveShapeTokens.ExtendedFab
      ) {
        Icon(
          imageVector = Icons.Rounded.Settings,
          contentDescription = null,
          modifier = Modifier.size(22.dp)
        )
        Spacer(modifier = Modifier.width(TTheme.spacing.sm))
        Text(
          text = stringResource(R.string.dashboard_settings),
          style = TTheme.typography.labelLarge
        )
      }
    }
  ) { padding ->
    Box(
      modifier = Modifier
        .fillMaxSize()
        .background(backgroundGradient)
        .padding(padding)
    ) {
      Column(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
      ) {
        Box(
          contentAlignment = Alignment.Center,
          modifier = Modifier
            .graphicsLayer {
              alpha = iconAlpha
              scaleX = iconScale
              scaleY = iconScale
              translationY = floatOffset
              rotationZ = iconRotation
            }
        ) {
          Box(
            modifier = Modifier
              .size(140.dp)
              .scale(glowScale)
              .blur(40.dp)
              .background(
                Brush.radialGradient(
                  colors = listOf(
                    colorScheme.primary.copy(alpha = 0.4f),
                    colorScheme.primaryContainer.copy(alpha = 0.2f),
                    colorScheme.surface.copy(alpha = 0f)
                  )
                )
              )
          )

          Surface(
            modifier = Modifier.size(120.dp),
            shape = CircleShape,
            color = colorScheme.primaryContainer,
            shadowElevation = 12.dp,
            tonalElevation = 8.dp
          ) {
            Box(
              modifier = Modifier
                .fillMaxSize()
                .clip(CircleShape)
                .background(
                  Brush.radialGradient(
                    colors = listOf(
                      colorScheme.primary.copy(alpha = 0.25f),
                      colorScheme.primaryContainer
                    )
                  )
                ),
              contentAlignment = Alignment.Center
            ) {
              Icon(
                imageVector = Icons.AutoMirrored.Rounded.Chat,
                contentDescription = null,
                modifier = Modifier.size(56.dp),
                tint = colorScheme.onPrimaryContainer
              )
            }
          }

          FilledTonalIconButton(
            onClick = { },
            modifier = Modifier
              .align(Alignment.TopEnd)
              .size(36.dp),
            colors = IconButtonDefaults.filledTonalIconButtonColors(
              containerColor = colorScheme.tertiaryContainer,
              contentColor = colorScheme.onTertiaryContainer
            )
          ) {
            Icon(
              imageVector = Icons.Rounded.AutoAwesome,
              contentDescription = null,
              modifier = Modifier.size(18.dp)
            )
          }
        }

        Spacer(modifier = Modifier.height(TTheme.spacing.xxl + TTheme.spacing.lg))

        Text(
          text = stringResource(R.string.dashboard_greeting, state.userName),
          style = TTheme.typography.displayMedium.copy(
            brush = gradientBrush,
            fontWeight = FontWeight.Bold
          ),
          textAlign = TextAlign.Center,
          modifier = Modifier
            .padding(horizontal = TTheme.spacing.lg)
            .graphicsLayer {
              alpha = greetingAlpha
              translationY = greetingOffset
            }
        )

        Spacer(modifier = Modifier.height(TTheme.spacing.lg))

        Column(
          horizontalAlignment = Alignment.CenterHorizontally,
          modifier = Modifier.graphicsLayer {
            alpha = subtitleAlpha
            translationY = subtitleOffset
          }
        ) {
          Text(
            text = stringResource(R.string.dashboard_welcome_title),
            style = TTheme.typography.titleLarge,
            color = colorScheme.onSurface,
            textAlign = TextAlign.Center
          )

          Spacer(modifier = Modifier.height(TTheme.spacing.sm))

          Text(
            text = stringResource(R.string.dashboard_welcome_subtitle),
            style = TTheme.typography.bodyLarge,
            color = colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(horizontal = TTheme.spacing.xxl)
          )
        }

        Spacer(modifier = Modifier.height(TTheme.spacing.xxl * 2))

        Box(
          modifier = Modifier.graphicsLayer {
            alpha = featuresAlpha
            translationY = featuresOffset
          }
        ) {
          FeaturePills()
        }
      }
    }
  }
}

@Composable
private fun FeaturePills() {
  val colorScheme = TTheme.colorScheme
  val features = listOf(
    stringResource(R.string.feature_chat),
    stringResource(R.string.feature_tools),
    stringResource(R.string.feature_vision),
    stringResource(R.string.feature_search)
  )

  Row(
    modifier = Modifier.fillMaxWidth(),
    horizontalArrangement = Arrangement.Center,
    verticalAlignment = Alignment.CenterVertically
  ) {
    features.forEachIndexed { index, feature ->
      val pillColor = when (index % 3) {
        0 -> colorScheme.primaryContainer.copy(alpha = 0.7f)
        1 -> colorScheme.secondaryContainer.copy(alpha = 0.7f)
        else -> colorScheme.tertiaryContainer.copy(alpha = 0.7f)
      }
      val textColor = when (index % 3) {
        0 -> colorScheme.onPrimaryContainer
        1 -> colorScheme.onSecondaryContainer
        else -> colorScheme.onTertiaryContainer
      }

      Surface(
        shape = ExpressiveShapeTokens.Pill,
        color = pillColor,
        tonalElevation = 4.dp,
        shadowElevation = 2.dp
      ) {
        Text(
          text = feature,
          style = TTheme.typography.labelMedium,
          fontWeight = FontWeight.Medium,
          color = textColor,
          modifier = Modifier.padding(
            horizontal = TTheme.spacing.md,
            vertical = TTheme.spacing.sm
          )
        )
      }

      if (index < features.lastIndex) {
        Spacer(modifier = Modifier.width(TTheme.spacing.sm))
      }
    }
  }
}
