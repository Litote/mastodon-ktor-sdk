package org.litote.mastodon.ktor.sdk.sharedAccountsapiv1accountsfamiliarfollowersget274d0c67.model

import kotlin.collections.List
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
public data class FeatureApproval(
  public val automatic: List<FeatureApprovalAutomaticEnum>,
  @SerialName("current_user")
  public val currentUser: FeatureApprovalCurrentUserEnum = FeatureApprovalCurrentUserEnum.UNKNOWN_,
  public val manual: List<QuoteApprovalAutomaticEnum>,
)
