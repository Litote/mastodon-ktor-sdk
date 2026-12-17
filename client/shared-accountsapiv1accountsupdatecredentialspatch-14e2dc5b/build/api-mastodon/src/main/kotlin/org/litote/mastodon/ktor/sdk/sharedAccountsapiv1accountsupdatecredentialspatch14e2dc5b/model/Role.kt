package org.litote.mastodon.ktor.sdk.sharedAccountsapiv1accountsupdatecredentialspatch14e2dc5b.model

import kotlin.Boolean
import kotlin.Long
import kotlin.String
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
public data class Role(
  @SerialName("collection_limit")
  public val collectionLimit: Long? = null,
  public val color: String,
  public val highlighted: Boolean,
  public val id: String,
  public val name: String,
  public val permissions: String,
)
