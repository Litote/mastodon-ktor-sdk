package org.litote.mastodon.ktor.sdk.accountsApiV1AccountsAccountIdInCollectionsGet.client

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

public interface AccountsApiV1AccountsAccountIdInCollectionsGetClient {
  /**
   * Get all Collections the current account is featured in
   */
  public suspend fun getAccountInCollections(
    accountId: String,
    limit: Long? = 40,
    offset: Long? = 0,
  ): GetAccountInCollectionsResponse

  @Serializable
  public sealed class GetAccountInCollectionsResponse : OperationResponse<Collections> {
    abstract override val headers: Headers
  }

  @Serializable
  public data class GetAccountInCollectionsResponseSuccess(
    override val body: Collections,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : GetAccountInCollectionsResponse(),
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
  public data class GetAccountInCollectionsResponseFailure401(
    override val body: Error,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : GetAccountInCollectionsResponse(),
      OperationResponseFailure<Error>

  @Serializable
  public data class GetAccountInCollectionsResponseFailure410(
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : GetAccountInCollectionsResponse(),
      OperationResponseFailure<Unit> {
    override val body: Unit
      get() = Unit
  }

  @Serializable
  public data class GetAccountInCollectionsResponseFailure(
    override val body: ValidationError,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : GetAccountInCollectionsResponse(),
      OperationResponseFailure<ValidationError>

  @Serializable
  public data class GetAccountInCollectionsResponseUnknownFailure(
    override val statusCode: Int,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : GetAccountInCollectionsResponse(),
      OperationResponseUnknownFailure
}

public fun AccountsApiV1AccountsAccountIdInCollectionsGetClient(configuration: ClientConfiguration = defaultClientConfiguration): AccountsApiV1AccountsAccountIdInCollectionsGetClient = DefaultAccountsApiV1AccountsAccountIdInCollectionsGetClient(configuration)

public class DefaultAccountsApiV1AccountsAccountIdInCollectionsGetClient(
  private val configuration: ClientConfiguration = defaultClientConfiguration,
) : AccountsApiV1AccountsAccountIdInCollectionsGetClient {
  override suspend fun getAccountInCollections(
    accountId: String,
    limit: Long?,
    offset: Long?,
  ): AccountsApiV1AccountsAccountIdInCollectionsGetClient.GetAccountInCollectionsResponse {
    try {
      val response = configuration.client.`get`("api/v1/accounts/{account_id}/in_collections".replace("/{account_id}", "/${accountId.encodeURLPathPart()}")) {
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
        200 -> AccountsApiV1AccountsAccountIdInCollectionsGetClient.GetAccountInCollectionsResponseSuccess(response.body<Collections>(), response.headers)
        401, 404, 429, 503 -> AccountsApiV1AccountsAccountIdInCollectionsGetClient.GetAccountInCollectionsResponseFailure401(response.body<Error>(), response.headers)
        410 -> AccountsApiV1AccountsAccountIdInCollectionsGetClient.GetAccountInCollectionsResponseFailure410(response.headers)
        422 -> AccountsApiV1AccountsAccountIdInCollectionsGetClient.GetAccountInCollectionsResponseFailure(response.body<ValidationError>(), response.headers)
        else -> AccountsApiV1AccountsAccountIdInCollectionsGetClient.GetAccountInCollectionsResponseUnknownFailure(response.status.value, response.headers)
      }
    }
    catch(e: CancellationException) {
      throw e
    }
    catch(e: Exception) {
      configuration.exceptionLogger(e)
      return AccountsApiV1AccountsAccountIdInCollectionsGetClient.GetAccountInCollectionsResponseUnknownFailure(500)
    }
  }

  private companion object {
    private val OAUTH2_SECURITY: List<Set<ClientConfiguration.SecurityScheme>> =
        listOf(setOf(ClientConfiguration.SecurityScheme.OAUTH2))
  }
}
