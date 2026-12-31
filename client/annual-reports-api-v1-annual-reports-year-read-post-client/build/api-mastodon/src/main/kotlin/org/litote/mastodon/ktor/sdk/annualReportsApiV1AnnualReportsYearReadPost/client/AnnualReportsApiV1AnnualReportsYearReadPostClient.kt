package org.litote.mastodon.ktor.sdk.annualReportsApiV1AnnualReportsYearReadPost.client

import io.ktor.client.call.body
import io.ktor.client.request.post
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

public interface AnnualReportsApiV1AnnualReportsYearReadPostClient {
  /**
   * Mark an annual report as read
   */
  public suspend fun postAnnualReportRead(year: String): PostAnnualReportReadResponse

  @Serializable
  public sealed class PostAnnualReportReadResponse : OperationResponse<Unit> {
    abstract override val headers: Headers
  }

  @Serializable
  public data class PostAnnualReportReadResponseSuccess(
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : PostAnnualReportReadResponse(),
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
  public data class PostAnnualReportReadResponseFailure401(
    override val body: Error,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : PostAnnualReportReadResponse(),
      OperationResponseFailure<Error>

  @Serializable
  public data class PostAnnualReportReadResponseFailure410(
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : PostAnnualReportReadResponse(),
      OperationResponseFailure<Unit> {
    override val body: Unit
      get() = Unit
  }

  @Serializable
  public data class PostAnnualReportReadResponseFailure(
    override val body: ValidationError,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : PostAnnualReportReadResponse(),
      OperationResponseFailure<ValidationError>

  @Serializable
  public data class PostAnnualReportReadResponseUnknownFailure(
    override val statusCode: Int,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : PostAnnualReportReadResponse(),
      OperationResponseUnknownFailure
}

public fun AnnualReportsApiV1AnnualReportsYearReadPostClient(configuration: ClientConfiguration = defaultClientConfiguration): AnnualReportsApiV1AnnualReportsYearReadPostClient = DefaultAnnualReportsApiV1AnnualReportsYearReadPostClient(configuration)

public class DefaultAnnualReportsApiV1AnnualReportsYearReadPostClient(
  private val configuration: ClientConfiguration = defaultClientConfiguration,
) : AnnualReportsApiV1AnnualReportsYearReadPostClient {
  override suspend fun postAnnualReportRead(year: String): AnnualReportsApiV1AnnualReportsYearReadPostClient.PostAnnualReportReadResponse {
    try {
      val response = configuration.client.post("api/v1/annual_reports/{year}/read".replace("/{year}", "/${year.encodeURLPathPart()}")) {
        configuration.authenticate(this, OAUTH2_SECURITY)
      }
      return when (response.status.value) {
        200 -> AnnualReportsApiV1AnnualReportsYearReadPostClient.PostAnnualReportReadResponseSuccess(response.headers)
        401, 404, 429, 503 -> AnnualReportsApiV1AnnualReportsYearReadPostClient.PostAnnualReportReadResponseFailure401(response.body<Error>(), response.headers)
        410 -> AnnualReportsApiV1AnnualReportsYearReadPostClient.PostAnnualReportReadResponseFailure410(response.headers)
        422 -> AnnualReportsApiV1AnnualReportsYearReadPostClient.PostAnnualReportReadResponseFailure(response.body<ValidationError>(), response.headers)
        else -> AnnualReportsApiV1AnnualReportsYearReadPostClient.PostAnnualReportReadResponseUnknownFailure(response.status.value, response.headers)
      }
    }
    catch(e: CancellationException) {
      throw e
    }
    catch(e: Exception) {
      configuration.exceptionLogger(e)
      return AnnualReportsApiV1AnnualReportsYearReadPostClient.PostAnnualReportReadResponseUnknownFailure(500)
    }
  }

  private companion object {
    private val OAUTH2_SECURITY: List<Set<ClientConfiguration.SecurityScheme>> =
        listOf(setOf(ClientConfiguration.SecurityScheme.OAUTH2))
  }
}
