package ru.renattele.taxist.core.domain.usecase.mcp

import ru.renattele.taxist.core.domain.repository.McpServerRepository

class DeleteMcpServerUseCase(
  private val repository: McpServerRepository
) {
  suspend operator fun invoke(serverId: String): Result<Unit> = runCatching {
    repository.deleteServer(serverId)
  }
}
