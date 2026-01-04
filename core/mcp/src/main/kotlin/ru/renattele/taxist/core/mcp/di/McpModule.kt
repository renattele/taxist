package ru.renattele.taxist.core.mcp.di

import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import org.koin.android.ext.koin.androidContext
import org.koin.core.qualifier.named
import org.koin.dsl.module
import ru.renattele.taxist.core.domain.service.McpClientManager
import ru.renattele.taxist.core.domain.service.ToolRegistryProvider
import ru.renattele.taxist.core.mcp.ToolRegistryProviderImpl
import ru.renattele.taxist.core.mcp.client.CachedToolRegistry
import ru.renattele.taxist.core.mcp.client.McpClientManagerImpl
import ru.renattele.taxist.core.mcp.client.McpTransportFactoryImpl
import ru.renattele.taxist.core.mcp.tools.AndroidToolSet
import ru.renattele.taxist.core.mcp.tools.ExaToolSet

val McpCoroutineScope = named("McpCoroutineScope")

val mcpModule = module {
  single(McpCoroutineScope) {
    CoroutineScope(Dispatchers.IO + SupervisorJob())
  }

  single<McpClientManager> {
    McpClientManagerImpl(
      coroutineScope = get(McpCoroutineScope),
      transportFactory = McpTransportFactoryImpl(),
      cacheTtlMs = CachedToolRegistry.DEFAULT_TTL_MS
    )
  }

  single {
    AndroidToolSet(context = androidContext())
  }

  single {
    ExaToolSet(preferencesRepository = get())
  }

  single<ToolRegistryProvider> {
    ToolRegistryProviderImpl(
      androidToolSet = get(),
      exaToolSet = get(),
      mcpServerRepository = get(),
      mcpClientManager = get(),
      getToolPreferencesUseCase = get(),
      coroutineScope = get(McpCoroutineScope)
    ).also {
      it.warmup()
    }
  }
}
