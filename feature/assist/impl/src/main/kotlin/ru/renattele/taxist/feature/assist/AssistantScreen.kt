package ru.renattele.taxist.feature.assist

import androidx.activity.compose.PredictiveBackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.EaseOutCubic
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.OpenInNew
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.outlined.Apps
import androidx.compose.material.icons.outlined.CameraAlt
import androidx.compose.material.icons.outlined.DeleteSweep
import androidx.compose.material.icons.outlined.Extension
import androidx.compose.material.icons.outlined.PhoneAndroid
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.rounded.Stop
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilledIconButton
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.arkivanov.decompose.extensions.compose.subscribeAsState
import dev.jeziellago.compose.markdowntext.MarkdownText
import kotlinx.coroutines.CancellationException
import ru.renattele.taxist.core.designsystem.theme.PredictiveBackTransform
import ru.renattele.taxist.core.designsystem.theme.TTheme
import ru.renattele.taxist.core.model.ToolIcon
import ru.renattele.taxist.feature.assist.api.AssistComponent
import ru.renattele.taxist.feature.assist.api.AssistComponent.ConversationTurn
import ru.renattele.taxist.feature.assist.api.AssistComponent.MessageStatus
import ru.renattele.taxist.feature.assist.api.AssistComponent.ToolCallInfo
import ru.renattele.taxist.feature.assist.api.AssistComponent.ToolCallStatus
import ru.renattele.taxist.feature.assist.impl.R
import ru.renattele.taxist.feature.assist.ui.ShimmerPlaceholder

