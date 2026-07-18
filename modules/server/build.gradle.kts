plugins {
    id("cube.shared")
    id("cube.shadow")
    application
}

application {
    mainClass.set("org.cubemc.server.Bootstrap")
}

dependencies {
    apiModule("api")
    api(libs.bundles.logging)
    api(libs.bundles.netty)
    api(libs.bundles.terminal) {
        exclude(group = "org.apache.logging.log4j", module = "log4j-core")
        exclude(group = "org.apache.logging.log4j", module = "log4j-slf4j2-impl")
        exclude(group = "org.jline", module = "jline-reader")
        exclude(group = "org.jline", module = "jline-terminal-jna")
        exclude(group = "org.jline", module = "jline-terminal")
    }
    api(libs.disruptor)
    api(libs.lombok)
    api(libs.ini4j)
    api(libs.netty.epoll)
    api(libs.netty.kqueue)

    annotationProcessor(libs.lombok)
}