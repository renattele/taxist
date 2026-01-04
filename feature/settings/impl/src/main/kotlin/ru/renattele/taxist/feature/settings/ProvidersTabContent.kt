package ru.renattele.taxist.feature.settings

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CloudQueue
import androidx.compose.material.icons.rounded.Build
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.SmartToy
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import ru.renattele.taxist.core.designsystem.component.standardContentPadding
import ru.renattele.taxist.core.designsystem.theme.TTheme
import ru.renattele.taxist.core.model.AiProvider
import ru.renattele.taxist.core.model.ProviderId
import ru.renattele.taxist.core.ui.state.isLoading
import ru.renattele.taxist.feature.providers.api.ProvidersComponent
import ru.renattele.taxist.feature.settings.impl.R

@Composable
fun ProvidersTabContent(
  state: ProvidersComponent.State,
  onProviderSelected: (ProviderId) -> Unit,
  onProviderEdit: (AiProvider) -> Unit,
  onProviderDelete: (ProviderId) -> Unit
) {
  Box(modifier = Modifier.fillMaxSize()) {
    when {
      state.loadingState.isLoading && state.providers.isEmpty() -> {
        CircularProgressIndicator(
          modifier = Modifier.align(Alignment.Center),
          color = TTheme.colorScheme.primary
        )
      }

      state.providers.isEmpty() -> {
        EmptyProvidersState(
          modifier = Modifier.align(Alignment.Center)
        )
      }

      else -> {
        ProvidersList(
          providers = state.providers,
          activeProviderId = state.activeProvider?.id,
          onProviderSelect = onProviderSelected,
          onProviderEdit = onProviderEdit,
          onProviderDelete = onProviderDelete
        )
      }
    }
  }
}

@Composable
private fun EmptyProvidersState(modifier: Modifier = Modifier) {
  Column(
    modifier = modifier.padding(TTheme.spacing.xxl),
    horizontalAlignment = Alignment.CenterHorizontally,
    verticalArrangement = Arrangement.Center
  ) {
    Surface(
      shape = CircleShape,
      color = TTheme.colorScheme.secondaryContainer,
      tonalElevation = 4.dp,
      modifier = Modifier.size(96.dp)
    ) {
      Box(
        modifier = Modifier
          .fillMaxSize()
          .clip(CircleShape)
          .background(
            Brush.radialGradient(
              colors = listOf(
                TTheme.colorScheme.secondary.copy(alpha = 0.2f),
                TTheme.colorScheme.secondaryContainer
              )
            )
          ),
        contentAlignment = Alignment.Center
      ) {
        Icon(
          imageVector = Icons.Outlined.CloudQueue,
          contentDescription = null,
          tint = TTheme.colorScheme.onSecondaryContainer,
          modifier = Modifier.size(48.dp)
        )
      }
    }

    Spacer(modifier = Modifier.height(TTheme.spacing.xl))

    Text(
      text = stringResource(R.string.providers_empty_title),
      style = TTheme.typography.headlineSmall,
      color = TTheme.colorScheme.onSurface
    )

    Spacer(modifier = Modifier.height(TTheme.spacing.sm))

    Text(
      text = stringResource(R.string.providers_empty_desc),
      style = TTheme.typography.bodyMedium,
      color = TTheme.colorScheme.onSurfaceVariant,
      textAlign = TextAlign.Center
    )

    Spacer(modifier = Modifier.height(TTheme.spacing.lg))

    Surface(
      shape = TTheme.shapes.medium,
      color = TTheme.colorScheme.primaryContainer.copy(alpha = 0.5f)
    ) {
      Text(
        text = stringResource(R.string.providers_empty_action),
        style = TTheme.typography.labelMedium,
        color = TTheme.colorScheme.primary,
        modifier = Modifier.padding(
          horizontal = TTheme.spacing.lg,
          vertical = TTheme.spacing.sm
        )
      )
    }
  }
}

