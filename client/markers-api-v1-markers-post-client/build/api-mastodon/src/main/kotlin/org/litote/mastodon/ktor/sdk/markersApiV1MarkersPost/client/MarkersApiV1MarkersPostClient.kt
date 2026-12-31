package org.litote.mastodon.ktor.sdk.markersApiV1MarkersPost.client

import io.ktor.client.call.body
import io.ktor.client.request.post
import io.ktor.client.request.setBody
import io.ktor.http.ContentType
import io.ktor.http.Headers
import io.ktor.http.contentType
import kotlin.Int
import kotlin.String
import kotlin.Unit
import kotlin.collections.List
import kotlin.collections.Map
import kotlin.collections.Set
import kotlin.coroutines.cancellation.CancellationException
import kotlinx.serialization.SerialName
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
import org.litote.mastodon.ktor.sdk.sharedMarkersapiv1markersgetMarkersapiv1markerspost.model.Marker

public interface MarkersApiV1MarkersPostClient {
  /**
   * Save your position in a timeline
   */
  public suspend fun createMarker(request: CreateMarkerRequest? = null): CreateMarkerResponse

  @Serializable
  public data class CreateMarkerRequest(
    public val home: Home? = null,
    public val notifications: Notifications? = null,
  ) {
    @Serializable
    public data class Home(
      @SerialName("last_read_id")
      public val lastReadId: String? = null,
    )

    @Serializable
    public data class Notifications(
      @SerialName("last_read_id")
      public val lastReadId: String? = null,
    )
  }

  @Serializable
  public sealed class CreateMarkerResponse : OperationResponse<Map<String, Marker>> {
    abstract override val headers: Headers
  }

  @Serializable
  public data class CreateMarkerResponseSuccess(
    override val body: Map<String, Marker>,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : CreateMarkerResponse(),
      OperationResponseSuccess<Map<String, Marker>> {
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
  public data class CreateMarkerResponseFailure401(
    override val body: Error,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : CreateMarkerResponse(),
      OperationResponseFailure<Error>

  @Serializable
  public data class CreateMarkerResponseFailure410(
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : CreateMarkerResponse(),
      OperationResponseFailure<Unit> {
    override val body: Unit
      get() = Unit
  }

  @Serializable
  public data class CreateMarkerResponseFailure(
    override val body: ValidationError,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : CreateMarkerResponse(),
      OperationResponseFailure<ValidationError>

  @Serializable
  public data class CreateMarkerResponseUnknownFailure(
    override val statusCode: Int,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : CreateMarkerResponse(),
      OperationResponseUnknownFailure
}

public fun MarkersApiV1MarkersPostClient(configuration: ClientConfiguration = defaultClientConfiguration): MarkersApiV1MarkersPostClient = DefaultMarkersApiV1MarkersPostClient(configuration)

public class DefaultMarkersApiV1MarkersPostClient(
  private val configuration: ClientConfiguration = defaultClientConfiguration,
) : MarkersApiV1MarkersPostClient {
  override suspend fun createMarker(request: MarkersApiV1MarkersPostClient.CreateMarkerRequest?): MarkersApiV1MarkersPostClient.CreateMarkerResponse {
    try {
      val response = configuration.client.post("api/v1/markers") {
        configuration.authenticate(this, OAUTH2_SECURITY)
        if (request != null) {
          setBody(request)
          contentType(ContentType.Application.Json)
        }
      }
      return when (response.status.value) {
        200 -> MarkersApiV1MarkersPostClient.CreateMarkerResponseSuccess(response.body<Map<String, Marker>>(), response.headers)
        401, 404, 429, 503 -> MarkersApiV1MarkersPostClient.CreateMarkerResponseFailure401(response.body<Error>(), response.headers)
        410 -> MarkersApiV1MarkersPostClient.CreateMarkerResponseFailure410(response.headers)
        422 -> MarkersApiV1MarkersPostClient.CreateMarkerResponseFailure(response.body<ValidationError>(), response.headers)
        else -> MarkersApiV1MarkersPostClient.CreateMarkerResponseUnknownFailure(response.status.value, response.headers)
      }
    }
    catch(e: CancellationException) {
      throw e
    }
    catch(e: Exception) {
      configuration.exceptionLogger(e)
      return MarkersApiV1MarkersPostClient.CreateMarkerResponseUnknownFailure(500)
    }
  }

  private companion object {
    private val OAUTH2_SECURITY: List<Set<ClientConfiguration.SecurityScheme>> =
        listOf(setOf(ClientConfiguration.SecurityScheme.OAUTH2))
  }
}
