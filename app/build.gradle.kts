import org.jetbrains.kotlin.gradle.dsl.JvmTarget

plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
}

// The Play Store signing key comes from GitHub secrets (see README). Without it, only the test APK is built.
val keystorePath: String? = System.getenv("MES_KEYSTORE")
val hasReleaseKey = keystorePath != null && file(keystorePath).exists()

android {
    namespace = "com.makeemsmile.app"
    compileSdk = 36

    defaultConfig {
        applicationId = "com.makeemsmile.app"
        minSdk = 26
        targetSdk = 36
        // Every GitHub build gets a higher number automatically (Google Play requires it to go up).
        versionCode = System.getenv("GITHUB_RUN_NUMBER")?.toIntOrNull() ?: 1
        versionName = "1.0"
    }

    signingConfigs {
        if (hasReleaseKey) {
            create("release") {
                storeFile = file(keystorePath!!)
                storePassword = System.getenv("MES_STORE_PASSWORD")
                keyAlias = System.getenv("MES_KEY_ALIAS")
                keyPassword = System.getenv("MES_KEY_PASSWORD")
            }
        }
    }

    buildTypes {
        release {
            isMinifyEnabled = false
            if (hasReleaseKey) signingConfig = signingConfigs.getByName("release")
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }

    // MediaPipe memory-maps the model file, and the grenade sounds are played straight from the app
    // package, so both must stay uncompressed.
    androidResources {
        noCompress += listOf("task", "ogg", "mp3", "m4a", "wav")
    }
}

kotlin {
    compilerOptions {
        jvmTarget.set(JvmTarget.JVM_17)
    }
}

dependencies {
    val camerax = "1.4.2"
    implementation("androidx.camera:camera-core:$camerax")
    implementation("androidx.camera:camera-camera2:$camerax")
    implementation("androidx.camera:camera-lifecycle:$camerax")
    implementation("androidx.camera:camera-view:$camerax")
    implementation("androidx.activity:activity-ktx:1.10.1")
    implementation("androidx.core:core-ktx:1.16.0")
    implementation("com.google.mediapipe:tasks-vision:0.10.26")
}
