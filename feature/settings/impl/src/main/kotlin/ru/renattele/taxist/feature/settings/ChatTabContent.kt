package ru.renattele.taxist.feature.settings

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import ru.renattele.taxist.core.designsystem.component.standardContentPadding
import ru.renattele.taxist.core.designsystem.theme.TTheme
import ru.renattele.taxist.feature.settings.api.SettingsComponent
import ru.renattele.taxist.feature.settings.impl.R

@Composable
fun ChatTabContent(
  state: SettingsComponent.State,
  onSystemPromptChange: (String?) -> Unit,
  onRerunOnboarding: () -> Unit
) {
  LazyColumn(
    modifier = Modifier.fillMaxSize(),
    contentPadding = standardContentPadding(),
    verticalArrangement = Arrangement.spacedBy(TTheme.spacing.lg)
  ) {
    item {
      ExpressiveSectionHeader(
        title = stringResource(R.string.chat_section_title),
        subtitle = stringResource(R.string.chat_section_subtitle),
        icon = Icons.Rounded.AutoAwesome
      )
    }

    item {
      SystemPromptCard(
        systemPrompt = state.systemPrompt,
        onSystemPromptChange = onSystemPromptChange
      )
    }

    item {
      Spacer(modifier = Modifier.height(TTheme.spacing.xl))
    }

    item {
      HelpCard()
    }

    item {
      Spacer(modifier = Modifier.height(TTheme.spacing.md))
    }

    item {
      RerunOnboardingCard(onClick = onRerunOnboarding)
    }
  }
}

