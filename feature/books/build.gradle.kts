plugins {
    id("homebookkeeper.kmp.compose")
}

kotlin {
    android {
        androidResources.enable = true
    }

    sourceSets {
        commonMain.dependencies {
            api(project(":api:books"))
            api(project(":api:photos"))
            implementation(project(":core:uikit"))
            implementation(project(":ui:messages"))
            implementation(libs.cmp.foundation)
            implementation(libs.cmp.material3)
            implementation(libs.cmp.icons)
            implementation(libs.cmp.adaptive)
            implementation(libs.cmp.preview)
            implementation(libs.cmp.resources)
            implementation(libs.cmp.viewmodel)
            implementation(libs.cmp.lifecycle)
            implementation(libs.kotlinx.coroutines.core)
            implementation(libs.coil.compose)
            implementation(libs.coil.network)
        }
        commonTest.dependencies {
            implementation(kotlin("test"))
            implementation(libs.kotlinx.coroutines.test)
        }
        androidMain.dependencies {
            implementation(libs.androidx.activity.compose)
        }
        getByName("desktopMain").dependencies {
            implementation(libs.cmp.backhandler)
        }
        getByName("desktopTest").dependencies {
            implementation(compose.desktop.currentOs)
            implementation(libs.cmp.test)
        }
    }
}

compose.resources {
    publicResClass = true
    packageOfResClass = "com.orionst.homebookkeeper.feature.books.resources"
}
