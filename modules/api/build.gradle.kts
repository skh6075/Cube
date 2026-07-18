plugins {
    id("cube.shared")
    id("cube.publish")
}

dependencies {
    api(libs.bundles.logging)
    api(libs.bundles.bedrock)
    api(libs.bundles.jackson)
    api(libs.kotlin.stdlib)
    api(libs.kotlin.reflect)
    api(libs.kotlinx.serialization.json)
    api(libs.guava)
    api(libs.lombok)
    annotationProcessor(libs.lombok)
}