package org.litote.mastodon.ktor.sdk.model

import kotlin.collections.List
import kotlinx.serialization.Serializable
import org.litote.mastodon.ktor.sdk.sharedAccountsapiv1accountsaccountidcollectionsgetE0114885.model.Collection
import org.litote.mastodon.ktor.sdk.sharedAccountsapiv1accountsfamiliarfollowersget274d0c67.model.Account

@Serializable
public data class CollectionWithAccounts(
  public val accounts: List<Account>,
  public val collection: Collection,
)
