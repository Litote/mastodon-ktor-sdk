package org.litote.mastodon.ktor.sdk.sharedAccountsapiv1accountsidstatusesgetA67b1111.model

import kotlin.Boolean
import kotlin.Long
import kotlin.String
import kotlin.collections.List
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.JsonElement
import org.litote.mastodon.ktor.sdk.sharedAccountsapiv1accountsidstatusesget5d6b4622.model.MediaAttachment
import org.litote.mastodon.ktor.sdk.sharedAccountsapiv1accountsidstatusesgetC5ac0936.model.ScheduledStatusParamsQuoteApprovalPolicyEnum
import org.litote.mastodon.ktor.sdk.sharedAccountsapiv1accountsidstatusesgetC5ac0936.model.StatusVisibilityEnum

@Serializable
public data class ScheduledStatus(
  public val id: String,
  @SerialName("media_attachments")
  public val mediaAttachments: List<MediaAttachment>,
  public val params: Params,
  @SerialName("scheduled_at")
  public val scheduledAt: String,
) : CreateStatusResponse() {
  @Serializable
  public data class Params(
    public val idempotency: String? = null,
    @SerialName("in_reply_to_id")
    public val inReplyToId: Long? = null,
    public val language: String? = null,
    @SerialName("media_ids")
    public val mediaIds: List<String>? = null,
    public val poll: Poll? = null,
    @SerialName("quote_approval_policy")
    public val quoteApprovalPolicy: ScheduledStatusParamsQuoteApprovalPolicyEnum? = null,
    @SerialName("quoted_status_id")
    public val quotedStatusId: String? = null,
    @SerialName("scheduled_at")
    public val scheduledAt: JsonElement? = null,
    public val sensitive: Boolean? = null,
    @SerialName("spoiler_text")
    public val spoilerText: String? = null,
    public val text: String,
    public val visibility: StatusVisibilityEnum = StatusVisibilityEnum.UNKNOWN_,
  ) {
    @Serializable
    public data class Poll(
      @SerialName("expires_in")
      public val expiresIn: Long,
      @SerialName("hide_totals")
      public val hideTotals: Boolean,
      public val multiple: Boolean,
      public val options: List<String>,
    )
  }
}
