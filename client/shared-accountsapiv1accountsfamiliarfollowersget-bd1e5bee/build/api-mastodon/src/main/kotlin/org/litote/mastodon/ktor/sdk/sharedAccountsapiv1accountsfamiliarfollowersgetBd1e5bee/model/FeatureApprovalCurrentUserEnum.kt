package org.litote.mastodon.ktor.sdk.sharedAccountsapiv1accountsfamiliarfollowersgetBd1e5bee.model

import kotlin.String
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.builtins.serializer

@Serializable
public enum class FeatureApprovalCurrentUserEnum {
  @SerialName("automatic")
  AUTOMATIC,
  @SerialName("manual")
  MANUAL,
  @SerialName("denied")
  DENIED,
  @SerialName("unknown")
  UNKNOWN,
  @SerialName("missing")
  MISSING,
  UNKNOWN_,
  ;

  public fun serialName(): String = FeatureApprovalCurrentUserEnum.serializer().descriptor.getElementName(this.ordinal)
}
