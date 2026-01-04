package ru.renattele.taxist.feature.assist.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CameraAlt
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import dev.jeziellago.compose.markdowntext.MarkdownText
import ru.renattele.taxist.core.designsystem.theme.TTheme
import ru.renattele.taxist.feature.assist.ExpressiveToolCallsRow
import ru.renattele.taxist.feature.assist.api.AssistComponent.AssistantMessage
import ru.renattele.taxist.feature.assist.api.AssistComponent.MessageStatus
import ru.renattele.taxist.feature.assist.api.AssistComponent.UserMessage
import ru.renattele.taxist.feature.assist.impl.R

/**
 * User message bubble with expressive Material 3 styling.
 * Uses asymmetric corners for visual interest.
 */
@Composable
internal fun CompactUserMessageBubble(
  message: UserMessage,
  modifier: Modifier = Modifier
) {
  val colorScheme = TTheme.colorScheme

  Surface(
    modifier = modifier
      .clip(
        RoundedCornerShape(
          topStart = 24.dp,
          topEnd = 24.dp,
          bottomStart = 24.dp,
          bottomEnd = 8.dp
        )
      ),
    color = colorScheme.primaryContainer,
    tonalElevation = 0.dp
  ) {
    Column(
      modifier = Modifier.padding(TTheme.spacing.lg),
      verticalArrangement = Arrangement.spacedBy(TTheme.spacing.xs)
    ) {
      if (message.imageUri != null) {
        Row(
          horizontalArrangement = Arrangement.spacedBy(TTheme.spacing.xs),
          verticalAlignment = Alignment.CenterVertically
        ) {
          Icon(
            Icons.Outlined.CameraAlt,
            contentDescription = stringResource(R.string.cd_screenshot),
            modifier = Modifier.size(14.dp),
            tint = colorScheme.onPrimaryContainer.copy(alpha = 0.7f)
          )
          Text(
            text = stringResource(R.string.label_screenshot),
            style = TTheme.typography.labelSmall,
            color = colorScheme.onPrimaryContainer.copy(alpha = 0.7f)
          )
        }
      }
      Text(
        text = message.text,
        style = TTheme.typography.bodyLarge,
        color = colorScheme.onPrimaryContainer
      )
    }
  }
}

/**
 * Assistant message bubble with expressive Material 3 styling.
 * Uses asymmetric corners for visual interest.
 */
@Composable
internal fun CompactAssistantMessageBubble(
  message: AssistantMessage,
  isStreaming: Boolean = false,
  modifier: Modifier = Modifier
) {
  val colorScheme = TTheme.colorScheme

  Surface(
    modifier = modifier
      .clip(
        RoundedCornerShape(
          topStart = 24.dp,
          topEnd = 24.dp,
          bottomStart = 8.dp,
          bottomEnd = 24.dp
        )
      ),
    color = colorScheme.secondaryContainer,
    tonalElevation = 0.dp
  ) {
    Column(
      modifier = Modifier.padding(TTheme.spacing.lg),
      verticalArrangement = Arrangement.spacedBy(TTheme.spacing.sm)
    ) {
      // Tool calls row
      if (message.toolCalls.isNotEmpty()) {
        ExpressiveToolCallsRow(toolCalls = message.toolCalls)
      }

      // Response text
      when {
        message.status == MessageStatus.STREAMING && message.text.isEmpty() -> {
          ShimmerPlaceholder(lineCount = 3)
        }

        message.status == MessageStatus.ERROR -> {
          Text(
            text = stringResource(R.string.error_prefix, message.text),
            style = TTheme.typography.bodyMedium,
            color = colorScheme.error
          )
        }

        else -> {
          MarkdownText(
            markdown = message.text,
            style = TTheme.typography.bodyMedium.copy(
              color = colorScheme.onSecondaryContainer
            )
          )
        }
      }
    }
  }
}
