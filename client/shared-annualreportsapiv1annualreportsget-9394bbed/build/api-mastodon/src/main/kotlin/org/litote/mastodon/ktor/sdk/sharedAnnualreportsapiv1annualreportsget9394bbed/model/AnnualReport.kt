package org.litote.mastodon.ktor.sdk.sharedAnnualreportsapiv1annualreportsget9394bbed.model

import kotlin.Double
import kotlin.Long
import kotlin.String
import kotlin.collections.List
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.builtins.serializer
import kotlinx.serialization.json.JsonElement

@Serializable
public data class AnnualReport(
  @SerialName("account_id")
  public val accountId: String? = null,
  public val `data`: Data? = null,
  @SerialName("schema_version")
  public val schemaVersion: Long? = null,
  @SerialName("share_url")
  public val shareUrl: String? = null,
  public val year: Long,
) {
  @Serializable
  public data class Data(
    public val archetype: Archetype = Archetype.UNKNOWN_,
    @SerialName("commonly_interacted_with_accounts")
    public val commonlyInteractedWithAccounts: List<JsonElement>,
    @SerialName("most_reblogged_accounts")
    public val mostRebloggedAccounts: List<JsonElement>,
    @SerialName("most_used_apps")
    public val mostUsedApps: List<JsonElement>,
    public val percentiles: Double,
    @SerialName("time_series")
    public val timeSeries: List<JsonElement>? = null,
    @SerialName("top_hashtags")
    public val topHashtags: List<JsonElement>? = null,
    @SerialName("top_statuses")
    public val topStatuses: JsonElement? = null,
    @SerialName("type_distribution")
    public val typeDistribution: JsonElement,
  ) {
    @Serializable
    public enum class Archetype {
      @SerialName("lurker")
      LURKER,
      @SerialName("booster")
      BOOSTER,
      @SerialName("pollster")
      POLLSTER,
      @SerialName("replier")
      REPLIER,
      @SerialName("oracle")
      ORACLE,
      UNKNOWN_,
      ;

      public fun serialName(): String = Archetype.serializer().descriptor.getElementName(this.ordinal)
    }
  }
}
