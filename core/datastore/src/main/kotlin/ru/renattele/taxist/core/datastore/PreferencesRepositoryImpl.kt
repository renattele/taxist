package ru.renattele.taxist.core.datastore

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import ru.renattele.taxist.core.domain.repository.PreferencesRepository

/**
 * Implementation of PreferencesRepository that delegates to PreferencesDataSource.
 */
class PreferencesRepositoryImpl(
  private val dataSource: PreferencesDataSource
) : PreferencesRepository {

  override suspend fun isOnboardingCompleted(): Boolean {
    return dataSource.isOnboardingCompleted()
  }

  override suspend fun setOnboardingCompleted(completed: Boolean) {
    dataSource.setOnboardingCompleted(completed)
  }

  override fun onboardingCompletedFlow(): Flow<Boolean> {
    return dataSource.onboardingCompletedFlow()
  }

  override suspend fun getToolEnabled(toolId: String): Boolean {
    return dataSource.getToolEnabled(toolId)
  }

  override suspend fun setToolEnabled(toolId: String, enabled: Boolean) {
    dataSource.setToolEnabled(toolId, enabled)
  }

  override fun getToolPreferencesFlow(): Flow<Map<String, Boolean>> {
    return dataSource.getToolPreferencesFlow()
  }

  override suspend fun getAllToolStatuses(): Map<String, Boolean> {
    return dataSource.getToolPreferencesFlow().first()
  }

  override suspend fun getExaApiKey(): String? {
    return dataSource.getExaApiKey()
  }

  override suspend fun setExaApiKey(apiKey: String?) {
    dataSource.setExaApiKey(apiKey)
  }

  override fun getExaApiKeyFlow(): Flow<String?> {
    return dataSource.getExaApiKeyFlow()
  }

  override suspend fun getSystemPrompt(): String? {
    return dataSource.getSystemPrompt()
  }

  override suspend fun setSystemPrompt(systemPrompt: String?) {
    dataSource.setSystemPrompt(systemPrompt)
  }

  override fun getSystemPromptFlow(): Flow<String?> {
    return dataSource.getSystemPromptFlow()
  }
}
