package org.litote.mastodon.ktor.sdk.sharedAccountsapiv1accountsidstatusesgetC5ac0936.model

import kotlin.String
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.builtins.serializer

@Serializable
public enum class ScheduledStatusParamsQuoteApprovalPolicyEnum {
  @SerialName("public")
  PUBLIC,
  @SerialName("followers")
  FOLLOWERS,
  @SerialName("nobody")
  NOBODY,
  UNKNOWN_,
  ;

  public fun serialName(): String = ScheduledStatusParamsQuoteApprovalPolicyEnum.serializer().descriptor.getElementName(this.ordinal)
}
