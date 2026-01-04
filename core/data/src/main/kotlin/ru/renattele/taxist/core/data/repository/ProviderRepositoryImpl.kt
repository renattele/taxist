package ru.renattele.taxist.core.data.repository

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import ru.renattele.taxist.core.data.repository.mapper.toEntity
import ru.renattele.taxist.core.data.repository.mapper.toModel
import ru.renattele.taxist.core.database.dao.AiProviderDao
import ru.renattele.taxist.core.domain.repository.ProviderRepository
import ru.renattele.taxist.core.model.AiProvider
import ru.renattele.taxist.core.model.ProviderId

class ProviderRepositoryImpl(
  private val aiProviderDao: AiProviderDao
) : ProviderRepository {

  override fun providers(): Flow<List<AiProvider>> =
    aiProviderDao.getAllProviders().map { entities ->
      entities.map { it.toModel() }
    }

  override suspend fun getActiveProvider(): AiProvider? =
    aiProviderDao.getActiveProvider()?.toModel()

  override suspend fun setActiveProvider(providerId: ProviderId) {
    // Deactivate all providers
    aiProviderDao.deactivateAllProviders()

    // Activate the selected provider
    aiProviderDao.getProviderById(providerId.value)?.let { provider ->
      aiProviderDao.updateProvider(provider.copy(isActive = true))
    }
  }

  override suspend fun addProvider(provider: AiProvider) {
    aiProviderDao.insertProvider(provider.toEntity())
  }

  override suspend fun updateProvider(provider: AiProvider) {
    aiProviderDao.updateProvider(provider.toEntity())
  }

  override suspend fun deleteProvider(providerId: ProviderId) {
    aiProviderDao.getProviderById(providerId.value)?.let { provider ->
      aiProviderDao.deleteProvider(provider)
    }
  }
}
