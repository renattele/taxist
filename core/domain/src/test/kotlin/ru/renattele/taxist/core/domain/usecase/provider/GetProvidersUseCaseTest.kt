package ru.renattele.taxist.core.domain.usecase.provider

import app.cash.turbine.test
import io.mockk.every
import io.mockk.mockk
import io.mockk.verify
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test
import ru.renattele.taxist.core.domain.repository.ProviderRepository
import ru.renattele.taxist.core.model.AiProvider
import ru.renattele.taxist.core.model.ProviderId

class GetProvidersUseCaseTest {

  private lateinit var providerRepository: ProviderRepository
  private lateinit var useCase: GetProvidersUseCase

  @Before
  fun setup() {
    providerRepository = mockk()
    useCase = GetProvidersUseCase(providerRepository)
  }

  @Test
  fun `invoke returns flow from repository`() = runTest {
    val providers = listOf(
      AiProvider(
        id = ProviderId("openai"),
        displayName = "OpenAI",
        model = "gpt-4",
        apiKey = "test-key",
        isActive = true
      )
    )
    every { providerRepository.providers() } returns flowOf(providers)

    useCase().test {
      assertEquals(providers, awaitItem())
      awaitComplete()
    }

    verify { providerRepository.providers() }
  }

  @Test
  fun `invoke returns empty list when no providers`() = runTest {
    every { providerRepository.providers() } returns flowOf(emptyList())

    useCase().test {
      assertEquals(emptyList<AiProvider>(), awaitItem())
      awaitComplete()
    }
  }

  @Test
  fun `invoke emits multiple providers`() = runTest {
    val provider1 = AiProvider(
      id = ProviderId("openai"),
      displayName = "OpenAI",
      model = "gpt-4",
      apiKey = "key1",
      isActive = true
    )
    val provider2 = AiProvider(
      id = ProviderId("anthropic"),
      displayName = "Anthropic",
      model = "claude-3",
      apiKey = "key2",
      isActive = false
    )
    every { providerRepository.providers() } returns flowOf(listOf(provider1, provider2))

    useCase().test {
      val result = awaitItem()
      assertEquals(2, result.size)
      assertEquals(provider1, result[0])
      assertEquals(provider2, result[1])
      awaitComplete()
    }
  }
}
