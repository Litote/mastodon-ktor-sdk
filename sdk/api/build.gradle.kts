plugins {
    id("kotlin-convention")
    alias(libs.plugins.generator)
    alias(openapi.plugins.serialization)
}

kotlin {
    sourceSets {
        commonMain.dependencies {
            api(openapi.ktor.client.engine.defaults)
        }
    }
}

mavenPublishing {
    pom {
        description = "Mastodon API clients used by the Mastodon SDKs"
    }
}

apiClientGenerator {
    generators {
        create("mastodon") {
            openApiFile = file("../../src/main/openapi/mastodon.json")
            basePackage = "org.litote.mastodon.ktor.sdk.api"
            // no default engine: Ktor takes the one of each platform, from ktor-client-engine-defaults
            // (CIO has no TLS on Kotlin/Native)
            engine = "platform"
            allowedPaths.set(
                setOf(
                    "/api/v1/statuses",
                    "/api/v1/statuses/{id}",
                    "/api/v2/media",
                    "/api/v1/media/{id}",
                    "/api/v1/timelines/home",
                    "/api/v1/notifications",
                    "/api/v1/notifications/{id}",
                    "/api/v1/notifications/{id}/dismiss",
                    "/api/v1/push/subscription",
                    "/api/v1/accounts/verify_credentials",
                    "/api/v2/search",
                ),
            )
            modulesIds.add("UnknownEnumValueModule")
            modulesIds.add("LoggingKotlinModule")
            modulesIds.add("BasicAuthModule")
        }
    }
}
