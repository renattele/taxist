package ru.renattele.taxist.core.domain.usecase.mcp

import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import ru.renattele.taxist.core.domain.repository.McpServerRepository

class ToggleMcpServerUseCaseTest {

  private lateinit var repository: McpServerRepository
  private lateinit var useCase: ToggleMcpServerUseCase

  @Before
  fun setup() {
    repository = mockk()
    useCase = ToggleMcpServerUseCase(repository)
  }

  @Test
  fun `invoke enables server successfully`() = runTest {
    val serverId = "server1"
    coEvery { repository.toggleServer(serverId, true) } returns Unit

    val result = useCase(serverId, enabled = true)

    assertTrue(result.isSuccess)
    coVerify { repository.toggleServer(serverId, true) }
  }

  @Test
  fun `invoke disables server successfully`() = runTest {
    val serverId = "server1"
    coEvery { repository.toggleServer(serverId, false) } returns Unit

    val result = useCase(serverId, enabled = false)

    assertTrue(result.isSuccess)
    coVerify { repository.toggleServer(serverId, false) }
  }

  @Test
  fun `invoke wraps exception in Result failure`() = runTest {
    val serverId = "nonexistent"
    val exception = IllegalArgumentException("Server not found")
    coEvery { repository.toggleServer(serverId, true) } throws exception

    val result = useCase(serverId, enabled = true)

    assertTrue(result.isFailure)
    assertTrue(result.exceptionOrNull() is IllegalArgumentException)
  }

  @Test
  fun `invoke toggles different servers`() = runTest {
    val serverId1 = "server1"
    val serverId2 = "server2"
    coEvery { repository.toggleServer(any(), any()) } returns Unit

    val result1 = useCase(serverId1, enabled = true)
    val result2 = useCase(serverId2, enabled = false)

    assertTrue(result1.isSuccess)
    assertTrue(result2.isSuccess)
    coVerify { repository.toggleServer(serverId1, true) }
    coVerify { repository.toggleServer(serverId2, false) }
  }
}
