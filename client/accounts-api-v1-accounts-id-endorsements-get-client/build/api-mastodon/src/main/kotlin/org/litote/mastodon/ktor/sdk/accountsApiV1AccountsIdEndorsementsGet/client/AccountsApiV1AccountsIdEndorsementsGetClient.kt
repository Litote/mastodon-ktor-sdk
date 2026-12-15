package org.litote.mastodon.ktor.sdk.accountsApiV1AccountsIdEndorsementsGet.client

import io.ktor.client.call.body
import io.ktor.client.request.`get`
import io.ktor.http.Headers
import io.ktor.http.encodeURLPathPart
import kotlin.Int
import kotlin.Long
import kotlin.String
import kotlin.Unit
import kotlin.collections.List
import kotlin.coroutines.cancellation.CancellationException
import kotlinx.serialization.Serializable
import kotlinx.serialization.Transient
import org.litote.mastodon.ktor.sdk.client.ClientConfiguration
import org.litote.mastodon.ktor.sdk.client.ClientConfiguration.Companion.defaultClientConfiguration
import org.litote.mastodon.ktor.sdk.client.OperationResponse
import org.litote.mastodon.ktor.sdk.client.OperationResponseFailure
import org.litote.mastodon.ktor.sdk.client.OperationResponseSuccess
import org.litote.mastodon.ktor.sdk.client.OperationResponseUnknownFailure
import org.litote.mastodon.ktor.sdk.sharedAccountsapiv1accountsaccountidcollectionsget3725d373.model.Error
import org.litote.mastodon.ktor.sdk.sharedAccountsapiv1accountsaccountidcollectionsgetE187bee5.model.ValidationError
import org.litote.mastodon.ktor.sdk.sharedAccountsapiv1accountsfamiliarfollowersgetBd1e5bee.model.Account

public interface AccountsApiV1AccountsIdEndorsementsGetClient {
  /**
   * Get featured accounts
   */
  public suspend fun getAccountEndorsements(
    id: String,
    limit: Long? = 40,
    maxId: String? = null,
    sinceId: String? = null,
  ): GetAccountEndorsementsResponse

  @Serializable
  public sealed class GetAccountEndorsementsResponse : OperationResponse<List<Account>> {
    abstract override val headers: Headers
  }

  @Serializable
  public data class GetAccountEndorsementsResponseSuccess(
    override val body: List<Account>,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : GetAccountEndorsementsResponse(),
      OperationResponseSuccess<List<Account>> {
    /**
     * Pagination links for browsing older or newer results. Format: Link: <https://mastodon.example/api/v1/endpoint?max_id=7163058>; rel="next", <https://mastodon.example/api/v1/endpoint?min_id=7275607>; rel="prev". See [RFC 8288](https://www.rfc-editor.org/rfc/rfc8288) for more information.
     */
    public val link: String?
      get() = headers["Link"]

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
  public data class GetAccountEndorsementsResponseFailure401(
    override val body: Error,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : GetAccountEndorsementsResponse(),
      OperationResponseFailure<Error>

  @Serializable
  public data class GetAccountEndorsementsResponseFailure410(
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : GetAccountEndorsementsResponse(),
      OperationResponseFailure<Unit> {
    override val body: Unit
      get() = Unit
  }

  @Serializable
  public data class GetAccountEndorsementsResponseFailure(
    override val body: ValidationError,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : GetAccountEndorsementsResponse(),
      OperationResponseFailure<ValidationError>

  @Serializable
  public data class GetAccountEndorsementsResponseUnknownFailure(
    override val statusCode: Int,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : GetAccountEndorsementsResponse(),
      OperationResponseUnknownFailure
}

public fun AccountsApiV1AccountsIdEndorsementsGetClient(configuration: ClientConfiguration = defaultClientConfiguration): AccountsApiV1AccountsIdEndorsementsGetClient = DefaultAccountsApiV1AccountsIdEndorsementsGetClient(configuration)

public class DefaultAccountsApiV1AccountsIdEndorsementsGetClient(
  private val configuration: ClientConfiguration = defaultClientConfiguration,
) : AccountsApiV1AccountsIdEndorsementsGetClient {
  override suspend fun getAccountEndorsements(
    id: String,
    limit: Long?,
    maxId: String?,
    sinceId: String?,
  ): AccountsApiV1AccountsIdEndorsementsGetClient.GetAccountEndorsementsResponse {
    try {
      val response = configuration.client.`get`("api/v1/accounts/{id}/endorsements".replace("/{id}", "/${id.encodeURLPathPart()}")) {
        url {
          if (limit != null) {
            parameters.append("limit", limit.toString())
          }
          if (maxId != null) {
            parameters.append("max_id", maxId)
          }
          if (sinceId != null) {
            parameters.append("since_id", sinceId)
          }
        }
      }
      return when (response.status.value) {
        200 -> AccountsApiV1AccountsIdEndorsementsGetClient.GetAccountEndorsementsResponseSuccess(response.body<List<Account>>(), response.headers)
        401, 404, 429, 503 -> AccountsApiV1AccountsIdEndorsementsGetClient.GetAccountEndorsementsResponseFailure401(response.body<Error>(), response.headers)
        410 -> AccountsApiV1AccountsIdEndorsementsGetClient.GetAccountEndorsementsResponseFailure410(response.headers)
        422 -> AccountsApiV1AccountsIdEndorsementsGetClient.GetAccountEndorsementsResponseFailure(response.body<ValidationError>(), response.headers)
        else -> AccountsApiV1AccountsIdEndorsementsGetClient.GetAccountEndorsementsResponseUnknownFailure(response.status.value, response.headers)
      }
    }
    catch(e: CancellationException) {
      throw e
    }
    catch(e: Exception) {
      configuration.exceptionLogger(e)
      return AccountsApiV1AccountsIdEndorsementsGetClient.GetAccountEndorsementsResponseUnknownFailure(500)
    }
  }
}