@Composable
private fun ProvidersList(
  providers: List<AiProvider>,
  activeProviderId: ProviderId?,
  onProviderSelect: (ProviderId) -> Unit,
  onProviderEdit: (AiProvider) -> Unit,
  onProviderDelete: (ProviderId) -> Unit
) {
  LazyColumn(
    modifier = Modifier.fillMaxSize(),
    contentPadding = standardContentPadding(),
    verticalArrangement = Arrangement.spacedBy(TTheme.spacing.md)
  ) {
    item {
      Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(TTheme.spacing.md)
      ) {
        Surface(
          shape = CircleShape,
          color = TTheme.colorScheme.primaryContainer,
          modifier = Modifier.size(40.dp)
        ) {
          Box(contentAlignment = Alignment.Center, modifier = Modifier.fillMaxSize()) {
            Icon(
              imageVector = Icons.Rounded.SmartToy,
              contentDescription = null,
              tint = TTheme.colorScheme.onPrimaryContainer,
              modifier = Modifier.size(20.dp)
            )
          }
        }
        Column {
          Text(
            text = stringResource(R.string.providers_section_title),
            style = TTheme.typography.titleLarge,
            color = TTheme.colorScheme.onSurface
          )
          Text(
            text = stringResource(R.string.providers_configured, providers.size),
            style = TTheme.typography.bodySmall,
            color = TTheme.colorScheme.onSurfaceVariant
          )
        }
      }
    }

    item {
      Spacer(modifier = Modifier.height(TTheme.spacing.sm))
    }

    itemsIndexed(
      items = providers,
      key = { _, provider -> provider.id.value }
    ) { index, provider ->
      ProviderCard(
        modifier = Modifier.animateItem(
          fadeInSpec = spring(stiffness = Spring.StiffnessMediumLow),
          fadeOutSpec = spring(stiffness = Spring.StiffnessMediumLow),
          placementSpec = spring(stiffness = Spring.StiffnessMediumLow)
        ),
        provider = provider,
        isActive = provider.id == activeProviderId,
        onSelect = { onProviderSelect(provider.id) },
        onEdit = { onProviderEdit(provider) },
        onDelete = { onProviderDelete(provider.id) }
      )
    }

    item {
      Spacer(modifier = Modifier.height(80.dp))
    }
  }
}

