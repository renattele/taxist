package ru.renattele.taxist.core.designsystem.theme

import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.slideOutVertically
import androidx.compose.ui.unit.dp

object ExpressiveMotion {
  val EasingStandard = CubicBezierEasing(0.2f, 0.0f, 0.0f, 1.0f)

  val EasingEmphasized = CubicBezierEasing(0.2f, 0.0f, 0.0f, 1.0f)

  val EasingEmphasizedAccelerate = CubicBezierEasing(0.3f, 0.0f, 0.8f, 0.15f)

  val EasingEmphasizedDecelerate = CubicBezierEasing(0.05f, 0.7f, 0.1f, 1.0f)

  const val DurationShort1 = 50

  const val DurationShort2 = 100

  const val DurationShort3 = 150

  const val DurationShort4 = 200

  const val DurationMedium1 = 250

  const val DurationMedium2 = 300

  const val DurationMedium3 = 350

  const val DurationMedium4 = 400

  const val DurationLong1 = 450

  const val DurationLong2 = 500

  const val DurationLong3 = 550

  const val DurationLong4 = 600

  const val DurationExtraLong1 = 700

  val ExpressiveSpatialSpring = spring<Float>(
    dampingRatio = 0.7f,
    stiffness = Spring.StiffnessLow
  )

  val FastSpatialSpring = spring<Float>(
    dampingRatio = 0.8f,
    stiffness = Spring.StiffnessMediumLow
  )

  val DefaultEffectsSpring = spring<Float>(
    dampingRatio = Spring.DampingRatioNoBouncy,
    stiffness = Spring.StiffnessMedium
  )

  val BouncySpring = spring<Float>(
    dampingRatio = Spring.DampingRatioMediumBouncy,
    stiffness = Spring.StiffnessMedium
  )

  val SnappySpring = spring<Float>(
    dampingRatio = 0.75f,
    stiffness = Spring.StiffnessMediumLow
  )

  const val PredictiveBackDuration = 350

  val predictiveBackTween = tween<Float>(
    durationMillis = PredictiveBackDuration,
    easing = EasingEmphasized
  )

  val NavigationEnterTransition: EnterTransition =
    slideInHorizontally(
      animationSpec = tween(DurationMedium3, easing = EasingEmphasizedDecelerate),
      initialOffsetX = { fullWidth -> (fullWidth * 0.15f).toInt() }
    ) + fadeIn(
      animationSpec = tween(DurationMedium2, easing = EasingStandard)
    ) + scaleIn(
      animationSpec = tween(DurationMedium3, easing = EasingEmphasizedDecelerate),
      initialScale = 0.92f
    )

  val NavigationExitTransition: ExitTransition =
    slideOutHorizontally(
      animationSpec = tween(DurationMedium3, easing = EasingEmphasizedAccelerate),
      targetOffsetX = { fullWidth -> -(fullWidth * 0.1f).toInt() }
    ) + fadeOut(
      animationSpec = tween(DurationShort4, easing = EasingStandard)
    ) + scaleOut(
      animationSpec = tween(DurationMedium3, easing = EasingEmphasizedAccelerate),
      targetScale = 0.95f
    )

  val NavigationPopEnterTransition: EnterTransition =
    slideInHorizontally(
      animationSpec = tween(DurationMedium3, easing = EasingEmphasizedDecelerate),
      initialOffsetX = { fullWidth -> -(fullWidth * 0.1f).toInt() }
    ) + fadeIn(
      animationSpec = tween(DurationMedium2, easing = EasingStandard)
    ) + scaleIn(
      animationSpec = tween(DurationMedium3, easing = EasingEmphasizedDecelerate),
      initialScale = 0.95f
    )

  val NavigationPopExitTransition: ExitTransition =
    slideOutHorizontally(
      animationSpec = tween(DurationMedium3, easing = EasingEmphasizedAccelerate),
      targetOffsetX = { fullWidth -> (fullWidth * 0.15f).toInt() }
    ) + fadeOut(
      animationSpec = tween(DurationShort4, easing = EasingStandard)
    ) + scaleOut(
      animationSpec = tween(DurationMedium3, easing = EasingEmphasizedAccelerate),
      targetScale = 0.92f
    )

  val FadeThroughEnter: EnterTransition =
    fadeIn(
      animationSpec = tween(DurationMedium2, delayMillis = DurationShort3, easing = EasingStandard)
    ) + scaleIn(
      animationSpec = tween(DurationMedium2, delayMillis = DurationShort3, easing = EasingStandard),
      initialScale = 0.92f
    )

  val FadeThroughExit: ExitTransition =
    fadeOut(
      animationSpec = tween(DurationShort3, easing = EasingStandard)
    )

  val SlideUpEnter: EnterTransition =
    slideInVertically(
      animationSpec = tween(DurationMedium3, easing = EasingEmphasizedDecelerate),
      initialOffsetY = { fullHeight -> fullHeight / 4 }
    ) + fadeIn(
      animationSpec = tween(DurationMedium2, easing = EasingStandard)
    )

  val SlideDownExit: ExitTransition =
    slideOutVertically(
      animationSpec = tween(DurationMedium2, easing = EasingEmphasizedAccelerate),
      targetOffsetY = { fullHeight -> fullHeight / 4 }
    ) + fadeOut(
      animationSpec = tween(DurationShort4, easing = EasingStandard)
    )
}

object PredictiveBackTransform {
  val MaxTranslationY = 80.dp

  const val MaxScaleReduction = 0.08f

  val MaxCornerRadius = 28.dp

  const val VisualThreshold = 0.05f

  fun calculateTransform(progress: Float): BackTransformValues {
    val adjustedProgress = ((progress - VisualThreshold) / (1f - VisualThreshold)).coerceIn(0f, 1f)
    return BackTransformValues(
      scale = 1f - (MaxScaleReduction * adjustedProgress),
      translationY = MaxTranslationY.value * adjustedProgress,
      alpha = 1f - (0.1f * adjustedProgress),
      cornerRadius = MaxCornerRadius.value * adjustedProgress
    )
  }
}

data class BackTransformValues(
  val scale: Float,
  val translationY: Float,
  val alpha: Float,
  val cornerRadius: Float
)
