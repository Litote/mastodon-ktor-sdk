package org.litote.mastodon.ktor.sdk.sharedNotificationsapiv1notificationsget1a339ee3.model

import kotlin.String
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.builtins.serializer

@Serializable
public enum class NotificationTypeEnum {
  @SerialName("mention")
  MENTION,
  @SerialName("status")
  STATUS,
  @SerialName("reblog")
  REBLOG,
  @SerialName("follow")
  FOLLOW,
  @SerialName("follow_request")
  FOLLOW_REQUEST,
  @SerialName("favourite")
  FAVOURITE,
  @SerialName("poll")
  POLL,
  @SerialName("update")
  UPDATE,
  @SerialName("admin.sign_up")
  ADMIN_SIGN_UP,
  @SerialName("admin.report")
  ADMIN_REPORT,
  @SerialName("severed_relationships")
  SEVERED_RELATIONSHIPS,
  @SerialName("moderation_warning")
  MODERATION_WARNING,
  @SerialName("quote")
  QUOTE,
  @SerialName("quoted_update")
  QUOTED_UPDATE,
  @SerialName("added_to_collection")
  ADDED_TO_COLLECTION,
  @SerialName("collection_update")
  COLLECTION_UPDATE,
  UNKNOWN_,
  ;

  public fun serialName(): String = NotificationTypeEnum.serializer().descriptor.getElementName(this.ordinal)
}
