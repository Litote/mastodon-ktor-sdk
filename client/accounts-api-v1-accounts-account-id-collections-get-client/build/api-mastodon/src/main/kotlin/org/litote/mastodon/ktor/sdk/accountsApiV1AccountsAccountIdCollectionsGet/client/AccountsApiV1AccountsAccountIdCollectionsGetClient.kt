package org.litote.mastodon.ktor.sdk.accountsApiV1AccountsAccountIdCollectionsGet.client

import io.ktor.client.call.body
import io.ktor.client.request.`get`
import io.ktor.http.Headers
import io.ktor.http.encodeURLPathPart
import kotlin.Int
import kotlin.Long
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
import org.litote.mastodon.ktor.sdk.sharedAccountsapiv1accountsaccountidcollectionsgetBfe3e574.model.ValidationError
import org.litote.mastodon.ktor.sdk.sharedAccountsapiv1accountsaccountidcollectionsgetCfe93a61.model.Error
import org.litote.mastodon.ktor.sdk.sharedAccountsapiv1accountsaccountidcollectionsgetFf6b3a8d.model.Collections

public interface AccountsApiV1AccountsAccountIdCollectionsGetClient {
  /**
   * Get all Collections from a given account
   */
  public suspend fun getAccountCollections(
    accountId: String,
    limit: Long? = 40,
    offset: Long? = 0,
  ): GetAccountCollectionsResponse

  @Serializable
  public sealed class GetAccountCollectionsResponse : OperationResponse<Collections> {
    abstract override val headers: Headers
  }

  @Serializable
  public data class GetAccountCollectionsResponseSuccess(
    override val body: Collections,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : GetAccountCollectionsResponse(),
      OperationResponseSuccess<Collections> {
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
  public data class GetAccountCollectionsResponseFailure401(
    override val body: Error,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : GetAccountCollectionsResponse(),
      OperationResponseFailure<Error>

  @Serializable
  public data class GetAccountCollectionsResponseFailure410(
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : GetAccountCollectionsResponse(),
      OperationResponseFailure<Unit> {
    override val body: Unit
      get() = Unit
  }

  @Serializable
  public data class GetAccountCollectionsResponseFailure(
    override val body: ValidationError,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : GetAccountCollectionsResponse(),
      OperationResponseFailure<ValidationError>

  @Serializable
  public data class GetAccountCollectionsResponseUnknownFailure(
    override val statusCode: Int,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : GetAccountCollectionsResponse(),
      OperationResponseUnknownFailure
}

public fun AccountsApiV1AccountsAccountIdCollectionsGetClient(configuration: ClientConfiguration = defaultClientConfiguration): AccountsApiV1AccountsAccountIdCollectionsGetClient = DefaultAccountsApiV1AccountsAccountIdCollectionsGetClient(configuration)

public class DefaultAccountsApiV1AccountsAccountIdCollectionsGetClient(
  private val configuration: ClientConfiguration = defaultClientConfiguration,
) : AccountsApiV1AccountsAccountIdCollectionsGetClient {
  override suspend fun getAccountCollections(
    accountId: String,
    limit: Long?,
    offset: Long?,
  ): AccountsApiV1AccountsAccountIdCollectionsGetClient.GetAccountCollectionsResponse {
    try {
      val response = configuration.client.`get`("api/v1/accounts/{account_id}/collections".replace("/{account_id}", "/${accountId.encodeURLPathPart()}")) {
        url {
          if (limit != null) {
            parameters.append("limit", limit.toString())
          }
          if (offset != null) {
            parameters.append("offset", offset.toString())
          }
        }
        configuration.authenticate(this, OAUTH2_SECURITY)
      }
      return when (response.status.value) {
        200 -> AccountsApiV1AccountsAccountIdCollectionsGetClient.GetAccountCollectionsResponseSuccess(response.body<Collections>(), response.headers)
        401, 404, 429, 503 -> AccountsApiV1AccountsAccountIdCollectionsGetClient.GetAccountCollectionsResponseFailure401(response.body<Error>(), response.headers)
        410 -> AccountsApiV1AccountsAccountIdCollectionsGetClient.GetAccountCollectionsResponseFailure410(response.headers)
        422 -> AccountsApiV1AccountsAccountIdCollectionsGetClient.GetAccountCollectionsResponseFailure(response.body<ValidationError>(), response.headers)
        else -> AccountsApiV1AccountsAccountIdCollectionsGetClient.GetAccountCollectionsResponseUnknownFailure(response.status.value, response.headers)
      }
    }
    catch(e: CancellationException) {
      throw e
    }
    catch(e: Exception) {
      configuration.exceptionLogger(e)
      return AccountsApiV1AccountsAccountIdCollectionsGetClient.GetAccountCollectionsResponseUnknownFailure(500)
    }
  }

  private companion object {
    private val OAUTH2_SECURITY: List<Set<ClientConfiguration.SecurityScheme>> =
        listOf(setOf(ClientConfiguration.SecurityScheme.OAUTH2))
  }
}
