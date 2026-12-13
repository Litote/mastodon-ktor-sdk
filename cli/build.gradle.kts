import com.github.jengelman.gradle.plugins.shadow.tasks.ShadowJar

plugins {
    id("kotlin-convention")
    alias(libs.plugins.shadow)
}

kotlin {
    linuxX64 { binaries { executable { baseName = "mastodon-cli"; entryPoint = "org.litote.mastodon.ktor.sdk.cli.main" } } }
    linuxArm64 { binaries { executable { baseName = "mastodon-cli"; entryPoint = "org.litote.mastodon.ktor.sdk.cli.main" } } }
    mingwX64 { binaries { executable { baseName = "mastodon-cli"; entryPoint = "org.litote.mastodon.ktor.sdk.cli.main" } } }
    if (providers.gradleProperty("appleTargets").map { it.toBoolean() }.getOrElse(true)) {
        macosArm64 { binaries { executable { baseName = "mastodon-cli"; entryPoint = "org.litote.mastodon.ktor.sdk.cli.main" } } }
    }

    sourceSets {
        commonMain.dependencies {
            implementation(project(":sdk:send"))
            implementation(project(":sdk:configuration"))
            implementation(project(":sdk:api"))
            implementation(libs.kotlinx.io.core)
            implementation(libs.clikt)
        }
        jvmMain.dependencies {
            runtimeOnly(libs.slf4j.simple)
        }
        jvmTest.dependencies {
            implementation(openapi.coroutines.test)
        }
    }
}

tasks.named<ShadowJar>("shadowJar") {
    group = "build"
    description = "Assembles a fat JAR containing all dependencies for the Mastodon CLI."
    archiveBaseName.set("mastodon-cli")
    archiveClassifier.set("")
    configurations = listOf(project.configurations.getByName("jvmRuntimeClasspath"))
    from(tasks.named("jvmJar"))
    manifest {
        attributes["Main-Class"] = "org.litote.mastodon.ktor.sdk.cli.MainKt"
    }
    // Shadow 9 defaults to EXCLUDE, which drops duplicate entries before the transformers merge them:
    // keep the duplicates of the merged files (service files, Kotlin module metadata), exclude the others
    duplicatesStrategy = DuplicatesStrategy.INCLUDE
    mergeServiceFiles()
    filesNotMatching(listOf("META-INF/services/**", "META-INF/*.kotlin_module")) {
        duplicatesStrategy = DuplicatesStrategy.EXCLUDE
    }
}
