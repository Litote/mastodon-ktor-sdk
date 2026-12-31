# Changelog

## [0.5.0](https://github.com/Litote/mastodon-ktor-sdk/compare/v0.4.0...v0.5.0) (2026-12-31)


### ⚠ BREAKING CHANGES

* bump openapi-ktor-client-generator to 0.12.0 ([#142](https://github.com/Litote/mastodon-ktor-sdk/issues/142))
* the Mastodon OpenAPI spec 5.0.0 (servers 4.3 or later) ([#134](https://github.com/Litote/mastodon-ktor-sdk/issues/134))

### Features

* bump openapi-ktor-client-generator to 0.12.0 ([#142](https://github.com/Litote/mastodon-ktor-sdk/issues/142)) ([8eec78a](https://github.com/Litote/mastodon-ktor-sdk/commit/8eec78a8a7cf14cb54af66ffca6bff715670be86))
* the Mastodon OpenAPI spec 5.0.0 (servers 4.3 or later) ([#134](https://github.com/Litote/mastodon-ktor-sdk/issues/134)) ([3e0d8c5](https://github.com/Litote/mastodon-ktor-sdk/commit/3e0d8c533d8e997577524c98158aa75613645c22))
* warn in simulate mode about images too narrow for Mastodon ([#132](https://github.com/Litote/mastodon-ktor-sdk/issues/132)) ([1a9f45c](https://github.com/Litote/mastodon-ktor-sdk/commit/1a9f45cf3a4a338433d547216ee29ce0592e0979))


### Bug Fixes

* a VAPID signature of the wrong size no longer crashes the process on Apple targets ([#140](https://github.com/Litote/mastodon-ktor-sdk/issues/140)) ([c41ae8a](https://github.com/Litote/mastodon-ktor-sdk/commit/c41ae8a80c2ff19aef859c94ccdeb529650e1764))
* merge duplicate service files and Kotlin module metadata in the fat jars ([#130](https://github.com/Litote/mastodon-ktor-sdk/issues/130)) ([2ae5555](https://github.com/Litote/mastodon-ktor-sdk/commit/2ae5555f94ee5e259e805929b2d74f896e10a318))
* the Web Push subscription read when Mastodon sends its id as a JSON number ([#133](https://github.com/Litote/mastodon-ktor-sdk/issues/133)) ([d229bbd](https://github.com/Litote/mastodon-ktor-sdk/commit/d229bbd424f603fb37f7bbe2be9d423a23e197ff))

## [0.4.0](https://github.com/Litote/mastodon-ktor-sdk/compare/v0.3.0...v0.4.0) (2026-12-13)


### ⚠ BREAKING CHANGES

* bump openapi-ktor-client-generator to 0.11.0 and publish as Kotlin Archive ([#129](https://github.com/Litote/mastodon-ktor-sdk/issues/129))
* HTTPS on Kotlin/Native, with the HTTP engine of each platform ([#119](https://github.com/Litote/mastodon-ktor-sdk/issues/119))
* do not publish all sub modules and upgrade openapi-ktor-client-generator to 0.9.0

### Features

* bump openapi-ktor-client-generator to 0.11.0 and publish as Kotlin Archive ([#129](https://github.com/Litote/mastodon-ktor-sdk/issues/129)) ([a874b7b](https://github.com/Litote/mastodon-ktor-sdk/commit/a874b7bcab7d84dec92a3a88a573f2527ad887f5))
* do not publish all sub modules and upgrade openapi-ktor-client-generator to 0.9.0 ([037f637](https://github.com/Litote/mastodon-ktor-sdk/commit/037f6371615acc6c6eed1e9202fd7a05404ad6f5))
* richer MCP tool definitions (titles, annotations, enums, usage and output descriptions) ([#126](https://github.com/Litote/mastodon-ktor-sdk/issues/126)) ([4c6bfdf](https://github.com/Litote/mastodon-ktor-sdk/commit/4c6bfdf87bace401a1aaf584c0ca70e53c68291a))
* the MCP server as a Docker image, listed in the MCP registry ([#118](https://github.com/Litote/mastodon-ktor-sdk/issues/118)) ([483f279](https://github.com/Litote/mastodon-ktor-sdk/commit/483f279574ee54d31ca245bffba29304715a2d84))
* validate the ABI of the published SDKs ([#115](https://github.com/Litote/mastodon-ktor-sdk/issues/115)) ([283f1f9](https://github.com/Litote/mastodon-ktor-sdk/commit/283f1f93dabe02eef46c5428c39cd7f5f31a91ae))
* Web Push subscription and decryption, filtered and single notifications, dismissal and verified credentials, for bots ([#127](https://github.com/Litote/mastodon-ktor-sdk/issues/127)) ([33fbbc7](https://github.com/Litote/mastodon-ktor-sdk/commit/33fbbc77553c98baf6346ca746d4b7dba1b78cdf))


### Bug Fixes

* **ci:** replace deprecated cache cleanup ([#70](https://github.com/Litote/mastodon-ktor-sdk/issues/70)) ([2a9cd6f](https://github.com/Litote/mastodon-ktor-sdk/commit/2a9cd6fa36776c1c52d273a7c34f917d3b31db71))
* HTTPS on Kotlin/Native, with the HTTP engine of each platform ([#119](https://github.com/Litote/mastodon-ktor-sdk/issues/119)) ([c6b9ade](https://github.com/Litote/mastodon-ktor-sdk/commit/c6b9adea1a951166aca445baac29d544ab64285a))
* kotlinter runs after the client generation when both are in the same build ([#128](https://github.com/Litote/mastodon-ktor-sdk/issues/128)) ([ea0c56f](https://github.com/Litote/mastodon-ktor-sdk/commit/ea0c56fbacabc624f5f84eafeedbaf761013f56b))
* the access token masked in the HTTP logs (generator 0.10.1) ([#121](https://github.com/Litote/mastodon-ktor-sdk/issues/121)) ([1574f5d](https://github.com/Litote/mastodon-ktor-sdk/commit/1574f5dbc63e236196f936d74121a5cbe679cfed))
* the MCP server writes only the MCP messages on stdout, the logs on stderr ([#120](https://github.com/Litote/mastodon-ktor-sdk/issues/120)) ([a3fa27c](https://github.com/Litote/mastodon-ktor-sdk/commit/a3fa27c860715e766917118e58d30d527f2047ab))

## [0.3.0](https://github.com/Litote/mastodon-ktor-sdk/compare/v0.2.0...v0.3.0) (2026-09-30)


### ⚠ BREAKING CHANGES

* SendResult has a new MediaProcessingFailure variant, so exhaustive `when` expressions on SendResult must handle it.

### Features

* add ReadSdk, status deletion and new MCP tools ([6fcdd31](https://github.com/Litote/mastodon-ktor-sdk/commit/6fcdd31827c54742bdf2123854aec3a5a621bb8c))
* wait for asynchronous media processing before posting a status ([3e3fe20](https://github.com/Litote/mastodon-ktor-sdk/commit/3e3fe204d3b926188357ffe33e88efc361d96746))


### Bug Fixes

* apply SdkConfiguration defaults in SendSdk and expose actionable error messages ([a5b180d](https://github.com/Litote/mastodon-ktor-sdk/commit/a5b180df53ef6621944057e9eb411734b7baaffc))
* cli build error - "ld.lld: error: duplicate symbol" ([ff3789a](https://github.com/Litote/mastodon-ktor-sdk/commit/ff3789a0a4ec8827187d6b4306451979fa73a6e9))

## [0.2.0](https://github.com/Litote/mastodon-ktor-sdk/compare/v0.1.0...v0.2.0) (2026-04-10)


### Features

* add cli fat jar ([a4799a0](https://github.com/Litote/mastodon-ktor-sdk/commit/a4799a0514f17d12a4acf2d5a2f4be23b9a3734e))
* add mcp server ([350b8a4](https://github.com/Litote/mastodon-ktor-sdk/commit/350b8a49b0a81954cbcdb8e44e38b09c4352dd04))
* move cli to kmp ([32e54b2](https://github.com/Litote/mastodon-ktor-sdk/commit/32e54b28f7d0cf0c75be82cb30180d3b1600af8c))

## [0.1.0](https://github.com/Litote/mastodon-ktor-sdk/compare/v0.0.1...v0.1.0) (2026-03-24)


### Features

* init release ([06221c9](https://github.com/Litote/mastodon-ktor-sdk/commit/06221c9062dc8f6616229c043e4fbd7e2b44d42a))
