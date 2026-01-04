package ru.renattele.taxist.core.domain.usecase.mcp

import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import ru.renattele.taxist.core.domain.repository.McpServerRepository

class DeleteMcpServerUseCaseTest {

  private lateinit var repository: McpServerRepository
  private lateinit var useCase: DeleteMcpServerUseCase

  @Before
  fun setup() {
    repository = mockk()
    useCase = DeleteMcpServerUseCase(repository)
  }

  @Test
  fun `invoke deletes server successfully`() = runTest {
    val serverId = "server1"
    coEvery { repository.deleteServer(serverId) } returns Unit

    val result = useCase(serverId)

    assertTrue(result.isSuccess)
    coVerify { repository.deleteServer(serverId) }
  }

  @Test
  fun `invoke wraps exception in Result failure`() = runTest {
    val serverId = "nonexistent"
    val exception = IllegalArgumentException("Server not found")
    coEvery { repository.deleteServer(serverId) } throws exception

    val result = useCase(serverId)

    assertTrue(result.isFailure)
    assertTrue(result.exceptionOrNull() is IllegalArgumentException)
  }

  @Test
  fun `invoke deletes multiple servers independently`() = runTest {
    val serverId1 = "server1"
    val serverId2 = "server2"
    coEvery { repository.deleteServer(any()) } returns Unit

    val result1 = useCase(serverId1)
    val result2 = useCase(serverId2)

    assertTrue(result1.isSuccess)
    assertTrue(result2.isSuccess)
    coVerify { repository.deleteServer(serverId1) }
    coVerify { repository.deleteServer(serverId2) }
  }

  @Test
  fun `invoke handles database error`() = runTest {
    val serverId = "server1"
    val exception = RuntimeException("Database connection lost")
    coEvery { repository.deleteServer(serverId) } throws exception

    val result = useCase(serverId)

    assertTrue(result.isFailure)
    assertTrue(result.exceptionOrNull() is RuntimeException)
  }
}
