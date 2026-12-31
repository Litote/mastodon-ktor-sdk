package org.litote.mastodon.ktor.sdk.conversationsApiV1ConversationsIdReadPost.client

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
import org.litote.mastodon.ktor.sdk.sharedConversationsapiv1conversationsget8e9e61a3.model.Conversation

public interface ConversationsApiV1ConversationsIdReadPostClient {
  /**
   * Mark a conversation as read
   */
  public suspend fun postConversationRead(id: String): PostConversationReadResponse

  @Serializable
  public sealed class PostConversationReadResponse : OperationResponse<Conversation> {
    abstract override val headers: Headers
  }

  @Serializable
  public data class PostConversationReadResponseSuccess(
    override val body: Conversation,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : PostConversationReadResponse(),
      OperationResponseSuccess<Conversation> {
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
  public data class PostConversationReadResponseFailure401(
    override val body: Error,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : PostConversationReadResponse(),
      OperationResponseFailure<Error>

  @Serializable
  public data class PostConversationReadResponseFailure410(
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : PostConversationReadResponse(),
      OperationResponseFailure<Unit> {
    override val body: Unit
      get() = Unit
  }

  @Serializable
  public data class PostConversationReadResponseFailure(
    override val body: ValidationError,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : PostConversationReadResponse(),
      OperationResponseFailure<ValidationError>

  @Serializable
  public data class PostConversationReadResponseUnknownFailure(
    override val statusCode: Int,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : PostConversationReadResponse(),
      OperationResponseUnknownFailure
}

public fun ConversationsApiV1ConversationsIdReadPostClient(configuration: ClientConfiguration = defaultClientConfiguration): ConversationsApiV1ConversationsIdReadPostClient = DefaultConversationsApiV1ConversationsIdReadPostClient(configuration)

public class DefaultConversationsApiV1ConversationsIdReadPostClient(
  private val configuration: ClientConfiguration = defaultClientConfiguration,
) : ConversationsApiV1ConversationsIdReadPostClient {
  override suspend fun postConversationRead(id: String): ConversationsApiV1ConversationsIdReadPostClient.PostConversationReadResponse {
    try {
      val response = configuration.client.post("api/v1/conversations/{id}/read".replace("/{id}", "/${id.encodeURLPathPart()}")) {
        configuration.authenticate(this, OAUTH2_SECURITY)
      }
      return when (response.status.value) {
        200 -> ConversationsApiV1ConversationsIdReadPostClient.PostConversationReadResponseSuccess(response.body<Conversation>(), response.headers)
        401, 404, 429, 503 -> ConversationsApiV1ConversationsIdReadPostClient.PostConversationReadResponseFailure401(response.body<Error>(), response.headers)
        410 -> ConversationsApiV1ConversationsIdReadPostClient.PostConversationReadResponseFailure410(response.headers)
        422 -> ConversationsApiV1ConversationsIdReadPostClient.PostConversationReadResponseFailure(response.body<ValidationError>(), response.headers)
        else -> ConversationsApiV1ConversationsIdReadPostClient.PostConversationReadResponseUnknownFailure(response.status.value, response.headers)
      }
    }
    catch(e: CancellationException) {
      throw e
    }
    catch(e: Exception) {
      configuration.exceptionLogger(e)
      return ConversationsApiV1ConversationsIdReadPostClient.PostConversationReadResponseUnknownFailure(500)
    }
  }

  private companion object {
    private val OAUTH2_SECURITY: List<Set<ClientConfiguration.SecurityScheme>> =
        listOf(setOf(ClientConfiguration.SecurityScheme.OAUTH2))
  }
}
