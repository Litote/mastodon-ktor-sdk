package org.litote.mastodon.ktor.sdk.sharedAccountsapiv1accountsaccountidcollectionsgetE0114885.model

import kotlin.Boolean
import kotlin.Long
import kotlin.String
import kotlin.collections.List
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import org.litote.mastodon.ktor.sdk.sharedAccountsapiv1accountsaccountidcollectionsgetA06e6de0.model.CollectionItem

@Serializable
public data class Collection(
  @SerialName("account_id")
  public val accountId: String,
  @SerialName("created_at")
  public val createdAt: String,
  public val description: String? = null,
  public val discoverable: Boolean,
  public val id: String,
  @SerialName("item_count")
  public val itemCount: Long,
  public val items: List<CollectionItem>,
  public val language: String? = null,
  public val local: Boolean,
  public val name: String,
  public val sensitive: Boolean,
  public val tag: ShallowTag? = null,
  @SerialName("updated_at")
  public val updatedAt: String,
  public val uri: String,
  public val url: String? = null,
)
