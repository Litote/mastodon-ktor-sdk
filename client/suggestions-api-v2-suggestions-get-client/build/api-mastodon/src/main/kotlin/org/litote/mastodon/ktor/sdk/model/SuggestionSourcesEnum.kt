package org.litote.mastodon.ktor.sdk.model

import kotlin.String
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.builtins.serializer

@Serializable
public enum class SuggestionSourcesEnum {
  @SerialName("featured")
  FEATURED,
  @SerialName("most_followed")
  MOST_FOLLOWED,
  @SerialName("most_interactions")
  MOST_INTERACTIONS,
  @SerialName("similar_to_recently_followed")
  SIMILAR_TO_RECENTLY_FOLLOWED,
  @SerialName("friends_of_friends")
  FRIENDS_OF_FRIENDS,
  UNKNOWN_,
  ;

  public fun serialName(): String = SuggestionSourcesEnum.serializer().descriptor.getElementName(this.ordinal)
}
