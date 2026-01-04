package ru.renattele.taxist.core.domain.usecase.tools

import ru.renattele.taxist.core.domain.repository.PreferencesRepository

class UpdateToolPreferenceUseCase(
  private val preferencesRepository: PreferencesRepository
) {
  suspend operator fun invoke(toolId: String, enabled: Boolean): Result<Unit> = runCatching {
    preferencesRepository.setToolEnabled(toolId, enabled)
  }
}
