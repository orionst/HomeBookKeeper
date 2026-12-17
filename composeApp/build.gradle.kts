import java.util.Properties

plugins {
    alias(libs.plugins.kotlin.multiplatform)
    alias(libs.plugins.android.kmp)
    alias(libs.plugins.compose.multiplatform)
    alias(libs.plugins.kotlin.compose)
}

abstract class GenerateFirebaseSecrets : DefaultTask() {
    @get:Input
    abstract val apiKey: Property<String>

    @get:OutputDirectory
    abstract val outputDirectory: DirectoryProperty

    @TaskAction
    fun generate() {
        val key = apiKey.get()
        if (key.isEmpty()) {
            logger.warn("Firebase API key is not set: requests to homelibrary-debug will fail.")
        }

        val file = outputDirectory
            .file("com/orionst/homebookkeeper/core/network/FirebaseSecrets.kt")
            .get()
            .asFile
        file.parentFile.mkdirs()
        file.writeText(
            """
            |package com.orionst.homebookkeeper.core.network
            |
            |internal const val FIREBASE_API_KEY: String = "$key"
            |
            """.trimMargin(),
        )
    }
}

val firebaseApiKey = providers.environmentVariable("HBK_FIREBASE_API_KEY")
    .orElse(
        providers.fileContents(rootProject.layout.projectDirectory.file("local.properties"))
            .asText
            .map { text ->
                Properties()
                    .apply { load(text.reader()) }
                    .getProperty("firebase.apiKey")
                    .orEmpty()
            },
    )
    .orElse("")

val generateFirebaseSecrets = tasks.register<GenerateFirebaseSecrets>("generateFirebaseSecrets") {
    apiKey.set(firebaseApiKey)
    outputDirectory.set(layout.buildDirectory.dir("generated/firebaseSecrets/commonMain/kotlin"))
}

tasks.matching { it.name == "prepareKotlinIdeaImport" }.configureEach {
    dependsOn(generateFirebaseSecrets)
}

kotlin {
    android {
        namespace = "com.orionst.homebookkeeper.shared"
        compileSdk = 37
        minSdk = 27
        compilerOptions.jvmTarget.set(org.jetbrains.kotlin.gradle.dsl.JvmTarget.JVM_11)
        androidResources.enable = true
        withHostTestBuilder {}.configure {}
    }
    jvm("desktop") {
        compilerOptions.jvmTarget.set(org.jetbrains.kotlin.gradle.dsl.JvmTarget.JVM_21)
    }

    sourceSets {
        commonMain.configure {
            kotlin.srcDir(generateFirebaseSecrets.flatMap { it.outputDirectory })
        }
        commonMain.dependencies {
            implementation(project(":core:database"))
            implementation(project(":core:uikit"))
            implementation(libs.cmp.foundation)
            implementation(libs.cmp.preview)
            implementation(libs.cmp.resources)
            implementation(libs.cmp.material3)
            implementation(libs.cmp.icons)
            implementation(libs.cmp.adaptive)
            implementation(libs.cmp.viewmodel)
            implementation(libs.cmp.lifecycle)
            implementation(libs.kotlinx.coroutines.core)
            api(libs.okio)
            implementation(libs.ktor.core)
            implementation(libs.ktor.okhttp)
            implementation(libs.json)
            implementation(libs.coil.compose)
            implementation(libs.coil.network)
        }
        commonTest.dependencies {
            implementation(kotlin("test"))
            implementation(libs.kotlinx.coroutines.test)
            implementation(libs.ktor.mock)
        }
        androidMain.dependencies {
            implementation(libs.androidx.activity.compose)
        }
        getByName("desktopTest").dependencies {
            implementation(libs.cmp.test)
        }
        getByName("desktopMain") {
            dependencies {
                implementation(compose.desktop.currentOs)
                implementation(libs.cmp.backhandler)
                implementation(libs.opencv)
                implementation(libs.keyring)
                implementation(libs.tesseract.desktop)
                implementation(libs.kotlinx.coroutines.swing)
            }
        }
    }
}

dependencies {
    "androidRuntimeClasspath"(libs.cmp.tooling)
}

tasks.withType<Test>().configureEach {
    inputs.property("firebaseEmulators", providers.environmentVariable("HBK_EMULATORS").orElse("0"))
    inputs.property("androidBridge", providers.environmentVariable("HBK_BRIDGE").orElse(""))
}

compose.resources {
    packageOfResClass = "com.orionst.homebookkeeper.resources"
}

val desktopJdk = extensions.getByType<JavaToolchainService>().launcherFor {
    languageVersion.set(JavaLanguageVersion.of(21))
}

compose.desktop {
    application {
        javaHome = desktopJdk.get().metadata.installationPath.asFile.absolutePath
        mainClass = "com.orionst.homebookkeeper.MainKt"
        nativeDistributions {
            packageName = "HomeBookKeeper"
            packageVersion = "1.0.0"
            modules(
                "java.sql",
                "jdk.unsupported",
                "jdk.crypto.ec",
                "java.logging",
                "java.naming",
                "java.security.jgss",
                "java.management",
                "java.net.http",
            )
            macOS {
                bundleID = "com.orionst.homebookkeeper"
                infoPlist {
                    extraKeysRawXml =
                        """
                        <key>NSCameraUsageDescription</key>
                        <string>Capture book covers for your library and recognize their text.</string>
                        """
                            .trimIndent()
                }
            }
        }
    }
}
