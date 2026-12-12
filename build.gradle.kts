import org.jetbrains.kotlin.gradle.plugin.KaptExtension
import org.jetbrains.kotlin.gradle.tasks.KotlinCompile

plugins {
    java
    kotlin("jvm") version "2.4.21" apply false
    kotlin("plugin.spring") version "2.4.21" apply false
    kotlin("kapt") version "2.4.21" apply false
    kotlin("plugin.lombok") version "2.4.21" apply false
    id("org.springframework.boot") version "4.2.0" apply false
    id("io.spring.dependency-management") version "1.1.7" apply false
}

allprojects {
    group = "ru.javavlsu.kb"
    version = "1.0.0"

    repositories {
        mavenCentral()
    }
}

extra["springAiVersion"] = "2.1.0"
extra["gigachatVersion"] = "2.0.2"

subprojects {
    apply(plugin = "java")
    apply(plugin = "org.jetbrains.kotlin.jvm")
    apply(plugin = "org.jetbrains.kotlin.plugin.spring")
    apply(plugin = "org.jetbrains.kotlin.kapt")
    apply(plugin = "org.springframework.boot")
    apply(plugin = "io.spring.dependency-management")

    dependencies {
        implementation("org.springframework.boot:spring-boot-starter-actuator")
        implementation("org.springframework.boot:spring-boot-starter-data-jpa")
        implementation("org.springframework.boot:spring-boot-starter-security")
        implementation("org.springframework.boot:spring-boot-starter-validation")
        implementation("org.springframework.boot:spring-boot-starter-webmvc")
        implementation("org.springframework.boot:spring-boot-starter-aspectj")
        implementation("org.springframework.boot:spring-boot-starter-data-mongodb")
        implementation("org.springframework.boot:spring-boot-starter-mail")
        implementation("org.springframework.boot:spring-boot-starter-kafka")
        implementation("org.springframework.boot:spring-boot-starter-flyway")
        implementation("org.flywaydb:flyway-database-postgresql")
        implementation("org.springdoc:springdoc-openapi-starter-webmvc-ui:3.0.2")
        implementation("com.auth0:java-jwt:4.3.0")
        implementation("com.fasterxml.jackson.module:jackson-module-kotlin")
        implementation("org.jetbrains.kotlin:kotlin-reflect")

        implementation("com.google.firebase:firebase-admin:9.1.1")
        implementation("io.micrometer:micrometer-registry-prometheus")

        // Mapstruct
        implementation("org.mapstruct:mapstruct:1.6.3")
        annotationProcessor("org.mapstruct:mapstruct-processor:1.6.3")

        compileOnly("org.projectlombok:lombok")
        annotationProcessor("org.projectlombok:lombok")
        annotationProcessor("org.projectlombok:lombok-mapstruct-binding:0.2.0")

        // AI
        implementation(platform("org.springframework.boot:spring-boot-dependencies:4.2.0"))
        implementation(platform("org.springframework.ai:spring-ai-bom:${property("springAiVersion")}"))
        implementation("chat.giga:spring-ai-starter-model-gigachat:${property("gigachatVersion")}")
        implementation("org.springframework.ai:spring-ai-starter-model-chat-memory-repository-jdbc")
    }

    configurations.compileOnly {
        extendsFrom(configurations.annotationProcessor.get())
    }

    extensions.configure<KaptExtension> {
        keepJavacAnnotationProcessors = true
    }

    tasks.withType<KotlinCompile>().configureEach {
        compilerOptions {
            freeCompilerArgs.addAll("-Xjsr305=strict", "-Xannotation-default-target=param-property")
        }
    }

    tasks.withType<Test> {
        useJUnitPlatform()
    }
}