dependencies {
    implementation ("ch.qos.logback:logback-classic:1.4.11")
    implementation("org.flywaydb:flyway-core:12.6.2")
    implementation("com.zaxxer:HikariCP:7.0.2")
    implementation("org.postgresql:postgresql:42.7.10")

    implementation("org.xerial:sqlite-jdbc:3.50.3.0")

    runtimeOnly("org.flywaydb:flyway-database-postgresql:12.6.2")

    testImplementation("org.junit.jupiter:junit-jupiter-engine:5.11.4")
    testImplementation("org.junit.jupiter:junit-jupiter-params:5.11.4")
    testImplementation("org.assertj:assertj-core:3.27.7")
    testImplementation("org.mockito:mockito-junit-jupiter:5.23.0")

    testImplementation("org.testcontainers:junit-jupiter:1.21.4")
    testImplementation("org.testcontainers:postgresql:1.21.4")
}

