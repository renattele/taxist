package ru.renattele.taxist.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.lifecycle.lifecycleScope
import com.arkivanov.decompose.ExperimentalDecomposeApi
import com.arkivanov.decompose.defaultComponentContext
import com.arkivanov.decompose.extensions.compose.stack.Children
import com.arkivanov.decompose.extensions.compose.stack.animation.fade
import com.arkivanov.decompose.extensions.compose.stack.animation.plus
import com.arkivanov.decompose.extensions.compose.stack.animation.predictiveback.predictiveBackAnimation
import com.arkivanov.decompose.extensions.compose.stack.animation.scale
import com.arkivanov.decompose.extensions.compose.stack.animation.slide
import com.arkivanov.decompose.extensions.compose.stack.animation.stackAnimation
import kotlinx.coroutines.launch
import org.koin.android.ext.android.inject
import ru.renattele.taxist.core.designsystem.theme.TaxistTheme
import ru.renattele.taxist.core.domain.repository.PreferencesRepository
import ru.renattele.taxist.feature.dashboard.DashboardScreen
import ru.renattele.taxist.feature.onboarding.OnboardingScreen
import ru.renattele.taxist.feature.providers.ProvidersScreen
import ru.renattele.taxist.feature.settings.UnifiedSettingsScreen

class MainActivity : ComponentActivity() {
  private val preferencesRepository: PreferencesRepository by inject()

  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)

    enableEdgeToEdge()

    lifecycleScope.launch {
      val isOnboardingCompleted = preferencesRepository.isOnboardingCompleted()

      val initialConfig = if (isOnboardingCompleted) {
        DefaultRootComponent.Config.Dashboard
      } else {
        DefaultRootComponent.Config.Onboarding
      }

      val rootComponent = DefaultRootComponent(
        componentContext = defaultComponentContext(),
        initialConfiguration = initialConfig
      )

      setContent {
        TaxistTheme {
          Surface(
            modifier = Modifier.fillMaxSize(),
            color = MaterialTheme.colorScheme.background
          ) {
            RootContent(component = rootComponent)
          }
        }
      }
    }
  }
}

@OptIn(ExperimentalDecomposeApi::class)
@Composable
fun RootContent(component: RootComponent) {
  Children(
    stack = component.childStack,
    modifier = Modifier.fillMaxSize(),
    animation = predictiveBackAnimation(
      backHandler = component.backHandler,
      fallbackAnimation = stackAnimation(fade() + scale() + slide()),
      onBack = component::navigateBack,
    ),
  ) { child ->
    when (val instance = child.instance) {
      is RootComponent.Child.OnboardingChild -> OnboardingScreen(component = instance.component)
      is RootComponent.Child.DashboardChild -> DashboardScreen(component = instance.component)
      is RootComponent.Child.ProvidersChild -> ProvidersScreen(component = instance.component)
      is RootComponent.Child.SettingsChild -> UnifiedSettingsScreen(component = instance.component)
    }
  }
}
