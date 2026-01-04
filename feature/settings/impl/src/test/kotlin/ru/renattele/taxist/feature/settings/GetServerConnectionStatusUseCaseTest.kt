package ru.renattele.taxist.feature.settings

import ai.koog.agents.core.tools.ToolRegistry
import io.mockk.every
import io.mockk.mockk
import io.mockk.verify
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test
import ru.renattele.taxist.core.domain.service.McpClientManager
import ru.renattele.taxist.core.model.McpServer
import ru.renattele.taxist.core.model.ServerConnectionStatus
import ru.renattele.taxist.core.model.TransportType

class GetServerConnectionStatusUseCaseTest {

  private lateinit var mcpClientManager: McpClientManager
  private lateinit var useCase: GetServerConnectionStatusUseCase

  @Before
  fun setup() {
    mcpClientManager = mockk()
    useCase = GetServerConnectionStatusUseCase(mcpClientManager)
  }

  @Test
  fun `invoke returns DISCONNECTED when server is disabled`() {
    val server = McpServer(
      id = "server1",
      name = "Test Server",
      url = "http://localhost:8080",
      transportType = TransportType.HTTP,
      isEnabled = false
    )

    val result = useCase(server)

    assertEquals(server, result.server)
    assertEquals(ServerConnectionStatus.DISCONNECTED, result.status)
  }

  @Test
  fun `invoke returns CONNECTED when registry exists for enabled server`() {
    val server = McpServer(
      id = "server1",
      name = "Test Server",
      url = "http://localhost:8080",
      transportType = TransportType.HTTP,
      isEnabled = true
    )
    val mockRegistry = mockk<ToolRegistry>()
    every { mcpClientManager.getRegistry(server.id) } returns mockRegistry

    val result = useCase(server)

    assertEquals(server, result.server)
    assertEquals(ServerConnectionStatus.CONNECTED, result.status)
    verify { mcpClientManager.getRegistry(server.id) }
  }

  @Test
  fun `invoke returns DISCONNECTED when registry is null for enabled server`() {
    val server = McpServer(
      id = "server1",
      name = "Test Server",
      url = "http://localhost:8080",
      transportType = TransportType.HTTP,
      isEnabled = true
    )
    every { mcpClientManager.getRegistry(server.id) } returns null

    val result = useCase(server)

    assertEquals(server, result.server)
    assertEquals(ServerConnectionStatus.DISCONNECTED, result.status)
    verify { mcpClientManager.getRegistry(server.id) }
  }

  @Test
  fun `invoke does not check registry when server is disabled`() {
    val server = McpServer(
      id = "server1",
      name = "Test Server",
      url = "http://localhost:8080",
      transportType = TransportType.HTTP,
      isEnabled = false
    )

    val result = useCase(server)

    assertEquals(ServerConnectionStatus.DISCONNECTED, result.status)
    verify(exactly = 0) { mcpClientManager.getRegistry(any()) }
  }

  @Test
  fun `invoke checks correct server id`() {
    val server1 = McpServer(
      id = "server1",
      name = "Server 1",
      url = "http://localhost:8080",
      transportType = TransportType.HTTP,
      isEnabled = true
    )
    val server2 = McpServer(
      id = "server2",
      name = "Server 2",
      url = "http://localhost:8081",
      transportType = TransportType.SSE,
      isEnabled = true
    )
    val mockRegistry = mockk<ToolRegistry>()
    every { mcpClientManager.getRegistry("server1") } returns mockRegistry
    every { mcpClientManager.getRegistry("server2") } returns null

    val result1 = useCase(server1)
    val result2 = useCase(server2)

    assertEquals(ServerConnectionStatus.CONNECTED, result1.status)
    assertEquals(ServerConnectionStatus.DISCONNECTED, result2.status)
  }
}
