plugins {
    `kotlin-dsl`
    `maven-publish`
}

dependencies {
    implementation(libs.kotlin.gradle.plugin)
    implementation(libs.kotlin.serialization)
    implementation(libs.shadow.gradle.plugin)
    api(gradleApi())
}

gradlePlugin {
    plugins {
        register("cube-dependency-handler-extensions") {
            id = "cube.dependency-handler-extensions"
            implementationClass = "DependencyHandlerExtensions"
        }
        register("cube-runtime-dependency-relocator") {
            id = "cube.runtime-dependency-relocator"
            implementationClass = "RuntimeDependencyRelocator"
        }
    }
}