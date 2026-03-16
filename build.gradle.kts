plugins {
    kotlin("jvm") version "2.0.21"
}

repositories {
    maven("https://repo.maven.apache.org/maven2/")
}

dependencies {
    testImplementation(kotlin("test"))
    testImplementation("io.mockk:mockk:1.13.10")
}

tasks.withType<org.jetbrains.kotlin.gradle.tasks.KotlinCompile> {
    kotlinOptions {
        freeCompilerArgs += listOf("-Xjvm-default=all")
    }
    jvmTargetValidationMode = org.jetbrains.kotlin.gradle.dsl.jvm.JvmTargetValidationMode.WARNING
}

tasks.test {
    useJUnitPlatform()
    testLogging {
        showStandardStreams = true
    }
    jvmArgs("-Dfile.encoding=UTF-8")
    systemProperty("file.encoding", "UTF-8")
}

kotlin {
    jvmToolchain(21)
}