@Composable
internal fun AssistantScreen(component: AssistComponent) {
  val state by component.state.subscribeAsState()

  PredictiveBackHandler(enabled = state.isVisible) { progress ->
    try {
      progress.collect { backEvent ->
        component.onEvent(AssistComponent.Event.BackGestureProgress(backEvent.progress))
      }
      component.onEvent(AssistComponent.Event.BackGestureComplete)
    } catch (e: CancellationException) {
      component.onEvent(AssistComponent.Event.BackGestureCancelled)
    }
  }

  LaunchedEffect(state.isVisible) {
    if (state.isVisible) {
      component.onEvent(AssistComponent.Event.BackGestureProgress(0f))
      component.onEvent(AssistComponent.Event.BackGestureCancelled)
    }
  }

  LaunchedEffect(state.isClosingFromBackGesture) {
    if (state.isClosingFromBackGesture) {
      kotlinx.coroutines.delay(200)
      component.onEvent(AssistComponent.Event.Close)
    }
  }

  val launchProgress by animateFloatAsState(
    targetValue = if (state.isVisible) 1f else 0f,
    animationSpec = spring(
      dampingRatio = 0.8f,
      stiffness = 300f
    ),
    label = "launch_animation"
  )

  val slideDownProgress by animateFloatAsState(
    targetValue = if (state.isClosingFromBackGesture) 1f else 0f,
    animationSpec = tween(durationMillis = 200, easing = EaseOutCubic),
    label = "slide_down"
  )

  val colorScheme = TTheme.colorScheme

  val scrimAlpha = if (state.isVisible) {
    0.6f * launchProgress * (1f - state.backGestureProgress) * (1f - slideDownProgress)
  } else {
    0f
  }

  Box(
    modifier = Modifier
      .fillMaxSize()
      .background(
        Brush.verticalGradient(
          colors = listOf(
            Color.Transparent,
            colorScheme.scrim.copy(alpha = scrimAlpha * 0.3f),
            colorScheme.scrim.copy(alpha = scrimAlpha)
          )
        )
      )
      .clickable(
        onClick = { component.onEvent(AssistComponent.Event.BackGestureComplete) },
        indication = null,
        interactionSource = remember { MutableInteractionSource() }
      )
  ) {
    val density = LocalDensity.current

    val scale = 1.0f - (state.backGestureProgress * 0.08f)

    val translationY = with(density) {
      val maxTranslation = PredictiveBackTransform.MaxTranslationY.toPx()
      val fullSlideDown = 1000.dp.toPx()
      ((1f - launchProgress) * maxTranslation) + (slideDownProgress * fullSlideDown)
    }

    Box(
      modifier = Modifier
        .align(Alignment.BottomCenter)
        .fillMaxWidth()
        .widthIn(max = 640.dp)
        .navigationBarsPadding()
        .imePadding()
        .graphicsLayer {
          scaleX = scale
          scaleY = scale
          this.translationY = translationY
          transformOrigin = TransformOrigin(0.5f, 1.0f)
        }
    ) {
      val totalItems = state.conversationHistory.size

      Surface(
        modifier = Modifier
          .fillMaxWidth()
          .padding(TTheme.spacing.md),
        shape = RoundedCornerShape(32.dp),
        color = colorScheme.surfaceContainerLow.copy(alpha = 0.95f),
        tonalElevation = 2.dp,
        shadowElevation = 16.dp
      ) {
        LazyColumn(
          modifier = Modifier.fillMaxWidth(),
          contentPadding = PaddingValues(
            horizontal = TTheme.spacing.lg,
            vertical = TTheme.spacing.lg
          )
        ) {
          item(key = "clear-conversation-header") {
            AnimatedVisibility(
              visible = state.conversationHistory.isNotEmpty() && !state.isClearingConversation,
              enter = fadeIn(animationSpec = tween(200)) + scaleIn(
                animationSpec = spring(
                  dampingRatio = Spring.DampingRatioMediumBouncy,
                  stiffness = Spring.StiffnessMedium
                ),
                initialScale = 0.8f
              ),
              exit = scaleOut(
                animationSpec = spring(
                  dampingRatio = Spring.DampingRatioMediumBouncy,
                  stiffness = Spring.StiffnessMedium
                ),
                targetScale = 0.8f
              ) + fadeOut(
                animationSpec = tween(200, easing = FastOutSlowInEasing)
              ) + shrinkVertically(
                animationSpec = spring(
                  dampingRatio = Spring.DampingRatioNoBouncy,
                  stiffness = Spring.StiffnessLow
                )
              )
            ) {
              Box(modifier = Modifier.padding(bottom = TTheme.spacing.md)) {
                ClearConversationHeader(
                  onClear = { component.onEvent(AssistComponent.Event.ClearConversation) }
                )
              }
            }
          }

          items(
            items = state.conversationHistory,
            key = { it.id }
          ) { turn ->
            val itemIndex = state.conversationHistory.indexOf(turn)
            val reverseIndex = totalItems - 1 - itemIndex
            val staggerDelay = reverseIndex * 80L

            val visible = remember { mutableStateOf(true) }
            LaunchedEffect(state.isClearingConversation) {
              if (state.isClearingConversation) {
                kotlinx.coroutines.delay(staggerDelay)
                visible.value = false
              } else {
                visible.value = true
              }
            }

            AnimatedVisibility(
              visible = visible.value,
              exit = scaleOut(
                animationSpec = spring(
                  dampingRatio = Spring.DampingRatioMediumBouncy,
                  stiffness = Spring.StiffnessMediumLow
                ),
                targetScale = 0.85f,
                transformOrigin = TransformOrigin(0.5f, 0.5f)
              ) + slideOutVertically(
                animationSpec = spring(
                  dampingRatio = Spring.DampingRatioMediumBouncy,
                  stiffness = Spring.StiffnessMediumLow
                ),
                targetOffsetY = { -it / 3 }
              ) + fadeOut(
                animationSpec = tween(250, easing = FastOutSlowInEasing)
              ) + shrinkVertically(
                animationSpec = spring(
                  dampingRatio = Spring.DampingRatioNoBouncy,
                  stiffness = Spring.StiffnessLow
                ),
                shrinkTowards = Alignment.Top
              ),
              modifier = Modifier.animateItem(
                fadeInSpec = tween(durationMillis = 300),
                fadeOutSpec = null,
                placementSpec = spring(
                  stiffness = Spring.StiffnessLow,
                  dampingRatio = Spring.DampingRatioMediumBouncy
                )
              )
            ) {
              Box(modifier = Modifier.padding(bottom = TTheme.spacing.md)) {
                ConversationTurnItem(turn = turn)
              }
            }
          }

          state.activeStreamingTurn?.let { streamingTurn ->
            item(key = "user-sent-message") {
              AnimatedVisibility(
                visible = true,
                enter = slideInVertically(
                  animationSpec = spring(dampingRatio = 0.7f),
                  initialOffsetY = { it / 2 }
                ) + fadeIn(animationSpec = tween(300)),
                exit = fadeOut(animationSpec = tween(200))
              ) {
                Box(modifier = Modifier.padding(bottom = TTheme.spacing.md)) {
                  UserMessageBubble(
                    text = streamingTurn.userMessage.text,
                    hasScreenshot = streamingTurn.userMessage.imageUri != null
                  )
                }
              }
            }
          }

          if (state.isVisible) {
            item(
              key = "current-user-input",
              contentType = "user-input"
            ) {
              AnimatedVisibility(
                visible = state.showInputField,
                enter = slideInVertically(
                  animationSpec = spring(dampingRatio = 0.7f),
                  initialOffsetY = { it / 2 }
                ) + fadeIn(animationSpec = tween(300)),
                exit = slideOutVertically(
                  animationSpec = tween(200),
                  targetOffsetY = { -it / 4 }
                ) + fadeOut(animationSpec = tween(200))
              ) {
                Box(modifier = Modifier.padding(bottom = TTheme.spacing.md)) {
                  ExpressiveInputField(
                    query = state.currentInput,
                    attachedScreenshotUri = state.attachedScreenshotUri,
                    supportsVision = state.supportsVision,
                    canSend = state.canSend,
                    isStreaming = state.isStreaming,
                    onQueryChange = { component.onEvent(AssistComponent.Event.QueryChange(it)) },
                    onSendQuery = { component.onEvent(AssistComponent.Event.SendQuery) },
                    onCancel = { component.onEvent(AssistComponent.Event.Cancel) },
                    onAttachScreenshot = { component.onEvent(AssistComponent.Event.AttachScreenshot) },
                    onRemoveScreenshot = { component.onEvent(AssistComponent.Event.RemoveScreenshot) }
                  )
                }
              }
            }
          }

          state.activeStreamingTurn?.let { streamingTurn ->
            item(key = "streaming-assistant") {
              StreamingAssistantBubble(
                assistantMessage = streamingTurn.assistantMessage,
                onCancel = { component.onEvent(AssistComponent.Event.Cancel) }
              )
            }
          }
        }
      }
    }
  }
}

