plugins {
    alias(libs.plugins.android.application)
}

val signingPath = providers.environmentVariable("WRIST_RELAY_KEYSTORE").orNull
val signingStorePassword = providers.environmentVariable("WRIST_RELAY_STORE_PASSWORD").orNull
val signingAlias = providers.environmentVariable("WRIST_RELAY_KEY_ALIAS").orNull
val signingKeyPassword = providers.environmentVariable("WRIST_RELAY_KEY_PASSWORD").orNull
val canSign = listOf(signingPath, signingStorePassword, signingAlias, signingKeyPassword).all { !it.isNullOrBlank() }

android {
    namespace = "com.smsm.wristrelay.watch"
    compileSdk = 36
    defaultConfig {
        applicationId = "com.smsm.wristping"
        minSdk = 30
        targetSdk = 36
        versionCode = 2
        versionName = "0.3.0"
    }
    sourceSets.getByName("main").res.srcDir("src/shared/res")
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
    signingConfigs {
        if (canSign) create("release") {
            storeFile = file(checkNotNull(signingPath))
            storePassword = signingStorePassword
            keyAlias = signingAlias
            keyPassword = signingKeyPassword
        }
    }
    buildTypes {
        debug { applicationIdSuffix = ".debug" }
        release {
            if (canSign) signingConfig = signingConfigs.getByName("release")
        }
    }
}

dependencies {
    implementation("com.google.android.gms:play-services-wearable:20.0.1")
    testImplementation(libs.junit)
}
