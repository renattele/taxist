package ru.renattele.taxist.core.domain.usecase.provider

import ru.renattele.taxist.core.domain.repository.ProviderRepository
import ru.renattele.taxist.core.model.ProviderId

class SetActiveProviderUseCase(
  private val providerRepository: ProviderRepository
) {
  suspend operator fun invoke(providerId: ProviderId): Result<Unit> = runCatching {
    providerRepository.setActiveProvider(providerId)
  }
}
