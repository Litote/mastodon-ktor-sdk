package org.litote.mastodon.ktor.sdk.sharedAccountsapiv1accountsupdatecredentialspatch14e2dc5b.model

import kotlin.Boolean
import kotlin.String
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
public data class AccountState(
  public val approved: Boolean,
  public val confirmed: Boolean,
  public val error: String? = null,
  @SerialName("error_code")
  public val errorCode: String? = null,
  public val functional: Boolean,
)
