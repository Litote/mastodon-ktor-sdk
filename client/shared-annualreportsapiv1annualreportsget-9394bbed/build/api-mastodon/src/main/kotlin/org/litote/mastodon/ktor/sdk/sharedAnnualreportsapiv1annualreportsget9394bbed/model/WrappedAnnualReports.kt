package org.litote.mastodon.ktor.sdk.sharedAnnualreportsapiv1annualreportsget9394bbed.model

import kotlin.collections.List
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import org.litote.mastodon.ktor.sdk.sharedAccountsapiv1accountsfamiliarfollowersgetBd1e5bee.model.Account
import org.litote.mastodon.ktor.sdk.sharedAccountsapiv1accountsidstatusesgetA67b1111.model.Status

@Serializable
public data class WrappedAnnualReports(
  public val accounts: List<Account>,
  @SerialName("annual_reports")
  public val annualReports: List<AnnualReport>,
  public val statuses: List<Status>,
)