@Composable
private fun ClearConversationHeader(onClear: () -> Unit) {
  Box(
    modifier = Modifier.fillMaxWidth(),
    contentAlignment = Alignment.CenterEnd
  ) {
    FilledTonalIconButton(
      onClick = onClear,
      modifier = Modifier.size(40.dp),
      colors = IconButtonDefaults.filledTonalIconButtonColors(
        containerColor = TTheme.colorScheme.surfaceContainerHigh
      )
    ) {
      Icon(
        imageVector = Icons.Outlined.DeleteSweep,
        contentDescription = stringResource(R.string.cd_clear_conversation),
        modifier = Modifier.size(20.dp),
        tint = TTheme.colorScheme.onSurfaceVariant
      )
    }
  }
}

@Composable
private fun ConversationTurnItem(turn: ConversationTurn) {
  Column(
    modifier = Modifier.fillMaxWidth(),
    verticalArrangement = Arrangement.spacedBy(TTheme.spacing.sm)
  ) {
    UserMessageBubble(
      text = turn.userMessage.text,
      hasScreenshot = turn.userMessage.imageUri != null
    )

    AssistantMessageBubble(
      message = turn.assistantMessage,
      isStreaming = false
    )
  }
}

@Composable
private fun UserMessageBubble(
  text: String,
  hasScreenshot: Boolean
) {
  val colorScheme = TTheme.colorScheme

  Surface(
    modifier = Modifier
      .fillMaxWidth()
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
      if (hasScreenshot) {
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
        text = text,
        style = TTheme.typography.bodyLarge,
        color = colorScheme.onPrimaryContainer
      )
    }
  }
}

