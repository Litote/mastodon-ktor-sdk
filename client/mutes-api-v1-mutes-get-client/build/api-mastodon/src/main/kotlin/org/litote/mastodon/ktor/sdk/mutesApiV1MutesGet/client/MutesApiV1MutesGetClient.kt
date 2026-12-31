package org.litote.mastodon.ktor.sdk.mutesApiV1MutesGet.client

import io.ktor.client.call.body
import io.ktor.client.request.`get`
import io.ktor.http.Headers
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
import org.litote.mastodon.ktor.sdk.model.MutedAccount
import org.litote.mastodon.ktor.sdk.sharedAccountsapiv1accountsaccountidcollectionsgetBfe3e574.model.ValidationError
import org.litote.mastodon.ktor.sdk.sharedAccountsapiv1accountsaccountidcollectionsgetCfe93a61.model.Error

public interface MutesApiV1MutesGetClient {
  /**
   * View muted accounts
   */
  public suspend fun getMutes(
    limit: Long? = 40,
    maxId: String? = null,
    sinceId: String? = null,
  ): GetMutesResponse

  @Serializable
  public sealed class GetMutesResponse : OperationResponse<List<MutedAccount>> {
    abstract override val headers: Headers
  }

  @Serializable
  public data class GetMutesResponseSuccess(
    override val body: List<MutedAccount>,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : GetMutesResponse(),
      OperationResponseSuccess<List<MutedAccount>> {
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
  public data class GetMutesResponseFailure401(
    override val body: Error,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : GetMutesResponse(),
      OperationResponseFailure<Error>

  @Serializable
  public data class GetMutesResponseFailure410(
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : GetMutesResponse(),
      OperationResponseFailure<Unit> {
    override val body: Unit
      get() = Unit
  }

  @Serializable
  public data class GetMutesResponseFailure(
    override val body: ValidationError,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : GetMutesResponse(),
      OperationResponseFailure<ValidationError>

  @Serializable
  public data class GetMutesResponseUnknownFailure(
    override val statusCode: Int,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : GetMutesResponse(),
      OperationResponseUnknownFailure
}

public fun MutesApiV1MutesGetClient(configuration: ClientConfiguration = defaultClientConfiguration): MutesApiV1MutesGetClient = DefaultMutesApiV1MutesGetClient(configuration)

public class DefaultMutesApiV1MutesGetClient(
  private val configuration: ClientConfiguration = defaultClientConfiguration,
) : MutesApiV1MutesGetClient {
  override suspend fun getMutes(
    limit: Long?,
    maxId: String?,
    sinceId: String?,
  ): MutesApiV1MutesGetClient.GetMutesResponse {
    try {
      val response = configuration.client.`get`("api/v1/mutes") {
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
        configuration.authenticate(this, OAUTH2_SECURITY)
      }
      return when (response.status.value) {
        200 -> MutesApiV1MutesGetClient.GetMutesResponseSuccess(response.body<List<MutedAccount>>(), response.headers)
        401, 404, 429, 503 -> MutesApiV1MutesGetClient.GetMutesResponseFailure401(response.body<Error>(), response.headers)
        410 -> MutesApiV1MutesGetClient.GetMutesResponseFailure410(response.headers)
        422 -> MutesApiV1MutesGetClient.GetMutesResponseFailure(response.body<ValidationError>(), response.headers)
        else -> MutesApiV1MutesGetClient.GetMutesResponseUnknownFailure(response.status.value, response.headers)
      }
    }
    catch(e: CancellationException) {
      throw e
    }
    catch(e: Exception) {
      configuration.exceptionLogger(e)
      return MutesApiV1MutesGetClient.GetMutesResponseUnknownFailure(500)
    }
  }

  private companion object {
    private val OAUTH2_SECURITY: List<Set<ClientConfiguration.SecurityScheme>> =
        listOf(setOf(ClientConfiguration.SecurityScheme.OAUTH2))
  }
}
