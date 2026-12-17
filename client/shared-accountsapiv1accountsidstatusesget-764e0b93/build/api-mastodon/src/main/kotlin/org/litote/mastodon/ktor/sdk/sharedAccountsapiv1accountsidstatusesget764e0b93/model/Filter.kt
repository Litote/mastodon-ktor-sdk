package org.litote.mastodon.ktor.sdk.sharedAccountsapiv1accountsidstatusesget764e0b93.model

import kotlin.String
import kotlin.collections.List
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import org.litote.mastodon.ktor.sdk.sharedAccountsapiv1accountsidstatusesget52ac9671.model.FilterContextEnum
import org.litote.mastodon.ktor.sdk.sharedAccountsapiv1accountsidstatusesget843b5790.model.FilterStatus
import org.litote.mastodon.ktor.sdk.sharedAccountsapiv1accountsidstatusesgetCd65f97e.model.FilterKeyword

@Serializable
public data class Filter(
  public val context: List<FilterContextEnum>,
  @SerialName("expires_at")
  public val expiresAt: String? = null,
  @SerialName("filter_action")
  public val filterAction: FilterFilterActionEnum = FilterFilterActionEnum.UNKNOWN_,
  public val id: String,
  public val keywords: List<FilterKeyword>? = null,
  public val statuses: List<FilterStatus>? = null,
  public val title: String,
)
