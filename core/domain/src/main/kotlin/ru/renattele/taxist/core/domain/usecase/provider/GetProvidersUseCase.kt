package ru.renattele.taxist.core.domain.usecase.provider

import kotlinx.coroutines.flow.Flow
import ru.renattele.taxist.core.domain.repository.ProviderRepository
import ru.renattele.taxist.core.model.AiProvider

class GetProvidersUseCase(
  private val providerRepository: ProviderRepository
) {
  operator fun invoke(): Flow<List<AiProvider>> =
    providerRepository.providers()
}
