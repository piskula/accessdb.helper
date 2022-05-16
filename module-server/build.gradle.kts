plugins {
    id("org.springframework.boot") version "2.6.3"
}

dependencies {
    implementation(project(":module-api"))

    implementation("org.springframework.boot:spring-boot-starter-jdbc")
    implementation("org.springframework.boot:spring-boot-starter-web")
    implementation("com.fasterxml.jackson.module:jackson-module-kotlin")
    implementation("org.jetbrains.kotlin:kotlin-reflect")
    implementation("org.jetbrains.kotlin:kotlin-stdlib-jdk8")
    implementation("net.sf.ucanaccess:ucanaccess:5.0.1")
    testImplementation("org.springframework.boot:spring-boot-starter-test")
}
