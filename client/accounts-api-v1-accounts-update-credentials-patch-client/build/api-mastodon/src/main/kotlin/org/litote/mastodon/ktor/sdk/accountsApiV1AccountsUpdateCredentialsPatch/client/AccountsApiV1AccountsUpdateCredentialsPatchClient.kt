package org.litote.mastodon.ktor.sdk.accountsApiV1AccountsUpdateCredentialsPatch.client

import io.ktor.client.call.body
import io.ktor.client.request.patch
import io.ktor.client.request.setBody
import io.ktor.http.ContentType
import io.ktor.http.Headers
import io.ktor.http.contentType
import kotlin.Boolean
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
import kotlinx.serialization.json.JsonElement
import org.litote.mastodon.ktor.sdk.client.ClientConfiguration
import org.litote.mastodon.ktor.sdk.client.ClientConfiguration.Companion.defaultClientConfiguration
import org.litote.mastodon.ktor.sdk.client.OperationResponse
import org.litote.mastodon.ktor.sdk.client.OperationResponseFailure
import org.litote.mastodon.ktor.sdk.client.OperationResponseSuccess
import org.litote.mastodon.ktor.sdk.client.OperationResponseUnknownFailure
import org.litote.mastodon.ktor.sdk.sharedAccountsapiv1accountsaccountidcollectionsgetCfe93a61.model.Error
import org.litote.mastodon.ktor.sdk.sharedAccountsapiv1accountsidstatusesgetA0d1426e.model.StatusVisibilityEnum
import org.litote.mastodon.ktor.sdk.sharedAccountsapiv1accountsupdatecredentialspatch14e2dc5b.model.CredentialAccount

public interface AccountsApiV1AccountsUpdateCredentialsPatchClient {
  /**
   * Update account credentials
   */
  public suspend fun patchAccountUpdateCredentials(request: PatchAccountUpdateCredentialsRequest? = null): PatchAccountUpdateCredentialsResponse

  @Serializable
  public data class PatchAccountUpdateCredentialsRequest(
    @SerialName("attribution_domains")
    public val attributionDomains: List<String>? = null,
    public val avatar: String? = null,
    @SerialName("avatar_description")
    public val avatarDescription: String? = null,
    public val bot: Boolean? = null,
    public val discoverable: Boolean? = null,
    @SerialName("display_name")
    public val displayName: String? = null,
    @SerialName("fields_attributes")
    public val fieldsAttributes: Map<String, JsonElement>? = null,
    public val `header`: String? = null,
    @SerialName("header_description")
    public val headerDescription: String? = null,
    @SerialName("hide_collections")
    public val hideCollections: Boolean? = null,
    public val indexable: Boolean? = null,
    public val locked: Boolean? = null,
    public val note: String? = null,
    public val source: Source? = null,
  ) {
    @Serializable
    public data class Source(
      public val language: String? = null,
      public val privacy: StatusVisibilityEnum? = null,
      @SerialName("quote_policy")
      public val quotePolicy: String? = null,
      public val sensitive: Boolean? = null,
      @SerialName("spoiler_field")
      public val spoilerField: Boolean? = null,
    )
  }

  @Serializable
  public sealed class PatchAccountUpdateCredentialsResponse : OperationResponse<CredentialAccount> {
    abstract override val headers: Headers
  }

  @Serializable
  public data class PatchAccountUpdateCredentialsResponseSuccess(
    override val body: CredentialAccount,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : PatchAccountUpdateCredentialsResponse(),
      OperationResponseSuccess<CredentialAccount> {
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
  public data class PatchAccountUpdateCredentialsResponseFailure401(
    override val body: Error,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : PatchAccountUpdateCredentialsResponse(),
      OperationResponseFailure<Error>

  @Serializable
  public data class PatchAccountUpdateCredentialsResponseFailure(
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : PatchAccountUpdateCredentialsResponse(),
      OperationResponseFailure<Unit> {
    override val body: Unit
      get() = Unit
  }

  @Serializable
  public data class PatchAccountUpdateCredentialsResponseUnknownFailure(
    override val statusCode: Int,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : PatchAccountUpdateCredentialsResponse(),
      OperationResponseUnknownFailure
}

public fun AccountsApiV1AccountsUpdateCredentialsPatchClient(configuration: ClientConfiguration = defaultClientConfiguration): AccountsApiV1AccountsUpdateCredentialsPatchClient = DefaultAccountsApiV1AccountsUpdateCredentialsPatchClient(configuration)

public class DefaultAccountsApiV1AccountsUpdateCredentialsPatchClient(
  private val configuration: ClientConfiguration = defaultClientConfiguration,
) : AccountsApiV1AccountsUpdateCredentialsPatchClient {
  override suspend fun patchAccountUpdateCredentials(request: AccountsApiV1AccountsUpdateCredentialsPatchClient.PatchAccountUpdateCredentialsRequest?): AccountsApiV1AccountsUpdateCredentialsPatchClient.PatchAccountUpdateCredentialsResponse {
    try {
      val response = configuration.client.patch("api/v1/accounts/update_credentials") {
        configuration.authenticate(this, OAUTH2_SECURITY)
        if (request != null) {
          setBody(request)
          contentType(ContentType.Application.Json)
        }
      }
      return when (response.status.value) {
        200 -> AccountsApiV1AccountsUpdateCredentialsPatchClient.PatchAccountUpdateCredentialsResponseSuccess(response.body<CredentialAccount>(), response.headers)
        401, 404, 422, 429, 503 -> AccountsApiV1AccountsUpdateCredentialsPatchClient.PatchAccountUpdateCredentialsResponseFailure401(response.body<Error>(), response.headers)
        410 -> AccountsApiV1AccountsUpdateCredentialsPatchClient.PatchAccountUpdateCredentialsResponseFailure(response.headers)
        else -> AccountsApiV1AccountsUpdateCredentialsPatchClient.PatchAccountUpdateCredentialsResponseUnknownFailure(response.status.value, response.headers)
      }
    }
    catch(e: CancellationException) {
      throw e
    }
    catch(e: Exception) {
      configuration.exceptionLogger(e)
      return AccountsApiV1AccountsUpdateCredentialsPatchClient.PatchAccountUpdateCredentialsResponseUnknownFailure(500)
    }
  }

  private companion object {
    private val OAUTH2_SECURITY: List<Set<ClientConfiguration.SecurityScheme>> =
        listOf(setOf(ClientConfiguration.SecurityScheme.OAUTH2))
  }
}
