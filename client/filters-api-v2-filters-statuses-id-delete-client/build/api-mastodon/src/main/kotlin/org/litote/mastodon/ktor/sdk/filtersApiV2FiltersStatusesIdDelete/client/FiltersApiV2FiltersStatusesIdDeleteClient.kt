package org.litote.mastodon.ktor.sdk.filtersApiV2FiltersStatusesIdDelete.client

import io.ktor.client.call.body
import io.ktor.client.request.delete
import io.ktor.http.Headers
import io.ktor.http.encodeURLPathPart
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
import org.litote.mastodon.ktor.sdk.sharedAccountsapiv1accountsidstatusesget9c155c84.model.FilterStatus

public interface FiltersApiV2FiltersStatusesIdDeleteClient {
  /**
   * Remove a status from a filter group
   */
  public suspend fun deleteFilterStatusV2(id: String): DeleteFilterStatusV2Response

  @Serializable
  public sealed class DeleteFilterStatusV2Response : OperationResponse<FilterStatus> {
    abstract override val headers: Headers
  }

  @Serializable
  public data class DeleteFilterStatusV2ResponseSuccess(
    override val body: FilterStatus,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : DeleteFilterStatusV2Response(),
      OperationResponseSuccess<FilterStatus> {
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
  public data class DeleteFilterStatusV2ResponseFailure401(
    override val body: Error,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : DeleteFilterStatusV2Response(),
      OperationResponseFailure<Error>

  @Serializable
  public data class DeleteFilterStatusV2ResponseFailure410(
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : DeleteFilterStatusV2Response(),
      OperationResponseFailure<Unit> {
    override val body: Unit
      get() = Unit
  }

  @Serializable
  public data class DeleteFilterStatusV2ResponseFailure(
    override val body: ValidationError,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : DeleteFilterStatusV2Response(),
      OperationResponseFailure<ValidationError>

  @Serializable
  public data class DeleteFilterStatusV2ResponseUnknownFailure(
    override val statusCode: Int,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : DeleteFilterStatusV2Response(),
      OperationResponseUnknownFailure
}

public fun FiltersApiV2FiltersStatusesIdDeleteClient(configuration: ClientConfiguration = defaultClientConfiguration): FiltersApiV2FiltersStatusesIdDeleteClient = DefaultFiltersApiV2FiltersStatusesIdDeleteClient(configuration)

public class DefaultFiltersApiV2FiltersStatusesIdDeleteClient(
  private val configuration: ClientConfiguration = defaultClientConfiguration,
) : FiltersApiV2FiltersStatusesIdDeleteClient {
  override suspend fun deleteFilterStatusV2(id: String): FiltersApiV2FiltersStatusesIdDeleteClient.DeleteFilterStatusV2Response {
    try {
      val response = configuration.client.delete("api/v2/filters/statuses/{id}".replace("/{id}", "/${id.encodeURLPathPart()}")) {
        configuration.authenticate(this, OAUTH2_SECURITY)
      }
      return when (response.status.value) {
        200 -> FiltersApiV2FiltersStatusesIdDeleteClient.DeleteFilterStatusV2ResponseSuccess(response.body<FilterStatus>(), response.headers)
        401, 404, 429, 503 -> FiltersApiV2FiltersStatusesIdDeleteClient.DeleteFilterStatusV2ResponseFailure401(response.body<Error>(), response.headers)
        410 -> FiltersApiV2FiltersStatusesIdDeleteClient.DeleteFilterStatusV2ResponseFailure410(response.headers)
        422 -> FiltersApiV2FiltersStatusesIdDeleteClient.DeleteFilterStatusV2ResponseFailure(response.body<ValidationError>(), response.headers)
        else -> FiltersApiV2FiltersStatusesIdDeleteClient.DeleteFilterStatusV2ResponseUnknownFailure(response.status.value, response.headers)
      }
    }
    catch(e: CancellationException) {
      throw e
    }
    catch(e: Exception) {
      configuration.exceptionLogger(e)
      return FiltersApiV2FiltersStatusesIdDeleteClient.DeleteFilterStatusV2ResponseUnknownFailure(500)
    }
  }

  private companion object {
    private val OAUTH2_SECURITY: List<Set<ClientConfiguration.SecurityScheme>> =
        listOf(setOf(ClientConfiguration.SecurityScheme.OAUTH2))
  }
}
