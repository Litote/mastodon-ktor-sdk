package org.litote.mastodon.ktor.sdk.model

import kotlin.collections.List
import kotlinx.serialization.Serializable
import org.litote.mastodon.ktor.sdk.sharedAccountsapiv1accountsfamiliarfollowersgetBd1e5bee.model.Account

@Serializable
public data class Suggestion(
  public val account: Account,
  public val sources: List<SuggestionSourcesEnum>,
)
