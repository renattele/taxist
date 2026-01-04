package ru.renattele.taxist.feature.onboarding

import android.app.role.RoleManager
import android.content.Context
import android.content.Intent
import android.os.Build
import android.provider.Settings
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.Chat
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.SmartToy
import androidx.compose.material.icons.rounded.Build
import androidx.compose.material.icons.rounded.Cloud
import androidx.compose.material.icons.rounded.Hub
import androidx.compose.material.icons.rounded.Psychology
import androidx.compose.material.icons.rounded.Rocket
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.arkivanov.decompose.ExperimentalDecomposeApi
import com.arkivanov.decompose.extensions.compose.stack.Children
import com.arkivanov.decompose.extensions.compose.stack.animation.fade
import com.arkivanov.decompose.extensions.compose.stack.animation.plus
import com.arkivanov.decompose.extensions.compose.stack.animation.predictiveback.predictiveBackAnimation
import com.arkivanov.decompose.extensions.compose.stack.animation.slide
import com.arkivanov.decompose.extensions.compose.stack.animation.stackAnimation
import com.arkivanov.decompose.extensions.compose.subscribeAsState
import mu.KotlinLogging
import ru.renattele.taxist.core.designsystem.component.TCard
import ru.renattele.taxist.core.designsystem.component.TCardStyle
import ru.renattele.taxist.core.designsystem.component.TFormField
import ru.renattele.taxist.core.designsystem.theme.TTheme
import ru.renattele.taxist.core.ui.components.TExpressiveChip
import ru.renattele.taxist.core.ui.components.TSectionHeaderCompact
import ru.renattele.taxist.core.ui.state.isLoading
import ru.renattele.taxist.feature.onboarding.api.OnboardingComponent
import ru.renattele.taxist.feature.onboarding.api.OnboardingComponent.AndroidPermission
import ru.renattele.taxist.feature.onboarding.api.OnboardingComponent.OnboardingStep
import ru.renattele.taxist.feature.onboarding.impl.R

private val logger = KotlinLogging.logger {}

