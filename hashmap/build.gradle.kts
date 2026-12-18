plugins {
    id("java-conventions")
}

group = "uz.goldeer"
version = "1.0-SNAPSHOT"

dependencies {
    testImplementation("net.jqwik:jqwik:1.10.2")
}

tasks.withType<JavaCompile>().configureEach {
    options.compilerArgs.add("-parameters")
}