@Composable
private fun AssistantMessageBubble(
  message: AssistComponent.AssistantMessage,
  isStreaming: Boolean
) {
  val colorScheme = TTheme.colorScheme

  Surface(
    modifier = Modifier
      .fillMaxWidth()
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
      if (message.toolCalls.isNotEmpty()) {
        ExpressiveToolCallsRow(toolCalls = message.toolCalls)
      }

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

@Composable
private fun StreamingAssistantBubble(
  assistantMessage: AssistComponent.AssistantMessage,
  onCancel: () -> Unit
) {
  val colorScheme = TTheme.colorScheme
  val isStreaming = assistantMessage.status == MessageStatus.STREAMING

  val streamingBorderBrush = if (isStreaming) {
    val infiniteTransition = rememberInfiniteTransition(label = "streaming_border")
    val gradientOffset by infiniteTransition.animateFloat(
      initialValue = 0f,
      targetValue = 1000f,
      animationSpec = infiniteRepeatable(
        animation = tween(2000, easing = LinearEasing),
        repeatMode = RepeatMode.Restart
      ),
      label = "gradient_offset"
    )
    Brush.linearGradient(
      colors = listOf(
        colorScheme.primary.copy(alpha = 0.6f),
        colorScheme.tertiary.copy(alpha = 0.6f),
        colorScheme.secondary.copy(alpha = 0.6f),
        colorScheme.primary.copy(alpha = 0.6f)
      ),
      start = Offset(gradientOffset, 0f),
      end = Offset(gradientOffset + 500f, 500f)
    )
  } else {
    null
  }

  Surface(
    modifier = Modifier
      .fillMaxWidth()
      .then(
        if (streamingBorderBrush != null) {
          Modifier
            .clip(
              RoundedCornerShape(
                topStart = 24.dp,
                topEnd = 24.dp,
                bottomStart = 8.dp,
                bottomEnd = 24.dp
              )
            )
            .border(
              width = 2.dp,
              brush = streamingBorderBrush,
              shape = RoundedCornerShape(
                topStart = 24.dp,
                topEnd = 24.dp,
                bottomStart = 8.dp,
                bottomEnd = 24.dp
              )
            )
        } else {
          Modifier.clip(
            RoundedCornerShape(
              topStart = 24.dp,
              topEnd = 24.dp,
              bottomStart = 8.dp,
              bottomEnd = 24.dp
            )
          )
        }
      ),
    color = colorScheme.secondaryContainer,
    tonalElevation = 0.dp
  ) {
    Column(
      modifier = Modifier.padding(TTheme.spacing.lg),
      verticalArrangement = Arrangement.spacedBy(TTheme.spacing.sm)
    ) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
      ) {
        Row(
          horizontalArrangement = Arrangement.spacedBy(TTheme.spacing.sm),
          verticalAlignment = Alignment.CenterVertically
        ) {
          if (isStreaming) {
            PulsingDot()
          }
          Text(
            text = when (assistantMessage.status) {
              MessageStatus.STREAMING -> stringResource(R.string.status_thinking)
              MessageStatus.COMPLETE -> stringResource(R.string.status_response)
              else -> stringResource(R.string.status_error)
            },
            style = TTheme.typography.labelLarge,
            color = colorScheme.onSecondaryContainer.copy(
              alpha = if (isStreaming) 0.8f else 1f
            )
          )
        }

        if (isStreaming) {
          FilledTonalIconButton(
            onClick = onCancel,
            modifier = Modifier.size(36.dp),
            colors = IconButtonDefaults.filledTonalIconButtonColors(
              containerColor = colorScheme.errorContainer
            )
          ) {
            Icon(
              Icons.Rounded.Stop,
              contentDescription = stringResource(R.string.cd_stop),
              modifier = Modifier.size(18.dp),
              tint = colorScheme.onErrorContainer
            )
          }
        }
      }

      if (assistantMessage.toolCalls.isNotEmpty()) {
        ExpressiveToolCallsRow(toolCalls = assistantMessage.toolCalls)
      }

      when {
        isStreaming && assistantMessage.text.isEmpty() -> {
          ShimmerPlaceholder(lineCount = 3)
        }

        else -> {
          MarkdownText(
            markdown = assistantMessage.text,
            style = TTheme.typography.bodyMedium.copy(
              color = colorScheme.onSecondaryContainer
            )
          )
        }
      }
    }
  }
}

