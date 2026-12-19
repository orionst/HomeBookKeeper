plugins {
    id("homebookkeeper.kmp.compose")
}

kotlin {
    sourceSets {
        commonMain.dependencies {
            implementation(libs.cmp.foundation)
            implementation(libs.cmp.material3)
        }
    }
}
