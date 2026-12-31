package org.litote.mastodon.ktor.sdk.profileApiV1ProfilePatch.client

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
import org.litote.mastodon.ktor.sdk.sharedProfileapiv1profilegetProfileapiv1profilepatch.model.Profile

public interface ProfileApiV1ProfilePatchClient {
  /**
   * Update current user profile
   */
  public suspend fun patchProfile(request: PatchProfileRequest? = null): PatchProfileResponse

  @Serializable
  public data class PatchProfileRequest(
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
    @SerialName("show_featured")
    public val showFeatured: Boolean? = null,
    @SerialName("show_media")
    public val showMedia: Boolean? = null,
    @SerialName("show_media_replies")
    public val showMediaReplies: Boolean? = null,
  )

  @Serializable
  public sealed class PatchProfileResponse : OperationResponse<Profile> {
    abstract override val headers: Headers
  }

  @Serializable
  public data class PatchProfileResponseSuccess(
    override val body: Profile,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : PatchProfileResponse(),
      OperationResponseSuccess<Profile> {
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
  public data class PatchProfileResponseFailure401(
    override val body: Error,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : PatchProfileResponse(),
      OperationResponseFailure<Error>

  @Serializable
  public data class PatchProfileResponseFailure(
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : PatchProfileResponse(),
      OperationResponseFailure<Unit> {
    override val body: Unit
      get() = Unit
  }

  @Serializable
  public data class PatchProfileResponseUnknownFailure(
    override val statusCode: Int,
    @Transient
    override val headers: Headers = Headers.Empty,
  ) : PatchProfileResponse(),
      OperationResponseUnknownFailure
}

public fun ProfileApiV1ProfilePatchClient(configuration: ClientConfiguration = defaultClientConfiguration): ProfileApiV1ProfilePatchClient = DefaultProfileApiV1ProfilePatchClient(configuration)

public class DefaultProfileApiV1ProfilePatchClient(
  private val configuration: ClientConfiguration = defaultClientConfiguration,
) : ProfileApiV1ProfilePatchClient {
  override suspend fun patchProfile(request: ProfileApiV1ProfilePatchClient.PatchProfileRequest?): ProfileApiV1ProfilePatchClient.PatchProfileResponse {
    try {
      val response = configuration.client.patch("api/v1/profile") {
        configuration.authenticate(this, OAUTH2_SECURITY)
        if (request != null) {
          setBody(request)
          contentType(ContentType.Application.Json)
        }
      }
      return when (response.status.value) {
        200 -> ProfileApiV1ProfilePatchClient.PatchProfileResponseSuccess(response.body<Profile>(), response.headers)
        401, 404, 422, 429, 503 -> ProfileApiV1ProfilePatchClient.PatchProfileResponseFailure401(response.body<Error>(), response.headers)
        410 -> ProfileApiV1ProfilePatchClient.PatchProfileResponseFailure(response.headers)
        else -> ProfileApiV1ProfilePatchClient.PatchProfileResponseUnknownFailure(response.status.value, response.headers)
      }
    }
    catch(e: CancellationException) {
      throw e
    }
    catch(e: Exception) {
      configuration.exceptionLogger(e)
      return ProfileApiV1ProfilePatchClient.PatchProfileResponseUnknownFailure(500)
    }
  }

  private companion object {
    private val OAUTH2_SECURITY: List<Set<ClientConfiguration.SecurityScheme>> =
        listOf(setOf(ClientConfiguration.SecurityScheme.OAUTH2))
  }
}
