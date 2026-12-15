package org.litote.mastodon.ktor.sdk.sharedAccountsapiv1accountsfamiliarfollowersgetBd1e5bee.model

import kotlin.String
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.builtins.serializer

@Serializable
public enum class FeatureApprovalAutomaticEnum {
  @SerialName("public")
  PUBLIC,
  @SerialName("followers")
  FOLLOWERS,
  @SerialName("following")
  FOLLOWING,
  @SerialName("unsupported_policy")
  UNSUPPORTED_POLICY,
  @SerialName("disabled")
  DISABLED,
  UNKNOWN_,
  ;

  public fun serialName(): String = FeatureApprovalAutomaticEnum.serializer().descriptor.getElementName(this.ordinal)
}
