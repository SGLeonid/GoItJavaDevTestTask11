plugins {
    id("java")
    id("war")
}

group = "org.forestwizard"
version = "1.0-SNAPSHOT"

repositories {
    mavenCentral()
}

dependencies {
    testImplementation(platform("org.junit:junit-bom:6.0.0"))
    testImplementation("org.junit.jupiter:junit-jupiter")
    testRuntimeOnly("org.junit.platform:junit-platform-launcher")
    providedCompile("javax.servlet:javax.servlet-api:4.0.1")
    implementation("org.thymeleaf:thymeleaf:3.1.5.RELEASE")
}

tasks.test {
    useJUnitPlatform()
}