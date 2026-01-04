package ru.renattele.taxist.core.domain.usecase.tools

import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import ru.renattele.taxist.core.domain.repository.PreferencesRepository
import ru.renattele.taxist.core.model.BuiltInTools

class UpdateToolPreferenceUseCaseTest {

  private lateinit var preferencesRepository: PreferencesRepository
  private lateinit var useCase: UpdateToolPreferenceUseCase

  @Before
  fun setup() {
    preferencesRepository = mockk()
    useCase = UpdateToolPreferenceUseCase(preferencesRepository)
  }

  @Test
  fun `invoke enables tool successfully`() = runTest {
    val toolId = BuiltInTools.DEVICE_INFO
    coEvery { preferencesRepository.setToolEnabled(toolId, true) } returns Unit

    val result = useCase(toolId, enabled = true)

    assertTrue(result.isSuccess)
    coVerify { preferencesRepository.setToolEnabled(toolId, true) }
  }

  @Test
  fun `invoke disables tool successfully`() = runTest {
    val toolId = BuiltInTools.LIST_APPS
    coEvery { preferencesRepository.setToolEnabled(toolId, false) } returns Unit

    val result = useCase(toolId, enabled = false)

    assertTrue(result.isSuccess)
    coVerify { preferencesRepository.setToolEnabled(toolId, false) }
  }

  @Test
  fun `invoke wraps exception in Result failure`() = runTest {
    val toolId = "invalid_tool"
    val exception = IllegalArgumentException("Tool not found")
    coEvery { preferencesRepository.setToolEnabled(toolId, true) } throws exception

    val result = useCase(toolId, enabled = true)

    assertTrue(result.isFailure)
    assertTrue(result.exceptionOrNull() is IllegalArgumentException)
  }

  @Test
  fun `invoke updates multiple tools independently`() = runTest {
    coEvery { preferencesRepository.setToolEnabled(any(), any()) } returns Unit

    val result1 = useCase(BuiltInTools.DEVICE_INFO, enabled = false)
    val result2 = useCase(BuiltInTools.OPEN_APP, enabled = true)
    val result3 = useCase(BuiltInTools.EXA_SEARCH, enabled = false)

    assertTrue(result1.isSuccess)
    assertTrue(result2.isSuccess)
    assertTrue(result3.isSuccess)
    coVerify { preferencesRepository.setToolEnabled(BuiltInTools.DEVICE_INFO, false) }
    coVerify { preferencesRepository.setToolEnabled(BuiltInTools.OPEN_APP, true) }
    coVerify { preferencesRepository.setToolEnabled(BuiltInTools.EXA_SEARCH, false) }
  }

  @Test
  fun `invoke handles storage error`() = runTest {
    val toolId = BuiltInTools.DEVICE_INFO
    val exception = RuntimeException("Storage error")
    coEvery { preferencesRepository.setToolEnabled(toolId, true) } throws exception

    val result = useCase(toolId, enabled = true)

    assertTrue(result.isFailure)
    assertTrue(result.exceptionOrNull() is RuntimeException)
  }
}
