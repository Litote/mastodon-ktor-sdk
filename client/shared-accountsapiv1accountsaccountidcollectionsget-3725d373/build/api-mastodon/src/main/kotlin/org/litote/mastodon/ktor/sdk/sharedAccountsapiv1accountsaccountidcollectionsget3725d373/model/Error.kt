package org.litote.mastodon.ktor.sdk.sharedAccountsapiv1accountsaccountidcollectionsget3725d373.model

import kotlin.String
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
public data class Error(
  public val error: String,
  @SerialName("error_description")
  public val errorDescription: String? = null,
)
