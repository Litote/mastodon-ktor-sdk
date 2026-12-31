package org.litote.mastodon.ktor.sdk.annualReportsApiV1AnnualReportsYearStateGet.client

import io.ktor.client.call.body
import io.ktor.client.request.`get`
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

public interface AnnualReportsApiV1AnnualReportsYearStateGetClient {
  /**
   * Get the state of an annual report
   */
  public suspend fun getAnnualReportState(year: String): GetAnnualReportStateResponse

  @Serializable
  public sealed class GetAnnualReportStateResponse : OperationResponse<Unit> {
    abstract override val headers: Headers
  }

  @Serializable
  public data class GetAnnualReportStateResponseSuccess(
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : GetAnnualReportStateResponse(),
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
  public data class GetAnnualReportStateResponseFailure401(
    override val body: Error,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : GetAnnualReportStateResponse(),
      OperationResponseFailure<Error>

  @Serializable
  public data class GetAnnualReportStateResponseFailure410(
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : GetAnnualReportStateResponse(),
      OperationResponseFailure<Unit> {
    override val body: Unit
      get() = Unit
  }

  @Serializable
  public data class GetAnnualReportStateResponseFailure(
    override val body: ValidationError,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : GetAnnualReportStateResponse(),
      OperationResponseFailure<ValidationError>

  @Serializable
  public data class GetAnnualReportStateResponseUnknownFailure(
    override val statusCode: Int,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : GetAnnualReportStateResponse(),
      OperationResponseUnknownFailure
}

public fun AnnualReportsApiV1AnnualReportsYearStateGetClient(configuration: ClientConfiguration = defaultClientConfiguration): AnnualReportsApiV1AnnualReportsYearStateGetClient = DefaultAnnualReportsApiV1AnnualReportsYearStateGetClient(configuration)

public class DefaultAnnualReportsApiV1AnnualReportsYearStateGetClient(
  private val configuration: ClientConfiguration = defaultClientConfiguration,
) : AnnualReportsApiV1AnnualReportsYearStateGetClient {
  override suspend fun getAnnualReportState(year: String): AnnualReportsApiV1AnnualReportsYearStateGetClient.GetAnnualReportStateResponse {
    try {
      val response = configuration.client.`get`("api/v1/annual_reports/{year}/state".replace("/{year}", "/${year.encodeURLPathPart()}")) {
        configuration.authenticate(this, OAUTH2_SECURITY)
      }
      return when (response.status.value) {
        200 -> AnnualReportsApiV1AnnualReportsYearStateGetClient.GetAnnualReportStateResponseSuccess(response.headers)
        401, 404, 429, 503 -> AnnualReportsApiV1AnnualReportsYearStateGetClient.GetAnnualReportStateResponseFailure401(response.body<Error>(), response.headers)
        410 -> AnnualReportsApiV1AnnualReportsYearStateGetClient.GetAnnualReportStateResponseFailure410(response.headers)
        422 -> AnnualReportsApiV1AnnualReportsYearStateGetClient.GetAnnualReportStateResponseFailure(response.body<ValidationError>(), response.headers)
        else -> AnnualReportsApiV1AnnualReportsYearStateGetClient.GetAnnualReportStateResponseUnknownFailure(response.status.value, response.headers)
      }
    }
    catch(e: CancellationException) {
      throw e
    }
    catch(e: Exception) {
      configuration.exceptionLogger(e)
      return AnnualReportsApiV1AnnualReportsYearStateGetClient.GetAnnualReportStateResponseUnknownFailure(500)
    }
  }

  private companion object {
    private val OAUTH2_SECURITY: List<Set<ClientConfiguration.SecurityScheme>> =
        listOf(setOf(ClientConfiguration.SecurityScheme.OAUTH2))
  }
}
