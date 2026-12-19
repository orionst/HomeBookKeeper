import java.util.Properties

plugins {
    id("homebookkeeper.kmp.library")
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
            .file("com/orionst/homebookkeeper/core/firebase/FirebaseSecrets.kt")
            .get()
            .asFile
        file.parentFile.mkdirs()
        file.writeText(
            """
            |package com.orionst.homebookkeeper.core.firebase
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
    sourceSets {
        commonMain.configure {
            kotlin.srcDir(generateFirebaseSecrets.flatMap { it.outputDirectory })
        }
        commonMain.dependencies {
            api(project(":common"))
            api(libs.ktor.core)
            api(libs.json)
            implementation(libs.kotlinx.coroutines.core)
        }
        commonTest.dependencies {
            implementation(kotlin("test"))
            implementation(libs.kotlinx.coroutines.test)
            implementation(libs.ktor.mock)
        }
    }
}
