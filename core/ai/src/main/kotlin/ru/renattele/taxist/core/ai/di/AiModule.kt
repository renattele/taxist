package ru.renattele.taxist.core.ai.di

import org.koin.dsl.module
import ru.renattele.taxist.core.ai.AiServiceImpl
import ru.renattele.taxist.core.domain.service.AiService

fun platformAiModule() = module {
  single<AiService> {
    AiServiceImpl(get())
  }
}
