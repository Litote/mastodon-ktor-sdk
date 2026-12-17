package org.litote.mastodon.ktor.sdk.sharedProfileapiv1profilegetProfileapiv1profilepatch.model

import kotlin.Boolean
import kotlin.String
import kotlin.collections.List
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import org.litote.mastodon.ktor.sdk.sharedAccountsapiv1accountsfamiliarfollowersgetA03ced3c.model.Field

@Serializable
public data class Profile(
  @SerialName("attribution_domains")
  public val attributionDomains: List<String>,
  public val avatar: String? = null,
  @SerialName("avatar_description")
  public val avatarDescription: String,
  @SerialName("avatar_static")
  public val avatarStatic: String? = null,
  public val bot: Boolean,
  public val discoverable: Boolean? = null,
  @SerialName("display_name")
  public val displayName: String,
  public val fields: List<Field>,
  public val `header`: String? = null,
  @SerialName("header_description")
  public val headerDescription: String,
  @SerialName("header_static")
  public val headerStatic: String? = null,
  @SerialName("hide_collections")
  public val hideCollections: Boolean? = null,
  public val id: String,
  public val indexable: Boolean,
  public val locked: Boolean,
  public val note: String,
  @SerialName("show_featured")
  public val showFeatured: Boolean,
  @SerialName("show_media")
  public val showMedia: Boolean,
  @SerialName("show_media_replies")
  public val showMediaReplies: Boolean,
)
