plugins {
    `kotlin-dsl`
}

fun pluginArtifact(plugin: Provider<PluginDependency>) = plugin.map {
    "${it.pluginId}:${it.pluginId}.gradle.plugin:${it.version}"
}

dependencies {
    compileOnly(pluginArtifact(libs.plugins.kotlin.multiplatform))
    compileOnly(pluginArtifact(libs.plugins.android.kmp))
}

gradlePlugin {
    plugins {
        register("kmpLibrary") {
            id = "homebookkeeper.kmp.library"
            implementationClass = "KmpLibraryPlugin"
        }
        register("kmpCompose") {
            id = "homebookkeeper.kmp.compose"
            implementationClass = "KmpComposePlugin"
        }
    }
}
