plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
}
// Nome do ficheiro APK. O applicationId non cambia, para que se instale como actualización.
base { archivesName.set("Puntual") }

android {
    namespace = "gal.horario.app"
    compileSdk = 36
    defaultConfig {
        applicationId = "gal.horario.app"
        minSdk = 29
        targetSdk = 36
        versionCode = (System.getenv("GITHUB_RUN_NUMBER") ?: "1").toInt()
        versionName = "1.0"
    }
    signingConfigs {
        create("horario") {
            storeFile = file("horario.jks")
            storeType = "pkcs12"
            storePassword = "horario-app"
            keyAlias = "horario"
            keyPassword = "horario-app"
        }
    }
    buildTypes {
        getByName("debug") { signingConfig = signingConfigs.getByName("horario") }
    }
    testOptions {
        unitTests.isReturnDefaultValues = true
        unitTests.isIncludeAndroidResources = true // Robolectric precisa os recursos
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
    kotlinOptions { jvmTarget = "17" }
}

dependencies {
    testImplementation("junit:junit:4.13.2")
    testImplementation("org.robolectric:robolectric:4.14.1")
}
