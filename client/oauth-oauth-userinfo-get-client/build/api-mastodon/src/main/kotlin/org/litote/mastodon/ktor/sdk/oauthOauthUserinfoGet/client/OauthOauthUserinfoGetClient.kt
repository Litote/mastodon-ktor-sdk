package org.litote.mastodon.ktor.sdk.oauthOauthUserinfoGet.client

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
import org.litote.mastodon.ktor.sdk.sharedAccountsapiv1accountsaccountidcollectionsgetBfe3e574.model.ValidationError
import org.litote.mastodon.ktor.sdk.sharedAccountsapiv1accountsaccountidcollectionsgetCfe93a61.model.Error

public interface OauthOauthUserinfoGetClient {
  /**
   * Retrieve user information
   */
  public suspend fun getOauthUserinfo(): GetOauthUserinfoResponse

  @Serializable
  public sealed class GetOauthUserinfoResponse : OperationResponse<Unit> {
    abstract override val headers: Headers
  }

  @Serializable
  public data class GetOauthUserinfoResponseSuccess(
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : GetOauthUserinfoResponse(),
      OperationResponseSuccess<Unit> {
    override val body: Unit
      get() = Unit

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
  public data class GetOauthUserinfoResponseFailure401(
    override val body: Error,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : GetOauthUserinfoResponse(),
      OperationResponseFailure<Error>

  @Serializable
  public data class GetOauthUserinfoResponseFailure410(
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : GetOauthUserinfoResponse(),
      OperationResponseFailure<Unit> {
    override val body: Unit
      get() = Unit
  }

  @Serializable
  public data class GetOauthUserinfoResponseFailure(
    override val body: ValidationError,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : GetOauthUserinfoResponse(),
      OperationResponseFailure<ValidationError>

  @Serializable
  public data class GetOauthUserinfoResponseUnknownFailure(
    override val statusCode: Int,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : GetOauthUserinfoResponse(),
      OperationResponseUnknownFailure
}

public fun OauthOauthUserinfoGetClient(configuration: ClientConfiguration = defaultClientConfiguration): OauthOauthUserinfoGetClient = DefaultOauthOauthUserinfoGetClient(configuration)

public class DefaultOauthOauthUserinfoGetClient(
  private val configuration: ClientConfiguration = defaultClientConfiguration,
) : OauthOauthUserinfoGetClient {
  override suspend fun getOauthUserinfo(): OauthOauthUserinfoGetClient.GetOauthUserinfoResponse {
    try {
      val response = configuration.client.`get`("oauth/userinfo") {
        configuration.authenticate(this, OAUTH2_SECURITY)
      }
      return when (response.status.value) {
        200 -> OauthOauthUserinfoGetClient.GetOauthUserinfoResponseSuccess(response.headers)
        401, 403, 404, 429, 503 -> OauthOauthUserinfoGetClient.GetOauthUserinfoResponseFailure401(response.body<Error>(), response.headers)
        410 -> OauthOauthUserinfoGetClient.GetOauthUserinfoResponseFailure410(response.headers)
        422 -> OauthOauthUserinfoGetClient.GetOauthUserinfoResponseFailure(response.body<ValidationError>(), response.headers)
        else -> OauthOauthUserinfoGetClient.GetOauthUserinfoResponseUnknownFailure(response.status.value, response.headers)
      }
    }
    catch(e: CancellationException) {
      throw e
    }
    catch(e: Exception) {
      configuration.exceptionLogger(e)
      return OauthOauthUserinfoGetClient.GetOauthUserinfoResponseUnknownFailure(500)
    }
  }

  private companion object {
    private val OAUTH2_SECURITY: List<Set<ClientConfiguration.SecurityScheme>> =
        listOf(setOf(ClientConfiguration.SecurityScheme.OAUTH2))
  }
}
