import java.util.Properties

plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
}

// API keys are read from local.properties (never committed, see .gitignore) or from
// environment variables in CI. They are never stored in the repository (SR11).
//   SAFE_BROWSING_API_KEY=...   Google Safe Browsing (FR04.7)
//   LLM_API_KEY=...             Claude API key for "Explain more" (FR04.11)
val localProps = Properties().apply {
    val f = rootProject.file("local.properties")
    if (f.exists()) f.inputStream().use { load(it) }
}
fun secret(name: String): String = (localProps.getProperty(name) ?: System.getenv(name) ?: "").trim()

android {
    namespace = "com.sahih"
    compileSdk = 34

    defaultConfig {
        applicationId = "com.sahih"
        minSdk = 24
        targetSdk = 34
        versionCode = 2
        versionName = "0.2-prototype"

        vectorDrawables {
            useSupportLibrary = true
        }

        buildConfigField("String", "SAFE_BROWSING_API_KEY", "\"${secret("SAFE_BROWSING_API_KEY")}\"")
        buildConfigField("String", "LLM_API_KEY", "\"${secret("LLM_API_KEY")}\"")
        buildConfigField("String", "LLM_MODEL", "\"claude-opus-5-5\"")
    }

    buildTypes {
        release {
            isMinifyEnabled = false
        }
    }

    buildFeatures {
        compose = true
        buildConfig = true
    }

    composeOptions {
        kotlinCompilerExtensionVersion = "1.5.8"
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_1_8
        targetCompatibility = JavaVersion.VERSION_1_8
        isCoreLibraryDesugaringEnabled = true
    }

    kotlinOptions {
        jvmTarget = "1.8"
    }

    // The TFLite model must stay uncompressed so it can be memory-mapped.
    androidResources {
        noCompress += "tflite"
    }

    packaging {
        resources {
            excludes += setOf(
                "/META-INF/{AL2.0,LGPL2.1}",
                "META-INF/DEPENDENCIES",
                "META-INF/INDEX.LIST",
                "META-INF/LICENSE*",
                "META-INF/NOTICE*",
                "META-INF/versions/9/module-info.class",
                "META-INF/io.netty.versions.properties",
            )
        }
    }
}

dependencies {
    implementation(platform("androidx.compose:compose-bom:2024.02.00"))
    implementation("androidx.compose.ui:ui")
    implementation("androidx.compose.ui:ui-graphics")
    implementation("androidx.compose.ui:ui-tooling-preview")
    implementation("androidx.compose.material3:material3")
    implementation("androidx.compose.material:material-icons-extended")
    implementation("androidx.activity:activity-compose:1.8.2")
    implementation("androidx.navigation:navigation-compose:2.7.7")
    implementation("androidx.core:core-ktx:1.12.0")
    implementation("androidx.lifecycle:lifecycle-runtime-ktx:2.7.0")
    implementation("androidx.lifecycle:lifecycle-viewmodel-compose:2.7.0")

    // Scam alerts (FR08.1)
    implementation("com.squareup.retrofit2:retrofit:2.11.0")
    implementation("com.squareup.retrofit2:converter-simplexml:2.11.0")

    // On-device AI (SR01): OCR (FR04.2), language ID (FR04.4), TFLite classifier (FR04.6)
    implementation("com.google.mlkit:text-recognition:16.0.1")
    implementation("com.google.mlkit:language-id:17.0.6")
    implementation("org.tensorflow:tensorflow-lite:2.16.1")
    implementation("org.jetbrains.kotlinx:kotlinx-coroutines-play-services:1.8.1")

    // Optional AI explanation (FR04.11). Official Anthropic Java SDK.
    implementation("com.anthropic:anthropic-java:3.17.0")
    coreLibraryDesugaring("com.android.tools:desugar_jdk_libs:2.0.4")

    testImplementation("junit:junit:4.13.2")
    testImplementation("org.jetbrains.kotlinx:kotlinx-coroutines-core:1.8.1")
    debugImplementation("androidx.compose.ui:ui-tooling")
}
