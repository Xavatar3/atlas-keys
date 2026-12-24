import org.jetbrains.kotlin.gradle.dsl.JvmTarget 

plugins {
  id("com.android.application")
  id("io.xavatarlabs.versioning")
  id("org.jetbrains.kotlin.plugin.compose")
  id("org.jetbrains.kotlin.plugin.serialization")
}
android {
    namespace = "io.xavatarlabs.atlaskeys"
    compileSdk {
        // Android 17 -CinnamonBun
        version = release(37) {
            minorApiLevel = 1
        }
    }

    defaultConfig {
        applicationId = "io.xavatarlabs.atlaskeys"
        minSdk = 24     // Android 7.0 - Nougat
        targetSdk = 34  // Android 14 - UpsideDown Cake
        versionCode = 1 // Default(Set by versioning plugin)
        versionName = "0.0.0" // Default(Set by versioning plugin)
    }

    buildFeatures {
        compose = true     // Compose Feautures
        buildConfig = true // Build Constants
        viewBinding = true // XML Layout Constants
    }
  
  buildTypes {
      release {
        isMinifyEnabled = true
        proguardFiles(
          getDefaultProguardFile("proguard-android-optimize.txt"),
          "proguard-rules.pro"
        )
      }
      
      debug {
        isMinifyEnabled = false
      }
    }
  
  compileOptions {
    sourceCompatibility = JavaVersion.VERSION_17
    targetCompatibility = JavaVersion.VERSION_17
  }
  
  kotlin {
    compilerOptions {
      jvmTarget = JvmTarget.JVM_17
    }
  }
  
  /*composeOptions {
    kotlinCompilerExtensionVersion = "1.5.15"
  }
  
  kotlinOptions {
        jvmTarget = "17"
    }*/
}

versioning {
    enabled = true
}

dependencies {
    implementation("org.jetbrains.kotlinx:kotlinx-serialization-json:1.9.0")
    implementation("androidx.core:core-ktx:1.12.0")
    implementation("androidx.core:core-splashscreen:1.2.0")
    implementation("androidx.appcompat:appcompat:1.8.0")
    implementation("com.google.android.material:material:1.14.0")
    implementation("androidx.lifecycle:lifecycle-runtime-ktx:2.10.0")
    implementation("org.jetbrains.kotlinx:kotlinx-coroutines-android:1.11.0")
    implementation("androidx.preference:preference-ktx:1.2.1")
    implementation("androidx.datastore:datastore-preferences:1.3.0")
    testImplementation("junit:junit:4.13.2")
    androidTestImplementation("androidx.test.ext:junit:1.3.0")
    androidTestImplementation("androidx.test.espresso:espresso-core:3.5.1")

    // Navigation
    implementation("androidx.navigation:navigation-compose:2.10.2")

    // Compose BOM
    implementation(platform("androidx.compose:compose-bom:2026.11.01"))

    // Core Compose UI
    implementation("androidx.compose.ui:ui")
    implementation("androidx.compose.material:material")
    implementation("androidx.compose.material3:material3")
    implementation("androidx.savedstate:savedstate:1.4.0")
    implementation("androidx.compose.ui:ui-tooling-preview")
    implementation("androidx.savedstate:savedstate-ktx:1.4.0")
    implementation("androidx.activity:activity-compose:1.12.4")
    implementation("androidx.lifecycle:lifecycle-runtime:2.10.0")
    implementation("androidx.lifecycle:lifecycle-viewmodel:2.10.0")
    implementation("androidx.compose.material:material-icons-extended")
    
    implementation("androidx.datastore:datastore-preferences:1.1.1")
    implementation("org.jetbrains.kotlinx:kotlinx-coroutines-android:1.8.1")
    debugImplementation("androidx.compose.ui:ui-tooling")
}
