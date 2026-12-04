import java.util.Properties

plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.compose)
    alias(libs.plugins.ksp)
}

android {
    namespace = "com.notix.grades"
    compileSdk = 37

    defaultConfig {
        applicationId = "com.notix.grades"
        minSdk = 37
        targetSdk = 37
        versionCode = 4
        versionName = "0.1.3"
    }

    buildFeatures { compose = true }
    packaging { resources.excludes += "/META-INF/{AL2.0,LGPL2.1}" }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }

    signingConfigs {
        create("release") {
            val signingProperties = Properties().apply {
                val propertiesFile = rootProject.file("app/keystore.properties")
                if (propertiesFile.exists()) propertiesFile.inputStream().use(::load)
            }
            val storeFile = (System.getenv("KEYSTORE_PATH")
                ?: signingProperties.getProperty("storeFile"))?.let { file(it) } ?: file("keystore.jks")
            val storePassword = System.getenv("KEYSTORE_PASSWORD")
                ?: signingProperties.getProperty("storePassword", "")
            val keyAlias = System.getenv("KEY_ALIAS")
                ?: signingProperties.getProperty("keyAlias", "")
            val keyPassword = System.getenv("KEY_PASSWORD")
                ?: signingProperties.getProperty("keyPassword", "")
            if (storeFile.exists() && storePassword.isNotBlank()) {
                this.storeFile = storeFile
                this.storePassword = storePassword
                this.keyAlias = keyAlias
                this.keyPassword = keyPassword
            }
        }
    }

    buildTypes {
        release {
            isMinifyEnabled = false
            proguardFiles(getDefaultProguardFile("proguard-android-optimize.txt"), "proguard-rules.pro")
            signingConfig = signingConfigs.getByName("release")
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
    implementation(libs.androidx.compose.material.icons)
    implementation(libs.androidx.lifecycle.runtime.compose)
    implementation(libs.androidx.lifecycle.viewmodel.compose)
    implementation(libs.androidx.navigation.compose)
    implementation(libs.androidx.room.runtime)
    implementation(libs.androidx.room.ktx)
    implementation(libs.androidx.datastore.preferences)
    ksp(libs.androidx.room.compiler)
    debugImplementation(libs.androidx.compose.ui.tooling)
    debugImplementation(libs.androidx.compose.ui.test.manifest)

    testImplementation(libs.junit)
    testImplementation(libs.kotlin.test.junit)
}

ksp {
    arg("room.schemaLocation", "$projectDir/schemas")
}
