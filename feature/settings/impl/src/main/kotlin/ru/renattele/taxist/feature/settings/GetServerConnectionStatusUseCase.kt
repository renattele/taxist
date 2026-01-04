package ru.renattele.taxist.feature.settings

import ru.renattele.taxist.core.domain.service.McpClientManager
import ru.renattele.taxist.core.model.McpServer
import ru.renattele.taxist.core.model.McpServerWithStatus
import ru.renattele.taxist.core.model.ServerConnectionStatus

class GetServerConnectionStatusUseCase(
  private val mcpClientManager: McpClientManager
) {
  operator fun invoke(server: McpServer): McpServerWithStatus {
    if (!server.isEnabled) {
      return McpServerWithStatus(
        server = server,
        status = ServerConnectionStatus.DISCONNECTED
      )
    }

    val registry = mcpClientManager.getRegistry(server.id)
    return if (registry != null) {
      McpServerWithStatus(
        server = server,
        status = ServerConnectionStatus.CONNECTED
      )
    } else {
      McpServerWithStatus(
        server = server,
        status = ServerConnectionStatus.DISCONNECTED
      )
    }
  }
}
