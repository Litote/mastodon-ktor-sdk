plugins {
    id("kotlin-convention")
}

kotlin {
    sourceSets {
        commonMain.dependencies {
            // api: Status, Notification and Search types are part of ReadSdk's public API.
            api(project(":sdk:api"))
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
        description = "Mastodon ReadSDK"
    }
}
