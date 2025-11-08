plugins {
    kotlin("jvm") version "2.1.0" apply false
    id("org.springframework.boot") version "3.3.4" apply false
    id("io.spring.dependency-management") version "1.1.5" apply false
}

allprojects {
    group = "sandbox"
    version = "0.0.1-SNAPSHOT"

    repositories {
        mavenCentral()
    }
}
