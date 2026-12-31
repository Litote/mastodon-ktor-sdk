package org.litote.mastodon.ktor.sdk.accountsApiV1AccountsFamiliarFollowersGet.client

import io.ktor.client.call.body
import io.ktor.client.request.`get`
import io.ktor.http.Headers
import kotlin.Int
import kotlin.String
import kotlin.Unit
import kotlin.collections.List
import kotlin.collections.Set
import kotlin.coroutines.cancellation.CancellationException
import kotlinx.serialization.Serializable
import kotlinx.serialization.Transient
import org.litote.mastodon.ktor.sdk.client.ClientConfiguration
import org.litote.mastodon.ktor.sdk.client.ClientConfiguration.Companion.defaultClientConfiguration
import org.litote.mastodon.ktor.sdk.client.OperationResponse
import org.litote.mastodon.ktor.sdk.client.OperationResponseFailure
import org.litote.mastodon.ktor.sdk.client.OperationResponseSuccess
import org.litote.mastodon.ktor.sdk.client.OperationResponseUnknownFailure
import org.litote.mastodon.ktor.sdk.model.FamiliarFollowers
import org.litote.mastodon.ktor.sdk.sharedAccountsapiv1accountsaccountidcollectionsgetCfe93a61.model.Error

public interface AccountsApiV1AccountsFamiliarFollowersGetClient {
  /**
   * Find familiar followers
   */
  public suspend fun getAccountFamiliarFollowers(id: List<String>? = null): GetAccountFamiliarFollowersResponse

  @Serializable
  public sealed class GetAccountFamiliarFollowersResponse : OperationResponse<List<FamiliarFollowers>> {
    abstract override val headers: Headers
  }

  @Serializable
  public data class GetAccountFamiliarFollowersResponseSuccess(
    override val body: List<FamiliarFollowers>,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : GetAccountFamiliarFollowersResponse(),
      OperationResponseSuccess<List<FamiliarFollowers>> {
    /**
     * Number of requests permitted per time period
     */
    public val xRateLimitLimit: Int?
      get() = headers["X-RateLimit-Limit"]?.toIntOrNull()

    /**
     * Number of requests you can still make
     */
    public val xRateLimitRemaining: Int?
      get() = headers["X-RateLimit-Remaining"]?.toIntOrNull()

    /**
     * Timestamp when your rate limit will reset
     */
    public val xRateLimitReset: String?
      get() = headers["X-RateLimit-Reset"]
  }

  @Serializable
  public data class GetAccountFamiliarFollowersResponseFailure401(
    override val body: Error,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : GetAccountFamiliarFollowersResponse(),
      OperationResponseFailure<Error>

  @Serializable
  public data class GetAccountFamiliarFollowersResponseFailure(
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : GetAccountFamiliarFollowersResponse(),
      OperationResponseFailure<Unit> {
    override val body: Unit
      get() = Unit
  }

  @Serializable
  public data class GetAccountFamiliarFollowersResponseUnknownFailure(
    override val statusCode: Int,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : GetAccountFamiliarFollowersResponse(),
      OperationResponseUnknownFailure
}

public fun AccountsApiV1AccountsFamiliarFollowersGetClient(configuration: ClientConfiguration = defaultClientConfiguration): AccountsApiV1AccountsFamiliarFollowersGetClient = DefaultAccountsApiV1AccountsFamiliarFollowersGetClient(configuration)

public class DefaultAccountsApiV1AccountsFamiliarFollowersGetClient(
  private val configuration: ClientConfiguration = defaultClientConfiguration,
) : AccountsApiV1AccountsFamiliarFollowersGetClient {
  override suspend fun getAccountFamiliarFollowers(id: List<String>?): AccountsApiV1AccountsFamiliarFollowersGetClient.GetAccountFamiliarFollowersResponse {
    try {
      val response = configuration.client.`get`("api/v1/accounts/familiar_followers") {
        url {
          if (id != null) {
            parameters.appendAll("id", id)
          }
        }
        configuration.authenticate(this, OAUTH2_SECURITY)
      }
      return when (response.status.value) {
        200 -> AccountsApiV1AccountsFamiliarFollowersGetClient.GetAccountFamiliarFollowersResponseSuccess(response.body<List<FamiliarFollowers>>(), response.headers)
        401, 404, 422, 429, 503 -> AccountsApiV1AccountsFamiliarFollowersGetClient.GetAccountFamiliarFollowersResponseFailure401(response.body<Error>(), response.headers)
        410 -> AccountsApiV1AccountsFamiliarFollowersGetClient.GetAccountFamiliarFollowersResponseFailure(response.headers)
        else -> AccountsApiV1AccountsFamiliarFollowersGetClient.GetAccountFamiliarFollowersResponseUnknownFailure(response.status.value, response.headers)
      }
    }
    catch(e: CancellationException) {
      throw e
    }
    catch(e: Exception) {
      configuration.exceptionLogger(e)
      return AccountsApiV1AccountsFamiliarFollowersGetClient.GetAccountFamiliarFollowersResponseUnknownFailure(500)
    }
  }

  private companion object {
    private val OAUTH2_SECURITY: List<Set<ClientConfiguration.SecurityScheme>> =
        listOf(setOf(ClientConfiguration.SecurityScheme.OAUTH2))
  }
}
