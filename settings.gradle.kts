rootProject.name = "backend"

include(":modules:jpa-model-common")
project(":modules:jpa-model-common").projectDir = file("modules/jpa-model-common")

include(":modules:validator-module")
project(":modules:validator-module").projectDir = file("modules/validator-module")

include(":modules:kafka-events-common")
project(":modules:kafka-events-common").projectDir = file("modules/kafka-events-common")

include(":modules:logging-aspect")
project(":modules:logging-aspect").projectDir = file("modules/logging-aspect")

include(":modules:outbox-module")
project(":modules:outbox-module").projectDir = file("modules/outbox-module")

include(":services:esap-core")
project(":services:esap-core").projectDir = file("services/esap-core")

include(":services:notification-service")
project(":services:notification-service").projectDir = file("services/notification-service")

include("services:api-gateway")
project(":services:api-gateway").projectDir = file("services/api-gateway")

include("services:auth-service")
project(":services:auth-service").projectDir = file("services/auth-service")