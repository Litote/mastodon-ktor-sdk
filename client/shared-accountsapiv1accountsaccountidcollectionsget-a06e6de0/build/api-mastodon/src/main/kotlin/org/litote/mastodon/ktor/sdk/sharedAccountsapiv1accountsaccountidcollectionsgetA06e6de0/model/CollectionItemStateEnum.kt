package org.litote.mastodon.ktor.sdk.sharedAccountsapiv1accountsaccountidcollectionsgetA06e6de0.model

import kotlin.String
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.builtins.serializer

@Serializable
public enum class CollectionItemStateEnum {
  @SerialName("pending")
  PENDING,
  @SerialName("accepted")
  ACCEPTED,
  @SerialName("rejected")
  REJECTED,
  @SerialName("revoked")
  REVOKED,
  UNKNOWN_,
  ;

  public fun serialName(): String = CollectionItemStateEnum.serializer().descriptor.getElementName(this.ordinal)
}
