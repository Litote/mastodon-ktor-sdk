package org.litote.mastodon.ktor.sdk.sharedAccountsapiv1accountsidstatusesgetC5ac0936.model

import kotlin.String
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.builtins.serializer

@Serializable
public enum class StatusVisibilityEnum {
  @SerialName("public")
  PUBLIC,
  @SerialName("unlisted")
  UNLISTED,
  @SerialName("private")
  PRIVATE,
  @SerialName("direct")
  DIRECT,
  UNKNOWN_,
  ;

  public fun serialName(): String = StatusVisibilityEnum.serializer().descriptor.getElementName(this.ordinal)
}