@Composable
private fun PulsingDot() {
  val infiniteTransition = rememberInfiniteTransition(label = "pulse")
  val scale by infiniteTransition.animateFloat(
    initialValue = 0.8f,
    targetValue = 1.2f,
    animationSpec = infiniteRepeatable(
      animation = tween(600, easing = EaseOutCubic),
      repeatMode = RepeatMode.Reverse
    ),
    label = "pulse_scale"
  )
  val alpha by infiniteTransition.animateFloat(
    initialValue = 0.6f,
    targetValue = 1f,
    animationSpec = infiniteRepeatable(
      animation = tween(600, easing = EaseOutCubic),
      repeatMode = RepeatMode.Reverse
    ),
    label = "pulse_alpha"
  )

  Box(
    modifier = Modifier
      .size(8.dp)
      .graphicsLayer {
        scaleX = scale
        scaleY = scale
        this.alpha = alpha
      }
      .background(
        color = TTheme.colorScheme.primary,
        shape = CircleShape
      )
  )
}

@Composable
private fun ExpressiveInputField(
  query: String,
  attachedScreenshotUri: String?,
  supportsVision: Boolean,
  canSend: Boolean,
  isStreaming: Boolean,
  onQueryChange: (String) -> Unit,
  onSendQuery: () -> Unit,
  onCancel: () -> Unit,
  onAttachScreenshot: () -> Unit,
  onRemoveScreenshot: () -> Unit
) {
  val colorScheme = TTheme.colorScheme

  val lineCount = remember(query) {
    if (query.isEmpty()) 1 else (query.count { it == '\n' } + 1).coerceIn(1, 4)
  }

  val targetHeight by animateFloatAsState(
    targetValue = when (lineCount) {
      1 -> 52f
      2 -> 72f
      3 -> 92f
      else -> 112f
    },
    animationSpec = spring(
      dampingRatio = 0.7f,
      stiffness = 400f
    ),
    label = "text_field_height"
  )

  val cornerRadius by animateFloatAsState(
    targetValue = if (lineCount == 1) 26f else 20f,
    animationSpec = spring(
      dampingRatio = 0.8f,
      stiffness = 500f
    ),
    label = "corner_radius"
  )

  Column(
    modifier = Modifier.fillMaxWidth(),
    verticalArrangement = Arrangement.spacedBy(TTheme.spacing.sm)
  ) {
    AnimatedVisibility(
      visible = supportsVision,
      enter = fadeIn(animationSpec = tween(150)) + scaleIn(
        animationSpec = spring(dampingRatio = 0.7f),
        initialScale = 0.8f
      ),
      exit = fadeOut(animationSpec = tween(150)) + scaleOut(animationSpec = tween(150))
    ) {
      val isSelected = attachedScreenshotUri != null
      val chipCornerRadius by animateFloatAsState(
        targetValue = if (isSelected) 12f else 18f,
        animationSpec = spring(
          dampingRatio = 0.7f,
          stiffness = 500f
        ),
        label = "chip_corner"
      )

      Surface(
        onClick = {
          if (isSelected) {
            onRemoveScreenshot()
          } else {
            onAttachScreenshot()
          }
        },
        modifier = Modifier.height(36.dp),
        shape = RoundedCornerShape(chipCornerRadius.dp),
        color = if (isSelected) {
          colorScheme.tertiaryContainer
        } else {
          colorScheme.surfaceContainerHigh
        },
        tonalElevation = 0.dp
      ) {
        Row(
          modifier = Modifier.padding(horizontal = TTheme.spacing.md),
          horizontalArrangement = Arrangement.spacedBy(TTheme.spacing.xs),
          verticalAlignment = Alignment.CenterVertically
        ) {
          Icon(
            imageVector = if (isSelected) Icons.Outlined.CameraAlt else Icons.Outlined.CameraAlt,
            contentDescription = null,
            modifier = Modifier.size(16.dp),
            tint = if (isSelected) {
              colorScheme.onTertiaryContainer
            } else {
              colorScheme.onSurfaceVariant
            }
          )
          Text(
            text = stringResource(R.string.label_screen),
            style = TTheme.typography.labelMedium,
            color = if (isSelected) {
              colorScheme.onTertiaryContainer
            } else {
              colorScheme.onSurfaceVariant
            }
          )
        }
      }
    }

    val showButton = isStreaming || canSend
    val buttonAreaWidth by animateFloatAsState(
      targetValue = if (showButton) 60f else 0f,
      animationSpec = spring(
        dampingRatio = 0.7f,
        stiffness = 500f
      ),
      label = "button_area_width"
    )
    val buttonAlpha by animateFloatAsState(
      targetValue = if (showButton) 1f else 0f,
      animationSpec = tween(
        durationMillis = if (showButton) 200 else 100
      ),
      label = "button_alpha"
    )
    val buttonScale by animateFloatAsState(
      targetValue = if (showButton) 1f else 0.6f,
      animationSpec = spring(
        dampingRatio = 0.5f,
        stiffness = 400f
      ),
      label = "button_scale"
    )

    Row(
      modifier = Modifier.fillMaxWidth(),
      verticalAlignment = Alignment.Bottom
    ) {
      Surface(
        modifier = Modifier
          .weight(1f)
          .height(targetHeight.dp),
        shape = RoundedCornerShape(cornerRadius.dp),
        color = colorScheme.surfaceContainerHighest,
        tonalElevation = 0.dp
      ) {
        BasicTextField(
          value = query,
          onValueChange = { newValue ->
            if (newValue.endsWith('\n') && !query.endsWith('\n')) {
              if (canSend) {
                onSendQuery()
              }
            } else {
              onQueryChange(newValue)
            }
          },
          modifier = Modifier
            .fillMaxSize()
            .padding(
              horizontal = TTheme.spacing.lg,
              vertical = TTheme.spacing.md
            ),
          textStyle = TTheme.typography.bodyLarge.copy(
            color = colorScheme.onSurface
          ),
          cursorBrush = SolidColor(colorScheme.primary),
          keyboardOptions = KeyboardOptions(
            capitalization = KeyboardCapitalization.Sentences,
            keyboardType = KeyboardType.Text,
            imeAction = ImeAction.Send
          ),
          keyboardActions = KeyboardActions(
            onSend = {
              if (canSend) {
                onSendQuery()
              }
            }
          ),
          maxLines = 4,
          decorationBox = { innerTextField ->
            Box(
              modifier = Modifier.fillMaxSize(),
              contentAlignment = if (lineCount == 1) {
                Alignment.CenterStart
              } else {
                Alignment.TopStart
              }
            ) {
              if (query.isEmpty()) {
                Text(
                  stringResource(R.string.hint_ask_anything),
                  style = TTheme.typography.bodyLarge,
                  color = colorScheme.onSurfaceVariant.copy(alpha = 0.6f)
                )
              }
              innerTextField()
            }
          }
        )
      }

      if (buttonAreaWidth > 0f) {
        Box(
          modifier = Modifier
            .width(buttonAreaWidth.dp)
            .height(52.dp),
          contentAlignment = Alignment.CenterEnd
        ) {
          Box(
            modifier = Modifier
              .size(52.dp)
              .graphicsLayer {
                alpha = buttonAlpha
                scaleX = buttonScale
                scaleY = buttonScale
              },
            contentAlignment = Alignment.Center
          ) {
            if (isStreaming) {
              FilledIconButton(
                onClick = onCancel,
                modifier = Modifier.size(52.dp),
                colors = IconButtonDefaults.filledIconButtonColors(
                  containerColor = colorScheme.errorContainer,
                  contentColor = colorScheme.onErrorContainer
                )
              ) {
                Icon(
                  imageVector = Icons.Rounded.Stop,
                  contentDescription = stringResource(R.string.cd_stop),
                  modifier = Modifier.size(24.dp)
                )
              }
            } else {
              FilledIconButton(
                onClick = { if (canSend) onSendQuery() },
                modifier = Modifier.size(52.dp),
                colors = IconButtonDefaults.filledIconButtonColors(
                  containerColor = colorScheme.primary,
                  contentColor = colorScheme.onPrimary
                )
              ) {
                Icon(
                  imageVector = Icons.AutoMirrored.Rounded.Send,
                  contentDescription = stringResource(R.string.cd_send),
                  modifier = Modifier.size(24.dp)
                )
              }
            }
          }
        }
      }
    }
  }
}

