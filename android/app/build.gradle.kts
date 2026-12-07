import java.net.URI

plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.compose)
    alias(libs.plugins.serialization)
    alias(libs.plugins.ksp)
    alias(libs.plugins.hilt)
}

val apiUrl = URI(providers.gradleProperty("ticketscan.apiUrl").orElse("http://10.0.2.2:8000/").get())
require(apiUrl.scheme in setOf("http", "https") && apiUrl.host != null &&
    apiUrl.userInfo == null && apiUrl.query == null && apiUrl.fragment == null &&
    apiUrl.path.endsWith("/")
) {
    "ticketscan.apiUrl debe ser una URL HTTP o HTTPS terminada en /"
}

android {
    namespace = "com.upchiapas.ticketscan"
    compileSdk {
        version = release(37)
    }

    defaultConfig {
        applicationId = "com.upchiapas.ticketscan"
        minSdk = 26
        targetSdk = 37
        versionCode = 1
        versionName = "1.0"
        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
        buildConfigField("String", "API_URL", "\"${apiUrl.toASCIIString()}\"")
    }

    buildFeatures {
        compose = true
        buildConfig = true
    }
}

dependencies {
    implementation(platform(libs.compose.bom))
    implementation(libs.compose.material3)
    implementation(libs.activity.compose)
    implementation(libs.androidx.core)
    implementation(libs.lifecycle.compose)
    implementation(libs.lifecycle.viewmodel)
    implementation(libs.datastore)
    implementation(libs.navigation)
    implementation(libs.hilt.android)
    implementation(libs.hilt.navigation.compose)
    ksp(libs.hilt.compiler)
    implementation(libs.retrofit)
    implementation(libs.retrofit.serialization)
    implementation(libs.serialization)
    implementation(libs.room.runtime)
    ksp(libs.room.compiler)
    testImplementation(libs.junit)
    androidTestImplementation(libs.junit)
    androidTestImplementation(libs.androidx.test.runner)
}
