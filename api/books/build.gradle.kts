plugins {
    id("homebookkeeper.kmp.library")
}

kotlin {
    sourceSets {
        commonMain.dependencies {
            api(project(":core:database"))
            api(libs.kotlinx.coroutines.core)
        }
        commonTest.dependencies {
            implementation(kotlin("test"))
        }
    }
}
