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
        val firebaseFile = project.file("google-services.json")
        if (firebaseFile.isFile) {
            val firebase = groovy.json.JsonSlurper().parse(firebaseFile) as Map<*, *>
            val info = firebase["project_info"] as Map<*, *>
            val clients = firebase["client"] as List<*>
            val client = clients.map { it as Map<*, *> }.first {
                val ci = it["client_info"] as Map<*, *>
                (ci["android_client_info"] as Map<*, *>)["package_name"] == "com.upchiapas.ticketscan"
            }
            val ci = client["client_info"] as Map<*, *>
            val key = (client["api_key"] as List<*>).first() as Map<*, *>
            resValue("string", "google_app_id", ci["mobilesdk_app_id"].toString())
            resValue("string", "google_api_key", key["current_key"].toString())
            resValue("string", "gcm_defaultSenderId", info["project_number"].toString())
            resValue("string", "project_id", info["project_id"].toString())
        }
        for (channel in listOf("EMAIL", "PHONE", "WHATSAPP")) {
            val value = providers.gradleProperty("ticketscan.support" + channel).orElse("").get()
            buildConfigField("String", "SUPPORT_" + channel, groovy.json.JsonOutput.toJson(value))
        }
        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
        buildConfigField("String", "API_URL", "\"${apiUrl.toASCIIString()}\"")
    }

    buildFeatures {
        compose = true
        buildConfig = true
        resValues = true
    }
}

dependencies {
    implementation(libs.camera.camera2)
    implementation(libs.camera.lifecycle)
    implementation(libs.camera.view)
    implementation(libs.mlkit.text)
    implementation(libs.firebase.messaging)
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
