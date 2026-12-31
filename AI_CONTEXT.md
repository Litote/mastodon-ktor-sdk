# AI Context — Mastodon Ktor SDK

> Codebase analysis for AI agents. Keep this file up-to-date after significant changes.

---

## Project Overview

Kotlin Multiplatform SDK for the [Mastodon API](https://docs.joinmastodon.org/methods/).

- **Group:** `org.litote.mastodon.ktor.sdk`
- **License:** Apache 2.0

---

## Module Structure

```
mastodon-ktor-sdk/
├── src/main/openapi/
│   └── mastodon.json          → Mastodon OpenAPI spec (source of truth for client/): abraham/mastodon-openapi 5.0.0, servers 4.3+
├── client/                    → Generated API clients (do NOT edit manually, sources committed under */build/api-mastodon) — NOT published
│   ├── shared/                → Shared ClientConfiguration (generated)
│   ├── shared-*/              → Shared model groups (generated)
│   └── *-client/              → One module per API operation (generated)
├── openapi/                   → Publishes mastodon.json (artifact `openapi`, `@json` notation)
├── samples/custom-client/     → Not published — example/test of user-side filtered generation
├── sdk/
│   ├── api/                   → Generated clients used by the SDKs (allowedPaths filter, package `org.litote.mastodon.ktor.sdk.api`)
│   ├── configuration/         → SdkConfiguration + toClientConfiguration()
│   ├── send/                  → SendSdk — high-level SDK to post text and media statuses, delete statuses
│   ├── read/                  → ReadSdk — home timeline, notifications, search
│   └── push/                  → PushSdk — Web Push subscription, decryption (cryptography-kotlin), VAPID check
├── cli/                       → `mastodon-cli` command (send-text, send-media) — fat jar + native binaries
├── mcp-server/                → MCP server exposing Mastodon tools via STDIO transport
├── gradle-plugin/             → Gradle plugin (sendText / sendMedia tasks)
├── convention/                → Gradle convention plugins
├── build.gradle.kts
└── settings.gradle.kts
```

---

## Convention Plugins (`convention/`)

| Plugin | Purpose |
|---|---|
| `kotlin-convention` | Kotlin Multiplatform, JVM 17, `explicitApi`, ktlint, Maven publishing, ABI validation of `:sdk:*` (`sdk/<module>/api/`) |
| `project-convention` | Sets `group` and `version` from `gradle.properties` |
| `signing-convention` | GPG signing via `gpg` command |

Version catalogs: `openapi` (imported from the generator's `version-catalog` artifact in `settings.gradle.kts`) provides
Kotlin / Ktor / coroutines / serialization versions and `coroutines-test`; `ktor-client-mock` and
`ktor-client-engine-defaults` are added to it there via `versionRef` so they follow the Ktor version of the generated clients. Never redeclare those
versions in `gradle/libs.versions.toml` (it holds the other dependencies only).

All modules (generated and hand-written) apply `kotlin-convention`, except `gradle-plugin` which uses `kotlin("jvm")` directly (Gradle plugin constraints), `openapi` (`java-library`, publishes the spec) and `samples/*` (`kotlin("jvm")`, not published).

---

## Publishing (Maven Central limits)

Maven Central limits files / size / releases per month and per organization. Hence:

- `:client:*` modules are not published (publish + sign tasks disabled in root `build.gradle.kts`); they only validate the spec.
  Published modules must depend on `:sdk:api`, never on `:client:*`.
- `:cli` and `:mcp-server` are not published to Maven Central either (same mechanism) — GitHub releases only (fat jars + native binaries).
  `:mcp-server` is also a Docker image (`ghcr.io/litote/mastodon-mcp-server`, from the fat jar, `:mcp-server:dockerContext`) listed in the MCP registry by `server.json` (`docker` and `mcp-registry` jobs of `release-please.yml`).
- `:sdk:api` is generated (single module, no split) with `allowedPaths` = operations used by the SDKs: clients are per tag
  (`StatusesClient`, `MediaClient`, `TimelinesClient`, `NotificationsClient`, `SearchClient`), models in `org.litote.mastodon.ktor.sdk.api.model`.
  To use a new operation in an SDK, add its path there.
- Users generate other operations themselves from the `openapi` artifact (`ADVANCED_USAGE.md` procedure, `samples/custom-client`).
  oneOf request/response models of filtered-out operations are not generated, so `allowedPaths` lists only the operations the SDKs call.
- Only md5/sha1 checksums, none for `.asc` (`gradle.properties`). No `iosX64` / tvOS / watchOS targets.
- Kotlin 2.5 publication format (`kotlin.publicationFormat=KOTLIN_ARCHIVE` in `gradle.properties`): the platform artifacts
  of the multiplatform modules, except JVM, are one `.kar` that holds every target (task `packKotlinArchive`). Kotlin
  fails to build it on a host that cannot compile them all; without cinterop it cross-compiles the Apple klibs on Linux,
  so the Linux `publish` job of `release-please.yml` publishes everything (one deployment) and `publish-macos` only builds
  the macOS binaries. A cinterop in a published module would require publishing from macOS.
- The snapshot workflow publishes an explicit module list.

## HTTP engine

`:sdk:api` is generated with `engine = "platform"` and depends on `io.ktor:ktor-client-engine-defaults`: `ClientConfiguration`
has no default engine and Ktor takes the one of each platform (OkHttp on the JVM, Curl on Linux, WinHttp on Windows, Darwin
on Apple, Js on JS/Wasm). CIO has no TLS on Kotlin/Native ("TLS sessions are not supported on Native platform"): only the
`:client:*` modules, generated with the default CIO engine, depend on it (`kotlin-convention`). The Linux binaries link
libcurl statically and read the CA certificates of the system.

## KDoc (GitHub Pages)

Dokka (+ `versioning-plugin`) is applied in the root `build.gradle.kts` to the hand-written modules only and aggregated at the root.
The `docs` job of `release-please.yml` (independent of the publish jobs; `workflow_dispatch` with `docs_only` to republish a tag)
restores previous versions from the `dokka-versions` branch (`versions/<version>/`) via `-PdokkaOlderVersionsDir`, archives the new output there, then deploys to Pages.

## Hand-written Modules

### `sdk/configuration`

Provides `SdkConfiguration` (server, token, visibility, language) and `toClientConfiguration()` which builds the Ktor `ClientConfiguration` with the token (`oauth2`) and JSON setup.
The generated operations add the token themselves (`ClientConfiguration.authenticate`, `OAuth2` scheme of the spec): a request sent directly with `ClientConfiguration.client` carries none.

### `sdk/send`

Provides `SendSdk` — high-level coroutine-based API:
- `sendText(TextStatus)` — posts a plain text status
- `sendMedia(MediaStatus, List<CreateMediaV2Form>)` — uploads attachments then posts a media status

Returns a sealed `SendResult` (`Success`, `PostFailure`, `UploadFailure`, `MediaProcessingFailure`, `Simulated`).
`PostFailure` / `UploadFailure` / `MediaProcessingFailure` expose `errorMessage` (server `error` + `error_description`, or `HTTP <code>`); callers (MCP, CLI, Gradle plugin) render it instead of generic messages.

`SdkConfiguration.visibility` / `language` are applied by `SendSdk` itself (`defaultVisibility` / `defaultLanguage` constructor params) to statuses that do not set their own value — callers must not copy them into the status. Unknown visibility → `null` (server account default).

`sendMedia` waits for asynchronous media processing: when `POST /api/v2/media` returns an attachment with `url == null`, it polls `GET /api/v1/media/{id}` (`MediaClient` from `:sdk:api`) every `mediaPollInterval` (default 1s) until 200, within `mediaProcessingTimeout` (default 60s) using `withTimeoutOrNull`. Any other response or timeout → `MediaProcessingFailure(mediaId, response?)` (`null` = timeout) and the status is not posted. Tests driving this use a `MockEngine` whose `dispatcher` is a `StandardTestDispatcher(testScheduler)` so delays and timeouts run in virtual time.

`deleteStatus(id)` returns a sealed `DeleteResult` (`Success`, `Failure` with `errorMessage`, `Simulated`); `dismissNotification(id)` a sealed `DismissResult` (same shape, `Success(id)`). In simulate mode `AttachmentInfo` carries `dimensions` (`ImageDimensions`, read from the PNG / GIF / JPEG / WebP header by the internal `imageDimensions(bytes)` of `ImageDimensions.kt`) and a computed `warning` (image narrower than 640 px, stretched and pixelated by the Mastodon web UI), rendered as `[simulate] warning:` by the CLI, the Gradle plugin and the MCP server. `mediaContentType(fileName)` is the shared extension → MIME mapping used by the CLI, the Gradle plugin and the MCP server.

### `sdk/read`

Provides `ReadSdk` (built from `SdkConfiguration` or `ClientConfiguration`):
- `homeTimeline(limit)`, `notifications(limit)` — `limit` in `1..MAX_READ_LIMIT` (40), default `DEFAULT_READ_LIMIT` (20)
- `search(query, type: SearchType?, limit)`

Returns a sealed `ReadResult<T>` (`Success(value)`, `Failure(errorMessage)`). A 206 on the home timeline (feed being regenerated) is a `Failure`. Generated clients are declared with `api()` since their `Status` / `Notification` / `Search` types are part of the public API. Reads never honour `simulate`.
- `notifications(filter: NotificationFilter, limit)` — `sinceId`, `maxId`, `types`, `excludeTypes` (the `notifications(limit)` overload is kept for binary compatibility); `notification(id)`; `verifyCredentials()` (`CredentialAccount`)

### `sdk/push`

Web Push, package `org.litote.mastodon.ktor.sdk.push`. A separate module so that `sdk:read` users (and the native
`mcp-server`) do not pull cryptography-kotlin (OpenSSL linked in the native binaries, CryptoKit / Swift on Apple).
Depends on `sdk:read` with `api()` (`ReadResult`, `sdk:api` models).
- `PushSdk` (commonMain) — `subscribe(endpoint, PushKeys, alerts, PushPolicy, standard = true)`, `subscription()`, `update(alerts, policy)`, `unsubscribe()`, all returning `ReadResult`. Always contacts the server (no `simulate`).
- `PushNotification.parse(json)` (commonMain) — decrypted Mastodon payload (`notification_id` sent as a number, read as a string); the `access_token` of the payload is deliberately dropped.
- commonMain, with [cryptography-kotlin](https://github.com/whyoleg/cryptography-kotlin) (`cryptography-core` + `cryptography-provider-optimal`: JDK, WebCrypto on JS/Wasm, OpenSSL3 prebuilt on Linux/Windows, CryptoKit + CommonCrypto on Apple; internal helpers in `WebPushCrypto.kt`). All the crypto functions are `suspend` (WebCrypto has no blocking API). Provider errors are not `Exception`s on JS/Wasm: catch them with `catchingCryptoError`. `WebPushKeys` (P-256 key pair + 16-byte auth secret, `suspend generate()`, `suspend of(privateKey, publicKeys)` which also checks the public key with an ECDH agreement, as the JDK decodes points outside the curve, `toString()` hides the private key), `WebPushDecryptor` (RFC 8291 / RFC 8188 `aes128gcm`, multi-record, throws `WebPushException`; the legacy `aesgcm` draft is not supported), `VapidVerifier` (`suspend verify`, `now: kotlin.time.Instant`; RFC 8292 ES256 JWT of `Authorization: vapid t=…, k=…` against the subscription `server_key`). Tests in `commonTest` (run on JVM, JS, Wasm and native): RFC 8291 appendix A vector, and a test-side sender (`PushTestEncryptor.kt`).

### `cli`

Clikt command `mastodon-cli` (`MastodonCli`) wrapping `SendSdk`, with subcommands:
- `send-text` — posts a plain text status
- `send-media` — posts a status with up to 4 media attachments

Options: `--server`, `--token` (required), `--visibility`, `--language`, `--simulate`.
Distributed as a fat jar (`shadowJar`, `Main-Class org.litote.mastodon.ktor.sdk.cli.MainKt`) and native
`mastodon-cli` binaries (linuxX64, linuxArm64, macosArm64, mingwX64).

### `mcp-server`

MCP (Model Context Protocol) server exposing Mastodon operations as MCP tools, usable from Claude Desktop, Claude Code, or any MCP client.

- **Transport:** STDIO (`StdioServerTransport` from `io.modelcontextprotocol:kotlin-sdk-server`)
- **Tools exposed:** `send_text_status`, `send_media_status` (local files, 1–4), `delete_status`, `get_home_timeline`, `get_notifications`, `search`. Tool definitions (title, description, annotations, input schema with enums) and the server instructions are in `ToolDefinitions.kt`, registration in `MastodonMcpServer.kt`; each tool delegates to an `internal suspend fun handleX(args, fn)` in `ToolHandlers.kt` (testable without transport); plain-text rendering of statuses/notifications/search (HTML → text) is in `TextRendering.kt`. Read tools ignore simulate mode.
- **Distribution:** fat-jar (JVM, universal) via `shadowJar` + native binaries (linuxX64, linuxArm64, macosArm64, mingwX64) + Docker image of the fat jar (`mcp-server/docker/`, smoke-tested by `smoke-test.sh`), listed in the MCP registry (`server.json` at the root, version set by the release). The image runs the JVM: one fat jar for linux/amd64 and linux/arm64, built once on the runner
- **Simulate mode:** set `MASTODON_SIMULATE=true` env var (or `SdkConfiguration.simulate = true`) to return `SendResult.Simulated` without calling the server. Each caller renders the `SimulateInfo` with its own format (`[simulate] ...` lines).
- **Source sets:** custom intermediate sets: `mcpMain` scopes the MCP SDK dependency to the server targets (JVM and desktop native), and `ssize_t` width differs between Unix (64-bit) and Windows (32-bit):
  - `mcpMain` (depends on `commonMain`) — server logic, MCP SDK dependency
  - `serverNativeMain` (depends on `mcpMain`) — `main()` entry point + `expect fun nativeStdinSource/Sink()`
  - `serverUnixMain` (depends on `serverNativeMain`) — `actual` POSIX impls for linuxX64, linuxArm64, macosArm64
  - `mingwX64Main` provides its own `actual` impls using Windows `_read`/`_write` (return `Int`)
  - `jvmMain` depends on `mcpMain`
- **`gradle.properties`:** `kotlin.mpp.applyDefaultHierarchyTemplate=false` (custom `dependsOn()` calls)
- **stdout:** only the MCP messages. `main` first calls `takeStdout()`, which keeps the original stdout for the MCP sink and points stdout to stderr (JVM: `System.setOut(System.err)`; native: `dup` + `dup2`, and `SetStdHandle` on Windows), so that what libraries print there (kotlin-logging startup message, Ktor `Logging` plugin which uses `println` on Kotlin/Native) goes to stderr. Tested in `jvmTest` and `linuxX64Test`
- **Entry point:** `org.litote.mastodon.ktor.sdk.mcp.main` (reads `MASTODON_SERVER`, `MASTODON_TOKEN`, `MASTODON_VISIBILITY`, `MASTODON_LANGUAGE` env vars)

```json
// Claude Desktop config example (JVM)
{ "mcpServers": { "mastodon": { "command": "java", "args": ["-jar", "/path/to/mastodon-mcp-server.jar"],
    "env": { "MASTODON_SERVER": "mastodon.social", "MASTODON_TOKEN": "..." } } } }
```

### `gradle-plugin`

Gradle plugin (`org.litote.mastodon.sdk`) providing `sendText` and `sendMedia` tasks.
Published to the Gradle Plugin Portal.

---

## Adding a Hand-written Module

1. Create the module directory (e.g. `sdk/mymodule/` or `mymodule/` at root)
2. Add `build.gradle.kts` applying `id("kotlin-convention")`
3. Add `include(":sdk:mymodule")` (or `include(":mymodule")`) to `settings.gradle.kts` **outside** the generated block

---

## Kotlin JS yarn locks

- `kotlin-js-store/yarn.lock` and `kotlin-js-store/wasm/yarn.lock` — `kotlinUpgradeYarnLock` restores the stored lock
  first and keeps its resolved versions, so delete both files before running it to pick up transitive fixes
  (the `dependabot-yarn-lock.yml` workflow does this).
- The root `build.gradle.kts` forces `ws` through a Yarn resolution (JS and Wasm), because `ktor-client-core` pins a
  vulnerable version. It only applies to the builds of this repository: JS consumers of the SDK resolve their own `ws`.
