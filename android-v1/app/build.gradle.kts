import java.util.Properties

plugins {
  id("com.google.gms.google-services")
  id("com.google.firebase.crashlytics")
  alias(libs.plugins.android.application)
  alias(libs.plugins.compose.compiler)
  alias(libs.plugins.kotlin.serialization)
}

val localProperties = Properties()
val localPropertiesFile = rootProject.file("local.properties")
if (localPropertiesFile.exists()) {
  localPropertiesFile.inputStream().use { localProperties.load(it) }
}
val mapsApiKey = (localProperties.getProperty("MAPS_API_KEY") ?: System.getenv("MAPS_API_KEY") ?: "").trim()

val releaseStoreFile = (localProperties.getProperty("RELEASE_STORE_FILE") ?: System.getenv("RELEASE_STORE_FILE"))?.trim()
val releaseStorePassword = (localProperties.getProperty("RELEASE_STORE_PASSWORD") ?: System.getenv("RELEASE_STORE_PASSWORD"))?.trim()
val releaseKeyAlias = (localProperties.getProperty("RELEASE_KEY_ALIAS") ?: System.getenv("RELEASE_KEY_ALIAS"))?.trim()
val releaseKeyPassword = (localProperties.getProperty("RELEASE_KEY_PASSWORD") ?: System.getenv("RELEASE_KEY_PASSWORD"))?.trim()

val hasReleaseSigning = !releaseStoreFile.isNullOrBlank() &&
                        !releaseStorePassword.isNullOrBlank() &&
                        !releaseKeyAlias.isNullOrBlank() &&
                        !releaseKeyPassword.isNullOrBlank() &&
                        file(releaseStoreFile).exists()

android {
  namespace = "com.ryda.app"
  compileSdk = 36
  defaultConfig {
    applicationId = "com.ryda.app"
    minSdk = 26
    targetSdk = 36
    versionCode = 8
    versionName = "1.0.7"
    manifestPlaceholders["MAPS_API_KEY"] = mapsApiKey
  }

  signingConfigs {
    create("release") {
      if (hasReleaseSigning) {
        storeFile = file(releaseStoreFile!!)
        storePassword = releaseStorePassword
        keyAlias = releaseKeyAlias
        keyPassword = releaseKeyPassword
      }
    }
  }

  buildTypes {
    debug {
      buildConfigField("String", "PROD_BASE_URL", "\"\"")
      buildConfigField("Boolean", "IS_PRODUCTION", "false")
    }
    release {
      isMinifyEnabled = false
      proguardFiles(getDefaultProguardFile("proguard-android-optimize.txt"), "proguard-rules.pro")
      buildConfigField("String", "PROD_BASE_URL", "\"https://api.ryda.bhushanparab.com/api/v1/\"")
      buildConfigField("Boolean", "IS_PRODUCTION", "true")
      if (!hasReleaseSigning) {
        throw GradleException(
          "Release build failed: Missing or invalid release signing configuration. " +
          "Ensure RELEASE_STORE_FILE, RELEASE_STORE_PASSWORD, RELEASE_KEY_ALIAS, and RELEASE_KEY_PASSWORD " +
          "are properly configured in local.properties or environment variables, and that the keystore file exists."
        )
      }
      signingConfig = signingConfigs.getByName("release")
    }
  }
  compileOptions {
    isCoreLibraryDesugaringEnabled = true
    sourceCompatibility = JavaVersion.VERSION_17
    targetCompatibility = JavaVersion.VERSION_17
  }
  buildFeatures {
    compose = true
    aidl = false
    buildConfig = true
    shaders = false
  }

  packaging {
    resources {
      excludes += "/META-INF/{AL2.0,LGPL2.1}"
    }
  }
}

configurations.all {
  // Navigation SDK bundles its own Google Maps renderer; exclude standalone play-services-maps to prevent duplicate classes.
  exclude(group = "com.google.android.gms", module = "play-services-maps")
}

kotlin {
  jvmToolchain(17)
}

dependencies {
  val composeBom = platform(libs.androidx.compose.bom)
  implementation(composeBom)
  androidTestImplementation(composeBom)

  // Firebase & Google Auth (Credential Manager)
  implementation(platform("com.google.firebase:firebase-bom:35.2.0"))
  implementation("com.google.firebase:firebase-auth")
  implementation("com.google.android.gms:play-services-auth:21.3.0")
  implementation("androidx.credentials:credentials:1.5.0")
  implementation("androidx.credentials:credentials-play-services-auth:1.5.0")
  implementation("com.google.android.libraries.identity.googleid:googleid:1.1.1")

  implementation("com.google.firebase:firebase-crashlytics")
  implementation("com.google.firebase:firebase-analytics")

  // Core Android dependencies
  implementation(libs.androidx.core.ktx)
  implementation(libs.androidx.lifecycle.runtime.ktx)
  implementation(libs.androidx.activity.compose)

  // Arch Components
  implementation(libs.androidx.lifecycle.runtime.compose)
  implementation(libs.androidx.lifecycle.viewmodel.compose)

  // Compose
  implementation(libs.androidx.compose.ui)
  implementation(libs.androidx.compose.ui.tooling.preview)
  implementation(libs.androidx.compose.material3)
  implementation(libs.androidx.compose.ui.text.google.fonts)
  // Tooling
  debugImplementation(libs.androidx.compose.ui.tooling)
  // Instrumented tests
  androidTestImplementation(libs.androidx.compose.ui.test.junit4)
  debugImplementation(libs.androidx.compose.ui.test.manifest)

  // Local tests: jUnit, coroutines, Android runner
  testImplementation(libs.junit)
  testImplementation(libs.kotlinx.coroutines.test)

  // Instrumented tests: jUnit rules and runners
  androidTestImplementation(libs.androidx.test.core)
  androidTestImplementation(libs.androidx.test.ext.junit)
  androidTestImplementation(libs.androidx.test.runner)
  androidTestImplementation(libs.androidx.test.espresso.core)

  // Navigation
  implementation(libs.androidx.navigation3.ui)
  implementation(libs.androidx.navigation3.runtime)
  implementation(libs.androidx.lifecycle.viewmodel.navigation3)

  // Location, Navigation SDK, Places SDK & Icons
  coreLibraryDesugaring(libs.desugar.jdk.libs)
  implementation(libs.play.services.location)
  implementation(libs.google.navigation)
  implementation(libs.google.places)
  implementation(libs.maps.compose)
  implementation(libs.compose.material.icons.extended)

  // WorkManager Background Sync
  implementation(libs.androidx.work.runtime)

  // Network layer
  implementation(libs.retrofit)
  implementation(libs.retrofit.kotlinx.converter)
  implementation(libs.okhttp)
  implementation(libs.okhttp.logging)
  implementation(libs.kotlinx.serialization.json)

  // DataStore (token storage, prefs)
  implementation(libs.androidx.datastore.preferences)

  // Coil Compose & SVG Image Loading
  implementation(libs.coil.compose)
  implementation(libs.coil.svg)
}
