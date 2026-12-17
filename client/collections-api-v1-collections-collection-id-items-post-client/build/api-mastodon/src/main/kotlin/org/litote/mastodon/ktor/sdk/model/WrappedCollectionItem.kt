package org.litote.mastodon.ktor.sdk.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import org.litote.mastodon.ktor.sdk.sharedAccountsapiv1accountsaccountidcollectionsgetD66e20cd.model.CollectionItem

@Serializable
public data class WrappedCollectionItem(
  @SerialName("collection_item")
  public val collectionItem: CollectionItem,
)
