plugins {
    id("java")
}

group = "ru.koshkin"
version = "unspecified"

repositories {
    mavenCentral()
}

dependencies {

    implementation(project(":hw22-cache"))
    compileOnly(libs.lombok)
    annotationProcessor(libs.lombok)
    implementation(libs.logback)
    implementation("org.hibernate.orm:hibernate-core:7.4.17.Final")
    implementation("org.postgresql:postgresql:42.7.15")
    implementation("org.flywaydb:flyway-core:12.6.2")
    runtimeOnly("org.flywaydb:flyway-database-postgresql:12.6.2")

    testImplementation(libs.bundles.testImpl)
    testImplementation(libs.testcontainers.postgres)
    testImplementation("com.h2database:h2:2.5.252")
}

tasks.test {
    useJUnitPlatform()
}