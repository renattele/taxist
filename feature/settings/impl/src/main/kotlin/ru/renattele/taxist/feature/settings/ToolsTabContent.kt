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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.OpenInNew
import androidx.compose.material.icons.outlined.Apps
import androidx.compose.material.icons.outlined.Cloud
import androidx.compose.material.icons.outlined.Extension
import androidx.compose.material.icons.outlined.Key
import androidx.compose.material.icons.outlined.PhoneAndroid
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.rounded.Build
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Cloud
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import ru.renattele.taxist.core.designsystem.component.standardContentPadding
import ru.renattele.taxist.core.designsystem.theme.TTheme
import ru.renattele.taxist.core.model.BuiltInTool
import ru.renattele.taxist.core.model.McpServerWithStatus
import ru.renattele.taxist.core.model.ToolIcon
import ru.renattele.taxist.feature.settings.api.SettingsComponent
import ru.renattele.taxist.feature.settings.impl.R

@Composable
fun ToolsTabContent(
  state: SettingsComponent.State,
  onToolToggle: (String, Boolean) -> Unit,
  onServerToggle: (String, Boolean) -> Unit,
  onServerEdit: (String) -> Unit,
  onServerDelete: (String) -> Unit,
  onExaApiKeyChange: (String?) -> Unit = {}
) {
  LazyColumn(
    modifier = Modifier.fillMaxSize(),
    contentPadding = standardContentPadding(),
    verticalArrangement = Arrangement.spacedBy(TTheme.spacing.md)
  ) {
    item {
      ExpressiveSectionHeader(
        title = stringResource(R.string.tools_builtin_title),
        subtitle = stringResource(R.string.tools_builtin_subtitle),
        icon = Icons.Rounded.Build
      )
    }

    item {
      BuiltInToolsCard(
        tools = state.builtInTools,
        onToolToggle = onToolToggle
      )
    }

    item {
      Spacer(modifier = Modifier.height(TTheme.spacing.lg))
    }

    item {
      ExpressiveSectionHeader(
        title = stringResource(R.string.tools_api_keys_title),
        subtitle = stringResource(R.string.tools_api_keys_subtitle),
        icon = Icons.Outlined.Key
      )
    }

    item {
      ExaApiKeyCard(
        apiKey = state.exaApiKey,
        onApiKeyChange = onExaApiKeyChange
      )
    }

    item {
      Spacer(modifier = Modifier.height(TTheme.spacing.lg))
    }

    item {
      ExpressiveSectionHeader(
        title = stringResource(R.string.tools_mcp_title),
        subtitle = stringResource(R.string.tools_mcp_subtitle, state.mcpServers.size),
        icon = Icons.Rounded.Cloud
      )
    }

    if (state.mcpServers.isEmpty()) {
      item {
        EmptyServersCard()
      }
    } else {
      items(
        items = state.mcpServers,
        key = { it.server.id }
      ) { serverWithStatus ->
        McpServerCard(
          modifier = Modifier.animateItem(
            fadeInSpec = spring(stiffness = Spring.StiffnessMediumLow),
            fadeOutSpec = spring(stiffness = Spring.StiffnessMediumLow),
            placementSpec = spring(stiffness = Spring.StiffnessMediumLow)
          ),
          serverWithStatus = serverWithStatus,
          onToggle = { enabled ->
            onServerToggle(serverWithStatus.server.id, enabled)
          },
          onEdit = { onServerEdit(serverWithStatus.server.id) },
          onDelete = { onServerDelete(serverWithStatus.server.id) }
        )
      }
    }

    item {
      Spacer(modifier = Modifier.height(80.dp))
    }
  }
}

