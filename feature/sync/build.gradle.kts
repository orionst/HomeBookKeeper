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
            api(project(":common"))
            api(project(":core:database"))
            api(project(":core:firebase"))
            implementation(project(":ui:messages"))
            implementation(libs.cmp.foundation)
            implementation(libs.cmp.material3)
            implementation(libs.cmp.resources)
            implementation(libs.kotlinx.coroutines.core)
        }
        commonTest.dependencies {
            implementation(kotlin("test"))
            implementation(libs.kotlinx.coroutines.test)
        }
        getByName("desktopTest").dependencies {
            implementation(compose.desktop.currentOs)
            implementation(libs.cmp.test)
        }
    }
}

compose.resources {
    publicResClass = true
    packageOfResClass = "com.orionst.homebookkeeper.feature.sync.resources"
}