@Composable
private fun ExpressiveSectionHeader(
  title: String,
  subtitle: String,
  icon: androidx.compose.ui.graphics.vector.ImageVector
) {
  Row(
    modifier = Modifier.fillMaxWidth(),
    verticalAlignment = Alignment.CenterVertically,
    horizontalArrangement = Arrangement.spacedBy(TTheme.spacing.md)
  ) {
    Surface(
      shape = CircleShape,
      color = TTheme.colorScheme.primaryContainer,
      tonalElevation = 2.dp,
      modifier = Modifier.size(48.dp)
    ) {
      Box(
        modifier = Modifier
          .fillMaxSize()
          .clip(CircleShape)
          .background(
            Brush.radialGradient(
              colors = listOf(
                TTheme.colorScheme.primary.copy(alpha = 0.2f),
                TTheme.colorScheme.primaryContainer
              )
            )
          ),
        contentAlignment = Alignment.Center
      ) {
        Icon(
          imageVector = icon,
          contentDescription = null,
          tint = TTheme.colorScheme.onPrimaryContainer,
          modifier = Modifier.size(24.dp)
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
private fun SystemPromptCard(
  systemPrompt: String?,
  onSystemPromptChange: (String?) -> Unit
) {
  var localPrompt by remember(systemPrompt) { mutableStateOf(systemPrompt ?: "") }
  val isCustomActive = !systemPrompt.isNullOrBlank()

  val borderColor by animateColorAsState(
    targetValue = if (isCustomActive) {
      TTheme.colorScheme.primary
    } else {
      TTheme.colorScheme.outlineVariant
    },
    animationSpec = spring(stiffness = Spring.StiffnessLow),
    label = "borderColor"
  )

  Card(
    modifier = Modifier.fillMaxWidth(),
    shape = TTheme.shapes.large,
    colors = CardDefaults.cardColors(
      containerColor = TTheme.colorScheme.surfaceContainerLow
    ),
    border = BorderStroke(1.dp, borderColor)
  ) {
    Column(
      modifier = Modifier
        .fillMaxWidth()
        .padding(TTheme.spacing.lg),
      verticalArrangement = Arrangement.spacedBy(TTheme.spacing.md)
    ) {
      Text(
        text = stringResource(R.string.chat_customize_title),
        style = TTheme.typography.titleMedium,
        color = TTheme.colorScheme.onSurface
      )

      Text(
        text = stringResource(R.string.chat_customize_desc),
        style = TTheme.typography.bodyMedium,
        color = TTheme.colorScheme.onSurfaceVariant
      )

      Spacer(modifier = Modifier.height(TTheme.spacing.sm))

      OutlinedTextField(
        value = localPrompt,
        onValueChange = { newValue ->
          localPrompt = newValue
          onSystemPromptChange(newValue.takeIf { it.isNotBlank() })
        },
        label = { Text(stringResource(R.string.chat_system_prompt_label)) },
        placeholder = {
          Text(
            text = stringResource(R.string.chat_system_prompt_hint),
            color = TTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f)
          )
        },
        modifier = Modifier.fillMaxWidth(),
        minLines = 5,
        maxLines = 10,
        shape = TTheme.shapes.medium,
        colors = OutlinedTextFieldDefaults.colors(
          focusedBorderColor = TTheme.colorScheme.primary,
          unfocusedBorderColor = TTheme.colorScheme.outline,
          focusedContainerColor = TTheme.colorScheme.surface,
          unfocusedContainerColor = TTheme.colorScheme.surface
        )
      )
    }
  }
}

@Composable
private fun HelpCard() {
  Card(
    modifier = Modifier.fillMaxWidth(),
    shape = TTheme.shapes.large,
    colors = CardDefaults.cardColors(
      containerColor = TTheme.colorScheme.tertiaryContainer.copy(alpha = 0.3f)
    )
  ) {
    Row(
      modifier = Modifier
        .fillMaxWidth()
        .padding(TTheme.spacing.lg),
      horizontalArrangement = Arrangement.spacedBy(TTheme.spacing.md)
    ) {
      Icon(
        imageVector = Icons.Rounded.Info,
        contentDescription = null,
        tint = TTheme.colorScheme.tertiary,
        modifier = Modifier.size(24.dp)
      )

      Column(
        verticalArrangement = Arrangement.spacedBy(TTheme.spacing.xs)
      ) {
        Text(
          text = stringResource(R.string.chat_tips_title),
          style = TTheme.typography.titleSmall,
          color = TTheme.colorScheme.onSurface
        )
        Text(
          text = stringResource(R.string.chat_tips_desc),
          style = TTheme.typography.bodySmall,
          color = TTheme.colorScheme.onSurfaceVariant
        )
      }
    }
  }
}

@Composable
private fun RerunOnboardingCard(onClick: () -> Unit) {
  Card(
    onClick = onClick,
    modifier = Modifier.fillMaxWidth(),
    shape = TTheme.shapes.large,
    colors = CardDefaults.cardColors(
      containerColor = TTheme.colorScheme.surfaceContainerLow
    )
  ) {
    Row(
      modifier = Modifier
        .fillMaxWidth()
        .padding(TTheme.spacing.lg),
      horizontalArrangement = Arrangement.spacedBy(TTheme.spacing.md),
      verticalAlignment = Alignment.CenterVertically
    ) {
      Surface(
        shape = CircleShape,
        color = TTheme.colorScheme.secondaryContainer,
        modifier = Modifier.size(40.dp)
      ) {
        Box(
          modifier = Modifier.fillMaxSize(),
          contentAlignment = Alignment.Center
        ) {
          Icon(
            imageVector = Icons.Rounded.Refresh,
            contentDescription = null,
            tint = TTheme.colorScheme.onSecondaryContainer,
            modifier = Modifier.size(20.dp)
          )
        }
      }

      Column(
        verticalArrangement = Arrangement.spacedBy(TTheme.spacing.xs)
      ) {
        Text(
          text = stringResource(R.string.onboarding_rerun_title),
          style = TTheme.typography.titleSmall,
          color = TTheme.colorScheme.onSurface
        )
        Text(
          text = stringResource(R.string.onboarding_rerun_desc),
          style = TTheme.typography.bodySmall,
          color = TTheme.colorScheme.onSurfaceVariant
        )
      }
    }
  }
}
