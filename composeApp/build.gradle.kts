plugins {
    id("homebookkeeper.kmp.compose")
}

kotlin {
    android {
        namespace = "com.orionst.homebookkeeper.shared"
        androidResources.enable = true
    }

    sourceSets {
        commonMain.dependencies {
            api(project(":api:auth"))
            api(project(":api:books"))
            api(project(":api:photos"))
            api(project(":feature:auth"))
            api(project(":feature:books"))
            api(project(":feature:family"))
            api(project(":feature:photos"))
            api(project(":feature:scanner"))
            api(project(":feature:sync"))
            implementation(project(":common"))
            implementation(project(":core:database"))
            implementation(project(":core:firebase"))
            implementation(project(":core:uikit"))
            implementation(project(":ui:messages"))
            implementation(libs.cmp.foundation)
            implementation(libs.cmp.resources)
            implementation(libs.cmp.material3)
            implementation(libs.cmp.icons)
            implementation(libs.cmp.viewmodel)
            implementation(libs.cmp.lifecycle)
            implementation(libs.kotlinx.coroutines.core)
            implementation(libs.ktor.okhttp)
            implementation(libs.okio)
        }
        getByName("desktopMain").dependencies {
            implementation(compose.desktop.currentOs)
            implementation(libs.kotlinx.coroutines.swing)
        }
        getByName("desktopTest").dependencies {
            implementation(kotlin("test"))
            implementation(libs.kotlinx.coroutines.test)
            implementation(libs.cmp.test)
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
