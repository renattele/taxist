package ru.renattele.taxist.core.data.repository.di

import org.koin.android.ext.koin.androidContext
import org.koin.dsl.module
import ru.renattele.taxist.core.data.image.ImageProcessor
import ru.renattele.taxist.core.data.image.ImageProcessorImpl
import ru.renattele.taxist.core.data.repository.McpServerRepositoryImpl
import ru.renattele.taxist.core.data.repository.MessageRepositoryImpl
import ru.renattele.taxist.core.data.repository.ProviderRepositoryImpl
import ru.renattele.taxist.core.domain.repository.McpServerRepository
import ru.renattele.taxist.core.domain.repository.MessageRepository
import ru.renattele.taxist.core.domain.repository.ProviderRepository

fun repositoryModule() = module {
  // Repository implementations
  single<ProviderRepository> {
    ProviderRepositoryImpl(
      aiProviderDao = get()
    )
  }

  single<McpServerRepository> {
    McpServerRepositoryImpl(
      mcpServerDao = get()
    )
  }

  // In-memory message repository - singleton for session persistence
  single<MessageRepository> { MessageRepositoryImpl() }

  // Image processing service
  single<ImageProcessor> {
    ImageProcessorImpl(
      context = androidContext()
    )
  }
}
