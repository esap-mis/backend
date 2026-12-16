dependencies {
    implementation(project(":modules:jpa-model-common"))
    implementation("org.springframework.boot:spring-boot-starter-kafka")
}

tasks.jar {
    enabled = true
}