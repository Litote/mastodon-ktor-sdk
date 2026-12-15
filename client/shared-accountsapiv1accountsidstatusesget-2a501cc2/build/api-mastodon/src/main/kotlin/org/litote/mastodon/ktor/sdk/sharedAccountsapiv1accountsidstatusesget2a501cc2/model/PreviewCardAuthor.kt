package org.litote.mastodon.ktor.sdk.sharedAccountsapiv1accountsidstatusesget2a501cc2.model

import kotlin.String
import kotlinx.serialization.Serializable
import org.litote.mastodon.ktor.sdk.sharedAccountsapiv1accountsfamiliarfollowersgetBd1e5bee.model.Account

@Serializable
public data class PreviewCardAuthor(
  public val account: Account? = null,
  public val name: String,
  public val url: String,
)