@Composable
private fun ExpressiveSectionHeader(
  title: String,
  subtitle: String,
  icon: ImageVector
) {
  Row(
    modifier = Modifier.fillMaxWidth(),
    verticalAlignment = Alignment.CenterVertically,
    horizontalArrangement = Arrangement.spacedBy(TTheme.spacing.md)
  ) {
    Surface(
      shape = CircleShape,
      color = TTheme.colorScheme.tertiaryContainer,
      modifier = Modifier.size(40.dp)
    ) {
      Box(
        modifier = Modifier
          .fillMaxSize()
          .clip(CircleShape)
          .background(
            Brush.radialGradient(
              colors = listOf(
                TTheme.colorScheme.tertiary.copy(alpha = 0.2f),
                TTheme.colorScheme.tertiaryContainer
              )
            )
          ),
        contentAlignment = Alignment.Center
      ) {
        Icon(
          imageVector = icon,
          contentDescription = null,
          tint = TTheme.colorScheme.onTertiaryContainer,
          modifier = Modifier.size(20.dp)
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
        style = TTheme.typography.bodySmall,
        color = TTheme.colorScheme.onSurfaceVariant
      )
    }
  }
}

@Composable
private fun BuiltInToolsCard(
  tools: List<BuiltInTool>,
  onToolToggle: (String, Boolean) -> Unit
) {
  Card(
    modifier = Modifier.fillMaxWidth(),
    shape = TTheme.shapes.large,
    colors = CardDefaults.cardColors(
      containerColor = TTheme.colorScheme.surfaceContainerLow
    ),
    border = BorderStroke(1.dp, TTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
  ) {
    Column(
      modifier = Modifier
        .fillMaxWidth()
        .padding(TTheme.spacing.sm)
    ) {
      tools.forEachIndexed { index, tool ->
        BuiltInToolRow(
          tool = tool,
          onToggle = { enabled ->
            onToolToggle(tool.id, enabled)
          }
        )
        if (index < tools.lastIndex) {
          Spacer(modifier = Modifier.height(TTheme.spacing.xxs))
        }
      }
    }
  }
}

@Composable
private fun BuiltInToolRow(
  tool: BuiltInTool,
  onToggle: (Boolean) -> Unit
) {
  val iconColor by animateColorAsState(
    targetValue = if (tool.isEnabled) {
      TTheme.colorScheme.primary
    } else {
      TTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f)
    },
    animationSpec = spring(stiffness = Spring.StiffnessLow),
    label = "iconColor"
  )

  Row(
    modifier = Modifier
      .fillMaxWidth()
      .padding(TTheme.spacing.md),
    horizontalArrangement = Arrangement.spacedBy(TTheme.spacing.md),
    verticalAlignment = Alignment.CenterVertically
  ) {
    Surface(
      shape = TTheme.shapes.small,
      color = if (tool.isEnabled) {
        TTheme.colorScheme.primaryContainer.copy(alpha = 0.5f)
      } else {
        TTheme.colorScheme.surfaceContainerHigh
      },
      modifier = Modifier.size(40.dp)
    ) {
      Box(contentAlignment = Alignment.Center, modifier = Modifier.fillMaxSize()) {
        Icon(
          imageVector = tool.icon.toImageVector(),
          contentDescription = null,
          modifier = Modifier.size(20.dp),
          tint = iconColor
        )
      }
    }

    Column(modifier = Modifier.weight(1f)) {
      Text(
        text = tool.name,
        style = TTheme.typography.bodyLarge,
        color = TTheme.colorScheme.onSurface
      )
      Text(
        text = tool.description,
        style = TTheme.typography.bodySmall,
        color = TTheme.colorScheme.onSurfaceVariant,
        maxLines = 2,
        overflow = TextOverflow.Ellipsis
      )
    }

    Switch(
      checked = tool.isEnabled,
      onCheckedChange = onToggle,
      colors = SwitchDefaults.colors(
        checkedThumbColor = TTheme.colorScheme.primary,
        checkedTrackColor = TTheme.colorScheme.primaryContainer
      )
    )
  }
}

private fun ToolIcon.toImageVector(): ImageVector = when (this) {
  ToolIcon.DEVICE_INFO -> Icons.Outlined.PhoneAndroid
  ToolIcon.LIST_APPS -> Icons.Outlined.Apps
  ToolIcon.OPEN_APP -> Icons.AutoMirrored.Outlined.OpenInNew
  ToolIcon.SEARCH -> Icons.Outlined.Search
  ToolIcon.EXTENSION -> Icons.Outlined.Extension
  ToolIcon.CLOUD -> Icons.Outlined.Cloud
  ToolIcon.DEFAULT -> Icons.Outlined.Extension
}

@Composable
private fun McpServerCard(
  modifier: Modifier = Modifier,
  serverWithStatus: McpServerWithStatus,
  onToggle: (Boolean) -> Unit,
  onEdit: () -> Unit,
  onDelete: () -> Unit
) {
  val server = serverWithStatus.server

  val borderColor by animateColorAsState(
    targetValue = if (server.isEnabled) {
      TTheme.colorScheme.outline
    } else {
      TTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)
    },
    animationSpec = spring(stiffness = Spring.StiffnessLow),
    label = "borderColor"
  )

  Card(
    modifier = modifier.fillMaxWidth(),
    shape = TTheme.shapes.large,
    colors = CardDefaults.cardColors(
      containerColor = if (server.isEnabled) {
        TTheme.colorScheme.surfaceContainerLow
      } else {
        TTheme.colorScheme.surfaceContainerLowest
      }
    ),
    border = BorderStroke(1.dp, borderColor)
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
            color = TTheme.colorScheme.surfaceContainerHigh,
            modifier = Modifier.size(48.dp)
          ) {
            Box(contentAlignment = Alignment.Center, modifier = Modifier.fillMaxSize()) {
              Icon(
                imageVector = Icons.Outlined.Cloud,
                contentDescription = null,
                tint = TTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(24.dp)
              )
            }
          }

          Column(modifier = Modifier.weight(1f)) {
            Text(
              text = server.name,
              style = TTheme.typography.titleMedium,
              color = TTheme.colorScheme.onSurface,
              maxLines = 1,
              overflow = TextOverflow.Ellipsis
            )
            Text(
              text = server.url,
              style = TTheme.typography.bodySmall,
              color = TTheme.colorScheme.onSurfaceVariant,
              maxLines = 1,
              overflow = TextOverflow.Ellipsis
            )
          }
        }

        Switch(
          checked = server.isEnabled,
          onCheckedChange = onToggle,
          colors = SwitchDefaults.colors(
            checkedThumbColor = TTheme.colorScheme.primary,
            checkedTrackColor = TTheme.colorScheme.primaryContainer
          )
        )
      }

      Spacer(modifier = Modifier.height(TTheme.spacing.md))

      Surface(
        shape = TTheme.shapes.small,
        color = TTheme.colorScheme.surfaceContainerHigh
      ) {
        Text(
          text = server.transportType.name,
          style = TTheme.typography.labelSmall,
          color = TTheme.colorScheme.onSurfaceVariant,
          modifier = Modifier.padding(
            horizontal = TTheme.spacing.sm,
            vertical = TTheme.spacing.xxs
          )
        )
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
private fun EmptyServersCard() {
  Card(
    modifier = Modifier.fillMaxWidth(),
    shape = TTheme.shapes.large,
    colors = CardDefaults.cardColors(
      containerColor = TTheme.colorScheme.surfaceContainerLowest
    ),
    border = BorderStroke(
      1.dp,
      TTheme.colorScheme.outlineVariant.copy(alpha = 0.3f)
    )
  ) {
    Column(
      modifier = Modifier
        .fillMaxWidth()
        .padding(TTheme.spacing.xl),
      horizontalAlignment = Alignment.CenterHorizontally
    ) {
      Surface(
        shape = CircleShape,
        color = TTheme.colorScheme.surfaceContainerHigh,
        modifier = Modifier.size(64.dp)
      ) {
        Box(contentAlignment = Alignment.Center, modifier = Modifier.fillMaxSize()) {
          Icon(
            imageVector = Icons.Outlined.Cloud,
            contentDescription = null,
            tint = TTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.size(32.dp)
          )
        }
      }

      Spacer(modifier = Modifier.height(TTheme.spacing.md))

      Text(
        text = stringResource(R.string.mcp_empty_title),
        style = TTheme.typography.titleMedium,
        color = TTheme.colorScheme.onSurface
      )

      Spacer(modifier = Modifier.height(TTheme.spacing.xs))

      Text(
        text = stringResource(R.string.mcp_empty_desc_extended),
        style = TTheme.typography.bodySmall,
        color = TTheme.colorScheme.onSurfaceVariant,
        textAlign = TextAlign.Center
      )
    }
  }
}

@Composable
private fun ExaApiKeyCard(
  apiKey: String?,
  onApiKeyChange: (String?) -> Unit
) {
  var localApiKey by remember(apiKey) { mutableStateOf(apiKey ?: "") }
  val hasKey = !apiKey.isNullOrBlank()

  val borderColor by animateColorAsState(
    targetValue = if (hasKey) {
      TTheme.colorScheme.primary
    } else {
      TTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)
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
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
      ) {
        Row(
          horizontalArrangement = Arrangement.spacedBy(TTheme.spacing.md),
          verticalAlignment = Alignment.CenterVertically
        ) {
          Surface(
            shape = TTheme.shapes.medium,
            color = if (hasKey) {
              TTheme.colorScheme.primaryContainer
            } else {
              TTheme.colorScheme.surfaceContainerHigh
            },
            modifier = Modifier.size(40.dp)
          ) {
            Box(contentAlignment = Alignment.Center, modifier = Modifier.fillMaxSize()) {
              Icon(
                imageVector = Icons.Outlined.Search,
                contentDescription = null,
                tint = if (hasKey) {
                  TTheme.colorScheme.onPrimaryContainer
                } else {
                  TTheme.colorScheme.onSurfaceVariant
                },
                modifier = Modifier.size(20.dp)
              )
            }
          }

          Column {
            Text(
              text = stringResource(R.string.exa_title),
              style = TTheme.typography.titleMedium,
              color = TTheme.colorScheme.onSurface
            )
            Text(
              text = if (hasKey) stringResource(R.string.exa_configured) else stringResource(R.string.exa_required),
              style = TTheme.typography.bodySmall,
              color = if (hasKey) {
                TTheme.colorScheme.primary
              } else {
                TTheme.colorScheme.error
              }
            )
          }
        }

        if (hasKey) {
          Surface(
            shape = TTheme.shapes.small,
            color = TTheme.colorScheme.primaryContainer
          ) {
            Row(
              modifier = Modifier.padding(
                horizontal = TTheme.spacing.sm,
                vertical = TTheme.spacing.xxs
              ),
              horizontalArrangement = Arrangement.spacedBy(TTheme.spacing.xxs),
              verticalAlignment = Alignment.CenterVertically
            ) {
              Icon(
                imageVector = Icons.Rounded.CheckCircle,
                contentDescription = null,
                tint = TTheme.colorScheme.primary,
                modifier = Modifier.size(12.dp)
              )
              Text(
                text = stringResource(R.string.exa_active),
                style = TTheme.typography.labelSmall,
                color = TTheme.colorScheme.primary
              )
            }
          }
        }
      }

      Text(
        text = stringResource(R.string.exa_desc),
        style = TTheme.typography.bodySmall,
        color = TTheme.colorScheme.onSurfaceVariant
      )

      OutlinedTextField(
        value = localApiKey,
        onValueChange = { newValue ->
          localApiKey = newValue
          onApiKeyChange(newValue.takeIf { it.isNotBlank() })
        },
        label = { Text(stringResource(R.string.exa_api_key_label)) },
        placeholder = {
          Text(
            text = stringResource(R.string.exa_api_key_hint),
            color = TTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f)
          )
        },
        visualTransformation = PasswordVisualTransformation(),
        modifier = Modifier.fillMaxWidth(),
        singleLine = true,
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
