package ru.renattele.taxist.feature.providers

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import com.arkivanov.decompose.extensions.compose.subscribeAsState
import kotlinx.coroutines.launch
import ru.renattele.taxist.core.designsystem.component.standardContentPadding
import ru.renattele.taxist.core.designsystem.theme.TTheme
import ru.renattele.taxist.core.model.AiProvider
import ru.renattele.taxist.core.ui.state.isLoading
import ru.renattele.taxist.feature.providers.api.ProvidersComponent
import ru.renattele.taxist.feature.providers.impl.R

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProvidersScreen(component: ProvidersComponent) {
  val state by component.state.subscribeAsState()
  val snackbarHostState = remember { SnackbarHostState() }

  LaunchedEffect(Unit) {
    component.effects.collect { effect ->
      when (effect) {
        is ProvidersComponent.Effect.ShowError -> {
          snackbarHostState.showSnackbar(effect.message)
        }

        is ProvidersComponent.Effect.ProviderAdded,
        is ProvidersComponent.Effect.ProviderUpdated,
        is ProvidersComponent.Effect.ProviderDeleted -> {
        }
      }
    }
  }

  Scaffold(
    containerColor = TTheme.colorScheme.surface,
    contentWindowInsets = WindowInsets(0, 0, 0, 0),
    topBar = {
      TopAppBar(
        title = { Text(stringResource(R.string.providers_title)) }
      )
    },
    floatingActionButton = {
      FloatingActionButton(
        onClick = { component.onEvent(ProvidersComponent.Event.ShowBottomSheet(null)) },
        modifier = Modifier.navigationBarsPadding(),
        containerColor = TTheme.colorScheme.primary
      ) {
        Icon(Icons.Default.Add, contentDescription = stringResource(R.string.cd_add_provider))
      }
    },
    snackbarHost = { SnackbarHost(snackbarHostState) }
  ) { padding ->
    Box(
      modifier = Modifier
        .fillMaxSize()
        .padding(padding)
    ) {
      when {
        state.loadingState.isLoading && state.providers.isEmpty() -> {
          CircularProgressIndicator(
            modifier = Modifier.align(Alignment.Center)
          )
        }

        state.providers.isEmpty() -> {
          EmptyProvidersMessage(
            modifier = Modifier.align(Alignment.Center)
          )
        }

        else -> {
          ProvidersList(
            providers = state.providers,
            activeProviderId = state.activeProvider?.id,
            onProviderSelect = { component.onEvent(ProvidersComponent.Event.ProviderSelected(it)) },
            onProviderEdit = { component.onEvent(ProvidersComponent.Event.ShowBottomSheet(it)) },
            onProviderDelete = { component.onEvent(ProvidersComponent.Event.DeleteProvider(it)) }
          )
        }
      }
    }
  }

  when (val sheetState = state.bottomSheetState) {
    is ProvidersComponent.BottomSheetState.AddNew -> {
      ProviderBottomSheet(
        provider = null,
        onDismiss = { component.onEvent(ProvidersComponent.Event.HideBottomSheet) },
        onSave = { displayName, modelName, apiKey, baseUrl, supportsTools, supportsVision ->
          component.onEvent(
            ProvidersComponent.Event.AddProvider(
              displayName = displayName,
              model = modelName,
              apiKey = apiKey,
              baseUrl = baseUrl,
              supportsTools = supportsTools,
              supportsVision = supportsVision
            )
          )
        }
      )
    }

    is ProvidersComponent.BottomSheetState.Edit -> {
      ProviderBottomSheet(
        provider = sheetState.provider,
        onDismiss = { component.onEvent(ProvidersComponent.Event.HideBottomSheet) },
        onSave = { displayName, modelName, apiKey, baseUrl, supportsTools, supportsVision ->
          component.onEvent(
            ProvidersComponent.Event.UpdateProvider(
              sheetState.provider.copy(
                displayName = displayName,
                model = modelName,
                apiKey = apiKey,
                baseUrl = baseUrl,
                supportsTools = supportsTools,
                supportsVision = supportsVision
              )
            )
          )
        }
      )
    }

    ProvidersComponent.BottomSheetState.Hidden -> Unit
  }
}

@Composable
private fun EmptyProvidersMessage(modifier: Modifier = Modifier) {
  Text(
    text = stringResource(R.string.providers_empty_desc),
    style = TTheme.typography.bodyLarge,
    color = TTheme.colorScheme.onSurfaceVariant,
    modifier = modifier
  )
}

