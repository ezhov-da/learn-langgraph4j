plugins {
    kotlin("jvm") version "2.3.0"
}

group = "ru.ezhov"
version = "1.0-SNAPSHOT"

repositories {
    mavenCentral()
}

dependencies {
    implementation(platform("org.bsc.langgraph4j:langgraph4j-bom:1.8.22"))
    implementation("org.bsc.langgraph4j:langgraph4j-core")

    implementation("dev.langchain4j:langchain4j-open-ai:1.18.1")
    implementation("dev.langchain4j:langchain4j:1.18.1")

    testImplementation(kotlin("test"))
}

kotlin {
    jvmToolchain(17)
}

tasks.test {
    useJUnitPlatform()
}