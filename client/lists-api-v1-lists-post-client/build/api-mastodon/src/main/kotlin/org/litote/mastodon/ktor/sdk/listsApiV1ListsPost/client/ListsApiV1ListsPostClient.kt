package org.litote.mastodon.ktor.sdk.listsApiV1ListsPost.client

import io.ktor.client.call.body
import io.ktor.client.request.post
import io.ktor.client.request.setBody
import io.ktor.http.ContentType
import io.ktor.http.Headers
import io.ktor.http.contentType
import kotlin.Boolean
import kotlin.Int
import kotlin.String
import kotlin.Unit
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
import org.litote.mastodon.ktor.sdk.sharedAccountsapiv1accountsaccountidcollectionsgetCfe93a61.model.Error
import org.litote.mastodon.ktor.sdk.sharedAccountsapiv1accountsidlistsgetDaf64318.model.ListRepliesPolicyEnum
import kotlin.collections.List as CollectionsList
import org.litote.mastodon.ktor.sdk.sharedAccountsapiv1accountsidlistsgetDaf64318.model.List as ModelList

public interface ListsApiV1ListsPostClient {
  /**
   * Create a list
   */
  public suspend fun createList(request: CreateListRequest): CreateListResponse

  @Serializable
  public data class CreateListRequest(
    public val exclusive: Boolean? = null,
    @SerialName("replies_policy")
    public val repliesPolicy: ListRepliesPolicyEnum? = null,
    public val title: String,
  )

  @Serializable
  public sealed class CreateListResponse : OperationResponse<ModelList> {
    abstract override val headers: Headers
  }

  @Serializable
  public data class CreateListResponseSuccess(
    override val body: ModelList,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : CreateListResponse(),
      OperationResponseSuccess<ModelList> {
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
  public data class CreateListResponseFailure401(
    override val body: Error,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : CreateListResponse(),
      OperationResponseFailure<Error>

  @Serializable
  public data class CreateListResponseFailure(
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : CreateListResponse(),
      OperationResponseFailure<Unit> {
    override val body: Unit
      get() = Unit
  }

  @Serializable
  public data class CreateListResponseUnknownFailure(
    override val statusCode: Int,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : CreateListResponse(),
      OperationResponseUnknownFailure
}

public fun ListsApiV1ListsPostClient(configuration: ClientConfiguration = defaultClientConfiguration): ListsApiV1ListsPostClient = DefaultListsApiV1ListsPostClient(configuration)

public class DefaultListsApiV1ListsPostClient(
  private val configuration: ClientConfiguration = defaultClientConfiguration,
) : ListsApiV1ListsPostClient {
  override suspend fun createList(request: ListsApiV1ListsPostClient.CreateListRequest): ListsApiV1ListsPostClient.CreateListResponse {
    try {
      val response = configuration.client.post("api/v1/lists") {
        configuration.authenticate(this, OAUTH2_SECURITY)
        setBody(request)
        contentType(ContentType.Application.Json)
      }
      return when (response.status.value) {
        200 -> ListsApiV1ListsPostClient.CreateListResponseSuccess(response.body<ModelList>(), response.headers)
        401, 404, 422, 429, 503 -> ListsApiV1ListsPostClient.CreateListResponseFailure401(response.body<Error>(), response.headers)
        410 -> ListsApiV1ListsPostClient.CreateListResponseFailure(response.headers)
        else -> ListsApiV1ListsPostClient.CreateListResponseUnknownFailure(response.status.value, response.headers)
      }
    }
    catch(e: CancellationException) {
      throw e
    }
    catch(e: Exception) {
      configuration.exceptionLogger(e)
      return ListsApiV1ListsPostClient.CreateListResponseUnknownFailure(500)
    }
  }

  private companion object {
    private val OAUTH2_SECURITY: CollectionsList<Set<ClientConfiguration.SecurityScheme>> =
        listOf(setOf(ClientConfiguration.SecurityScheme.OAUTH2))
  }
}
