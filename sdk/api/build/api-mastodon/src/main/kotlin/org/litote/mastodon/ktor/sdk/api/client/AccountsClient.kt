package org.litote.mastodon.ktor.sdk.api.client

import io.ktor.client.call.body
import io.ktor.client.request.`get`
import io.ktor.http.Headers
import kotlin.Int
import kotlin.String
import kotlin.Unit
import kotlin.coroutines.cancellation.CancellationException
import kotlinx.serialization.Serializable
import kotlinx.serialization.Transient
import org.litote.mastodon.ktor.sdk.api.client.ClientConfiguration.Companion.defaultClientConfiguration
import org.litote.mastodon.ktor.sdk.api.model.CredentialAccount
import org.litote.mastodon.ktor.sdk.api.model.Error

public interface AccountsClient {
  /**
   * Verify account credentials
   */
  public suspend fun getAccountsVerifyCredentials(): GetAccountsVerifyCredentialsResponse

  @Serializable
  public sealed class GetAccountsVerifyCredentialsResponse : OperationResponse<CredentialAccount> {
    abstract override val headers: Headers
  }

  @Serializable
  public data class GetAccountsVerifyCredentialsResponseSuccess(
    override val body: CredentialAccount,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : GetAccountsVerifyCredentialsResponse(),
      OperationResponseSuccess<CredentialAccount> {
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
  public data class GetAccountsVerifyCredentialsResponseFailure401(
    override val body: Error,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : GetAccountsVerifyCredentialsResponse(),
      OperationResponseFailure<Error>

  @Serializable
  public data class GetAccountsVerifyCredentialsResponseFailure(
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : GetAccountsVerifyCredentialsResponse(),
      OperationResponseFailure<Unit> {
    override val body: Unit
      get() = Unit
  }

  @Serializable
  public data class GetAccountsVerifyCredentialsResponseUnknownFailure(
    override val statusCode: Int,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : GetAccountsVerifyCredentialsResponse(),
      OperationResponseUnknownFailure
}

public fun AccountsClient(configuration: ClientConfiguration = defaultClientConfiguration): AccountsClient = DefaultAccountsClient(configuration)

public class DefaultAccountsClient(
  private val configuration: ClientConfiguration = defaultClientConfiguration,
) : AccountsClient {
  override suspend fun getAccountsVerifyCredentials(): AccountsClient.GetAccountsVerifyCredentialsResponse {
    try {
      val response = configuration.client.`get`("api/v1/accounts/verify_credentials") {
      }
      return when (response.status.value) {
        200 -> AccountsClient.GetAccountsVerifyCredentialsResponseSuccess(response.body<CredentialAccount>(), response.headers)
        401, 403, 404, 422, 429, 503 -> AccountsClient.GetAccountsVerifyCredentialsResponseFailure401(response.body<Error>(), response.headers)
        410 -> AccountsClient.GetAccountsVerifyCredentialsResponseFailure(response.headers)
        else -> AccountsClient.GetAccountsVerifyCredentialsResponseUnknownFailure(response.status.value, response.headers)
      }
    }
    catch(e: CancellationException) {
      throw e
    }
    catch(e: Exception) {
      configuration.exceptionLogger(e)
      return AccountsClient.GetAccountsVerifyCredentialsResponseUnknownFailure(500)
    }
  }
}
