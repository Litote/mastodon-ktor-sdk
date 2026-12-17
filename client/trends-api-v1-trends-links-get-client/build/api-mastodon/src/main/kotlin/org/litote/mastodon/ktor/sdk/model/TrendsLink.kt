package org.litote.mastodon.ktor.sdk.model

import kotlin.Boolean
import kotlin.Long
import kotlin.String
import kotlin.collections.List
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.JsonElement
import org.litote.mastodon.ktor.sdk.sharedAccountsapiv1accountsidstatusesget2a501cc2.model.PreviewCardAuthor
import org.litote.mastodon.ktor.sdk.sharedAccountsapiv1accountsidstatusesget2a501cc2.model.TrendsLinkTypeEnum

@Serializable
public data class TrendsLink(
  @SerialName("author_name")
  public val authorName: String,
  @SerialName("author_url")
  public val authorUrl: String,
  public val authors: List<PreviewCardAuthor>,
  public val blurhash: String? = null,
  public val description: String,
  @SerialName("embed_url")
  public val embedUrl: String,
  public val height: Long,
  public val history: List<JsonElement>,
  public val html: String,
  public val image: String? = null,
  @SerialName("missing_attribution")
  public val missingAttribution: Boolean? = null,
  @SerialName("provider_name")
  public val providerName: String,
  @SerialName("provider_url")
  public val providerUrl: String,
  @SerialName("published_at")
  public val publishedAt: String? = null,
  public val title: String,
  public val type: TrendsLinkTypeEnum = TrendsLinkTypeEnum.UNKNOWN_,
  public val url: String,
  public val width: Long,
)
