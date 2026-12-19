import com.android.build.api.dsl.KotlinMultiplatformAndroidLibraryTarget
import org.gradle.api.Plugin
import org.gradle.api.Project
import org.gradle.api.plugins.ExtensionAware
import org.gradle.kotlin.dsl.configure
import org.jetbrains.kotlin.gradle.dsl.JvmTarget
import org.jetbrains.kotlin.gradle.dsl.KotlinMultiplatformExtension

class KmpLibraryPlugin : Plugin<Project> {
    override fun apply(target: Project) {
        target.pluginManager.apply("org.jetbrains.kotlin.multiplatform")
        target.pluginManager.apply("com.android.kotlin.multiplatform.library")

        target.extensions.configure<KotlinMultiplatformExtension> {
            (this as ExtensionAware).extensions.configure<KotlinMultiplatformAndroidLibraryTarget> {
                namespace = "com.orionst.homebookkeeper" + target.path.replace(':', '.')
                compileSdk = 37
                minSdk = 27
                compilerOptions.jvmTarget.set(JvmTarget.JVM_11)
                withHostTestBuilder {}.configure {}
            }
            jvm("desktop") {
                compilerOptions.jvmTarget.set(JvmTarget.JVM_21)
            }
        }
    }
}