@OptIn(ExperimentalDecomposeApi::class)
@Composable
fun OnboardingScreen(component: OnboardingComponent) {
  val state by component.state.subscribeAsState()
  val childStack by component.childStack.subscribeAsState()
  val snackbarHostState = remember { SnackbarHostState() }
  val colorScheme = TTheme.colorScheme

  val currentStep = when (childStack.active.instance) {
    is OnboardingComponent.Child.Welcome -> OnboardingStep.Welcome
    is OnboardingComponent.Child.ProviderSetup -> OnboardingStep.ProviderSetup
    is OnboardingComponent.Child.Permissions -> OnboardingStep.Permissions
  }

  val backgroundGradient = Brush.verticalGradient(
    colors = listOf(
      colorScheme.surface,
      colorScheme.surfaceContainerLow,
      colorScheme.surfaceContainerLowest
    )
  )

  LaunchedEffect(Unit) {
    component.effects.collect { effect ->
      when (effect) {
        is OnboardingComponent.Effect.ShowError -> {
          snackbarHostState.showSnackbar(effect.message)
        }

        is OnboardingComponent.Effect.NavigateToHome -> {
        }
      }
    }
  }

  Scaffold(
    containerColor = colorScheme.surface,
    contentWindowInsets = WindowInsets(0, 0, 0, 0),
    topBar = {
      Row(
        modifier = Modifier
          .fillMaxWidth()
          .padding(top = WindowInsets.statusBars.asPaddingValues().calculateTopPadding())
          .padding(horizontal = 8.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
      ) {
        if (currentStep !is OnboardingStep.Welcome) {
          IconButton(
            onClick = { component.onEvent(OnboardingComponent.Event.PreviousStep) }
          ) {
            Icon(
              Icons.AutoMirrored.Filled.ArrowBack,
              stringResource(R.string.cd_go_back),
              tint = colorScheme.onSurface
            )
          }
        } else {
          Spacer(modifier = Modifier.size(48.dp))
        }

        Spacer(modifier = Modifier.weight(1f))

        OnboardingStepIndicator(currentStep = currentStep)

        Spacer(modifier = Modifier.weight(1f))
        Spacer(modifier = Modifier.size(48.dp))
      }
    },
    snackbarHost = { SnackbarHost(snackbarHostState) }
  ) { padding ->
    Children(
      stack = component.childStack,
      modifier = Modifier
        .fillMaxSize()
        .padding(padding),
      animation = predictiveBackAnimation(
        backHandler = component.backHandler,
        fallbackAnimation = stackAnimation(fade() + slide()),
        onBack = component::onBackClicked,
      ),
    ) { child ->
      Box(
        modifier = Modifier
          .fillMaxSize()
          .background(backgroundGradient)
      ) {
        when (child.instance) {
          is OnboardingComponent.Child.Welcome -> WelcomeStep(
            onNext = { component.onEvent(OnboardingComponent.Event.NextStep) }
          )

          is OnboardingComponent.Child.ProviderSetup -> ProviderSetupStep(
            form = state.providerForm,
            onNameInput = {
              component.onEvent(OnboardingComponent.Event.ProviderNameInput(it))
            },
            onModelInput = {
              component.onEvent(OnboardingComponent.Event.ProviderModelInput(it))
            },
            onApiKeyInput = {
              component.onEvent(OnboardingComponent.Event.ProviderApiKeyInput(it))
            },
            onBaseUrlInput = {
              component.onEvent(OnboardingComponent.Event.ProviderBaseUrlInput(it))
            },
            onSupportsToolsInput = {
              component.onEvent(OnboardingComponent.Event.ProviderSupportsToolsInput(it))
            },
            onSupportsVisionInput = {
              component.onEvent(OnboardingComponent.Event.ProviderSupportsVisionInput(it))
            },
            onNext = { component.onEvent(OnboardingComponent.Event.NextStep) },
            isLoading = state.loadingState.isLoading,
            canProceed = state.canProceedFromProviderSetup
          )

          is OnboardingComponent.Child.Permissions -> PermissionsStep(
            permissions = state.permissions,
            onPermissionResult = { permission, granted ->
              component.onEvent(
                OnboardingComponent.Event.PermissionResult(permission, granted)
              )
            },
            onComplete = { component.onEvent(OnboardingComponent.Event.NextStep) },
            canProceed = state.canProceedFromPermissions
          )
        }
      }
    }
  }
}

@Composable
private fun OnboardingStepIndicator(currentStep: OnboardingStep) {
  val colorScheme = TTheme.colorScheme

  Row(
    horizontalArrangement = Arrangement.spacedBy(8.dp),
    verticalAlignment = Alignment.CenterVertically
  ) {
    StepDot(isActive = currentStep is OnboardingStep.Welcome)
    StepDot(isActive = currentStep is OnboardingStep.ProviderSetup)
    StepDot(isActive = currentStep is OnboardingStep.Permissions)
  }
}

@Composable
private fun StepDot(isActive: Boolean) {
  val colorScheme = TTheme.colorScheme

  val width by animateDpAsState(
    targetValue = if (isActive) 24.dp else 8.dp,
    animationSpec = spring(dampingRatio = 0.7f, stiffness = 500f),
    label = "width"
  )

  val color by animateColorAsState(
    targetValue = if (isActive) colorScheme.primary else colorScheme.outlineVariant,
    animationSpec = spring(stiffness = Spring.StiffnessLow),
    label = "color"
  )

  Box(
    modifier = Modifier
      .width(width)
      .height(8.dp)
      .clip(CircleShape)
      .background(color)
  )
}


@Composable
private fun WelcomeStep(onNext: () -> Unit) {
  val colorScheme = TTheme.colorScheme


  val scaleAnim = remember { Animatable(0.8f) }
  val alphaAnim = remember { Animatable(0f) }

  LaunchedEffect(Unit) {
    scaleAnim.animateTo(
      targetValue = 1f,
      animationSpec = spring(
        dampingRatio = Spring.DampingRatioMediumBouncy,
        stiffness = Spring.StiffnessLow
      )
    )
  }

  LaunchedEffect(Unit) {
    alphaAnim.animateTo(
      targetValue = 1f,
      animationSpec = tween(600, easing = FastOutSlowInEasing)
    )
  }


  val infiniteTransition = rememberInfiniteTransition(label = "welcome")


  val floatOffset by infiniteTransition.animateFloat(
    initialValue = 0f,
    targetValue = 12f,
    animationSpec = infiniteRepeatable(
      animation = tween(2000, easing = FastOutSlowInEasing),
      repeatMode = RepeatMode.Reverse
    ),
    label = "float"
  )


  val patternWidth = 1000f
  val gradientOffset by infiniteTransition.animateFloat(
    initialValue = 0f,
    targetValue = patternWidth,
    animationSpec = infiniteRepeatable(
      animation = tween(4000, easing = LinearEasing),
      repeatMode = RepeatMode.Restart
    ),
    label = "gradient"
  )


  val color1 = colorScheme.primary
  val color2 = colorScheme.secondary
  val color3 = colorScheme.tertiary
  val color4 = colorScheme.primaryContainer

  val gradientBrush = remember(gradientOffset, color1, color2, color3, color4) {
    Brush.linearGradient(
      colorStops = arrayOf(
        0.0f to color1,
        0.25f to color2,
        0.5f to color3,
        0.75f to color4,
        1.0f to color1
      ),
      start = Offset(-gradientOffset, 0f),
      end = Offset(-gradientOffset + patternWidth, 0f)
    )
  }

  Column(
    modifier = Modifier
      .fillMaxSize()
      .verticalScroll(rememberScrollState())
      .padding(24.dp)
      .graphicsLayer {
        scaleX = scaleAnim.value
        scaleY = scaleAnim.value
        alpha = alphaAnim.value
      },
    horizontalAlignment = Alignment.CenterHorizontally
  ) {
    Spacer(modifier = Modifier.height(24.dp))


    Surface(
      modifier = Modifier
        .size(120.dp)
        .graphicsLayer {
          translationY = floatOffset
        },
      shape = CircleShape,
      color = colorScheme.primaryContainer,
      shadowElevation = 8.dp,
      tonalElevation = 4.dp
    ) {
      Box(
        modifier = Modifier
          .fillMaxSize()
          .clip(CircleShape)
          .background(
            Brush.radialGradient(
              colors = listOf(
                colorScheme.primary.copy(alpha = 0.3f),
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

    Spacer(modifier = Modifier.height(32.dp))


    Text(
      text = stringResource(R.string.onboarding_welcome_title),
      style = TTheme.typography.displaySmall.copy(
        brush = gradientBrush,
        fontWeight = FontWeight.Bold
      ),
      textAlign = TextAlign.Center
    )

    Spacer(modifier = Modifier.height(8.dp))

    Text(
      text = stringResource(R.string.onboarding_welcome_subtitle),
      style = TTheme.typography.titleMedium,
      textAlign = TextAlign.Center,
      color = colorScheme.onSurfaceVariant
    )

    Spacer(modifier = Modifier.height(48.dp))


    OnboardingFeatureCard(
      icon = Icons.Rounded.Psychology,
      title = stringResource(R.string.feature_ai_title),
      description = stringResource(R.string.feature_ai_desc),
      gradientColor = colorScheme.primary,
      delayMs = 0
    )

    Spacer(modifier = Modifier.height(12.dp))

    OnboardingFeatureCard(
      icon = Icons.Rounded.Hub,
      title = stringResource(R.string.feature_providers_title),
      description = stringResource(R.string.feature_providers_desc),
      gradientColor = colorScheme.secondary,
      delayMs = 100
    )

    Spacer(modifier = Modifier.height(12.dp))

    OnboardingFeatureCard(
      icon = Icons.Rounded.Rocket,
      title = stringResource(R.string.feature_assistant_title),
      description = stringResource(R.string.feature_assistant_desc),
      gradientColor = colorScheme.tertiary,
      delayMs = 200
    )

    Spacer(modifier = Modifier.weight(1f))
    Spacer(modifier = Modifier.height(32.dp))


    Button(
      onClick = onNext,
      modifier = Modifier
        .fillMaxWidth()
        .height(56.dp),
      shape = TTheme.shapes.large,
      colors = ButtonDefaults.buttonColors(
        containerColor = colorScheme.primary,
        contentColor = colorScheme.onPrimary
      )
    ) {
      Text(
        stringResource(R.string.onboarding_get_started),
        style = TTheme.typography.titleMedium,
        fontWeight = FontWeight.SemiBold
      )
    }

    Spacer(modifier = Modifier
      .height(24.dp)
      .navigationBarsPadding())
  }
}


@Composable
private fun OnboardingFeatureCard(
  icon: ImageVector,
  title: String,
  description: String,
  gradientColor: androidx.compose.ui.graphics.Color,
  delayMs: Int
) {
  val colorScheme = TTheme.colorScheme
  val visible = remember { Animatable(0f) }

  LaunchedEffect(Unit) {
    kotlinx.coroutines.delay(delayMs.toLong())
    visible.animateTo(
      targetValue = 1f,
      animationSpec = spring(
        dampingRatio = 0.7f,
        stiffness = 300f
      )
    )
  }

  TCard(
    modifier = Modifier.graphicsLayer {
      alpha = visible.value
      translationY = (1f - visible.value) * 20f
    },
    style = TCardStyle.DEFAULT
  ) {
    Row(
      modifier = Modifier.padding(16.dp),
      horizontalArrangement = Arrangement.spacedBy(16.dp),
      verticalAlignment = Alignment.CenterVertically
    ) {

    Surface(
        shape = CircleShape,
        color = gradientColor.copy(alpha = 0.15f),
        modifier = Modifier.size(48.dp)
      ) {
        Box(
          modifier = Modifier
            .fillMaxSize()
            .clip(CircleShape)
            .background(
              Brush.radialGradient(
                colors = listOf(
                  gradientColor.copy(alpha = 0.2f),
                  gradientColor.copy(alpha = 0.05f)
                )
              )
            ),
          contentAlignment = Alignment.Center
        ) {
          Icon(
            imageVector = icon,
            contentDescription = null,
            tint = gradientColor,
            modifier = Modifier.size(24.dp)
          )
        }
      }

      Column(modifier = Modifier.weight(1f)) {
        Text(
          text = title,
          style = TTheme.typography.titleMedium,
          fontWeight = FontWeight.SemiBold,
          color = colorScheme.onSurface
        )
        Text(
          text = description,
          style = TTheme.typography.bodyMedium,
          color = colorScheme.onSurfaceVariant
        )
      }
    }
  }
}

/**
 * Provider setup step with form fields.
 * Matches the provider form in UnifiedSettingsScreen for consistency.
 */
@Composable
private fun ProviderSetupStep(
  form: OnboardingComponent.ProviderFormData,
  onNameInput: (String) -> Unit,
  onModelInput: (String) -> Unit,
  onApiKeyInput: (String) -> Unit,
  onBaseUrlInput: (String) -> Unit,
  onSupportsToolsInput: (Boolean) -> Unit,
  onSupportsVisionInput: (Boolean) -> Unit,
  onNext: () -> Unit,
  isLoading: Boolean,
  canProceed: Boolean
) {
  val colorScheme = TTheme.colorScheme

  Column(
    modifier = Modifier
      .fillMaxSize()
      .verticalScroll(rememberScrollState())
      .padding(24.dp),
    verticalArrangement = Arrangement.spacedBy(16.dp)
  ) {

    TSectionHeaderCompact(
      title = stringResource(R.string.provider_setup_title),
      subtitle = stringResource(R.string.provider_setup_desc),
      icon = Icons.Rounded.Cloud
    )

    Spacer(modifier = Modifier.height(8.dp))


    TFormField(
      value = form.displayName,
      onValueChange = onNameInput,
      label = stringResource(R.string.provider_name_label),
      placeholder = stringResource(R.string.provider_name_hint),
      enabled = !isLoading
    )

    TFormField(
      value = form.model,
      onValueChange = onModelInput,
      label = stringResource(R.string.provider_model_label),
      placeholder = stringResource(R.string.provider_model_hint),
      enabled = !isLoading
    )

    TFormField(
      value = form.apiKey,
      onValueChange = onApiKeyInput,
      label = stringResource(R.string.provider_api_key_label),
      placeholder = stringResource(R.string.provider_api_key_hint),
      isPassword = true,
      enabled = !isLoading
    )

    TFormField(
      value = form.baseUrl,
      onValueChange = onBaseUrlInput,
      label = stringResource(R.string.provider_base_url_label),
      placeholder = stringResource(R.string.provider_base_url_hint),
      enabled = !isLoading
    )

    Spacer(modifier = Modifier.height(8.dp))


    TCard(style = TCardStyle.SUBTLE) {
      Column(modifier = Modifier.padding(16.dp)) {
        Text(
          text = stringResource(R.string.provider_capabilities),
          style = TTheme.typography.titleSmall,
          color = colorScheme.primary,
          modifier = Modifier.padding(bottom = 4.dp)
        )

        Text(
          text = stringResource(R.string.provider_capabilities_desc),
          style = TTheme.typography.bodySmall,
          color = colorScheme.onSurfaceVariant,
          modifier = Modifier.padding(bottom = 12.dp)
        )

        Row(
          horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {

          TExpressiveChip(
            selected = form.supportsTools,
            onClick = { onSupportsToolsInput(!form.supportsTools) },
            label = stringResource(R.string.badge_tools),
            icon = Icons.Rounded.Build,
            enabled = !isLoading
          )


          TExpressiveChip(
            selected = form.supportsVision,
            onClick = { onSupportsVisionInput(!form.supportsVision) },
            label = stringResource(R.string.badge_vision),
            icon = Icons.Rounded.Visibility,
            enabled = !isLoading
          )
        }
      }
    }

    Spacer(modifier = Modifier.weight(1f))


    Button(
      onClick = onNext,
      enabled = canProceed && !isLoading,
      modifier = Modifier
        .fillMaxWidth()
        .height(56.dp),
      shape = TTheme.shapes.large,
      colors = ButtonDefaults.buttonColors(
        containerColor = colorScheme.primary,
        contentColor = colorScheme.onPrimary
      )
    ) {
      if (isLoading) {
        CircularProgressIndicator(
          color = colorScheme.onPrimary,
          modifier = Modifier
            .size(24.dp)
            .padding(end = 8.dp),
          strokeWidth = 2.dp
        )
      }
      Text(
        text = if (isLoading) {
          stringResource(R.string.action_saving)
        } else {
          stringResource(R.string.action_continue)
        },
        style = TTheme.typography.titleMedium,
        fontWeight = FontWeight.SemiBold
      )
    }

    Spacer(modifier = Modifier.navigationBarsPadding())
  }
}


@Composable
private fun PermissionsStep(
  permissions: Map<AndroidPermission, Boolean>,
  onPermissionResult: (AndroidPermission, Boolean) -> Unit,
  onComplete: () -> Unit,
  canProceed: Boolean
) {
  val context = LocalContext.current
  val lifecycleOwner = LocalLifecycleOwner.current
  val colorScheme = TTheme.colorScheme

  val isAssistantGranted = permissions[AndroidPermission.DEFAULT_ASSISTANT] == true


  fun checkDefaultAssistantStatus() {
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
      try {
        val roleManager = context.getSystemService(Context.ROLE_SERVICE) as? RoleManager
        if (roleManager != null && roleManager.isRoleAvailable(RoleManager.ROLE_ASSISTANT)) {
          val isAssistant = roleManager.isRoleHeld(RoleManager.ROLE_ASSISTANT)
          onPermissionResult(AndroidPermission.DEFAULT_ASSISTANT, isAssistant)
        } else {
          onPermissionResult(AndroidPermission.DEFAULT_ASSISTANT, true)
        }
      } catch (e: Exception) {
        logger.warn(e) { "Failed to check default assistant status" }
        onPermissionResult(AndroidPermission.DEFAULT_ASSISTANT, true)
      }
    } else {
      onPermissionResult(AndroidPermission.DEFAULT_ASSISTANT, true)
    }
  }


  LaunchedEffect(Unit) {
    checkDefaultAssistantStatus()
  }


  DisposableEffect(lifecycleOwner) {
    val observer = LifecycleEventObserver { _, event ->
      if (event == Lifecycle.Event.ON_RESUME) {
        checkDefaultAssistantStatus()
      }
    }
    lifecycleOwner.lifecycle.addObserver(observer)
    onDispose {
      lifecycleOwner.lifecycle.removeObserver(observer)
    }
  }

  Column(
    modifier = Modifier
      .fillMaxSize()
      .padding(24.dp),
    horizontalAlignment = Alignment.CenterHorizontally
  ) {
    Spacer(modifier = Modifier.weight(0.5f))


    Text(
      text = stringResource(R.string.permissions_title),
      style = TTheme.typography.displaySmall,
      fontWeight = FontWeight.Bold,
      textAlign = TextAlign.Center,
      color = colorScheme.onSurface
    )

    Spacer(modifier = Modifier.height(8.dp))

    Text(
      text = stringResource(R.string.permissions_desc),
      style = TTheme.typography.bodyLarge,
      textAlign = TextAlign.Center,
      color = colorScheme.onSurfaceVariant
    )

    Spacer(modifier = Modifier.height(48.dp))


    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
      ExpressivePermissionCard(
        icon = Icons.Default.SmartToy,
        title = stringResource(R.string.permission_assistant_title),
        description = stringResource(R.string.permission_assistant_desc),
        isGranted = isAssistantGranted,
        onRequest = {
          try {
            val intent = Intent(Settings.ACTION_VOICE_INPUT_SETTINGS)
            context.startActivity(intent)
          } catch (e: Exception) {
            try {
              val roleManager =
                context.getSystemService(Context.ROLE_SERVICE) as? RoleManager
              if (roleManager != null &&
                roleManager.isRoleAvailable(RoleManager.ROLE_ASSISTANT)
              ) {
                val roleIntent =
                  roleManager.createRequestRoleIntent(RoleManager.ROLE_ASSISTANT)
                context.startActivity(roleIntent)
              } else {
                val settingsIntent = Intent(Settings.ACTION_SETTINGS)
                context.startActivity(settingsIntent)
              }
            } catch (ex: Exception) {
              logger.warn(ex) { "Failed to open settings" }
            }
          }
        }
      )
    }

    Spacer(modifier = Modifier.weight(1f))


    Button(
      onClick = onComplete,
      enabled = canProceed,
      modifier = Modifier
        .fillMaxWidth()
        .height(56.dp),
      shape = TTheme.shapes.large,
      colors = ButtonDefaults.buttonColors(
        containerColor = colorScheme.primary,
        contentColor = colorScheme.onPrimary
      )
    ) {
      Text(
        stringResource(R.string.action_complete_setup),
        style = TTheme.typography.titleMedium,
        fontWeight = FontWeight.SemiBold
      )
    }

    Spacer(modifier = Modifier
      .height(24.dp)
      .navigationBarsPadding())
  }
}


@Composable
private fun ExpressivePermissionCard(
  icon: ImageVector,
  title: String,
  description: String,
  isGranted: Boolean,
  onRequest: () -> Unit
) {
  val colorScheme = TTheme.colorScheme
  val infiniteTransition = rememberInfiniteTransition(label = "border")


  val borderOffset by infiniteTransition.animateFloat(
    initialValue = 0f,
    targetValue = 1000f,
    animationSpec = infiniteRepeatable(
      animation = tween(2000, easing = LinearEasing),
      repeatMode = RepeatMode.Restart
    ),
    label = "borderOffset"
  )


  val borderBrush = if (!isGranted) {
    Brush.linearGradient(
      colors = listOf(
        colorScheme.primary,
        colorScheme.tertiary,
        colorScheme.secondary,
        colorScheme.primary
      ),
      start = Offset(borderOffset, 0f),
      end = Offset(borderOffset + 500f, 500f)
    )
  } else {
    null
  }

  val containerColor by animateColorAsState(
    targetValue = if (isGranted) {
      colorScheme.primaryContainer
    } else {
      colorScheme.surfaceContainerLow
    },
    animationSpec = spring(stiffness = Spring.StiffnessLow),
    label = "containerColor"
  )

  Surface(
    modifier = Modifier
      .fillMaxWidth()
      .then(
        if (borderBrush != null) {
          Modifier.border(
            width = 2.dp,
            brush = borderBrush,
            shape = RoundedCornerShape(24.dp)
          )
        } else {
          Modifier
        }
      ),
    shape = RoundedCornerShape(24.dp),
    color = containerColor,
    tonalElevation = if (isGranted) 0.dp else 4.dp
  ) {
    Column(
      modifier = Modifier
        .fillMaxWidth()
        .padding(24.dp),
      horizontalAlignment = Alignment.CenterHorizontally
    ) {

    Surface(
        shape = CircleShape,
        color = if (isGranted) {
          colorScheme.primary.copy(alpha = 0.2f)
        } else {
          colorScheme.tertiaryContainer
        },
        modifier = Modifier.size(72.dp)
      ) {
        Box(
          modifier = Modifier.fillMaxSize(),
          contentAlignment = Alignment.Center
        ) {
          Icon(
            imageVector = icon,
            contentDescription = null,
            modifier = Modifier.size(36.dp),
            tint = if (isGranted) {
              colorScheme.primary
            } else {
              colorScheme.onTertiaryContainer
            }
          )
        }
      }

      Spacer(modifier = Modifier.height(16.dp))

      Text(
        text = title,
        style = TTheme.typography.titleLarge,
        fontWeight = FontWeight.SemiBold,
        textAlign = TextAlign.Center,
        color = colorScheme.onSurface
      )

      Spacer(modifier = Modifier.height(4.dp))

      Text(
        text = description,
        style = TTheme.typography.bodyMedium,
        textAlign = TextAlign.Center,
        color = colorScheme.onSurfaceVariant
      )

      Spacer(modifier = Modifier.height(20.dp))

      AnimatedVisibility(visible = isGranted) {
        Row(
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
          Icon(
            imageVector = Icons.Default.Check,
            contentDescription = null,
            tint = colorScheme.primary,
            modifier = Modifier.size(24.dp)
          )
          Text(
            text = stringResource(R.string.permission_granted),
            style = TTheme.typography.labelLarge,
            color = colorScheme.primary,
            fontWeight = FontWeight.Medium
          )
        }
      }

      AnimatedVisibility(visible = !isGranted) {
        Button(
          onClick = onRequest,
          shape = TTheme.shapes.medium,
          colors = ButtonDefaults.buttonColors(
            containerColor = colorScheme.primary,
            contentColor = colorScheme.onPrimary
          )
        ) {
          Text(
            stringResource(R.string.permission_grant),
            style = TTheme.typography.labelLarge,
            fontWeight = FontWeight.Medium
          )
        }
      }
    }
  }
}
