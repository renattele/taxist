package ru.renattele.taxist.core.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class ExaSearchRequest(
  @SerialName("query")
  val query: String,

  @SerialName("numResults")
  val numResults: Int = 10,

  @SerialName("type")
  val type: String = "neural",

  @SerialName("category")
  val category: String? = null,

  @SerialName("includeDomains")
  val includeDomains: List<String>? = null,

  @SerialName("excludeDomains")
  val excludeDomains: List<String>? = null,

  @SerialName("startPublishedDate")
  val startPublishedDate: String? = null,

  @SerialName("endPublishedDate")
  val endPublishedDate: String? = null,

  @SerialName("includeText")
  val includeText: List<String>? = null,

  @SerialName("excludeText")
  val excludeText: List<String>? = null
)

@Serializable
data class ExaSearchResponse(
  @SerialName("results")
  val results: List<ExaSearchResult>,

  @SerialName("requestId")
  val requestId: String? = null
)

@Serializable
data class ExaSearchResult(
  @SerialName("title")
  val title: String,

  @SerialName("url")
  val url: String,

  @SerialName("publishedDate")
  val publishedDate: String? = null,

  @SerialName("author")
  val author: String? = null,

  @SerialName("score")
  val score: Double? = null,

  @SerialName("text")
  val text: String? = null,

  @SerialName("highlights")
  val highlights: List<String>? = null,

  @SerialName("highlightScores")
  val highlightScores: List<Double>? = null
)
