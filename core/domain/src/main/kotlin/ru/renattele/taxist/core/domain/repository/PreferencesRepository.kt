package ru.renattele.taxist.core.domain.repository

import kotlinx.coroutines.flow.Flow

/**
 * Repository for managing app preferences and settings using DataStore.
 */
interface PreferencesRepository {
  /**
   * Check if onboarding has been completed.
   * @return true if onboarding is completed, false otherwise
   */
  suspend fun isOnboardingCompleted(): Boolean

  /**
   * Set the onboarding completion status.
   * @param completed true to mark onboarding as completed
   */
  suspend fun setOnboardingCompleted(completed: Boolean)

  /**
   * Get a Flow of onboarding completion status for reactive updates.
   * @return Flow emitting true when onboarding is completed, false otherwise
   */
  fun onboardingCompletedFlow(): Flow<Boolean>

  /**
   * Get enabled status for a specific built-in tool.
   * @param toolId Tool identifier (e.g., "device_info", "list_apps")
   * @return true if tool is enabled, true by default for all tools
   */
  suspend fun getToolEnabled(toolId: String): Boolean

  /**
   * Set enabled status for a built-in tool.
   * @param toolId Tool identifier
   * @param enabled true to enable the tool, false to disable
   */
  suspend fun setToolEnabled(toolId: String, enabled: Boolean)

  /**
   * Get a Flow of all tool preferences for reactive updates.
   * @return Flow emitting map of tool IDs to enabled status
   */
  fun getToolPreferencesFlow(): Flow<Map<String, Boolean>>

  /**
   * Get all tool enabled statuses as a map.
   * @return Map of tool IDs to enabled status (defaults to true)
   */
  suspend fun getAllToolStatuses(): Map<String, Boolean>

  /**
   * Get the Exa API key.
   * @return Exa API key if set, null otherwise
   */
  suspend fun getExaApiKey(): String?

  /**
   * Set the Exa API key.
   * @param apiKey The Exa API key to store
   */
  suspend fun setExaApiKey(apiKey: String?)

  /**
   * Get a Flow of Exa API key for reactive updates.
   * @return Flow emitting the Exa API key
   */
  fun getExaApiKeyFlow(): Flow<String?>

  /**
   * Get the custom system prompt for chat.
   * @return System prompt if set, null otherwise (will use default)
   */
  suspend fun getSystemPrompt(): String?

  /**
   * Set the custom system prompt for chat.
   * @param systemPrompt The system prompt to store (null or blank to use default)
   */
  suspend fun setSystemPrompt(systemPrompt: String?)

  /**
   * Get a Flow of system prompt for reactive updates.
   * @return Flow emitting the system prompt
   */
  fun getSystemPromptFlow(): Flow<String?>
}
