package org.litote.mastodon.ktor.sdk.oauthOauthAuthorizeGet.client

import io.ktor.client.call.body
import io.ktor.client.request.`get`
import io.ktor.http.Headers
import kotlin.Boolean
import kotlin.Int
import kotlin.String
import kotlin.Unit
import kotlin.coroutines.cancellation.CancellationException
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.Transient
import kotlinx.serialization.builtins.serializer
import org.litote.mastodon.ktor.sdk.client.ClientConfiguration
import org.litote.mastodon.ktor.sdk.client.ClientConfiguration.Companion.defaultClientConfiguration
import org.litote.mastodon.ktor.sdk.client.OperationResponse
import org.litote.mastodon.ktor.sdk.client.OperationResponseFailure
import org.litote.mastodon.ktor.sdk.client.OperationResponseSuccess
import org.litote.mastodon.ktor.sdk.client.OperationResponseUnknownFailure
import org.litote.mastodon.ktor.sdk.sharedAccountsapiv1accountsaccountidcollectionsget3725d373.model.Error
import org.litote.mastodon.ktor.sdk.sharedAccountsapiv1accountsaccountidcollectionsgetE187bee5.model.ValidationError

public interface OauthOauthAuthorizeGetClient {
  /**
   * Authorize a user
   */
  public suspend fun getOauthAuthorize(
    clientId: String,
    redirectUri: String,
    responseType: String,
    codeChallenge: String? = null,
    codeChallengeMethod: String? = null,
    forceLogin: Boolean? = null,
    inviteCode: String? = null,
    lang: String? = null,
    prompt: Prompt? = null,
    scope: String? = "read",
    state: String? = null,
  ): GetOauthAuthorizeResponse

  @Serializable
  public enum class Prompt {
    @SerialName("create")
    CREATE,
    @SerialName("login")
    LOGIN,
    ;

    public fun serialName(): String = Prompt.serializer().descriptor.getElementName(this.ordinal)
  }

  @Serializable
  public sealed class GetOauthAuthorizeResponse : OperationResponse<Unit> {
    abstract override val headers: Headers
  }

  @Serializable
  public data class GetOauthAuthorizeResponseSuccess(
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : GetOauthAuthorizeResponse(),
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
  public data class GetOauthAuthorizeResponseFailure400(
    override val body: Error,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : GetOauthAuthorizeResponse(),
      OperationResponseFailure<Error>

  @Serializable
  public data class GetOauthAuthorizeResponseFailure410(
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : GetOauthAuthorizeResponse(),
      OperationResponseFailure<Unit> {
    override val body: Unit
      get() = Unit
  }

  @Serializable
  public data class GetOauthAuthorizeResponseFailure(
    override val body: ValidationError,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : GetOauthAuthorizeResponse(),
      OperationResponseFailure<ValidationError>

  @Serializable
  public data class GetOauthAuthorizeResponseUnknownFailure(
    override val statusCode: Int,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : GetOauthAuthorizeResponse(),
      OperationResponseUnknownFailure
}

public fun OauthOauthAuthorizeGetClient(configuration: ClientConfiguration = defaultClientConfiguration): OauthOauthAuthorizeGetClient = DefaultOauthOauthAuthorizeGetClient(configuration)

public class DefaultOauthOauthAuthorizeGetClient(
  private val configuration: ClientConfiguration = defaultClientConfiguration,
) : OauthOauthAuthorizeGetClient {
  override suspend fun getOauthAuthorize(
    clientId: String,
    redirectUri: String,
    responseType: String,
    codeChallenge: String?,
    codeChallengeMethod: String?,
    forceLogin: Boolean?,
    inviteCode: String?,
    lang: String?,
    prompt: OauthOauthAuthorizeGetClient.Prompt?,
    scope: String?,
    state: String?,
  ): OauthOauthAuthorizeGetClient.GetOauthAuthorizeResponse {
    try {
      val response = configuration.client.`get`("oauth/authorize") {
        url {
          parameters.append("client_id", clientId)
          parameters.append("redirect_uri", redirectUri)
          parameters.append("response_type", responseType)
          if (codeChallenge != null) {
            parameters.append("code_challenge", codeChallenge)
          }
          if (codeChallengeMethod != null) {
            parameters.append("code_challenge_method", codeChallengeMethod)
          }
          if (forceLogin != null) {
            parameters.append("force_login", forceLogin.toString())
          }
          if (inviteCode != null) {
            parameters.append("invite_code", inviteCode)
          }
          if (lang != null) {
            parameters.append("lang", lang)
          }
          if (prompt != null) {
            parameters.append("prompt", prompt.serialName())
          }
          if (scope != null) {
            parameters.append("scope", scope)
          }
          if (state != null) {
            parameters.append("state", state)
          }
        }
      }
      return when (response.status.value) {
        200 -> OauthOauthAuthorizeGetClient.GetOauthAuthorizeResponseSuccess(response.headers)
        400, 401, 404, 429, 503 -> OauthOauthAuthorizeGetClient.GetOauthAuthorizeResponseFailure400(response.body<Error>(), response.headers)
        410 -> OauthOauthAuthorizeGetClient.GetOauthAuthorizeResponseFailure410(response.headers)
        422 -> OauthOauthAuthorizeGetClient.GetOauthAuthorizeResponseFailure(response.body<ValidationError>(), response.headers)
        else -> OauthOauthAuthorizeGetClient.GetOauthAuthorizeResponseUnknownFailure(response.status.value, response.headers)
      }
    }
    catch(e: CancellationException) {
      throw e
    }
    catch(e: Exception) {
      configuration.exceptionLogger(e)
      return OauthOauthAuthorizeGetClient.GetOauthAuthorizeResponseUnknownFailure(500)
    }
  }
}
