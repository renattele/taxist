package ru.renattele.taxist.core.domain.usecase.mcp

import app.cash.turbine.test
import io.mockk.every
import io.mockk.mockk
import io.mockk.verify
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test
import ru.renattele.taxist.core.domain.repository.McpServerRepository
import ru.renattele.taxist.core.model.McpServer
import ru.renattele.taxist.core.model.TransportType

class ListMcpServersUseCaseTest {

  private lateinit var repository: McpServerRepository
  private lateinit var useCase: ListMcpServersUseCase

  @Before
  fun setup() {
    repository = mockk()
    useCase = ListMcpServersUseCase(repository)
  }

  @Test
  fun `invoke returns flow from repository`() = runTest {
    val servers = listOf(
      McpServer(
        id = "server1",
        name = "Test Server",
        url = "http://localhost:8080",
        transportType = TransportType.HTTP,
        isEnabled = true
      )
    )
    every { repository.getAllServers() } returns flowOf(servers)

    useCase().test {
      assertEquals(servers, awaitItem())
      awaitComplete()
    }

    verify { repository.getAllServers() }
  }

  @Test
  fun `invoke returns empty list when no servers`() = runTest {
    every { repository.getAllServers() } returns flowOf(emptyList())

    useCase().test {
      assertEquals(emptyList<McpServer>(), awaitItem())
      awaitComplete()
    }
  }

  @Test
  fun `invoke emits multiple servers`() = runTest {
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
      transportType = TransportType.STDIO,
      isEnabled = false
    )
    every { repository.getAllServers() } returns flowOf(listOf(server1, server2))

    useCase().test {
      val result = awaitItem()
      assertEquals(2, result.size)
      assertEquals("server1", result[0].id)
      assertEquals("server2", result[1].id)
      awaitComplete()
    }
  }
}
