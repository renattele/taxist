package ru.renattele.taxist.core.data.repository

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import ru.renattele.taxist.core.data.repository.mapper.toEntity
import ru.renattele.taxist.core.data.repository.mapper.toModel
import ru.renattele.taxist.core.database.dao.McpServerDao
import ru.renattele.taxist.core.domain.repository.McpServerRepository
import ru.renattele.taxist.core.model.McpServer

/**
 * Implementation of McpServerRepository using Room database.
 */
class McpServerRepositoryImpl(
  private val mcpServerDao: McpServerDao
) : McpServerRepository {

  override fun getAllServers(): Flow<List<McpServer>> =
    mcpServerDao.getAllServers().map { entities ->
      entities.map { it.toModel() }
    }

  override fun getEnabledServers(): Flow<List<McpServer>> =
    mcpServerDao.getEnabledServers().map { entities ->
      entities.map { it.toModel() }
    }

  override suspend fun getServerById(id: String): McpServer? =
    mcpServerDao.getServerById(id)?.toModel()

  override suspend fun addServer(server: McpServer) {
    mcpServerDao.insertServer(server.toEntity())
  }

  override suspend fun updateServer(server: McpServer) {
    mcpServerDao.updateServer(server.toEntity())
  }

  override suspend fun deleteServer(id: String) {
    mcpServerDao.getServerById(id)?.let { entity ->
      mcpServerDao.deleteServer(entity)
    }
  }

  override suspend fun toggleServer(id: String, enabled: Boolean) {
    mcpServerDao.getServerById(id)?.let { entity ->
      mcpServerDao.updateServer(entity.copy(isEnabled = enabled))
    }
  }
}
