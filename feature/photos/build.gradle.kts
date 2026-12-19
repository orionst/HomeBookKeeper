plugins {
    id("homebookkeeper.kmp.compose")
}

kotlin {
    android {
        androidResources.enable = true
    }

    sourceSets {
        commonMain.dependencies {
            api(project(":api:photos"))
            api(project(":common"))
            api(project(":core:database"))
            api(project(":core:firebase"))
            api(libs.okio)
            implementation(project(":ui:messages"))
            implementation(libs.cmp.resources)
            implementation(libs.cmp.runtime)
            implementation(libs.cmp.viewmodel.core)
            implementation(libs.kotlinx.coroutines.core)
        }
        commonTest.dependencies {
            implementation(kotlin("test"))
            implementation(libs.kotlinx.coroutines.test)
        }
        getByName("desktopMain").dependencies {
            implementation(compose.desktop.currentOs)
            implementation(libs.cmp.foundation)
            implementation(libs.cmp.material3)
            implementation(libs.cmp.lifecycle)
            implementation(libs.opencv)
        }
        getByName("desktopTest").dependencies {
            implementation(libs.cmp.test)
        }
    }
}

compose.resources {
    publicResClass = true
    packageOfResClass = "com.orionst.homebookkeeper.feature.photos.resources"
}
