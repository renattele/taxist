package ru.renattele.taxist.app.di

import org.koin.dsl.module
import ru.renattele.taxist.core.domain.usecase.mcp.AddMcpServerUseCase
import ru.renattele.taxist.core.domain.usecase.mcp.DeleteMcpServerUseCase
import ru.renattele.taxist.core.domain.usecase.mcp.ListMcpServersUseCase
import ru.renattele.taxist.core.domain.usecase.mcp.ToggleMcpServerUseCase
import ru.renattele.taxist.core.domain.usecase.mcp.UpdateMcpServerUseCase
import ru.renattele.taxist.core.domain.usecase.message.GetMessagesUseCase
import ru.renattele.taxist.core.domain.usecase.message.SendMessageUseCase
import ru.renattele.taxist.core.domain.usecase.message.SendStreamingMessageUseCase
import ru.renattele.taxist.core.domain.usecase.provider.GetProvidersUseCase
import ru.renattele.taxist.core.domain.usecase.provider.SetActiveProviderUseCase
import ru.renattele.taxist.core.domain.usecase.tools.GetToolPreferencesUseCase
import ru.renattele.taxist.core.domain.usecase.tools.UpdateToolPreferenceUseCase

fun useCaseModule() = module {
  factory { GetMessagesUseCase(get()) }
  factory { SendMessageUseCase(get(), get(), get(), get()) }
  factory { SendStreamingMessageUseCase(get(), get(), get(), get()) }

  factory { GetProvidersUseCase(get()) }
  factory { SetActiveProviderUseCase(get()) }

  factory { AddMcpServerUseCase(repository = get()) }
  factory { ListMcpServersUseCase(repository = get()) }
  factory { ToggleMcpServerUseCase(repository = get()) }
  factory { DeleteMcpServerUseCase(repository = get()) }
  factory { UpdateMcpServerUseCase(repository = get()) }

  factory { GetToolPreferencesUseCase(get()) }
  factory { UpdateToolPreferenceUseCase(get()) }
}
