plugins {
    id("kotlin-convention")
}

kotlin {
    sourceSets {
        commonMain.dependencies {
            // ClientConfiguration is part of the public API (toClientConfiguration()).
            api(project(":sdk:api"))
        }

        jvmTest.dependencies {
            implementation(openapi.ktor.client.mock)
            implementation(openapi.coroutines.test)
        }
    }
}

mavenPublishing {
    pom {
        description = "Mastodon SDK configuration"
    }
}
