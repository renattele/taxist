package ru.renattele.taxist.core.domain.usecase.mcp

import ru.renattele.taxist.core.domain.repository.McpServerRepository
import ru.renattele.taxist.core.model.McpServer

class UpdateMcpServerUseCase(
  private val repository: McpServerRepository
) {
  suspend operator fun invoke(server: McpServer): Result<Unit> = runCatching {
    repository.updateServer(server)
  }
}
