import org.jetbrains.compose.desktop.application.dsl.TargetFormat
import org.jetbrains.kotlin.gradle.dsl.JvmTarget
import java.util.Properties

plugins {
    alias(libs.plugins.kotlinMultiplatform)
    alias(libs.plugins.androidKotlinMultiplatformLibrary)
    alias(libs.plugins.composeMultiplatform)
    alias(libs.plugins.composeCompiler)
    alias(libs.plugins.kotlinxSerialization)
    jacoco
}

val secretPropsFile = rootProject.file("secret.properties")
val secretProps = Properties()
if (secretPropsFile.exists()) {
    secretProps.load(secretPropsFile.inputStream())
}

kotlin {
    android {
        namespace = "com.abilash.gotcharacters.shared"
        compileSdk = libs.versions.android.compileSdk.get().toInt()
        minSdk = libs.versions.android.minSdk.get().toInt()

        compilerOptions {
            jvmTarget.set(JvmTarget.JVM_11)
        }
    }
    jvm()
    listOf(
        iosArm64(),
        iosSimulatorArm64()
    ).forEach { iosTarget ->
        iosTarget.binaries.framework {
            baseName = "ComposeApp"
            isStatic = true
        }
    }
    
    sourceSets {
        androidMain.dependencies {
            implementation(libs.compose.uiToolingPreview)
            implementation(libs.androidx.activity.compose)
            implementation(libs.androidx.lifecycle.viewmodelCompose)
            implementation(libs.ktor.client.okhttp)
        }
        iosMain.dependencies {
            implementation(libs.ktor.client.darwin)
        }
        jvmMain.dependencies {
            implementation(libs.ktor.client.okhttp)
        }
        commonMain.dependencies {
            implementation(libs.compose.runtime)
            implementation(libs.compose.foundation)
            implementation(libs.compose.material3)
            implementation(libs.compose.ui)
            implementation(libs.compose.components.resources)
            implementation(libs.compose.uiToolingPreview)
            // ViewModel + viewModelScope on all platforms; lifecycle-viewmodel-compose only on Android (avoids iOS IrLinkageError with koin-compose-viewmodel)
            implementation(libs.androidx.lifecycle.viewmodel)
            implementation(libs.androidx.lifecycle.viewmodel.savedstate)
            implementation(libs.androidx.lifecycle.runtimeCompose)
            implementation(libs.koin.core)
            implementation(libs.koin.compose)
            implementation(libs.koin.core.viewmodel)
            implementation(libs.koin.compose.viewmodel)
            implementation(libs.ktor.client.core)
            implementation(libs.ktor.client.content.negotiation)
            implementation(libs.ktor.serialization.kotlinx.json)
            implementation(libs.kotlinx.serialization.json)
        }
        commonTest.dependencies {
            implementation(libs.kotlin.test)
            implementation(libs.ktor.client.mock)
            implementation(libs.ktor.client.core)
            implementation(libs.ktor.client.content.negotiation)
            implementation(libs.ktor.serialization.kotlinx.json)
        }
    }
}

// Generate BuildSecrets.kt for iosMain so the auth header from secret.properties
// is available on iOS.
val generateIosBuildSecrets by tasks.registering {
    val outputDir = layout.buildDirectory.dir("generated/iosSecrets")
    val authHeader = secretProps.getProperty("AUTH_HEADER", "")
    outputs.dir(outputDir)
    doLast {
        val dir = outputDir.get().asFile.resolve("com/abilash/gotcharacters/di")
        dir.mkdirs()
        dir.resolve("BuildSecrets.kt").writeText(
            """
            |package com.abilash.gotcharacters.di
            |
            |internal object BuildSecrets {
            |    const val AUTH_HEADER: String = "$authHeader"
            |}
            """.trimMargin()
        )
    }
}
kotlin.sourceSets.getByName("iosMain") {
    kotlin.srcDir(generateIosBuildSecrets.map { it.outputs.files.singleFile })
}

// Generate BuildSecrets.kt for androidMain so auth header isn't stored in code.
// Note: Android-KMP library plugin does not support BuildConfig.
val generateAndroidBuildSecrets by tasks.registering {
    val outputDir = layout.buildDirectory.dir("generated/androidSecrets")
    val authHeader = secretProps.getProperty("AUTH_HEADER", "")
    outputs.dir(outputDir)
    doLast {
        val dir = outputDir.get().asFile.resolve("com/abilash/gotcharacters/di")
        dir.mkdirs()
        dir.resolve("BuildSecrets.kt").writeText(
            """
            |package com.abilash.gotcharacters.di
            |
            |internal object BuildSecrets {
            |    const val AUTH_HEADER: String = "$authHeader"
            |}
            """.trimMargin()
        )
    }
}
kotlin.sourceSets.getByName("androidMain") {
    kotlin.srcDir(generateAndroidBuildSecrets.map { it.outputs.files.singleFile })
}

// JaCoCo: coverage for JVM tests only; restricted to domain + data (exclude presentation, di, entry)
val jvmTest = tasks.named<Test>("jvmTest")
jvmTest.configure {
    extensions.findByType<org.gradle.testing.jacoco.plugins.JacocoTaskExtension>()?.isEnabled = true
}
val jvmMainClasses = kotlin.targets.getByName("jvm").compilations.getByName("main").output.classesDirs
val jacocoExecFile = layout.buildDirectory.file("jacoco/jvmTest.exec")

val coverageExcludes = listOf(
    "**/com/abilash/gotcharacters/presentation/**",
    "**/com/abilash/gotcharacters/di/**",
    "**/com/abilash/gotcharacters/App*.class",
    "**/com/abilash/gotcharacters/Greeting*.class",
    "**/com/abilash/gotcharacters/Platform*.class",
    "**/com/abilash/gotcharacters/KoinInit*.class",
    "**/HttpClientFactory*.class",
    "**/ApiConfig*.class",
)

tasks.register<org.gradle.testing.jacoco.tasks.JacocoReport>("jacocoTestReport") {
    group = "verification"
    description = "Generates JaCoCo coverage report (domain + data only) from JVM tests"
    dependsOn(jvmTest)
    executionData.from(jacocoExecFile)
    sourceDirectories.from(files(kotlin.sourceSets.getByName("commonMain").kotlin.srcDirs))
    classDirectories.from(
        jvmMainClasses.map { dir ->
            fileTree(dir) {
                exclude(coverageExcludes)
            }
        }
    )
    reports {
        html.required.set(true)
        xml.required.set(true)
    }
}

tasks.register<org.gradle.testing.jacoco.tasks.JacocoCoverageVerification>("jacocoTestCoverageVerification") {
    group = "verification"
    description = "Fails if line coverage (domain + data) is below 67%"
    dependsOn(tasks.named("jacocoTestReport"))
    executionData.from(jacocoExecFile)
    sourceDirectories.from(files(kotlin.sourceSets.getByName("commonMain").kotlin.srcDirs))
    classDirectories.from(
        jvmMainClasses.map { dir ->
            fileTree(dir) {
                exclude(coverageExcludes)
            }
        }
    )
    violationRules {
        rule {
            limit {
                minimum = "0.67".toBigDecimal()
                counter = "LINE"
            }
        }
    }
}

tasks.named("check") {
    dependsOn(tasks.named("jacocoTestCoverageVerification"))
}

