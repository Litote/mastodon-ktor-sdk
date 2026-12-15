package org.litote.mastodon.ktor.sdk.api.model

import kotlin.String
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
public data class Notification(
  public val account: Account,
  public val collection: Collection? = null,
  @SerialName("created_at")
  public val createdAt: String,
  public val event: RelationshipSeveranceEvent? = null,
  public val fallback: NotificationFallback? = null,
  @SerialName("group_key")
  public val groupKey: String,
  public val id: String,
  @SerialName("moderation_warning")
  public val moderationWarning: AccountWarning? = null,
  public val report: Report? = null,
  public val status: Status? = null,
  public val type: NotificationTypeEnum = NotificationTypeEnum.UNKNOWN_,
)
