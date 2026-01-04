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

class UpdateMcpServerUseCaseTest {

  private lateinit var repository: McpServerRepository
  private lateinit var useCase: UpdateMcpServerUseCase

  @Before
  fun setup() {
    repository = mockk()
    useCase = UpdateMcpServerUseCase(repository)
  }

  @Test
  fun `invoke updates server successfully`() = runTest {
    val server = McpServer(
      id = "server1",
      name = "Updated Server",
      url = "http://localhost:9090",
      transportType = TransportType.HTTP,
      isEnabled = true
    )
    coEvery { repository.updateServer(server) } returns Unit

    val result = useCase(server)

    assertTrue(result.isSuccess)
    coVerify { repository.updateServer(server) }
  }

  @Test
  fun `invoke wraps exception in Result failure`() = runTest {
    val server = McpServer(
      id = "nonexistent",
      name = "Test Server",
      url = "http://localhost:8080",
      transportType = TransportType.HTTP,
      isEnabled = true
    )
    val exception = IllegalArgumentException("Server not found")
    coEvery { repository.updateServer(server) } throws exception

    val result = useCase(server)

    assertTrue(result.isFailure)
    assertTrue(result.exceptionOrNull() is IllegalArgumentException)
  }

  @Test
  fun `invoke updates server with modified properties`() = runTest {
    val originalServer = McpServer(
      id = "server1",
      name = "Original Name",
      url = "http://localhost:8080",
      transportType = TransportType.HTTP,
      isEnabled = true
    )
    val updatedServer = originalServer.copy(
      name = "New Name",
      url = "http://localhost:9090",
      isEnabled = false
    )
    coEvery { repository.updateServer(updatedServer) } returns Unit

    val result = useCase(updatedServer)

    assertTrue(result.isSuccess)
    coVerify { repository.updateServer(updatedServer) }
  }
}
