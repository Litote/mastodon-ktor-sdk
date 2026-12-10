import org.gradle.testing.jacoco.tasks.JacocoReport
import org.jetbrains.kotlin.gradle.dsl.JvmTarget
import org.jetbrains.kotlin.gradle.dsl.abi.ExperimentalAbiValidation

plugins {
    id("project-convention")
    id("signing-convention")
    kotlin("multiplatform")
    id("jacoco")
}

plugin("vanniktech.maven.publish")
plugin("ktlint")

// kotlinter also reads the generated sources (build/api-mastodon): when the generation runs in the same build, it must
// run first, or Gradle fails on the undeclared dependency. mustRunAfter only orders: formatting does not regenerate.
tasks.configureEach {
    if (name.startsWith("lintKotlin") || name.startsWith("formatKotlin")) {
        mustRunAfter(tasks.named { it == "generateMastodon" })
    }
}

kotlin {
    jvm {
        compilerOptions {
            jvmTarget.set(JvmTarget.JVM_17)
            freeCompilerArgs.addAll("-Xjdk-release=17", "-Xconsistent-data-class-copy-visibility")
        }
    }

        if (providers.gradleProperty("appleTargets").map { it.toBoolean() }.getOrElse(true)) {
            // tvOS, watchOS and iosX64 are not published: Maven Central limits the number of published files.
            iosArm64()
            iosSimulatorArm64()
            macosArm64()
        }

        js {
            browser { testTask { enabled = false } }
            nodejs()
        }

        @OptIn(org.jetbrains.kotlin.gradle.ExperimentalWasmDsl::class)
        wasmJs {
            browser { testTask { enabled = false } }
            nodejs()
        }

    linuxX64()
    linuxArm64()

    mingwX64()

    sourceSets {
        commonTest.dependencies {
            implementation(kotlin("test"))
        }
        commonMain.dependencies {
            api(lib("serialization"))
            api(lib("coroutines"))
            api(lib("logging"))
            api(lib("ktor-core"))
            api(lib("ktor-contentnegotiation"))
            api(lib("ktor-json"))
            api(lib("ktor-log"))
            // CIO only for the clients generated with its default engine: the other modules use the engine of each
            // platform (ktor-client-engine-defaults of :sdk:api), as CIO has no TLS on Kotlin/Native and would be
            // chosen on JS without a better engine
            if (path.startsWith(":client:")) {
                api(lib("ktor-cio"))
            }
        }
    }

    explicitApi()

    // Binary compatibility of the published SDKs: checkKotlinAbi (run by `check`) compares their API with the
    // reference dumps (sdk/<module>/api/). After an intended API change: ./gradlew updateKotlinAbi
    if (path.startsWith(":sdk:")) {
        @OptIn(ExperimentalAbiValidation::class)
        abiValidation()
    }
}
