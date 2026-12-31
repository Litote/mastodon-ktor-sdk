package org.litote.mastodon.ktor.sdk.suggestionsApiV1SuggestionsAccountIdDelete.client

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

public interface SuggestionsApiV1SuggestionsAccountIdDeleteClient {
  /**
   * Remove a suggestion
   */
  public suspend fun deleteSuggestion(accountId: String): DeleteSuggestionResponse

  @Serializable
  public sealed class DeleteSuggestionResponse : OperationResponse<Unit> {
    abstract override val headers: Headers
  }

  @Serializable
  public data class DeleteSuggestionResponseSuccess(
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : DeleteSuggestionResponse(),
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
  public data class DeleteSuggestionResponseFailure401(
    override val body: Error,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : DeleteSuggestionResponse(),
      OperationResponseFailure<Error>

  @Serializable
  public data class DeleteSuggestionResponseFailure410(
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : DeleteSuggestionResponse(),
      OperationResponseFailure<Unit> {
    override val body: Unit
      get() = Unit
  }

  @Serializable
  public data class DeleteSuggestionResponseFailure(
    override val body: ValidationError,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : DeleteSuggestionResponse(),
      OperationResponseFailure<ValidationError>

  @Serializable
  public data class DeleteSuggestionResponseUnknownFailure(
    override val statusCode: Int,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : DeleteSuggestionResponse(),
      OperationResponseUnknownFailure
}

public fun SuggestionsApiV1SuggestionsAccountIdDeleteClient(configuration: ClientConfiguration = defaultClientConfiguration): SuggestionsApiV1SuggestionsAccountIdDeleteClient = DefaultSuggestionsApiV1SuggestionsAccountIdDeleteClient(configuration)

public class DefaultSuggestionsApiV1SuggestionsAccountIdDeleteClient(
  private val configuration: ClientConfiguration = defaultClientConfiguration,
) : SuggestionsApiV1SuggestionsAccountIdDeleteClient {
  override suspend fun deleteSuggestion(accountId: String): SuggestionsApiV1SuggestionsAccountIdDeleteClient.DeleteSuggestionResponse {
    try {
      val response = configuration.client.delete("api/v1/suggestions/{account_id}".replace("/{account_id}", "/${accountId.encodeURLPathPart()}")) {
        configuration.authenticate(this, OAUTH2_SECURITY)
      }
      return when (response.status.value) {
        200 -> SuggestionsApiV1SuggestionsAccountIdDeleteClient.DeleteSuggestionResponseSuccess(response.headers)
        401, 404, 429, 503 -> SuggestionsApiV1SuggestionsAccountIdDeleteClient.DeleteSuggestionResponseFailure401(response.body<Error>(), response.headers)
        410 -> SuggestionsApiV1SuggestionsAccountIdDeleteClient.DeleteSuggestionResponseFailure410(response.headers)
        422 -> SuggestionsApiV1SuggestionsAccountIdDeleteClient.DeleteSuggestionResponseFailure(response.body<ValidationError>(), response.headers)
        else -> SuggestionsApiV1SuggestionsAccountIdDeleteClient.DeleteSuggestionResponseUnknownFailure(response.status.value, response.headers)
      }
    }
    catch(e: CancellationException) {
      throw e
    }
    catch(e: Exception) {
      configuration.exceptionLogger(e)
      return SuggestionsApiV1SuggestionsAccountIdDeleteClient.DeleteSuggestionResponseUnknownFailure(500)
    }
  }

  private companion object {
    private val OAUTH2_SECURITY: List<Set<ClientConfiguration.SecurityScheme>> =
        listOf(setOf(ClientConfiguration.SecurityScheme.OAUTH2))
  }
}
