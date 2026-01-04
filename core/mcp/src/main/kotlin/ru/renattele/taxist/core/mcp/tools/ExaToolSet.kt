package ru.renattele.taxist.core.mcp.tools

import ai.koog.agents.core.tools.annotations.LLMDescription
import ai.koog.agents.core.tools.annotations.Tool
import ai.koog.agents.core.tools.reflect.ToolSet
import kotlinx.coroutines.runBlocking
import kotlinx.serialization.Serializable
import mu.KotlinLogging
import ru.renattele.taxist.core.domain.repository.PreferencesRepository
import ru.renattele.taxist.core.model.ExaSearchRequest
import ru.renattele.taxist.core.network.ExaApiClient

private val logger = KotlinLogging.logger {}

@LLMDescription(
  "Web search with Exa AI. ALWAYS use for current info beyond your knowledge cutoff or when user asks to search. " +
    "NOT for questions you can definitively answer from training data."
)
class ExaToolSet(
  private val preferencesRepository: PreferencesRepository
) : ToolSet {

  @Tool
  @LLMDescription(
    "Search web for current info. ALWAYS call when user asks about recent events, news, current data, " +
      "or explicitly says 'search/find/look up'. NOT if you can answer from your training."
  )
  fun searchWeb(
    @LLMDescription("Natural language query. Be specific and descriptive.")
    query: String,

    @LLMDescription("Number of results. Default: 10, Max: 100")
    numResults: Int = 10,

    @LLMDescription("'neural' (default), 'auto', or 'fast'")
    searchType: String = "neural",

    @LLMDescription(
      "Filter by type: 'research paper', 'news', 'company', 'github', 'tweet', 'personal site', 'pdf', or null"
    )
    category: String? = null,

    @LLMDescription("Domains to include (e.g., ['arxiv.org']). Null for all.")
    includeDomains: List<String>? = null,

    @LLMDescription("Domains to exclude (e.g., ['reddit.com']). Null for none.")
    excludeDomains: List<String>? = null
  ): ExaSearchResult {
    logger.debug { "Searching web with Exa: query='$query', numResults=$numResults" }

    val apiKey = runBlocking {
      preferencesRepository.getExaApiKey()
    }

    if (apiKey.isNullOrBlank()) {
      logger.warn { "Exa API key not configured" }
      return ExaSearchResult(
        success = false,
        message = "Exa API key is not configured. Please set your API key in settings.",
        results = emptyList(),
        query = query
      )
    }

    return try {
      val client = ExaApiClient(apiKey)
      val request = ExaSearchRequest(
        query = query,
        numResults = numResults.coerceIn(1, 100),
        type = searchType,
        category = category,
        includeDomains = includeDomains,
        excludeDomains = excludeDomains
      )

      val response = runBlocking {
        client.search(request)
      }

      client.close()

      ExaSearchResult(
        success = true,
        message = "Found ${response.results.size} results",
        results = response.results.map { result ->
          SearchResultItem(
            title = result.title,
            url = result.url,
            publishedDate = result.publishedDate,
            author = result.author,
            score = result.score,
            highlights = result.highlights ?: emptyList()
          )
        },
        query = query,
        requestId = response.requestId
      )
    } catch (e: Exception) {
      logger.error(e) { "Failed to search with Exa" }
      ExaSearchResult(
        success = false,
        message = "Search failed: ${e.message}",
        results = emptyList(),
        query = query
      )
    }
  }
}

@Serializable
data class ExaSearchResult(
  val success: Boolean,
  val message: String,
  val results: List<SearchResultItem>,
  val query: String,
  val requestId: String? = null
)

@Serializable
data class SearchResultItem(
  val title: String,
  val url: String,
  val publishedDate: String? = null,
  val author: String? = null,
  val score: Double? = null,
  val highlights: List<String>
)