@Composable
private fun ProviderCard(
  modifier: Modifier = Modifier,
  provider: AiProvider,
  isActive: Boolean,
  onSelect: () -> Unit,
  onEdit: () -> Unit,
  onDelete: () -> Unit
) {
  val borderColor by animateColorAsState(
    targetValue = if (isActive) {
      TTheme.colorScheme.primary
    } else {
      TTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)
    },
    animationSpec = spring(stiffness = Spring.StiffnessLow),
    label = "borderColor"
  )

  val containerColor by animateColorAsState(
    targetValue = if (isActive) {
      TTheme.colorScheme.primaryContainer.copy(alpha = 0.3f)
    } else {
      TTheme.colorScheme.surfaceContainerLow
    },
    animationSpec = spring(stiffness = Spring.StiffnessLow),
    label = "containerColor"
  )

  Card(
    modifier = modifier
      .fillMaxWidth()
      .clickable(onClick = onSelect),
    shape = TTheme.shapes.large,
    colors = CardDefaults.cardColors(containerColor = containerColor),
    border = BorderStroke(
      width = if (isActive) 2.dp else 1.dp,
      color = borderColor
    )
  ) {
    Column(
      modifier = Modifier
        .fillMaxWidth()
        .padding(TTheme.spacing.lg)
    ) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.Top
      ) {
        Row(
          horizontalArrangement = Arrangement.spacedBy(TTheme.spacing.md),
          verticalAlignment = Alignment.CenterVertically,
          modifier = Modifier.weight(1f)
        ) {
          Surface(
            shape = TTheme.shapes.medium,
            color = if (isActive) {
              TTheme.colorScheme.primary
            } else {
              TTheme.colorScheme.surfaceContainerHigh
            },
            modifier = Modifier.size(48.dp)
          ) {
            Box(contentAlignment = Alignment.Center, modifier = Modifier.fillMaxSize()) {
              Icon(
                imageVector = Icons.Rounded.Person,
                contentDescription = null,
                tint = if (isActive) {
                  TTheme.colorScheme.onPrimary
                } else {
                  TTheme.colorScheme.onSurfaceVariant
                },
                modifier = Modifier.size(24.dp)
              )
            }
          }

          Column(modifier = Modifier.weight(1f)) {
            Text(
              text = provider.displayName,
              style = TTheme.typography.titleMedium,
              color = TTheme.colorScheme.onSurface,
              maxLines = 1,
              overflow = TextOverflow.Ellipsis
            )
            Text(
              text = provider.model,
              style = TTheme.typography.bodyMedium,
              color = TTheme.colorScheme.onSurfaceVariant,
              maxLines = 1,
              overflow = TextOverflow.Ellipsis
            )
          }
        }

        AnimatedVisibility(
          visible = isActive,
          enter = scaleIn(spring(stiffness = Spring.StiffnessMedium)) + fadeIn(),
          exit = scaleOut() + fadeOut()
        ) {
          Surface(
            shape = CircleShape,
            color = TTheme.colorScheme.primary
          ) {
            Icon(
              imageVector = Icons.Rounded.Check,
              contentDescription = stringResource(R.string.cd_selected),
              tint = TTheme.colorScheme.onPrimary,
              modifier = Modifier
                .padding(TTheme.spacing.xs)
                .size(20.dp)
            )
          }
        }
      }

      Spacer(modifier = Modifier.height(TTheme.spacing.md))

      Row(
        horizontalArrangement = Arrangement.spacedBy(TTheme.spacing.sm)
      ) {
        if (provider.supportsTools) {
          FeatureBadge(text = stringResource(R.string.badge_tools))
        }
        if (provider.supportsVision) {
          FeatureBadge(text = stringResource(R.string.badge_vision))
        }
      }

      Spacer(modifier = Modifier.height(TTheme.spacing.md))

      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.End,
        verticalAlignment = Alignment.CenterVertically
      ) {
        FilledTonalIconButton(
          onClick = onEdit,
          colors = IconButtonDefaults.filledTonalIconButtonColors(
            containerColor = TTheme.colorScheme.surfaceContainerHigh
          )
        ) {
          Icon(
            imageVector = Icons.Rounded.Edit,
            contentDescription = stringResource(R.string.cd_edit),
            tint = TTheme.colorScheme.primary
          )
        }

        FilledTonalIconButton(
          onClick = onDelete,
          colors = IconButtonDefaults.filledTonalIconButtonColors(
            containerColor = TTheme.colorScheme.errorContainer.copy(alpha = 0.5f)
          )
        ) {
          Icon(
            imageVector = Icons.Rounded.Delete,
            contentDescription = stringResource(R.string.cd_delete),
            tint = TTheme.colorScheme.error
          )
        }
      }
    }
  }
}

@Composable
private fun FeatureBadge(text: String) {
  val icon = when (text) {
    "Tools" -> Icons.Rounded.Build
    "Vision" -> Icons.Rounded.Visibility
    else -> Icons.Rounded.Check
  }

  Surface(
    shape = androidx.compose.foundation.shape.RoundedCornerShape(12.dp),
    color = TTheme.colorScheme.primaryContainer,
    tonalElevation = 0.dp
  ) {
    Row(
      modifier = Modifier
        .height(28.dp)
        .padding(horizontal = TTheme.spacing.sm),
      horizontalArrangement = Arrangement.spacedBy(TTheme.spacing.xxs),
      verticalAlignment = Alignment.CenterVertically
    ) {
      Icon(
        imageVector = icon,
        contentDescription = null,
        modifier = Modifier.size(14.dp),
        tint = TTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.8f)
      )
      Text(
        text = text,
        style = TTheme.typography.labelSmall,
        color = TTheme.colorScheme.onPrimaryContainer
      )
    }
  }
}
