package ru.renattele.taxist.core.domain.usecase.mcp

import ru.renattele.taxist.core.domain.repository.McpServerRepository

class ToggleMcpServerUseCase(
  private val repository: McpServerRepository
) {
  suspend operator fun invoke(serverId: String, enabled: Boolean): Result<Unit> = runCatching {
    repository.toggleServer(serverId, enabled)
  }
}
