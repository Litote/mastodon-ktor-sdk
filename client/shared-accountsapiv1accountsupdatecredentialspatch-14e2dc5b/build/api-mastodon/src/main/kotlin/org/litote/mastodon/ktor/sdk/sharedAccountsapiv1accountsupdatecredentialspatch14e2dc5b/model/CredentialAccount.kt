package org.litote.mastodon.ktor.sdk.sharedAccountsapiv1accountsupdatecredentialspatch14e2dc5b.model

import kotlin.Boolean
import kotlin.Long
import kotlin.String
import kotlin.collections.List
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import org.litote.mastodon.ktor.sdk.sharedAccountsapiv1accountsfamiliarfollowersget17af3f4b.model.CustomEmoji
import org.litote.mastodon.ktor.sdk.sharedAccountsapiv1accountsfamiliarfollowersgetA03ced3c.model.Field
import org.litote.mastodon.ktor.sdk.sharedAccountsapiv1accountsfamiliarfollowersgetBd1e5bee.model.Account
import org.litote.mastodon.ktor.sdk.sharedAccountsapiv1accountsfamiliarfollowersgetBd1e5bee.model.AccountRole
import org.litote.mastodon.ktor.sdk.sharedAccountsapiv1accountsfamiliarfollowersgetBd1e5bee.model.FeatureApproval
import org.litote.mastodon.ktor.sdk.sharedAccountsapiv1accountsidstatusesgetC5ac0936.model.ScheduledStatusParamsQuoteApprovalPolicyEnum
import org.litote.mastodon.ktor.sdk.sharedAccountsapiv1accountsidstatusesgetC5ac0936.model.StatusVisibilityEnum

@Serializable
public data class CredentialAccount(
  public val acct: String,
  public val avatar: String,
  @SerialName("avatar_description")
  public val avatarDescription: String? = null,
  @SerialName("avatar_static")
  public val avatarStatic: String,
  public val bot: Boolean,
  @SerialName("created_at")
  public val createdAt: String,
  public val discoverable: Boolean? = null,
  @SerialName("display_name")
  public val displayName: String,
  public val emojis: List<CustomEmoji>,
  @SerialName("feature_approval")
  public val featureApproval: FeatureApproval? = null,
  public val fields: List<Field>,
  @SerialName("followers_count")
  public val followersCount: Long,
  @SerialName("following_count")
  public val followingCount: Long,
  public val group: Boolean,
  public val `header`: String,
  @SerialName("header_description")
  public val headerDescription: String? = null,
  @SerialName("header_static")
  public val headerStatic: String,
  @SerialName("hide_collections")
  public val hideCollections: Boolean? = null,
  public val id: String,
  public val indexable: Boolean,
  @SerialName("last_status_at")
  public val lastStatusAt: String? = null,
  public val limited: Boolean? = null,
  public val locked: Boolean,
  public val memorial: Boolean? = null,
  public val moved: Account? = null,
  public val noindex: Boolean? = null,
  public val note: String,
  public val role: Role,
  public val roles: List<AccountRole>? = null,
  @SerialName("show_featured")
  public val showFeatured: Boolean? = null,
  @SerialName("show_media")
  public val showMedia: Boolean? = null,
  @SerialName("show_media_replies")
  public val showMediaReplies: Boolean? = null,
  public val source: Source,
  public val state: AccountState? = null,
  @SerialName("statuses_count")
  public val statusesCount: Long,
  public val suspended: Boolean? = null,
  public val uri: String,
  public val url: String? = null,
  public val username: String,
) {
  @Serializable
  public data class Source(
    @SerialName("attribution_domains")
    public val attributionDomains: List<String>? = null,
    public val discoverable: Boolean? = null,
    public val fields: List<Field>,
    @SerialName("follow_requests_count")
    public val followRequestsCount: Long,
    @SerialName("hide_collections")
    public val hideCollections: Boolean? = null,
    public val indexable: Boolean,
    public val language: String? = null,
    public val note: String,
    public val privacy: StatusVisibilityEnum = StatusVisibilityEnum.UNKNOWN_,
    @SerialName("quote_policy")
    public val quotePolicy: ScheduledStatusParamsQuoteApprovalPolicyEnum? = null,
    public val sensitive: Boolean,
    @SerialName("spoiler_field")
    public val spoilerField: Boolean? = null,
  )
}
