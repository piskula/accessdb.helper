plugins {
    id("org.springframework.boot") version "2.6.3"
}

val uiProject = project(":module-ui")

dependencies {
    implementation(project(":module-api"))
    implementation(uiProject) /* because of putting static sources into jar, can be removed */

    implementation("org.springframework.boot:spring-boot-starter-jdbc")
    implementation("org.springframework.boot:spring-boot-starter-web")
    // pagination
    implementation("org.springframework.data:spring-data-commons")
    implementation("com.fasterxml.jackson.module:jackson-module-kotlin")
    implementation("org.jetbrains.kotlin:kotlin-reflect")
    implementation("org.jetbrains.kotlin:kotlin-stdlib-jdk8")
    implementation("net.sf.ucanaccess:ucanaccess:5.0.1")

    // make swagger documentation available
    implementation("org.springdoc:springdoc-openapi-ui:1.6.11")

    // excel export
    implementation("org.apache.poi:poi-ooxml:5.2.3")

    testImplementation("org.springframework.boot:spring-boot-starter-test")
}

val frontendDestination = "src/main/resources/static"
// extend cleanup also to angular build directory
tasks.clean {
    doFirst { delete(frontendDestination) }
}

val copyFrontend = tasks.create("copyFrontend", Copy::class) {
    from("${uiProject.buildDir}/generated-resources/static")
    into(frontendDestination)
}

copyFrontend.dependsOn += tasks.getByPath(":module-ui:npmBuild")

tasks.processResources {
    dependsOn(copyFrontend)
}
