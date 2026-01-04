package ru.renattele.taxist.core.datastore

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import ru.renattele.taxist.core.model.BuiltInTools

class PreferencesDataSource(private val context: Context) {

  private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "taxist_preferences")

  private object Keys {
    val ONBOARDING_COMPLETED = booleanPreferencesKey("onboarding_completed")

    val TOOL_DEVICE_INFO_ENABLED = booleanPreferencesKey("tool_device_info_enabled")
    val TOOL_LIST_APPS_ENABLED = booleanPreferencesKey("tool_list_apps_enabled")
    val TOOL_OPEN_APP_ENABLED = booleanPreferencesKey("tool_open_app_enabled")
    val TOOL_EXA_SEARCH_ENABLED = booleanPreferencesKey("tool_exa_search_enabled")

    val EXA_API_KEY = stringPreferencesKey("exa_api_key")

    val SYSTEM_PROMPT = stringPreferencesKey("system_prompt")
  }

  suspend fun isOnboardingCompleted(): Boolean {
    return context.dataStore.data.map { prefs ->
      prefs[Keys.ONBOARDING_COMPLETED] ?: false
    }.first()
  }

  suspend fun setOnboardingCompleted(completed: Boolean) {
    context.dataStore.edit { prefs ->
      prefs[Keys.ONBOARDING_COMPLETED] = completed
    }
  }

  fun onboardingCompletedFlow(): Flow<Boolean> {
    return context.dataStore.data.map { prefs ->
      prefs[Keys.ONBOARDING_COMPLETED] ?: false
    }
  }

  suspend fun getToolEnabled(toolId: String): Boolean {
    val key = getToolPreferenceKey(toolId)
    return context.dataStore.data.map { prefs ->
      prefs[key] ?: true
    }.first()
  }

  suspend fun setToolEnabled(toolId: String, enabled: Boolean) {
    val key = getToolPreferenceKey(toolId)
    context.dataStore.edit { prefs ->
      prefs[key] = enabled
    }
  }

  fun getToolPreferencesFlow(): Flow<Map<String, Boolean>> {
    return context.dataStore.data.map { prefs ->
      mapOf(
        BuiltInTools.DEVICE_INFO to (prefs[Keys.TOOL_DEVICE_INFO_ENABLED] ?: true),
        BuiltInTools.LIST_APPS to (prefs[Keys.TOOL_LIST_APPS_ENABLED] ?: true),
        BuiltInTools.OPEN_APP to (prefs[Keys.TOOL_OPEN_APP_ENABLED] ?: true),
        BuiltInTools.EXA_SEARCH to (prefs[Keys.TOOL_EXA_SEARCH_ENABLED] ?: true)
      )
    }
  }

  /**
   * Map tool ID to preference key.
   */
  private fun getToolPreferenceKey(toolId: String): Preferences.Key<Boolean> {
    return when (toolId) {
      BuiltInTools.DEVICE_INFO -> Keys.TOOL_DEVICE_INFO_ENABLED
      BuiltInTools.LIST_APPS -> Keys.TOOL_LIST_APPS_ENABLED
      BuiltInTools.OPEN_APP -> Keys.TOOL_OPEN_APP_ENABLED
      BuiltInTools.EXA_SEARCH -> Keys.TOOL_EXA_SEARCH_ENABLED
      else -> throw IllegalArgumentException("Unknown tool ID: $toolId")
    }
  }

  suspend fun getExaApiKey(): String? {
    return context.dataStore.data.map { prefs ->
      prefs[Keys.EXA_API_KEY]
    }.first()
  }

  suspend fun setExaApiKey(apiKey: String?) {
    context.dataStore.edit { prefs ->
      if (apiKey != null) {
        prefs[Keys.EXA_API_KEY] = apiKey
      } else {
        prefs.remove(Keys.EXA_API_KEY)
      }
    }
  }

  /**
   * Get a Flow of Exa API key for reactive updates.
   * @return Flow emitting the Exa API key
   */
  fun getExaApiKeyFlow(): Flow<String?> {
    return context.dataStore.data.map { prefs ->
      prefs[Keys.EXA_API_KEY]
    }
  }

  /**
   * Get the custom system prompt for chat.
   * @return System prompt if set, null otherwise (will use default)
   */
  suspend fun getSystemPrompt(): String? {
    return context.dataStore.data.map { prefs ->
      prefs[Keys.SYSTEM_PROMPT]
    }.first()
  }

  /**
   * Set the custom system prompt for chat.
   * @param systemPrompt The system prompt to store (null to use default)
   */
  suspend fun setSystemPrompt(systemPrompt: String?) {
    context.dataStore.edit { prefs ->
      if (systemPrompt != null && systemPrompt.isNotBlank()) {
        prefs[Keys.SYSTEM_PROMPT] = systemPrompt
      } else {
        prefs.remove(Keys.SYSTEM_PROMPT)
      }
    }
  }

  /**
   * Get a Flow of system prompt for reactive updates.
   * @return Flow emitting the system prompt
   */
  fun getSystemPromptFlow(): Flow<String?> {
    return context.dataStore.data.map { prefs ->
      prefs[Keys.SYSTEM_PROMPT]
    }
  }
}
