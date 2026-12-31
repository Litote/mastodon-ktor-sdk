# Contributing

## Prerequisites

- JDK 17+
- Gradle 9+

## Coding conventions

### Follow [official kotlin conventions](https://kotlinlang.org/docs/coding-conventions.html)

## Commit signing

All commits merged into `main` **must be signed**. The repository enforces this via branch protection rules.

See [Signing commits](https://docs.github.com/en/authentication/managing-commit-signature-verification/signing-commits)

## Conventional Commits

All PR titles **must** follow the [Conventional Commits](https://www.conventionalcommits.org/) specification.
This is enforced automatically via `amannn/action-semantic-pull-request` in `ci.yml`.

### Branch naming

PR branches should mirror the PR title using the same Conventional Commits type as prefix:

```
<type>/<short-kebab-description>

# Examples:
feat/yaml-content-type-support
fix/enum-null-value-parsing
chore/update-ktor-version
docs/contributing-branch-naming
refactor/split-renderer-module
```

Use the same types as for PR titles (`feat`, `fix`, `perf`, `chore`, `docs`, `test`, `refactor`, `ci`).
The description should be short, lowercase, and hyphen-separated.

| Type | Version bump | When to use |
|------|-------------|-------------|
| `feat:` | Minor (`0.3.0` → `0.4.0`) | New user-facing feature |
| `fix:` | Patch (`0.3.0` → `0.3.1`) | Bug fix |
| `perf:` | Patch | Performance improvement |
| `feat!:` / `BREAKING CHANGE:` | Major (`0.3.0` → `1.0.0`) | Breaking API change |
| `chore:`, `docs:`, `test:`, `refactor:`, `ci:` | No release | Internal changes |

> **Note:** While the major version is `0`, `feat:` commits bump the minor version (not major). This is controlled by `bump-minor-pre-major: true` in `release-please-config.json`.


### Directory structure mirrors package structure

Each **Gradle module** defines its own root package. Following the [Kotlin recommendation](https://kotlinlang.org/docs/coding-conventions.html#directory-structure), the module's root package is the *common root package* and is omitted from the directory path — all source files live directly under `src/main/kotlin/`.

Sub-packages within a module are reflected as subdirectories only if the module itself contains files from multiple packages.

### [Choose good names](https://kotlinlang.org/docs/coding-conventions.html#choose-good-names) for classes

- do not suffix names with `Impl` or `ImplBase`, or `Util`
- use `Sdk` suffix for sdk classes
- use `Configuration` suffix for configuration classes
- for Util classes prefer `Files.kt` to `FileUtils.kt`

### Prefer top-level function to stateless object declaration

### Be consistent

If you use Spec suffix for domain types, use it for all domain types


## Project structure

```
client/          # Generated API clients (one module per endpoint) — validate the spec, NOT published
  shared/        # Shared Ktor client configuration (ClientConfiguration)
  shared-*/      # Shared model groups (generated)
  *-client/      # One client per API operation (generated)
sdk/
  api/           # Generated clients of the operations used by the SDKs (published as `api`)
  configuration/ # SdkConfiguration — shared auth/server config
  send/          # SendSdk — high-level SDK to post text and media statuses
  read/          # ReadSdk — home timeline, notifications, search
  push/          # PushSdk — Web Push subscription, decryption and VAPID check (cryptography-kotlin)
openapi/         # Publishes src/main/openapi/mastodon.json (artifact `openapi`)
samples/
  custom-client/ # Not published — example of generating only the clients you need
cli/             # Command-line tools to post statuses (SendText, SendMedia)
mcp-server/      # MCP server
gradle-plugin/   # Gradle plugin (sendText / sendMedia tasks)
convention/      # Gradle convention plugins
src/main/openapi/
  mastodon.json  # Mastodon OpenAPI specification (source of truth)
```

## Code generation

`src/main/openapi/mastodon.json` is `dist/schema.json` of [abraham/mastodon-openapi](https://github.com/abraham/mastodon-openapi)
(currently 5.0.0, commit `c39c87d`), copied as is. On an update, compare its `required` fields with the previous spec:
a field becoming required breaks the reading of the servers that do not send it (a breaking change, `feat!:`).

All modules under `client/` are generated from `src/main/openapi/mastodon.json` using the [openapi-ktor-client-generator](https://github.com/Litote/openapi-ktor-client-generator) Gradle plugin (version defined in `gradle/libs.versions.toml`).

To regenerate the clients after updating the spec:

```bash
./gradlew initApiClientSubproject -PopenApiFile=src/main/openapi/mastodon.json -PsplitByClient=true -PbasePackage=org.litote.mastodon.ktor.sdk -PsplitGranularity=BY_TAG_AND_OPERATION -PsharedModelGranularity=SHARED_PER_GROUP -PsubprojectRootDirectory=client
./gradlew generateMastodon
```

The list of generated `include()` entries in `settings.gradle.kts` is maintained between the `// <openapi-ktor-generated-includes>` markers — do not edit that block manually.

`sdk/api` is generated by its own `generateMastodon` task (single module, `allowedPaths` restricted to the operations
used by the SDKs). When an SDK needs a new operation, add its path to `allowedPaths` in `sdk/api/build.gradle.kts`.

The generated sources (`client/*/build/api-mastodon/`, `sdk/api/build/api-mastodon/`) are committed: the build
regenerates them, so commit them with the change that alters them (spec, `allowedPaths` or generator version).
On a Dependabot bump, the *Update Gradle verification metadata* workflow commits them with the verification metadata.
Generator bumps are excluded from auto-merge: they change the public API of `:sdk:api`, so review the generated diff
and choose the release type (`feat:` / `feat!:`) when merging.

The public API of the published SDKs (`:sdk:*`) is recorded in `sdk/<module>/api/` (Kotlin ABI validation):
`checkKotlinAbi`, run by `check`, fails if it changes. After an intended API change, update the dumps and review
their diff: a removed or changed declaration is a breaking change (`feat!:`).

```bash
./gradlew updateKotlinAbi
```

The klib dumps list the Apple targets: on Linux, their ABI is inferred from the other targets, and `-PappleTargets=false`
would drop them from the dumps. So the Linux CI job leaves out `checkKotlinAbi`, which runs in the macOS job.
On a Dependabot bump, the *Update Gradle verification metadata* workflow also commits the dumps whose changes only add
non abstract members; a removed or changed declaration, or an abstract member, is left to a review.

## Publishing and Maven Central limits

Maven Central limits the number of files (artifacts, signatures and checksums), the size and the number of releases
published per month and per organization. To stay within them:

- modules under `client/` are **not published**: their publish and signing tasks are disabled in the root
  `build.gradle.kts`. Published modules must not depend on them — use `:sdk:api` instead;
- `cli` and `mcp-server` are **not published** to Maven Central either (same mechanism): they are distributed as
  fat jars and native binaries on GitHub releases. The MCP server is also a Docker image on GitHub Container Registry
  (`mcp-server/docker/Dockerfile`, built from the fat jar by `:mcp-server:dockerContext`), listed in the MCP registry
  with `server.json`: the release sets its version, and publishes it once the GitHub release is published. The
  `MCP_PRIVATE_KEY` secret proves the ownership of `org.litote/*` (DNS record on `litote.org`);
- only `md5`/`sha1` checksums are published, and none for `.asc` signatures (`gradle.properties`);
- `iosX64`, tvOS and watchOS targets are not built (`kotlin-convention`);
- the multiplatform modules use the Kotlin 2.5 publication format (`kotlin.publicationFormat=KOTLIN_ARCHIVE` in
  `gradle.properties`, experimental): their platform artifacts, except JVM, are published as a single Kotlin Archive
  (`.kar`, XZ-compressed) that holds every target. Kotlin refuses to build it on a host that cannot compile all of
  them; as the modules have no cinterop, it cross-compiles the Apple klibs on Linux, so the release publishes every
  module from the Linux job (the macOS job only builds the macOS binaries). Adding a cinterop would make the archive
  require a macOS host. Check the content with `./gradlew :sdk:send:packKotlinArchive` (`sdk/send/build/kar/`).

Each new published module adds files to every release — check the impact before adding one. A Kotlin target of a
multiplatform module only grows its `.kar`, except a JVM or Android target, which adds its own publication.

## API documentation (KDoc)

The KDoc of the hand-written modules is aggregated by Dokka (`./gradlew dokkaGeneratePublicationHtml`, output in
`build/dokka/html/`) and deployed to [GitHub Pages](https://litote.github.io/mastodon-ktor-sdk/) by the `docs` job of
`release-please.yml` on each release. It is versioned with the Dokka versioning plugin:

- the site root serves the latest release, previous releases are under `older/<version>/` (version selector);
- each release output is archived in `versions/<version>/` of the `dokka-versions` branch, which is passed back to
  Dokka with `-PdokkaOlderVersionsDir` since a Pages deployment replaces the whole site;
- source links point to the release tag (`v<version>`);
- the `docs` job does not depend on the Maven Central jobs. To (re)publish the documentation of an existing tag only,
  run the *Release Please* workflow manually with the tag and `docs_only` checked.

## Update dependencies

Kotlin, Ktor, coroutines and kotlinx-serialization versions come from the generator's version catalog (`openapi`,
imported in `settings.gradle.kts` at the `generator` version of `gradle/libs.versions.toml`): they are upgraded by
bumping `generator`. Libraries of these families that the generator catalog does not provide (`ktor-client-mock`,
`ktor-client-engine-defaults`) are added to the `openapi` catalog in `settings.gradle.kts` with a `versionRef`, so that
they stay aligned. `gradle/libs.versions.toml` only holds the other dependencies.

```bash
# 1. Update version catalog to latest available versions
./gradlew versionCatalogUpdate --dependency-verification lenient

# 2. Regenerate dependency verification metadata (MANDATORY after any dependency change)
./gradlew updateVerificationMetadata --dependency-verification lenient
```

> ⚠️ **Always run `updateVerificationMetadata` after any dependency upgrade.**
> Skipping this step causes `Dependency verification failed` errors in IntelliJ and for other contributors.

The `updateVerificationMetadata` task rewrites `gradle/verification-metadata.xml` with fresh SHA-256
checksums for all resolved artifacts. It preserves the `trusted-artifacts` rules (sources JARs,
javadoc JARs, `.pom`, `.module` files) which are IDE-only and exempt from checksum verification.

## Convention plugins

Gradle convention plugins are defined in `convention/`:

| Plugin | Purpose |
|---|---|
| `kotlin-convention` | Kotlin Multiplatform, JVM 17, `explicitApi`, ktlint, Maven publishing, ABI validation of `:sdk:*` |
| `project-convention` | Sets `group` and `version` from `gradle.properties` |
| `signing-convention` | GPG signing via `gpg` command |

All modules (generated and hand-written) should apply `kotlin-convention`, except `openapi`, `gradle-plugin` and
`samples/*`, which are not Kotlin Multiplatform libraries.

## Adding a new hand-written module

1. Create the module directory (e.g. `sdk/mymodule/` or `mymodule/` at root)
2. Add a `build.gradle.kts` applying `id("kotlin-convention")`
3. Add `include(":sdk:mymodule")` (or `include(":mymodule")`) to `settings.gradle.kts` **outside** the `// <openapi-ktor-generated-includes>` block
