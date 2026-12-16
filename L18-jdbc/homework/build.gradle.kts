dependencies {
    implementation(project(":L18-jdbc:demo"))
    implementation(project(":hw22-cache"))

    implementation("ch.qos.logback:logback-classic:1.4.11")
    implementation("org.flywaydb:flyway-core:12.6.2")
    implementation("org.postgresql:postgresql:42.7.10")
    compileOnly(libs.lombok)
    annotationProcessor(libs.lombok)
}
