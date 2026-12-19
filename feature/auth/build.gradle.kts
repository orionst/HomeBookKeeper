plugins {
    id("homebookkeeper.kmp.compose")
}

kotlin {
    android {
        androidResources.enable = true
    }

    sourceSets {
        commonMain.dependencies {
            api(project(":api:auth"))
            api(project(":common"))
            api(project(":core:firebase"))
            implementation(project(":ui:messages"))
            implementation(libs.cmp.foundation)
            implementation(libs.cmp.material3)
            implementation(libs.cmp.icons)
            implementation(libs.cmp.resources)
            implementation(libs.kotlinx.coroutines.core)
        }
        getByName("desktopMain").dependencies {
            implementation(libs.keyring)
        }
        getByName("desktopTest").dependencies {
            implementation(kotlin("test"))
            implementation(compose.desktop.currentOs)
            implementation(libs.cmp.test)
        }
    }
}

compose.resources {
    publicResClass = true
    packageOfResClass = "com.orionst.homebookkeeper.feature.auth.resources"
}
