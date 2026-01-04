package ru.renattele.taxist.core.domain.usecase.provider

import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import ru.renattele.taxist.core.domain.repository.ProviderRepository
import ru.renattele.taxist.core.model.ProviderId

class SetActiveProviderUseCaseTest {

  private lateinit var providerRepository: ProviderRepository
  private lateinit var useCase: SetActiveProviderUseCase

  @Before
  fun setup() {
    providerRepository = mockk()
    useCase = SetActiveProviderUseCase(providerRepository)
  }

  @Test
  fun `invoke sets active provider successfully`() = runTest {
    val providerId = ProviderId("openai")
    coEvery { providerRepository.setActiveProvider(providerId) } returns Unit

    val result = useCase(providerId)

    assertTrue(result.isSuccess)
    coVerify { providerRepository.setActiveProvider(providerId) }
  }

  @Test
  fun `invoke wraps exception in Result failure`() = runTest {
    val providerId = ProviderId("invalid")
    val exception = IllegalArgumentException("Provider not found")
    coEvery { providerRepository.setActiveProvider(providerId) } throws exception

    val result = useCase(providerId)

    assertTrue(result.isFailure)
    assertTrue(result.exceptionOrNull() is IllegalArgumentException)
  }

  @Test
  fun `invoke handles different provider IDs`() = runTest {
    val providerId1 = ProviderId("anthropic")
    val providerId2 = ProviderId("openai")
    coEvery { providerRepository.setActiveProvider(any()) } returns Unit

    val result1 = useCase(providerId1)
    val result2 = useCase(providerId2)

    assertTrue(result1.isSuccess)
    assertTrue(result2.isSuccess)
    coVerify { providerRepository.setActiveProvider(providerId1) }
    coVerify { providerRepository.setActiveProvider(providerId2) }
  }
}
