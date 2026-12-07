import com.google.gms.googleservices.GoogleServicesPlugin.MissingGoogleServicesStrategy
import java.net.URI
import java.util.Properties

plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.compose)
    alias(libs.plugins.serialization)
    alias(libs.plugins.ksp)
    alias(libs.plugins.hilt)
    alias(libs.plugins.google.services)
}

googleServices {
    missingGoogleServicesStrategy = MissingGoogleServicesStrategy.WARN
}

fun ticketScanApiUrl(value: String): String {
    val url = URI(value)
    require(url.scheme in setOf("http", "https") && url.host != null &&
        url.userInfo == null && url.query == null && url.fragment == null &&
        url.path.endsWith("/")
    ) {
        "ticketscan.apiUrl debe ser una URL HTTP o HTTPS terminada en /"
    }
    return url.toASCIIString()
}

val apiUrlOverride = providers.gradleProperty("ticketscan.apiUrl").orNull
val apiUrl = ticketScanApiUrl(apiUrlOverride ?: "http://10.0.2.2:8000/")
val localProperties = Properties().apply {
    providers.fileContents(rootProject.layout.projectDirectory.file("local.properties"))
        .asText.orNull?.reader()?.use { load(it) }
}
val debugApiUrl = ticketScanApiUrl(apiUrlOverride ?: localProperties.getProperty("ticketscan.apiUrl") ?: apiUrl)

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
        for (channel in listOf("EMAIL", "PHONE", "WHATSAPP")) {
            val value = providers.gradleProperty("ticketscan.support" + channel).orElse("").get()
            buildConfigField("String", "SUPPORT_" + channel, groovy.json.JsonOutput.toJson(value))
        }
        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
        buildConfigField("String", "API_URL", "\"$apiUrl\"")
    }

    buildTypes {
        getByName("debug") {
            buildConfigField("String", "API_URL", "\"$debugApiUrl\"")
        }
    }

    buildFeatures {
        compose = true
        buildConfig = true
    }
}

dependencies {
    implementation(libs.camera.camera2)
    implementation(libs.camera.lifecycle)
    implementation(libs.camera.view)
    implementation(libs.mlkit.text)
    implementation(platform(libs.firebase.bom))
    implementation(libs.firebase.messaging)
    implementation(libs.firebase.analytics)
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
