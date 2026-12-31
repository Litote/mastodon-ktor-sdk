package org.litote.mastodon.ktor.sdk.api.client

import io.ktor.client.call.body
import io.ktor.client.request.`get`
import io.ktor.http.Headers
import kotlin.Boolean
import kotlin.Int
import kotlin.String
import kotlin.Unit
import kotlin.collections.List
import kotlin.collections.Set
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
  public suspend fun getAccountVerifyCredentials(allowNonfunctional: Boolean? = false): GetAccountVerifyCredentialsResponse

  @Serializable
  public sealed class GetAccountVerifyCredentialsResponse : OperationResponse<CredentialAccount> {
    abstract override val headers: Headers
  }

  @Serializable
  public data class GetAccountVerifyCredentialsResponseSuccess(
    override val body: CredentialAccount,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : GetAccountVerifyCredentialsResponse(),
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
  public data class GetAccountVerifyCredentialsResponseFailure401(
    override val body: Error,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : GetAccountVerifyCredentialsResponse(),
      OperationResponseFailure<Error>

  @Serializable
  public data class GetAccountVerifyCredentialsResponseFailure(
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : GetAccountVerifyCredentialsResponse(),
      OperationResponseFailure<Unit> {
    override val body: Unit
      get() = Unit
  }

  @Serializable
  public data class GetAccountVerifyCredentialsResponseUnknownFailure(
    override val statusCode: Int,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : GetAccountVerifyCredentialsResponse(),
      OperationResponseUnknownFailure
}

public fun AccountsClient(configuration: ClientConfiguration = defaultClientConfiguration): AccountsClient = DefaultAccountsClient(configuration)

public class DefaultAccountsClient(
  private val configuration: ClientConfiguration = defaultClientConfiguration,
) : AccountsClient {
  override suspend fun getAccountVerifyCredentials(allowNonfunctional: Boolean?): AccountsClient.GetAccountVerifyCredentialsResponse {
    try {
      val response = configuration.client.`get`("api/v1/accounts/verify_credentials") {
        url {
          if (allowNonfunctional != null) {
            parameters.append("allow_nonfunctional", allowNonfunctional.toString())
          }
        }
        configuration.authenticate(this, OAUTH2_SECURITY)
      }
      return when (response.status.value) {
        200 -> AccountsClient.GetAccountVerifyCredentialsResponseSuccess(response.body<CredentialAccount>(), response.headers)
        401, 403, 404, 422, 429, 503 -> AccountsClient.GetAccountVerifyCredentialsResponseFailure401(response.body<Error>(), response.headers)
        410 -> AccountsClient.GetAccountVerifyCredentialsResponseFailure(response.headers)
        else -> AccountsClient.GetAccountVerifyCredentialsResponseUnknownFailure(response.status.value, response.headers)
      }
    }
    catch(e: CancellationException) {
      throw e
    }
    catch(e: Exception) {
      configuration.exceptionLogger(e)
      return AccountsClient.GetAccountVerifyCredentialsResponseUnknownFailure(500)
    }
  }

  private companion object {
    private val OAUTH2_SECURITY: List<Set<ClientConfiguration.SecurityScheme>> =
        listOf(setOf(ClientConfiguration.SecurityScheme.OAUTH2))
  }
}
