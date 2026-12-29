plugins {
    id("java")
}

group = "ru.koshkin"
version = "unspecified"
val jetty = libs.versions.jetty.get()
val freemarker = libs.versions.freemarker.get()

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
    implementation("org.eclipse.jetty.ee10:jetty-ee10-servlet:${jetty}")
    implementation("org.eclipse.jetty:jetty-server:${jetty}")
    implementation("org.eclipse.jetty.ee10:jetty-ee10-webapp:${jetty}")
    implementation("org.eclipse.jetty:jetty-security:${jetty}")
    implementation("org.eclipse.jetty:jetty-http:${jetty}")
    implementation("org.eclipse.jetty:jetty-io:${jetty}")
    implementation("org.eclipse.jetty:jetty-util:${jetty}")
    implementation ("org.freemarker:freemarker:${freemarker}")
    // Source: https://mvnrepository.com/artifact/com.google.code.gson/gson
    implementation("com.google.code.gson:gson:2.15.0")



    testImplementation(libs.bundles.testImpl)
    testImplementation(libs.testcontainers.postgres)
    testImplementation("com.h2database:h2:2.5.252")
}

tasks.test {
    useJUnitPlatform()
}