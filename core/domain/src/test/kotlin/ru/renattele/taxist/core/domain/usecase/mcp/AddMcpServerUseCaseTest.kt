package ru.renattele.taxist.core.domain.usecase.mcp

import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import ru.renattele.taxist.core.domain.repository.McpServerRepository
import ru.renattele.taxist.core.model.McpServer
import ru.renattele.taxist.core.model.TransportType

class AddMcpServerUseCaseTest {

  private lateinit var repository: McpServerRepository
  private lateinit var useCase: AddMcpServerUseCase

  @Before
  fun setup() {
    repository = mockk()
    useCase = AddMcpServerUseCase(repository)
  }

  @Test
  fun `invoke adds server successfully`() = runTest {
    val server = McpServer(
      id = "server1",
      name = "Test Server",
      url = "http://localhost:8080",
      transportType = TransportType.HTTP,
      isEnabled = true
    )
    coEvery { repository.addServer(server) } returns Unit

    val result = useCase(server)

    assertTrue(result.isSuccess)
    coVerify { repository.addServer(server) }
  }

  @Test
  fun `invoke wraps exception in Result failure`() = runTest {
    val server = McpServer(
      id = "server1",
      name = "Test Server",
      url = "http://localhost:8080",
      transportType = TransportType.HTTP,
      isEnabled = true
    )
    val exception = RuntimeException("Database error")
    coEvery { repository.addServer(server) } throws exception

    val result = useCase(server)

    assertTrue(result.isFailure)
    assertTrue(result.exceptionOrNull() is RuntimeException)
  }

  @Test
  fun `invoke adds server with all properties`() = runTest {
    val server = McpServer(
      id = "server1",
      name = "Full Server",
      url = "http://localhost:8080",
      transportType = TransportType.STDIO,
      commandPath = "/usr/bin/mcp-server",
      commandArgs = "--port 8080",
      isEnabled = false,
      timeoutMs = 30000L,
      headers = mapOf("Authorization" to "Bearer token")
    )
    coEvery { repository.addServer(server) } returns Unit

    val result = useCase(server)

    assertTrue(result.isSuccess)
    coVerify { repository.addServer(server) }
  }
}
