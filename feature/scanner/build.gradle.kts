plugins {
    id("homebookkeeper.kmp.compose")
}

kotlin {
    android {
        androidResources.enable = true
    }

    sourceSets {
        commonMain.dependencies {
            implementation(project(":core:uikit"))
            implementation(project(":ui:messages"))
            implementation(libs.cmp.foundation)
            implementation(libs.cmp.material3)
            implementation(libs.cmp.icons)
            implementation(libs.cmp.preview)
            implementation(libs.cmp.resources)
            implementation(libs.cmp.viewmodel.core)
            implementation(libs.kotlinx.coroutines.core)
            implementation(libs.okio)
        }
        commonTest.dependencies {
            implementation(kotlin("test"))
            implementation(libs.kotlinx.coroutines.test)
        }
        getByName("desktopMain").dependencies {
            implementation(libs.tesseract.desktop)
        }
        getByName("desktopTest").dependencies {
            implementation(compose.desktop.currentOs)
            implementation(libs.cmp.test)
        }
    }
}

compose.resources {
    publicResClass = true
    packageOfResClass = "com.orionst.homebookkeeper.feature.scanner.resources"
}
