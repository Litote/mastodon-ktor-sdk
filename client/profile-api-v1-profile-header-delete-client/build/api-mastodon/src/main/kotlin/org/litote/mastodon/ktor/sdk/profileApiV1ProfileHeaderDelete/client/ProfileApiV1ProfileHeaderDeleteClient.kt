package org.litote.mastodon.ktor.sdk.profileApiV1ProfileHeaderDelete.client

import io.ktor.client.call.body
import io.ktor.client.request.delete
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
import org.litote.mastodon.ktor.sdk.sharedAccountsapiv1accountsupdatecredentialspatch14e2dc5b.model.CredentialAccount

public interface ProfileApiV1ProfileHeaderDeleteClient {
  /**
   * Delete profile header
   */
  public suspend fun deleteProfileHeader(): DeleteProfileHeaderResponse

  @Serializable
  public sealed class DeleteProfileHeaderResponse : OperationResponse<CredentialAccount> {
    abstract override val headers: Headers
  }

  @Serializable
  public data class DeleteProfileHeaderResponseSuccess(
    override val body: CredentialAccount,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : DeleteProfileHeaderResponse(),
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
  public data class DeleteProfileHeaderResponseFailure401(
    override val body: Error,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : DeleteProfileHeaderResponse(),
      OperationResponseFailure<Error>

  @Serializable
  public data class DeleteProfileHeaderResponseFailure410(
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : DeleteProfileHeaderResponse(),
      OperationResponseFailure<Unit> {
    override val body: Unit
      get() = Unit
  }

  @Serializable
  public data class DeleteProfileHeaderResponseFailure(
    override val body: ValidationError,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : DeleteProfileHeaderResponse(),
      OperationResponseFailure<ValidationError>

  @Serializable
  public data class DeleteProfileHeaderResponseUnknownFailure(
    override val statusCode: Int,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : DeleteProfileHeaderResponse(),
      OperationResponseUnknownFailure
}

public fun ProfileApiV1ProfileHeaderDeleteClient(configuration: ClientConfiguration = defaultClientConfiguration): ProfileApiV1ProfileHeaderDeleteClient = DefaultProfileApiV1ProfileHeaderDeleteClient(configuration)

public class DefaultProfileApiV1ProfileHeaderDeleteClient(
  private val configuration: ClientConfiguration = defaultClientConfiguration,
) : ProfileApiV1ProfileHeaderDeleteClient {
  override suspend fun deleteProfileHeader(): ProfileApiV1ProfileHeaderDeleteClient.DeleteProfileHeaderResponse {
    try {
      val response = configuration.client.delete("api/v1/profile/header") {
        configuration.authenticate(this, OAUTH2_SECURITY)
      }
      return when (response.status.value) {
        200 -> ProfileApiV1ProfileHeaderDeleteClient.DeleteProfileHeaderResponseSuccess(response.body<CredentialAccount>(), response.headers)
        401, 404, 429, 503 -> ProfileApiV1ProfileHeaderDeleteClient.DeleteProfileHeaderResponseFailure401(response.body<Error>(), response.headers)
        410 -> ProfileApiV1ProfileHeaderDeleteClient.DeleteProfileHeaderResponseFailure410(response.headers)
        422 -> ProfileApiV1ProfileHeaderDeleteClient.DeleteProfileHeaderResponseFailure(response.body<ValidationError>(), response.headers)
        else -> ProfileApiV1ProfileHeaderDeleteClient.DeleteProfileHeaderResponseUnknownFailure(response.status.value, response.headers)
      }
    }
    catch(e: CancellationException) {
      throw e
    }
    catch(e: Exception) {
      configuration.exceptionLogger(e)
      return ProfileApiV1ProfileHeaderDeleteClient.DeleteProfileHeaderResponseUnknownFailure(500)
    }
  }

  private companion object {
    private val OAUTH2_SECURITY: List<Set<ClientConfiguration.SecurityScheme>> =
        listOf(setOf(ClientConfiguration.SecurityScheme.OAUTH2))
  }
}
