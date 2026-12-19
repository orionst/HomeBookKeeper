plugins {
    id("homebookkeeper.kmp.library")
}

kotlin {
    sourceSets {
        commonMain.dependencies {
            api(libs.cmp.viewmodel.core)
            api(libs.kotlinx.coroutines.core)
        }
    }
}
