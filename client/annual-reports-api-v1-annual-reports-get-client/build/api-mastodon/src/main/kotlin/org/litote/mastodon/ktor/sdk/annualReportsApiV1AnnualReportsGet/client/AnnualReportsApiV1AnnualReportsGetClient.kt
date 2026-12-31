package org.litote.mastodon.ktor.sdk.annualReportsApiV1AnnualReportsGet.client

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
import org.litote.mastodon.ktor.sdk.sharedAnnualreportsapiv1annualreportsget9394bbed.model.WrappedAnnualReports

public interface AnnualReportsApiV1AnnualReportsGetClient {
  /**
   * Get all annual reports
   */
  public suspend fun getAnnualReports(): GetAnnualReportsResponse

  @Serializable
  public sealed class GetAnnualReportsResponse : OperationResponse<WrappedAnnualReports> {
    abstract override val headers: Headers
  }

  @Serializable
  public data class GetAnnualReportsResponseSuccess(
    override val body: WrappedAnnualReports,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : GetAnnualReportsResponse(),
      OperationResponseSuccess<WrappedAnnualReports> {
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
  public data class GetAnnualReportsResponseFailure401(
    override val body: Error,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : GetAnnualReportsResponse(),
      OperationResponseFailure<Error>

  @Serializable
  public data class GetAnnualReportsResponseFailure410(
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : GetAnnualReportsResponse(),
      OperationResponseFailure<Unit> {
    override val body: Unit
      get() = Unit
  }

  @Serializable
  public data class GetAnnualReportsResponseFailure(
    override val body: ValidationError,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : GetAnnualReportsResponse(),
      OperationResponseFailure<ValidationError>

  @Serializable
  public data class GetAnnualReportsResponseUnknownFailure(
    override val statusCode: Int,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : GetAnnualReportsResponse(),
      OperationResponseUnknownFailure
}

public fun AnnualReportsApiV1AnnualReportsGetClient(configuration: ClientConfiguration = defaultClientConfiguration): AnnualReportsApiV1AnnualReportsGetClient = DefaultAnnualReportsApiV1AnnualReportsGetClient(configuration)

public class DefaultAnnualReportsApiV1AnnualReportsGetClient(
  private val configuration: ClientConfiguration = defaultClientConfiguration,
) : AnnualReportsApiV1AnnualReportsGetClient {
  override suspend fun getAnnualReports(): AnnualReportsApiV1AnnualReportsGetClient.GetAnnualReportsResponse {
    try {
      val response = configuration.client.`get`("api/v1/annual_reports") {
        configuration.authenticate(this, OAUTH2_SECURITY)
      }
      return when (response.status.value) {
        200 -> AnnualReportsApiV1AnnualReportsGetClient.GetAnnualReportsResponseSuccess(response.body<WrappedAnnualReports>(), response.headers)
        401, 404, 429, 503 -> AnnualReportsApiV1AnnualReportsGetClient.GetAnnualReportsResponseFailure401(response.body<Error>(), response.headers)
        410 -> AnnualReportsApiV1AnnualReportsGetClient.GetAnnualReportsResponseFailure410(response.headers)
        422 -> AnnualReportsApiV1AnnualReportsGetClient.GetAnnualReportsResponseFailure(response.body<ValidationError>(), response.headers)
        else -> AnnualReportsApiV1AnnualReportsGetClient.GetAnnualReportsResponseUnknownFailure(response.status.value, response.headers)
      }
    }
    catch(e: CancellationException) {
      throw e
    }
    catch(e: Exception) {
      configuration.exceptionLogger(e)
      return AnnualReportsApiV1AnnualReportsGetClient.GetAnnualReportsResponseUnknownFailure(500)
    }
  }

  private companion object {
    private val OAUTH2_SECURITY: List<Set<ClientConfiguration.SecurityScheme>> =
        listOf(setOf(ClientConfiguration.SecurityScheme.OAUTH2))
  }
}
