plugins {
    id("kotlin-convention")
}

kotlin {
    sourceSets {
        commonMain.dependencies {
            // api: PushSdk returns ReadResult, and WebPushSubscription / NotificationTypeEnum (from :sdk:api) are part
            // of its public API.
            api(project(":sdk:read"))
            implementation(project(":sdk:configuration"))
            // Web Push keys, decryption and VAPID check on every target (JDK, WebCrypto, OpenSSL3, CryptoKit)
            implementation(libs.cryptography.core)
            implementation(libs.cryptography.provider.optimal)
        }

        commonTest.dependencies {
            implementation(openapi.coroutines.test)
        }

        jvmTest.dependencies {
            implementation(openapi.ktor.client.mock)
            implementation(openapi.coroutines.test)
        }
    }
}

mavenPublishing {
    pom {
        description = "Mastodon PushSDK"
    }
}
