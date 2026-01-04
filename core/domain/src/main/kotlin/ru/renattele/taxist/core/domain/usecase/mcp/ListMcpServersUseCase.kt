package ru.renattele.taxist.core.domain.usecase.mcp

import kotlinx.coroutines.flow.Flow
import ru.renattele.taxist.core.domain.repository.McpServerRepository
import ru.renattele.taxist.core.model.McpServer

class ListMcpServersUseCase(
  private val repository: McpServerRepository
) {
  operator fun invoke(): Flow<List<McpServer>> = repository.getAllServers()
}
