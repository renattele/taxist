package ru.renattele.taxist.core.domain.repository

import kotlinx.coroutines.flow.Flow
import ru.renattele.taxist.core.model.AiProvider
import ru.renattele.taxist.core.model.ProviderId

/**
 * Repository for managing AI providers (OpenAI, custom endpoints, etc.)
 */
interface ProviderRepository {
  fun providers(): Flow<List<AiProvider>>
  suspend fun getActiveProvider(): AiProvider?
  suspend fun setActiveProvider(providerId: ProviderId)
  suspend fun addProvider(provider: AiProvider)
  suspend fun updateProvider(provider: AiProvider)
  suspend fun deleteProvider(providerId: ProviderId)
}
