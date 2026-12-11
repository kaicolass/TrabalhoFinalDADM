plugins {
    alias(libs.plugins.android.application)
}

android {
    namespace = "br.edu.pucgoias.corcerta"
    compileSdk = 37

    defaultConfig {
        applicationId = "br.edu.pucgoias.corcerta"
        minSdk = 26
        targetSdk = 37
        versionCode = 1
        versionName = "1.0"
    }

    buildTypes {
        release {
            isMinifyEnabled = false
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
}

dependencies {
    implementation(libs.appcompat)
    implementation(libs.material)
    implementation(libs.constraintlayout)
    implementation(libs.recyclerview)
    implementation(libs.cardview)
}
