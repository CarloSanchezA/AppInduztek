import java.io.FileInputStream
import java.util.Properties

plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.compose)
    alias(libs.plugins.ksp)
}

// Credenciales de firma del APK release (archivo local, no se versiona).
// Si keystore.properties no existe el release se firma con la clave de debug,
// asi el proyecto sigue compilando e instalando en cualquier equipo.
val archivoKeystore = rootProject.file("keystore.properties")
val propiedadesKeystore = Properties().apply {
    if (archivoKeystore.exists()) {
        FileInputStream(archivoKeystore).use { cargar ->
            load(cargar)
        }
    }
}
val hayFirmaRelease = archivoKeystore.exists()

android {
    namespace = "com.example.appinduztek"
    compileSdk = 37

    defaultConfig {
        applicationId = "com.example.appinduztek"
        minSdk = 24
        targetSdk = 35

        versionCode = 1
        versionName = "1.0"

        testInstrumentationRunner =
            "androidx.test.runner.AndroidJUnitRunner"
    }

    signingConfigs {
        if (hayFirmaRelease) {
            create("release") {
                storeFile = rootProject.file(propiedadesKeystore.getProperty("storeFile"))
                storePassword = propiedadesKeystore.getProperty("storePassword")
                keyAlias = propiedadesKeystore.getProperty("keyAlias")
                keyPassword = propiedadesKeystore.getProperty("keyPassword")
            }
        }
    }

    buildTypes {
        release {
            isMinifyEnabled = false
            // Con keystore propio se firma con la clave de release; si el archivo
            // no existe (otro equipo, CI) se usa la clave de debug para que el
            // build siempre deje un APK instalable.
            signingConfig = if (hayFirmaRelease) {
                signingConfigs.getByName("release")
            } else {
                signingConfigs.getByName("debug")
            }
        }
    }

    buildFeatures {
        compose = true
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }

    kotlin {
        compilerOptions {
            jvmTarget.set(
                org.jetbrains.kotlin.gradle.dsl.JvmTarget.JVM_17
            )
        }
    }
}

dependencies {
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.activity.compose)

    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.compose.ui)
    implementation(libs.androidx.compose.ui.graphics)
    implementation(libs.androidx.compose.ui.tooling.preview)
    implementation(libs.androidx.compose.material3)

    implementation(libs.androidx.lifecycle.viewmodel.compose)
    implementation(libs.androidx.lifecycle.runtime.compose)
    implementation(libs.androidx.navigation.compose)

    implementation(libs.androidx.room.runtime)
    implementation(libs.androidx.room.ktx)
    ksp(libs.androidx.room.compiler)

    implementation(libs.retrofit.core)
    implementation(libs.retrofit.converter.gson)
    implementation(libs.okhttp.logging)

    testImplementation(libs.junit)
    testImplementation(libs.kotlinx.coroutines.test)
    androidTestImplementation(libs.androidx.junit)
    androidTestImplementation(libs.androidx.espresso.core)

    debugImplementation(libs.androidx.compose.ui.tooling)
}