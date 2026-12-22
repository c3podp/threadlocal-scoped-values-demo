plugins {
    java
}

group = "com.example"
version = "1.0.0"

java {
    toolchain {
        // Scoped Values are final in Java 25 (JEP 506) — no preview flag needed.
        languageVersion = JavaLanguageVersion.of(25)
    }
}

repositories {
    mavenLocal()
    mavenCentral()
}

dependencies {
    testImplementation(platform("org.junit:junit-bom:5.11.4"))
    testImplementation("org.junit.jupiter:junit-jupiter")
    testRuntimeOnly("org.junit.platform:junit-platform-launcher")
}

tasks.test {
    useJUnitPlatform()
    testLogging {
        events("passed", "failed", "skipped")
    }
}

tasks.wrapper {
    validateDistributionUrl = false
}
