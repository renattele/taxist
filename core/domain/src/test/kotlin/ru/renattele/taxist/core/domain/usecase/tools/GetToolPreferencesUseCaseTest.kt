package ru.renattele.taxist.core.domain.usecase.tools

import app.cash.turbine.test
import io.mockk.coEvery
import io.mockk.every
import io.mockk.mockk
import io.mockk.verify
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import ru.renattele.taxist.core.domain.repository.PreferencesRepository
import ru.renattele.taxist.core.model.BuiltInTools

class GetToolPreferencesUseCaseTest {

  private lateinit var preferencesRepository: PreferencesRepository
  private lateinit var useCase: GetToolPreferencesUseCase

  @Before
  fun setup() {
    preferencesRepository = mockk()
    useCase = GetToolPreferencesUseCase(preferencesRepository)
  }

  @Test
  fun `invoke returns all tools with default enabled status`() = runTest {
    every { preferencesRepository.getToolPreferencesFlow() } returns flowOf(emptyMap())

    useCase().test {
      val tools = awaitItem()
      assertEquals(BuiltInTools.ALL_TOOLS.size, tools.size)
      tools.forEach { tool ->
        assertTrue("Tool ${tool.id} should be enabled by default", tool.isEnabled)
      }
      awaitComplete()
    }

    verify { preferencesRepository.getToolPreferencesFlow() }
  }

  @Test
  fun `invoke returns tools with custom preferences`() = runTest {
    val preferences = mapOf(
      BuiltInTools.DEVICE_INFO to false,
      BuiltInTools.LIST_APPS to true,
      BuiltInTools.OPEN_APP to false
    )
    every { preferencesRepository.getToolPreferencesFlow() } returns flowOf(preferences)

    useCase().test {
      val tools = awaitItem()
      val deviceInfo = tools.find { it.id == BuiltInTools.DEVICE_INFO }
      val listApps = tools.find { it.id == BuiltInTools.LIST_APPS }
      val openApp = tools.find { it.id == BuiltInTools.OPEN_APP }

      assertFalse(deviceInfo!!.isEnabled)
      assertTrue(listApps!!.isEnabled)
      assertFalse(openApp!!.isEnabled)
      awaitComplete()
    }
  }

  @Test
  fun `invoke emits updates when preferences change`() = runTest {
    every { preferencesRepository.getToolPreferencesFlow() } returns flowOf(
      emptyMap(),
      mapOf(BuiltInTools.DEVICE_INFO to false)
    )

    useCase().test {
      val first = awaitItem()
      assertTrue(first.find { it.id == BuiltInTools.DEVICE_INFO }!!.isEnabled)

      val second = awaitItem()
      assertFalse(second.find { it.id == BuiltInTools.DEVICE_INFO }!!.isEnabled)
      awaitComplete()
    }
  }

  @Test
  fun `getToolStatuses returns map from repository`() = runTest {
    val statuses = mapOf(
      BuiltInTools.DEVICE_INFO to true,
      BuiltInTools.LIST_APPS to false
    )
    coEvery { preferencesRepository.getAllToolStatuses() } returns statuses

    val result = useCase.getToolStatuses()

    assertEquals(statuses, result)
  }

  @Test
  fun `getToolStatuses returns empty map when no preferences`() = runTest {
    coEvery { preferencesRepository.getAllToolStatuses() } returns emptyMap()

    val result = useCase.getToolStatuses()

    assertTrue(result.isEmpty())
  }
}
