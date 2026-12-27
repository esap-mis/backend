import org.jetbrains.kotlin.gradle.plugin.KaptExtension
import org.jetbrains.kotlin.gradle.tasks.KotlinCompile

plugins {
    java
    kotlin("jvm") version "2.4.21" apply false
    kotlin("plugin.spring") version "2.4.21" apply false
    kotlin("plugin.jpa") version "2.4.21" apply false
    kotlin("kapt") version "2.4.21" apply false
    kotlin("plugin.lombok") version "2.4.21" apply false
    id("org.springframework.boot") version "4.2.0" apply false
    id("io.spring.dependency-management") version "1.1.7" apply false
    id("org.graalvm.buildtools.native") version "0.10.6" apply false
}

allprojects {
    group = "ru.javavlsu.kb"
    version = "1.0.0"

    repositories {
        mavenCentral()
    }
}

extra["springAiVersion"] = "2.1.0"

subprojects {
    apply(plugin = "java")
    apply(plugin = "org.jetbrains.kotlin.jvm")
    apply(plugin = "org.jetbrains.kotlin.plugin.spring")
    apply(plugin = "org.jetbrains.kotlin.plugin.jpa")
    apply(plugin = "org.jetbrains.kotlin.kapt")
    apply(plugin = "io.spring.dependency-management")

    dependencies {
        implementation(platform("org.springframework.boot:spring-boot-dependencies:4.2.0"))
        implementation(platform("org.springframework.ai:spring-ai-bom:${property("springAiVersion")}"))
        annotationProcessor(platform("org.springframework.boot:spring-boot-dependencies:4.2.0"))

        implementation("org.springframework.boot:spring-boot-starter-flyway")
        implementation("org.flywaydb:flyway-database-postgresql")
        implementation("org.jetbrains.kotlin:kotlin-reflect")

        // Mapstruct
        implementation("org.mapstruct:mapstruct:1.6.3")
        annotationProcessor("org.mapstruct:mapstruct-processor:1.6.3")

        compileOnly("org.projectlombok:lombok")
        annotationProcessor("org.projectlombok:lombok")
        annotationProcessor("org.projectlombok:lombok-mapstruct-binding:0.2.0")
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