@Composable
internal fun ExpressiveToolCallsRow(toolCalls: List<ToolCallInfo>) {
  Row(
    modifier = Modifier
      .fillMaxWidth()
      .horizontalScroll(rememberScrollState()),
    horizontalArrangement = Arrangement.spacedBy(TTheme.spacing.xs)
  ) {
    toolCalls.forEach { toolCall ->
      key(toolCall.name) {
        ToolCallChip(toolCall = toolCall)
      }
    }
  }
}

@Composable
private fun ToolCallChip(toolCall: ToolCallInfo) {
  val colorScheme = TTheme.colorScheme

  val chipColor = when (toolCall.status) {
    ToolCallStatus.EXECUTING -> colorScheme.tertiaryContainer
    ToolCallStatus.COMPLETED -> colorScheme.primaryContainer
    ToolCallStatus.FAILED -> colorScheme.errorContainer
  }
  val contentColor = when (toolCall.status) {
    ToolCallStatus.EXECUTING -> colorScheme.onTertiaryContainer
    ToolCallStatus.COMPLETED -> colorScheme.onPrimaryContainer
    ToolCallStatus.FAILED -> colorScheme.onErrorContainer
  }

  val toolChipCorner by animateFloatAsState(
    targetValue = when (toolCall.status) {
      ToolCallStatus.EXECUTING -> 16f
      ToolCallStatus.COMPLETED -> 10f
      ToolCallStatus.FAILED -> 10f
    },
    animationSpec = spring(
      dampingRatio = 0.7f,
      stiffness = 500f
    ),
    label = "tool_chip_corner"
  )

  Surface(
    modifier = Modifier.height(32.dp),
    shape = RoundedCornerShape(toolChipCorner.dp),
    color = chipColor,
    tonalElevation = 0.dp
  ) {
    Row(
      modifier = Modifier.padding(horizontal = TTheme.spacing.md),
      horizontalArrangement = Arrangement.spacedBy(TTheme.spacing.xs),
      verticalAlignment = Alignment.CenterVertically
    ) {
      Icon(
        imageVector = toolCall.icon.toImageVector(),
        contentDescription = null,
        modifier = Modifier.size(14.dp),
        tint = contentColor.copy(alpha = 0.8f)
      )

      when (toolCall.status) {
        ToolCallStatus.EXECUTING -> {
          CircularProgressIndicator(
            modifier = Modifier.size(12.dp),
            strokeWidth = 1.5.dp,
            color = contentColor
          )
        }

        ToolCallStatus.COMPLETED -> {
          Icon(
            imageVector = Icons.Default.Check,
            contentDescription = stringResource(R.string.cd_completed),
            modifier = Modifier.size(12.dp),
            tint = contentColor
          )
        }

        ToolCallStatus.FAILED -> {
          Icon(
            imageVector = Icons.Default.Close,
            contentDescription = stringResource(R.string.cd_failed),
            modifier = Modifier.size(12.dp),
            tint = contentColor
          )
        }
      }

      Text(
        text = toolCall.displayName,
        style = TTheme.typography.labelSmall,
        color = contentColor
      )
    }
  }
}

@Composable
internal fun CompactToolCallsRow(toolCalls: List<ToolCallInfo>) {
  ExpressiveToolCallsRow(toolCalls = toolCalls)
}

private fun ToolIcon.toImageVector(): ImageVector = when (this) {
  ToolIcon.DEVICE_INFO -> Icons.Outlined.PhoneAndroid
  ToolIcon.LIST_APPS -> Icons.Outlined.Apps
  ToolIcon.OPEN_APP -> Icons.AutoMirrored.Outlined.OpenInNew
  ToolIcon.SEARCH -> Icons.Outlined.Search
  ToolIcon.EXTENSION -> Icons.Outlined.Extension
  ToolIcon.CLOUD -> Icons.Outlined.Extension
  ToolIcon.DEFAULT -> Icons.Outlined.Extension
}
