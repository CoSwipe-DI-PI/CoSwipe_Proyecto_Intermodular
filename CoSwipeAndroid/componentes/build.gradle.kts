plugins {
    id("com.android.library")
    id("org.jetbrains.kotlin.android")
    id("org.jetbrains.kotlin.plugin.compose")
    id("de.mannodermaus.android-junit") version "2.0.2"
    id("org.jetbrains.dokka")
}

version = "1.0"
android {
    namespace = "com.coswipe.componentes"
    compileSdk = 36
    defaultConfig {
        minSdk = 26
        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }
    buildFeatures { compose = true }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
}
kotlin { jvmToolchain(17) }
dependencies {
    implementation(platform("androidx.compose:compose-bom:2025.10.01"))
    api("androidx.compose.ui:ui")
    api("androidx.compose.runtime:runtime")
    implementation("androidx.compose.foundation:foundation")
    implementation("androidx.compose.material3:material3")
    testImplementation(platform("org.junit:junit-bom:5.14.1"))
    testImplementation("org.junit.jupiter:junit-jupiter-api")
    testRuntimeOnly("org.junit.jupiter:junit-jupiter-engine")
    testRuntimeOnly("org.junit.platform:junit-platform-launcher")
    androidTestImplementation(platform("org.junit:junit-bom:5.14.1"))
    androidTestImplementation("org.junit.jupiter:junit-jupiter-api")
    androidTestImplementation(platform("androidx.compose:compose-bom:2025.10.01"))
    androidTestImplementation("androidx.compose.ui:ui-test-android")
    androidTestImplementation("androidx.test:runner:1.6.2")
    debugImplementation("androidx.compose.ui:ui-test-manifest")

}
    // Genera coswipe-componentes-1.0.jar con el código compilado de los componentes,
    // para usarlo en otros proyectos Android con Jetpack Compose.
    tasks.register<Copy>("jarComponentes") {
        group = "build"
        description = "Genera el JAR de los componentes"
        dependsOn("assembleRelease")
        from(zipTree(layout.buildDirectory.file("outputs/aar/componentes-release.aar").get().asFile)) {
            include("classes.jar")
            rename { "coswipe-componentes-${project.version}.jar" }
        }
        into(layout.buildDirectory.dir("outputs/jar"))
}
