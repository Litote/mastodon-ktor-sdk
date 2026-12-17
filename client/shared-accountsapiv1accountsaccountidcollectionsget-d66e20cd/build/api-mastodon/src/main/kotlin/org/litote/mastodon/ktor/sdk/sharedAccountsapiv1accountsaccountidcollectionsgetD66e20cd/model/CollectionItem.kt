package org.litote.mastodon.ktor.sdk.sharedAccountsapiv1accountsaccountidcollectionsgetD66e20cd.model

import kotlin.String
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
public data class CollectionItem(
  @SerialName("account_id")
  public val accountId: String? = null,
  @SerialName("created_at")
  public val createdAt: String,
  public val id: String,
  public val state: CollectionItemStateEnum = CollectionItemStateEnum.UNKNOWN_,
)
