package ru.renattele.taxist.core.designsystem.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.Typography
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.platform.LocalContext

@Composable
fun TaxistTheme(
  useDarkTheme: Boolean = isSystemInDarkTheme(),
  typography: Typography = ExpressiveTypography,
  shapes: Shapes = ExpressiveShapes,
  spacing: TSpacing = DefaultSpacing,
  content: @Composable () -> Unit,
) {
  val colorScheme = when {
    Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
      val context = LocalContext.current
      if (useDarkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
    }

    else -> if (useDarkTheme) ExpressiveDarkColorScheme else ExpressiveLightColorScheme
  }

  CompositionLocalProvider(LocalSpacing provides spacing) {
    MaterialTheme(colorScheme = colorScheme, typography = typography, shapes = shapes) {
      content()
    }
  }
}

object TTheme {
  val colorScheme: ColorScheme
    @Composable get() = MaterialTheme.colorScheme

  val typography: Typography
    @Composable get() = MaterialTheme.typography

  val shapes: Shapes
    @Composable get() = MaterialTheme.shapes

  val spacing: TSpacing
    @Composable get() = LocalSpacing.current
}