@Composable
private fun ProvidersList(
  providers: List<AiProvider>,
  activeProviderId: ru.renattele.taxist.core.model.ProviderId?,
  onProviderSelect: (ru.renattele.taxist.core.model.ProviderId) -> Unit,
  onProviderEdit: (AiProvider) -> Unit,
  onProviderDelete: (ru.renattele.taxist.core.model.ProviderId) -> Unit
) {
  LazyColumn(
    modifier = Modifier.fillMaxSize(),
    contentPadding = standardContentPadding(),
    verticalArrangement = Arrangement.spacedBy(TTheme.spacing.sm)
  ) {
    items(
      items = providers,
      key = { provider -> provider.id.value }
    ) { provider ->
      ProviderItem(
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
  }
}

@Composable
private fun ProviderItem(
  modifier: Modifier = Modifier,
  provider: AiProvider,
  isActive: Boolean,
  onSelect: () -> Unit,
  onEdit: () -> Unit,
  onDelete: () -> Unit
) {
  Card(
    modifier = modifier.fillMaxWidth(),
    elevation = CardDefaults.cardElevation(
      defaultElevation = if (isActive) TTheme.spacing.xs else TTheme.spacing.xxs
    ),
    colors = CardDefaults.cardColors(
      containerColor = if (isActive) {
        TTheme.colorScheme.primaryContainer
      } else {
        TTheme.colorScheme.surface
      }
    )
  ) {
    Row(
      modifier = Modifier
        .fillMaxWidth()
        .padding(TTheme.spacing.lg),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.SpaceBetween
    ) {
      Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier.weight(1f)
      ) {
        RadioButton(
          selected = isActive,
          onClick = onSelect
        )
        ProviderInfo(
          provider = provider,
          modifier = Modifier.padding(start = TTheme.spacing.sm)
        )
      }
      ProviderActions(
        onEdit = onEdit,
        onDelete = onDelete
      )
    }
  }
}

@Composable
private fun ProviderInfo(
  provider: AiProvider,
  modifier: Modifier = Modifier
) {
  Column(modifier = modifier) {
    Text(
      text = provider.displayName,
      style = TTheme.typography.titleMedium
    )
    Text(
      text = provider.model,
      style = TTheme.typography.bodySmall,
      color = TTheme.colorScheme.onSurfaceVariant
    )
  }
}

@Composable
private fun ProviderActions(
  onEdit: () -> Unit,
  onDelete: () -> Unit
) {
  Row {
    IconButton(onClick = onEdit) {
      Icon(
        Icons.Default.Edit,
        contentDescription = stringResource(R.string.cd_edit),
        tint = TTheme.colorScheme.primary
      )
    }
    IconButton(onClick = onDelete) {
      Icon(
        Icons.Default.Delete,
        contentDescription = stringResource(R.string.cd_delete),
        tint = TTheme.colorScheme.error
      )
    }
  }
}

private data class ProviderFormState(
  val displayName: String = "",
  val model: String = "gpt-4",
  val apiKey: String = "",
  val baseUrl: String = "",
  val supportsTools: Boolean = true,
  val supportsVision: Boolean = false
) {
  val isValid: Boolean
    get() = displayName.isNotBlank() && model.isNotBlank() && apiKey.isNotBlank()
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ProviderBottomSheet(
  provider: AiProvider?,
  onDismiss: () -> Unit,
  onSave: (displayName: String, model: String, apiKey: String, baseUrl: String?, supportsTools: Boolean, supportsVision: Boolean) -> Unit
) {
  val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
  val scope = rememberCoroutineScope()
  val isEditMode = provider != null

  var formState by remember {
    mutableStateOf(
      ProviderFormState(
        displayName = provider?.displayName ?: "",
        model = provider?.model ?: "gpt-4",
        apiKey = provider?.apiKey ?: "",
        baseUrl = provider?.baseUrl ?: "",
        supportsTools = provider?.supportsTools ?: true,
        supportsVision = provider?.supportsVision ?: false
      )
    )
  }

  ModalBottomSheet(
    onDismissRequest = onDismiss,
    sheetState = sheetState
  ) {
    Column(
      modifier = Modifier
        .fillMaxWidth()
        .verticalScroll(rememberScrollState())
        .padding(horizontal = TTheme.spacing.lg)
        .padding(bottom = TTheme.spacing.xxl),
      verticalArrangement = Arrangement.spacedBy(TTheme.spacing.lg)
    ) {
      Text(
        text = if (isEditMode) stringResource(R.string.provider_dialog_title_edit) else stringResource(
          R.string.provider_dialog_title_add
        ),
        style = TTheme.typography.headlineSmall,
        modifier = Modifier.padding(bottom = TTheme.spacing.sm)
      )

      ProviderFormFields(
        formState = formState,
        onFormStateChange = { formState = it }
      )

      ProviderBottomSheetActions(
        isEditMode = isEditMode,
        isSaveEnabled = formState.isValid,
        onDismiss = {
          scope.launch {
            sheetState.hide()
            onDismiss()
          }
        },
        onSave = {
          scope.launch {
            sheetState.hide()
            onSave(
              formState.displayName,
              formState.model,
              formState.apiKey,
              formState.baseUrl.takeIf { it.isNotBlank() },
              formState.supportsTools,
              formState.supportsVision
            )
          }
        }
      )
    }
  }
}

@Composable
private fun ProviderFormFields(
  formState: ProviderFormState,
  onFormStateChange: (ProviderFormState) -> Unit
) {
  OutlinedTextField(
    value = formState.displayName,
    onValueChange = { onFormStateChange(formState.copy(displayName = it)) },
    label = { Text(stringResource(R.string.provider_display_name_label)) },
    modifier = Modifier.fillMaxWidth()
  )

  OutlinedTextField(
    value = formState.model,
    onValueChange = { onFormStateChange(formState.copy(model = it)) },
    label = { Text(stringResource(R.string.provider_model_label)) },
    modifier = Modifier.fillMaxWidth()
  )

  OutlinedTextField(
    value = formState.apiKey,
    onValueChange = { onFormStateChange(formState.copy(apiKey = it)) },
    label = { Text(stringResource(R.string.provider_api_key_label)) },
    modifier = Modifier.fillMaxWidth()
  )

  OutlinedTextField(
    value = formState.baseUrl,
    onValueChange = { onFormStateChange(formState.copy(baseUrl = it)) },
    label = { Text(stringResource(R.string.provider_base_url_label)) },
    modifier = Modifier.fillMaxWidth()
  )

  Row(
    modifier = Modifier.fillMaxWidth(),
    horizontalArrangement = Arrangement.SpaceBetween,
    verticalAlignment = Alignment.CenterVertically
  ) {
    Column(modifier = Modifier.weight(1f)) {
      Text(
        text = stringResource(R.string.provider_tools_support),
        style = TTheme.typography.bodyLarge
      )
      Text(
        text = stringResource(R.string.provider_tools_support_desc),
        style = TTheme.typography.bodySmall,
        color = TTheme.colorScheme.onSurfaceVariant
      )
    }
    androidx.compose.material3.Switch(
      checked = formState.supportsTools,
      onCheckedChange = { onFormStateChange(formState.copy(supportsTools = it)) }
    )
  }

  Row(
    modifier = Modifier.fillMaxWidth(),
    horizontalArrangement = Arrangement.SpaceBetween,
    verticalAlignment = Alignment.CenterVertically
  ) {
    Column(modifier = Modifier.weight(1f)) {
      Text(
        text = stringResource(R.string.provider_vision_support),
        style = TTheme.typography.bodyLarge
      )
      Text(
        text = stringResource(R.string.provider_vision_support_desc),
        style = TTheme.typography.bodySmall,
        color = TTheme.colorScheme.onSurfaceVariant
      )
    }
    androidx.compose.material3.Switch(
      checked = formState.supportsVision,
      onCheckedChange = { onFormStateChange(formState.copy(supportsVision = it)) }
    )
  }
}

@Composable
private fun ProviderBottomSheetActions(
  isEditMode: Boolean,
  isSaveEnabled: Boolean,
  onDismiss: () -> Unit,
  onSave: () -> Unit
) {
  Row(
    modifier = Modifier.fillMaxWidth(),
    horizontalArrangement = Arrangement.End,
    verticalAlignment = Alignment.CenterVertically
  ) {
    TextButton(onClick = onDismiss) {
      Text(stringResource(R.string.action_cancel))
    }

    TextButton(
      onClick = onSave,
      enabled = isSaveEnabled
    ) {
      Text(if (isEditMode) stringResource(R.string.action_update) else stringResource(R.string.action_add))
    }
  }
}
