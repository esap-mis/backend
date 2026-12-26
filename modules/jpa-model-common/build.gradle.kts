dependencies {
    implementation(project(":modules:validator-module"))
    implementation(project(":modules:outbox-module"))

    implementation("org.springframework.boot:spring-boot-starter-data-jpa")
    implementation("org.springframework.boot:spring-boot-starter-validation")
}

tasks.jar {
    enabled = true
}