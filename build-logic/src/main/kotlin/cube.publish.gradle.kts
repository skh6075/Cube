plugins {
    `maven-publish`
}

val sourcesJar by tasks.registering(Jar::class) {
    from((project.extensions.getByName("sourceSets") as SourceSetContainer)["main"].allSource)
    archiveClassifier.set("sources")
}