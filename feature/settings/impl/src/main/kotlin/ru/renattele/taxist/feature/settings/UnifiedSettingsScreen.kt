package ru.renattele.taxist.feature.settings

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Build
import androidx.compose.material.icons.outlined.ChatBubbleOutline
import androidx.compose.material.icons.outlined.Language
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Build
import androidx.compose.material.icons.rounded.ChatBubble
import androidx.compose.material.icons.rounded.Cloud
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.LargeTopAppBar
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SecondaryTabRow
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRowDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.material3.rememberTopAppBarState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.arkivanov.decompose.extensions.compose.subscribeAsState
import kotlinx.coroutines.launch
import ru.renattele.taxist.core.designsystem.theme.TTheme
import ru.renattele.taxist.core.model.AiProvider
import ru.renattele.taxist.core.model.McpServer
import ru.renattele.taxist.core.model.TransportType
import ru.renattele.taxist.core.ui.components.TExpressiveChip
import ru.renattele.taxist.feature.providers.api.ProvidersComponent
import ru.renattele.taxist.feature.settings.api.SettingsComponent
import ru.renattele.taxist.feature.settings.api.UnifiedSettingsComponent
import ru.renattele.taxist.feature.settings.api.UnifiedSettingsComponent.SettingsTab
import ru.renattele.taxist.feature.settings.impl.R

