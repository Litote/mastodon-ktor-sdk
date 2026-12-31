package org.litote.mastodon.ktor.sdk.sharedAccountsapiv1accountsidstatusesget2c869831.model

import kotlin.String
import kotlinx.serialization.Serializable
import org.litote.mastodon.ktor.sdk.sharedAccountsapiv1accountsfamiliarfollowersget274d0c67.model.Account

@Serializable
public data class PreviewCardAuthor(
  public val account: Account? = null,
  public val name: String,
  public val url: String,
)
