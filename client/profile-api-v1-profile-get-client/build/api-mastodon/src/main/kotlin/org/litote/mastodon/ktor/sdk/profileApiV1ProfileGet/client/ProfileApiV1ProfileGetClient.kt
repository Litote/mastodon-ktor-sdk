package org.litote.mastodon.ktor.sdk.profileApiV1ProfileGet.client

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
import org.litote.mastodon.ktor.sdk.sharedProfileapiv1profilegetProfileapiv1profilepatch.model.Profile

public interface ProfileApiV1ProfileGetClient {
  /**
   * Get current user profile
   */
  public suspend fun getProfile(): GetProfileResponse

  @Serializable
  public sealed class GetProfileResponse : OperationResponse<Profile> {
    abstract override val headers: Headers
  }

  @Serializable
  public data class GetProfileResponseSuccess(
    override val body: Profile,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : GetProfileResponse(),
      OperationResponseSuccess<Profile> {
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
  public data class GetProfileResponseFailure401(
    override val body: Error,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : GetProfileResponse(),
      OperationResponseFailure<Error>

  @Serializable
  public data class GetProfileResponseFailure410(
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : GetProfileResponse(),
      OperationResponseFailure<Unit> {
    override val body: Unit
      get() = Unit
  }

  @Serializable
  public data class GetProfileResponseFailure(
    override val body: ValidationError,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : GetProfileResponse(),
      OperationResponseFailure<ValidationError>

  @Serializable
  public data class GetProfileResponseUnknownFailure(
    override val statusCode: Int,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : GetProfileResponse(),
      OperationResponseUnknownFailure
}

public fun ProfileApiV1ProfileGetClient(configuration: ClientConfiguration = defaultClientConfiguration): ProfileApiV1ProfileGetClient = DefaultProfileApiV1ProfileGetClient(configuration)

public class DefaultProfileApiV1ProfileGetClient(
  private val configuration: ClientConfiguration = defaultClientConfiguration,
) : ProfileApiV1ProfileGetClient {
  override suspend fun getProfile(): ProfileApiV1ProfileGetClient.GetProfileResponse {
    try {
      val response = configuration.client.`get`("api/v1/profile") {
        configuration.authenticate(this, OAUTH2_SECURITY)
      }
      return when (response.status.value) {
        200 -> ProfileApiV1ProfileGetClient.GetProfileResponseSuccess(response.body<Profile>(), response.headers)
        401, 404, 429, 503 -> ProfileApiV1ProfileGetClient.GetProfileResponseFailure401(response.body<Error>(), response.headers)
        410 -> ProfileApiV1ProfileGetClient.GetProfileResponseFailure410(response.headers)
        422 -> ProfileApiV1ProfileGetClient.GetProfileResponseFailure(response.body<ValidationError>(), response.headers)
        else -> ProfileApiV1ProfileGetClient.GetProfileResponseUnknownFailure(response.status.value, response.headers)
      }
    }
    catch(e: CancellationException) {
      throw e
    }
    catch(e: Exception) {
      configuration.exceptionLogger(e)
      return ProfileApiV1ProfileGetClient.GetProfileResponseUnknownFailure(500)
    }
  }

  private companion object {
    private val OAUTH2_SECURITY: List<Set<ClientConfiguration.SecurityScheme>> =
        listOf(setOf(ClientConfiguration.SecurityScheme.OAUTH2))
  }
}
