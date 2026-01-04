package ru.renattele.taxist.core.domain.usecase.tools

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import ru.renattele.taxist.core.domain.repository.PreferencesRepository
import ru.renattele.taxist.core.model.BuiltInTool
import ru.renattele.taxist.core.model.BuiltInTools

class GetToolPreferencesUseCase(
  private val preferencesRepository: PreferencesRepository
) {
  operator fun invoke(): Flow<List<BuiltInTool>> {
    return preferencesRepository.getToolPreferencesFlow().map { prefs ->
      BuiltInTools.ALL_TOOLS.map { tool ->
        tool.copy(isEnabled = prefs[tool.id] ?: true)
      }
    }
  }

  suspend fun getToolStatuses(): Map<String, Boolean> {
    return preferencesRepository.getAllToolStatuses()
  }
}
