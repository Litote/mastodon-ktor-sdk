package org.litote.mastodon.ktor.sdk.api.model

import kotlin.String
import kotlinx.serialization.Serializable

@Serializable
public data class NotificationFallback(
  public val details: String? = null,
  public val summary: String? = null,
  public val title: String,
)
