package org.litote.mastodon.ktor.sdk.sharedCollectionsapiv1collectionsidpatch654d9ab6.model

import kotlin.String
import kotlin.collections.List
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.JsonElement

@Serializable
public data class CustomError422(
  public val error: Error,
) {
  @Serializable
  public data class Error(
    public val details: Details,
    public val error: String,
  ) {
    @Serializable
    public data class Details(
      public val name: List<JsonElement>,
    )
  }
}
