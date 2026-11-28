pluginManagement {
    plugins {
        java
        kotlin("jvm") version "2.4.21" apply false
        kotlin("plugin.spring") version "2.4.21" apply false
        kotlin("kapt") version "2.4.21" apply false
        id("org.springframework.boot") version "4.2.0" apply false
        id("io.spring.dependency-management") version "1.1.7" apply false
        kotlin("plugin.lombok") version "2.4.21"
    }
}

rootProject.name = "backend"

include(":esap-core")
include(":notification-service")