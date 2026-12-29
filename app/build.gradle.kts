plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
}

android {
    namespace = "id.aon.game"
    compileSdk = 35
    defaultConfig {
        // Pengenal aplikasi di HP dan Play Store, dipilih pemilik 2026-12-29. Jangan diganti lagi: HP menganggap
        // nama lain sebagai aplikasi baru, jadi permainan tersimpan dan peta pemain tidak ikut.
        applicationId = "id.kedatuan.game"
        minSdk = 26
        targetSdk = 35
        versionCode = (System.getenv("NOMOR_BUILD") ?: "1").toInt()
        versionName = "0.9-nusantara"
    }
    // Build main di CI memakai kunci rilis dari GitHub Secrets; selain itu kunci uji.
    signingConfigs {
        getByName("debug") {
            val rilis = System.getenv("BERKAS_KUNCI")
            storeFile = if (rilis != null) file(rilis) else file("uji.keystore")
            storePassword = if (rilis != null) System.getenv("SANDI_KUNCI").trim() else "android"
            keyAlias = if (rilis != null) "rilis" else "uji"
            keyPassword = storePassword
        }
    }
    buildTypes {
        // Yang dibagikan ke pemain: tanpa mode debug, sehingga jauh lebih lancar di HP.
        getByName("release") {
            signingConfig = signingConfigs.getByName("debug")
            isMinifyEnabled = false
        }
    }
    lint { checkReleaseBuilds = false }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
    kotlinOptions { jvmTarget = "17" }
}

dependencies { implementation(project(":inti")) }
