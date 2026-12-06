plugins {
    `java-library`
    kotlin("jvm")
}

group = "app.absentmotion"
version = "0.1.0"

java {
    toolchain.languageVersion.set(JavaLanguageVersion.of(21))
    sourceCompatibility = JavaVersion.VERSION_17
    targetCompatibility = JavaVersion.VERSION_17
}

kotlin {
    jvmToolchain(21)
    compilerOptions.jvmTarget.set(org.jetbrains.kotlin.gradle.dsl.JvmTarget.JVM_17)
}

dependencies {
    implementation("org.dyn4j:dyn4j:5.0.2")
    testImplementation("junit:junit:4.13.2")
}

tasks.test {
    maxParallelForks = 1
    testLogging { events("failed", "skipped") }
}
