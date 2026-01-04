package ru.renattele.taxist.core.common

import kotlinx.serialization.json.Json

/**
 * Unified Json configuration for serialization/deserialization across the application.
 * This configuration is used by all modules to ensure consistent JSON handling.
 */
val AppJson = Json {
  ignoreUnknownKeys = true
  isLenient = true
  prettyPrint = false
  encodeDefaults = true
}
