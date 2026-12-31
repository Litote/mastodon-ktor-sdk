package org.litote.mastodon.ktor.sdk.appsApiV1AppsVerifyCredentialsGet.client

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
import org.litote.mastodon.ktor.sdk.model.Application
import org.litote.mastodon.ktor.sdk.sharedAccountsapiv1accountsaccountidcollectionsgetBfe3e574.model.ValidationError
import org.litote.mastodon.ktor.sdk.sharedAccountsapiv1accountsaccountidcollectionsgetCfe93a61.model.Error

public interface AppsApiV1AppsVerifyCredentialsGetClient {
  /**
   * Verify your app works
   */
  public suspend fun getAppVerifyCredentials(): GetAppVerifyCredentialsResponse

  @Serializable
  public sealed class GetAppVerifyCredentialsResponse : OperationResponse<Application> {
    abstract override val headers: Headers
  }

  @Serializable
  public data class GetAppVerifyCredentialsResponseSuccess(
    override val body: Application,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : GetAppVerifyCredentialsResponse(),
      OperationResponseSuccess<Application> {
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
  public data class GetAppVerifyCredentialsResponseFailure401(
    override val body: Error,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : GetAppVerifyCredentialsResponse(),
      OperationResponseFailure<Error>

  @Serializable
  public data class GetAppVerifyCredentialsResponseFailure410(
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : GetAppVerifyCredentialsResponse(),
      OperationResponseFailure<Unit> {
    override val body: Unit
      get() = Unit
  }

  @Serializable
  public data class GetAppVerifyCredentialsResponseFailure(
    override val body: ValidationError,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : GetAppVerifyCredentialsResponse(),
      OperationResponseFailure<ValidationError>

  @Serializable
  public data class GetAppVerifyCredentialsResponseUnknownFailure(
    override val statusCode: Int,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : GetAppVerifyCredentialsResponse(),
      OperationResponseUnknownFailure
}

public fun AppsApiV1AppsVerifyCredentialsGetClient(configuration: ClientConfiguration = defaultClientConfiguration): AppsApiV1AppsVerifyCredentialsGetClient = DefaultAppsApiV1AppsVerifyCredentialsGetClient(configuration)

public class DefaultAppsApiV1AppsVerifyCredentialsGetClient(
  private val configuration: ClientConfiguration = defaultClientConfiguration,
) : AppsApiV1AppsVerifyCredentialsGetClient {
  override suspend fun getAppVerifyCredentials(): AppsApiV1AppsVerifyCredentialsGetClient.GetAppVerifyCredentialsResponse {
    try {
      val response = configuration.client.`get`("api/v1/apps/verify_credentials") {
        configuration.authenticate(this, OAUTH2_SECURITY)
      }
      return when (response.status.value) {
        200 -> AppsApiV1AppsVerifyCredentialsGetClient.GetAppVerifyCredentialsResponseSuccess(response.body<Application>(), response.headers)
        401, 404, 429, 503 -> AppsApiV1AppsVerifyCredentialsGetClient.GetAppVerifyCredentialsResponseFailure401(response.body<Error>(), response.headers)
        410 -> AppsApiV1AppsVerifyCredentialsGetClient.GetAppVerifyCredentialsResponseFailure410(response.headers)
        422 -> AppsApiV1AppsVerifyCredentialsGetClient.GetAppVerifyCredentialsResponseFailure(response.body<ValidationError>(), response.headers)
        else -> AppsApiV1AppsVerifyCredentialsGetClient.GetAppVerifyCredentialsResponseUnknownFailure(response.status.value, response.headers)
      }
    }
    catch(e: CancellationException) {
      throw e
    }
    catch(e: Exception) {
      configuration.exceptionLogger(e)
      return AppsApiV1AppsVerifyCredentialsGetClient.GetAppVerifyCredentialsResponseUnknownFailure(500)
    }
  }

  private companion object {
    private val OAUTH2_SECURITY: List<Set<ClientConfiguration.SecurityScheme>> =
        listOf(setOf(ClientConfiguration.SecurityScheme.OAUTH2))
  }
}
