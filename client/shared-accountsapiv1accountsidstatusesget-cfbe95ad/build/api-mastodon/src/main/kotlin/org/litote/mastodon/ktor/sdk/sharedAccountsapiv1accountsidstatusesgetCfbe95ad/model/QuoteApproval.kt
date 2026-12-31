package org.litote.mastodon.ktor.sdk.sharedAccountsapiv1accountsidstatusesgetCfbe95ad.model

import kotlin.collections.List
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import org.litote.mastodon.ktor.sdk.sharedAccountsapiv1accountsfamiliarfollowersget274d0c67.model.QuoteApprovalAutomaticEnum

@Serializable
public data class QuoteApproval(
  public val automatic: List<QuoteApprovalAutomaticEnum>,
  @SerialName("current_user")
  public val currentUser: QuoteApprovalCurrentUserEnum = QuoteApprovalCurrentUserEnum.UNKNOWN_,
  public val manual: List<QuoteApprovalAutomaticEnum>,
)