@OptIn(ExperimentalMaterial3Api::class, ExperimentalFoundationApi::class)
@Composable
fun UnifiedSettingsScreen(component: UnifiedSettingsComponent) {
  val unifiedState by component.state.subscribeAsState()
  val providersState by component.providersComponent.state.subscribeAsState()
  val settingsState by component.settingsComponent.state.subscribeAsState()
  val snackbarHostState = remember { SnackbarHostState() }
  val coroutineScope = rememberCoroutineScope()
  val scrollBehavior = TopAppBarDefaults.exitUntilCollapsedScrollBehavior(rememberTopAppBarState())

  val tabs = SettingsTab.entries
  val pagerState = rememberPagerState(
    initialPage = tabs.indexOf(unifiedState.selectedTab),
    pageCount = { tabs.size }
  )

  LaunchedEffect(pagerState.currentPage) {
    val newTab = tabs[pagerState.currentPage]
    if (newTab != unifiedState.selectedTab) {
      component.onEvent(UnifiedSettingsComponent.Event.TabSelected(newTab))
    }
  }

  LaunchedEffect(Unit) {
    component.providersComponent.effects.collect { effect ->
      when (effect) {
        is ProvidersComponent.Effect.ShowError -> snackbarHostState.showSnackbar(effect.message)
        else -> {}
      }
    }
  }

  LaunchedEffect(Unit) {
    component.settingsComponent.effects.collect { effect ->
      when (effect) {
        is SettingsComponent.Effect.ShowError -> snackbarHostState.showSnackbar(effect.message)
        is SettingsComponent.Effect.ShowSuccess -> snackbarHostState.showSnackbar(effect.message)
      }
    }
  }

  val showFab = unifiedState.selectedTab != SettingsTab.CHAT

  Scaffold(
    modifier = Modifier.nestedScroll(scrollBehavior.nestedScrollConnection),
    containerColor = TTheme.colorScheme.surface,
    contentWindowInsets = WindowInsets(0, 0, 0, 0),
    topBar = {
      LargeTopAppBar(
        title = {
          Text(
            text = stringResource(R.string.settings_title),
            style = TTheme.typography.headlineMedium
          )
        },
        colors = TopAppBarDefaults.topAppBarColors(
          containerColor = TTheme.colorScheme.surface,
          scrolledContainerColor = TTheme.colorScheme.surfaceContainer,
          titleContentColor = TTheme.colorScheme.onSurface
        ),
        scrollBehavior = scrollBehavior
      )
    },
    floatingActionButton = {
      AnimatedVisibility(
        visible = showFab,
        modifier = Modifier.navigationBarsPadding(),
        enter = scaleIn(
          animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMedium
          )
        ) + fadeIn(),
        exit = scaleOut() + fadeOut()
      ) {
        ExtendedFloatingActionButton(
          onClick = {
            when (unifiedState.selectedTab) {
              SettingsTab.PROVIDERS -> component.providersComponent.onEvent(
                ProvidersComponent.Event.ShowBottomSheet(
                  null
                )
              )

              SettingsTab.TOOLS -> component.settingsComponent.onEvent(
                SettingsComponent.Event.ShowServerBottomSheet(
                  null
                )
              )
              else -> {}
            }
          },
          containerColor = TTheme.colorScheme.primaryContainer,
          contentColor = TTheme.colorScheme.onPrimaryContainer,
          shape = TTheme.shapes.large
        ) {
          Icon(
            imageVector = Icons.Rounded.Add,
            contentDescription = null,
            modifier = Modifier.size(24.dp)
          )
          Spacer(modifier = Modifier.size(TTheme.spacing.sm))
          Text(
            text = when (unifiedState.selectedTab) {
              SettingsTab.PROVIDERS -> stringResource(R.string.fab_add_provider)
              SettingsTab.TOOLS -> stringResource(R.string.fab_add_server)
              else -> stringResource(R.string.fab_add)
            },
            style = TTheme.typography.labelLarge
          )
        }
      }
    },
    snackbarHost = { SnackbarHost(snackbarHostState) }
  ) { padding ->
    Column(
      modifier = Modifier
        .fillMaxSize()
        .padding(padding)
    ) {
      ExpressiveTabRow(
        selectedTab = unifiedState.selectedTab,
        onTabSelected = { tab ->
          component.onEvent(UnifiedSettingsComponent.Event.TabSelected(tab))
          coroutineScope.launch {
            pagerState.animateScrollToPage(tabs.indexOf(tab))
          }
        }
      )

      HorizontalPager(
        state = pagerState,
        modifier = Modifier.fillMaxSize()
      ) { page ->
        when (tabs[page]) {
          SettingsTab.CHAT -> {
            ChatTabContent(
              state = settingsState,
              onSystemPromptChange = { prompt ->
                component.settingsComponent.onEvent(
                  SettingsComponent.Event.SystemPromptChange(
                    prompt
                  )
                )
              },
              onRerunOnboarding = {
                component.onEvent(UnifiedSettingsComponent.Event.RerunOnboarding)
              }
            )
          }

          SettingsTab.PROVIDERS -> {
            ProvidersTabContent(
              state = providersState,
              onProviderSelected = { id ->
                component.providersComponent.onEvent(ProvidersComponent.Event.ProviderSelected(id))
              },
              onProviderEdit = { provider ->
                component.providersComponent.onEvent(
                  ProvidersComponent.Event.ShowBottomSheet(
                    provider
                  )
                )
              },
              onProviderDelete = { id ->
                component.providersComponent.onEvent(ProvidersComponent.Event.DeleteProvider(id))
              }
            )
          }

          SettingsTab.TOOLS -> {
            ToolsTabContent(
              state = settingsState,
              onToolToggle = { toolId, enabled ->
                component.settingsComponent.onEvent(
                  SettingsComponent.Event.ToolToggle(
                    toolId,
                    enabled
                  )
                )
              },
              onServerToggle = { serverId, enabled ->
                component.settingsComponent.onEvent(
                  SettingsComponent.Event.ServerToggle(
                    serverId,
                    enabled
                  )
                )
              },
              onServerEdit = { serverId ->
                settingsState.mcpServers.find { it.server.id == serverId }
                  ?.let { serverWithStatus ->
                    component.settingsComponent.onEvent(
                      SettingsComponent.Event.ShowServerBottomSheet(
                        serverWithStatus.server
                      )
                    )
                  }
              },
              onServerDelete = { serverId ->
                component.settingsComponent.onEvent(SettingsComponent.Event.DeleteServer(serverId))
              },
              onExaApiKeyChange = { apiKey ->
                component.settingsComponent.onEvent(SettingsComponent.Event.ExaApiKeyChange(apiKey))
              }
            )
          }
        }
      }
    }
  }

  when (val sheetState = providersState.bottomSheetState) {
    is ProvidersComponent.BottomSheetState.AddNew -> {
      ProviderBottomSheet(
        provider = null,
        onDismiss = {
          component.providersComponent.onEvent(ProvidersComponent.Event.HideBottomSheet)
        },
        onSave = { displayName, modelName, apiKey, baseUrl, supportsTools, supportsVision ->
          component.providersComponent.onEvent(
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
        onDismiss = {
          component.providersComponent.onEvent(ProvidersComponent.Event.HideBottomSheet)
        },
        onSave = { displayName, modelName, apiKey, baseUrl, supportsTools, supportsVision ->
          component.providersComponent.onEvent(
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

  when (val sheetState = settingsState.serverBottomSheetState) {
    is SettingsComponent.ServerBottomSheetState.AddNew -> {
      ServerBottomSheet(
        server = null,
        onDismiss = {
          component.settingsComponent.onEvent(SettingsComponent.Event.HideServerBottomSheet)
        },
        onSave = { name, url, transportType, timeout, headers ->
          component.settingsComponent.onEvent(
            SettingsComponent.Event.AddServer(
              name = name,
              url = url,
              transportType = transportType,
              timeoutMs = timeout,
              headers = headers
            )
          )
        }
      )
    }

    is SettingsComponent.ServerBottomSheetState.Edit -> {
      ServerBottomSheet(
        server = sheetState.server,
        onDismiss = {
          component.settingsComponent.onEvent(SettingsComponent.Event.HideServerBottomSheet)
        },
        onSave = { name, url, transportType, timeout, headers ->
          component.settingsComponent.onEvent(
            SettingsComponent.Event.UpdateServer(
              sheetState.server.copy(
                name = name,
                url = url,
                transportType = transportType,
                timeoutMs = timeout,
                headers = headers
              )
            )
          )
        }
      )
    }

    SettingsComponent.ServerBottomSheetState.Hidden -> Unit
  }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ExpressiveTabRow(
  selectedTab: SettingsTab,
  onTabSelected: (SettingsTab) -> Unit
) {
  val tabs = SettingsTab.entries
  val selectedIndex = tabs.indexOf(selectedTab)

  SecondaryTabRow(
    selectedTabIndex = selectedIndex,
    containerColor = TTheme.colorScheme.surfaceContainerLow,
    contentColor = TTheme.colorScheme.onSurface,
    indicator = {
      TabRowDefaults.SecondaryIndicator(
        modifier = Modifier.tabIndicatorOffset(selectedIndex),
        color = TTheme.colorScheme.primary
      )
    },
    divider = {}
  ) {
    Tab(
      selected = selectedTab == SettingsTab.CHAT,
      onClick = { onTabSelected(SettingsTab.CHAT) },
      text = {
        Text(
          text = stringResource(R.string.tab_chat),
          style = TTheme.typography.titleSmall
        )
      },
      icon = {
        Icon(
          imageVector = if (selectedTab == SettingsTab.CHAT) {
            Icons.Rounded.ChatBubble
          } else {
            Icons.Outlined.ChatBubbleOutline
          },
          contentDescription = null,
          modifier = Modifier.size(20.dp)
        )
      },
      selectedContentColor = TTheme.colorScheme.primary,
      unselectedContentColor = TTheme.colorScheme.onSurfaceVariant
    )

    Tab(
      selected = selectedTab == SettingsTab.PROVIDERS,
      onClick = { onTabSelected(SettingsTab.PROVIDERS) },
      text = {
        Text(
          text = stringResource(R.string.tab_providers),
          style = TTheme.typography.titleSmall
        )
      },
      icon = {
        Icon(
          imageVector = if (selectedTab == SettingsTab.PROVIDERS) {
            Icons.Rounded.Person
          } else {
            Icons.Outlined.Person
          },
          contentDescription = null,
          modifier = Modifier.size(20.dp)
        )
      },
      selectedContentColor = TTheme.colorScheme.primary,
      unselectedContentColor = TTheme.colorScheme.onSurfaceVariant
    )

    Tab(
      selected = selectedTab == SettingsTab.TOOLS,
      onClick = { onTabSelected(SettingsTab.TOOLS) },
      text = {
        Text(
          text = stringResource(R.string.tab_tools),
          style = TTheme.typography.titleSmall
        )
      },
      icon = {
        Icon(
          imageVector = if (selectedTab == SettingsTab.TOOLS) {
            Icons.Rounded.Build
          } else {
            Icons.Outlined.Build
          },
          contentDescription = null,
          modifier = Modifier.size(20.dp)
        )
      },
      selectedContentColor = TTheme.colorScheme.primary,
      unselectedContentColor = TTheme.colorScheme.onSurfaceVariant
    )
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
    sheetState = sheetState,
    containerColor = TTheme.colorScheme.surfaceContainerLow,
    shape = ru.renattele.taxist.core.designsystem.theme.ExpressiveShapeTokens.BottomSheetTop
  ) {
    Column(
      modifier = Modifier
        .fillMaxWidth()
        .verticalScroll(rememberScrollState())
        .padding(horizontal = TTheme.spacing.lg)
        .padding(bottom = TTheme.spacing.xxl),
      verticalArrangement = Arrangement.spacedBy(TTheme.spacing.lg)
    ) {
      Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(TTheme.spacing.md)
      ) {
        androidx.compose.material3.Surface(
          shape = androidx.compose.foundation.shape.CircleShape,
          color = TTheme.colorScheme.primaryContainer,
          modifier = Modifier.size(48.dp)
        ) {
          Box(contentAlignment = Alignment.Center, modifier = Modifier.fillMaxSize()) {
            Icon(
              imageVector = Icons.Rounded.Person,
              contentDescription = null,
              tint = TTheme.colorScheme.onPrimaryContainer,
              modifier = Modifier.size(24.dp)
            )
          }
        }
        Column {
          Text(
            text = if (isEditMode) stringResource(R.string.provider_dialog_title_edit) else stringResource(
              R.string.provider_dialog_title_add
            ),
            style = TTheme.typography.headlineSmall,
            color = TTheme.colorScheme.onSurface
          )
          Text(
            text = if (isEditMode) stringResource(R.string.provider_dialog_subtitle_edit) else stringResource(
              R.string.provider_dialog_subtitle_add
            ),
            style = TTheme.typography.bodySmall,
            color = TTheme.colorScheme.onSurfaceVariant
          )
        }
      }

      Spacer(modifier = Modifier.height(TTheme.spacing.sm))

      OutlinedTextField(
        value = formState.displayName,
        onValueChange = { formState = formState.copy(displayName = it) },
        label = { Text(stringResource(R.string.provider_display_name_label)) },
        placeholder = { Text(stringResource(R.string.provider_display_name_hint)) },
        modifier = Modifier.fillMaxWidth(),
        shape = TTheme.shapes.medium,
        colors = androidx.compose.material3.OutlinedTextFieldDefaults.colors(
          focusedBorderColor = TTheme.colorScheme.primary,
          unfocusedBorderColor = TTheme.colorScheme.outline,
          focusedContainerColor = TTheme.colorScheme.surface,
          unfocusedContainerColor = TTheme.colorScheme.surface
        )
      )

      OutlinedTextField(
        value = formState.model,
        onValueChange = { formState = formState.copy(model = it) },
        label = { Text(stringResource(R.string.provider_model_label)) },
        placeholder = { Text(stringResource(R.string.provider_model_hint)) },
        modifier = Modifier.fillMaxWidth(),
        shape = TTheme.shapes.medium,
        colors = androidx.compose.material3.OutlinedTextFieldDefaults.colors(
          focusedBorderColor = TTheme.colorScheme.primary,
          unfocusedBorderColor = TTheme.colorScheme.outline,
          focusedContainerColor = TTheme.colorScheme.surface,
          unfocusedContainerColor = TTheme.colorScheme.surface
        )
      )

      OutlinedTextField(
        value = formState.apiKey,
        onValueChange = { formState = formState.copy(apiKey = it) },
        label = { Text(stringResource(R.string.provider_api_key_label)) },
        placeholder = { Text(stringResource(R.string.provider_api_key_hint)) },
        visualTransformation = androidx.compose.ui.text.input.PasswordVisualTransformation(),
        modifier = Modifier.fillMaxWidth(),
        shape = TTheme.shapes.medium,
        colors = androidx.compose.material3.OutlinedTextFieldDefaults.colors(
          focusedBorderColor = TTheme.colorScheme.primary,
          unfocusedBorderColor = TTheme.colorScheme.outline,
          focusedContainerColor = TTheme.colorScheme.surface,
          unfocusedContainerColor = TTheme.colorScheme.surface
        )
      )

      OutlinedTextField(
        value = formState.baseUrl,
        onValueChange = { formState = formState.copy(baseUrl = it) },
        label = { Text(stringResource(R.string.provider_base_url_label)) },
        placeholder = { Text(stringResource(R.string.provider_base_url_hint)) },
        modifier = Modifier.fillMaxWidth(),
        shape = TTheme.shapes.medium,
        colors = androidx.compose.material3.OutlinedTextFieldDefaults.colors(
          focusedBorderColor = TTheme.colorScheme.primary,
          unfocusedBorderColor = TTheme.colorScheme.outline,
          focusedContainerColor = TTheme.colorScheme.surface,
          unfocusedContainerColor = TTheme.colorScheme.surface
        )
      )

      androidx.compose.material3.Card(
        modifier = Modifier.fillMaxWidth(),
        shape = TTheme.shapes.large,
        colors = androidx.compose.material3.CardDefaults.cardColors(
          containerColor = TTheme.colorScheme.surfaceContainer
        )
      ) {
        Column(modifier = Modifier.padding(TTheme.spacing.md)) {
          Text(
            text = stringResource(R.string.provider_capabilities),
            style = TTheme.typography.titleSmall,
            color = TTheme.colorScheme.primary,
            modifier = Modifier.padding(bottom = TTheme.spacing.sm)
          )

          Text(
            text = stringResource(R.string.provider_capabilities_desc),
            style = TTheme.typography.bodySmall,
            color = TTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(bottom = TTheme.spacing.md)
          )

          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(TTheme.spacing.sm)
          ) {
            TExpressiveChip(
              selected = formState.supportsTools,
              onClick = { formState = formState.copy(supportsTools = !formState.supportsTools) },
              label = stringResource(R.string.badge_tools),
              icon = Icons.Rounded.Build
            )

            TExpressiveChip(
              selected = formState.supportsVision,
              onClick = { formState = formState.copy(supportsVision = !formState.supportsVision) },
              label = stringResource(R.string.badge_vision),
              icon = Icons.Rounded.Visibility
            )
          }
        }
      }

      Spacer(modifier = Modifier.height(TTheme.spacing.sm))

      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(TTheme.spacing.md, Alignment.End),
        verticalAlignment = Alignment.CenterVertically
      ) {
        androidx.compose.material3.OutlinedButton(
          onClick = {
            scope.launch {
              sheetState.hide()
              onDismiss()
            }
          },
          shape = TTheme.shapes.medium
        ) {
          Text(stringResource(R.string.action_cancel))
        }

        androidx.compose.material3.Button(
          onClick = {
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
          },
          enabled = formState.isValid,
          shape = TTheme.shapes.medium,
          colors = androidx.compose.material3.ButtonDefaults.buttonColors(
            containerColor = TTheme.colorScheme.primary
          )
        ) {
          Text(if (isEditMode) stringResource(R.string.action_update) else stringResource(R.string.action_add_provider))
        }
      }
    }
  }
}


private data class ServerFormState(
  val name: String = "",
  val url: String = "",
  val transportType: TransportType = TransportType.SSE,
  val timeout: String = "15000",
  val headersText: String = ""
) {
  val isValid: Boolean
    get() = name.isNotBlank() &&
      url.isNotBlank() &&
      timeout.toLongOrNull() != null

  val timeoutLong: Long
    get() = timeout.toLongOrNull() ?: 15000L

  val headersMap: Map<String, String>?
    get() {
      if (headersText.isBlank()) return null
      return headersText.lines()
        .filter { it.isNotBlank() }
        .mapNotNull { line ->
          val colonIndex = line.indexOf(':')
          if (colonIndex > 0) {
            val key = line.substring(0, colonIndex).trim()
            val value = line.substring(colonIndex + 1).trim()
            if (key.isNotBlank() && value.isNotBlank()) key to value else null
          } else {
            null
          }
        }
        .toMap()
        .takeIf { it.isNotEmpty() }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ServerBottomSheet(
  server: McpServer?,
  onDismiss: () -> Unit,
  onSave: (name: String, url: String, transportType: TransportType, timeout: Long, headers: Map<String, String>?) -> Unit
) {
  val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
  val scope = rememberCoroutineScope()
  val isEditMode = server != null

  var formState by remember {
    mutableStateOf(
      ServerFormState(
        name = server?.name ?: "",
        url = server?.url ?: "",
        transportType = server?.transportType ?: TransportType.SSE,
        timeout = server?.timeoutMs?.toString() ?: "15000",
        headersText = server?.headers?.entries?.joinToString("\n") { "${it.key}: ${it.value}" }
          ?: ""
      )
    )
  }

  ModalBottomSheet(
    onDismissRequest = onDismiss,
    sheetState = sheetState,
    containerColor = TTheme.colorScheme.surfaceContainerLow,
    shape = ru.renattele.taxist.core.designsystem.theme.ExpressiveShapeTokens.BottomSheetTop
  ) {
    Column(
      modifier = Modifier
        .fillMaxWidth()
        .verticalScroll(rememberScrollState())
        .padding(horizontal = TTheme.spacing.lg)
        .padding(bottom = TTheme.spacing.xxl),
      verticalArrangement = Arrangement.spacedBy(TTheme.spacing.lg)
    ) {
      Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(TTheme.spacing.md)
      ) {
        androidx.compose.material3.Surface(
          shape = androidx.compose.foundation.shape.CircleShape,
          color = TTheme.colorScheme.tertiaryContainer,
          modifier = Modifier.size(48.dp)
        ) {
          Box(contentAlignment = Alignment.Center, modifier = Modifier.fillMaxSize()) {
            Icon(
              imageVector = androidx.compose.material.icons.Icons.Rounded.Cloud,
              contentDescription = null,
              tint = TTheme.colorScheme.onTertiaryContainer,
              modifier = Modifier.size(24.dp)
            )
          }
        }
        Column {
          Text(
            text = if (isEditMode) stringResource(R.string.mcp_dialog_title_edit) else stringResource(
              R.string.mcp_dialog_title_add
            ),
            style = TTheme.typography.headlineSmall,
            color = TTheme.colorScheme.onSurface
          )
          Text(
            text = if (isEditMode) stringResource(R.string.mcp_dialog_subtitle_edit) else stringResource(
              R.string.mcp_dialog_subtitle_add
            ),
            style = TTheme.typography.bodySmall,
            color = TTheme.colorScheme.onSurfaceVariant
          )
        }
      }

      Spacer(modifier = Modifier.height(TTheme.spacing.sm))

      OutlinedTextField(
        value = formState.name,
        onValueChange = { formState = formState.copy(name = it) },
        label = { Text(stringResource(R.string.mcp_server_name_label)) },
        placeholder = { Text(stringResource(R.string.mcp_server_name_hint)) },
        modifier = Modifier.fillMaxWidth(),
        shape = TTheme.shapes.medium,
        colors = androidx.compose.material3.OutlinedTextFieldDefaults.colors(
          focusedBorderColor = TTheme.colorScheme.primary,
          unfocusedBorderColor = TTheme.colorScheme.outline,
          focusedContainerColor = TTheme.colorScheme.surface,
          unfocusedContainerColor = TTheme.colorScheme.surface
        )
      )

      OutlinedTextField(
        value = formState.url,
        onValueChange = { formState = formState.copy(url = it) },
        label = { Text(stringResource(R.string.mcp_url_label)) },
        placeholder = { Text(stringResource(R.string.mcp_url_hint)) },
        modifier = Modifier.fillMaxWidth(),
        shape = TTheme.shapes.medium,
        colors = androidx.compose.material3.OutlinedTextFieldDefaults.colors(
          focusedBorderColor = TTheme.colorScheme.primary,
          unfocusedBorderColor = TTheme.colorScheme.outline,
          focusedContainerColor = TTheme.colorScheme.surface,
          unfocusedContainerColor = TTheme.colorScheme.surface
        )
      )

      androidx.compose.material3.Card(
        modifier = Modifier.fillMaxWidth(),
        shape = TTheme.shapes.large,
        colors = androidx.compose.material3.CardDefaults.cardColors(
          containerColor = TTheme.colorScheme.surfaceContainer
        )
      ) {
        Column(modifier = Modifier.padding(TTheme.spacing.md)) {
          Text(
            text = stringResource(R.string.mcp_transport_type),
            style = TTheme.typography.titleSmall,
            color = TTheme.colorScheme.primary,
            modifier = Modifier.padding(bottom = TTheme.spacing.sm)
          )

          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(TTheme.spacing.sm)
          ) {
            TExpressiveChip(
              selected = formState.transportType == TransportType.SSE,
              onClick = { formState = formState.copy(transportType = TransportType.SSE) },
              label = stringResource(R.string.mcp_transport_sse_short),
              icon = Icons.Rounded.Cloud
            )

            TExpressiveChip(
              selected = formState.transportType == TransportType.HTTP,
              onClick = { formState = formState.copy(transportType = TransportType.HTTP) },
              label = stringResource(R.string.mcp_transport_http),
              icon = Icons.Outlined.Language
            )
          }
        }
      }

      OutlinedTextField(
        value = formState.timeout,
        onValueChange = { formState = formState.copy(timeout = it) },
        label = { Text(stringResource(R.string.mcp_timeout_label)) },
        placeholder = { Text(stringResource(R.string.mcp_timeout_hint)) },
        modifier = Modifier.fillMaxWidth(),
        shape = TTheme.shapes.medium,
        colors = androidx.compose.material3.OutlinedTextFieldDefaults.colors(
          focusedBorderColor = TTheme.colorScheme.primary,
          unfocusedBorderColor = TTheme.colorScheme.outline,
          focusedContainerColor = TTheme.colorScheme.surface,
          unfocusedContainerColor = TTheme.colorScheme.surface
        )
      )

      OutlinedTextField(
        value = formState.headersText,
        onValueChange = { formState = formState.copy(headersText = it) },
        label = { Text(stringResource(R.string.mcp_headers_label)) },
        placeholder = {
          Text(
            stringResource(R.string.mcp_headers_hint_short),
            color = TTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f)
          )
        },
        supportingText = {
          Text(
            stringResource(R.string.mcp_headers_supporting),
            color = TTheme.colorScheme.onSurfaceVariant
          )
        },
        modifier = Modifier.fillMaxWidth(),
        minLines = 2,
        maxLines = 4,
        shape = TTheme.shapes.medium,
        colors = androidx.compose.material3.OutlinedTextFieldDefaults.colors(
          focusedBorderColor = TTheme.colorScheme.primary,
          unfocusedBorderColor = TTheme.colorScheme.outline,
          focusedContainerColor = TTheme.colorScheme.surface,
          unfocusedContainerColor = TTheme.colorScheme.surface
        )
      )

      Spacer(modifier = Modifier.height(TTheme.spacing.sm))

      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(TTheme.spacing.md, Alignment.End),
        verticalAlignment = Alignment.CenterVertically
      ) {
        androidx.compose.material3.OutlinedButton(
          onClick = {
            scope.launch {
              sheetState.hide()
              onDismiss()
            }
          },
          shape = TTheme.shapes.medium
        ) {
          Text(stringResource(R.string.action_cancel))
        }

        androidx.compose.material3.Button(
          onClick = {
            scope.launch {
              sheetState.hide()
              onSave(
                formState.name,
                formState.url,
                formState.transportType,
                formState.timeoutLong,
                formState.headersMap
              )
            }
          },
          enabled = formState.isValid,
          shape = TTheme.shapes.medium,
          colors = androidx.compose.material3.ButtonDefaults.buttonColors(
            containerColor = TTheme.colorScheme.primary
          )
        ) {
          Text(if (isEditMode) stringResource(R.string.action_update) else stringResource(R.string.action_add_server))
        }
      }
    }
  }
}

