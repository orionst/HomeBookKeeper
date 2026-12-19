plugins {
    id("homebookkeeper.kmp.compose")
}

kotlin {
    android {
        androidResources.enable = true
    }

    sourceSets {
        commonMain.dependencies {
            api(project(":common"))
            api(libs.cmp.resources)
            implementation(libs.cmp.foundation)
            implementation(libs.cmp.material3)
        }
    }
}

compose.resources {
    publicResClass = true
    packageOfResClass = "com.orionst.homebookkeeper.ui.messages.resources"
}
