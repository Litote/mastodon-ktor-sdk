package org.litote.mastodon.ktor.sdk.annualReportsApiV1AnnualReportsYearGeneratePost.client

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

public interface AnnualReportsApiV1AnnualReportsYearGeneratePostClient {
  /**
   * Generate a new annual report {generate}
   */
  public suspend fun postAnnualReportGenerate(year: String): PostAnnualReportGenerateResponse

  @Serializable
  public sealed class PostAnnualReportGenerateResponse : OperationResponse<Unit> {
    abstract override val headers: Headers
  }

  @Serializable
  public data class PostAnnualReportGenerateResponseSuccess(
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : PostAnnualReportGenerateResponse(),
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
  public data class PostAnnualReportGenerateResponseFailure401(
    override val body: Error,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : PostAnnualReportGenerateResponse(),
      OperationResponseFailure<Error>

  @Serializable
  public data class PostAnnualReportGenerateResponseFailure410(
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : PostAnnualReportGenerateResponse(),
      OperationResponseFailure<Unit> {
    override val body: Unit
      get() = Unit
  }

  @Serializable
  public data class PostAnnualReportGenerateResponseFailure(
    override val body: ValidationError,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : PostAnnualReportGenerateResponse(),
      OperationResponseFailure<ValidationError>

  @Serializable
  public data class PostAnnualReportGenerateResponseUnknownFailure(
    override val statusCode: Int,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : PostAnnualReportGenerateResponse(),
      OperationResponseUnknownFailure
}

public fun AnnualReportsApiV1AnnualReportsYearGeneratePostClient(configuration: ClientConfiguration = defaultClientConfiguration): AnnualReportsApiV1AnnualReportsYearGeneratePostClient = DefaultAnnualReportsApiV1AnnualReportsYearGeneratePostClient(configuration)

public class DefaultAnnualReportsApiV1AnnualReportsYearGeneratePostClient(
  private val configuration: ClientConfiguration = defaultClientConfiguration,
) : AnnualReportsApiV1AnnualReportsYearGeneratePostClient {
  override suspend fun postAnnualReportGenerate(year: String): AnnualReportsApiV1AnnualReportsYearGeneratePostClient.PostAnnualReportGenerateResponse {
    try {
      val response = configuration.client.post("api/v1/annual_reports/{year}/generate".replace("/{year}", "/${year.encodeURLPathPart()}")) {
        configuration.authenticate(this, OAUTH2_SECURITY)
      }
      return when (response.status.value) {
        200, 202 -> AnnualReportsApiV1AnnualReportsYearGeneratePostClient.PostAnnualReportGenerateResponseSuccess(response.headers)
        401, 404, 429, 503 -> AnnualReportsApiV1AnnualReportsYearGeneratePostClient.PostAnnualReportGenerateResponseFailure401(response.body<Error>(), response.headers)
        410 -> AnnualReportsApiV1AnnualReportsYearGeneratePostClient.PostAnnualReportGenerateResponseFailure410(response.headers)
        422 -> AnnualReportsApiV1AnnualReportsYearGeneratePostClient.PostAnnualReportGenerateResponseFailure(response.body<ValidationError>(), response.headers)
        else -> AnnualReportsApiV1AnnualReportsYearGeneratePostClient.PostAnnualReportGenerateResponseUnknownFailure(response.status.value, response.headers)
      }
    }
    catch(e: CancellationException) {
      throw e
    }
    catch(e: Exception) {
      configuration.exceptionLogger(e)
      return AnnualReportsApiV1AnnualReportsYearGeneratePostClient.PostAnnualReportGenerateResponseUnknownFailure(500)
    }
  }

  private companion object {
    private val OAUTH2_SECURITY: List<Set<ClientConfiguration.SecurityScheme>> =
        listOf(setOf(ClientConfiguration.SecurityScheme.OAUTH2))
  }
}
