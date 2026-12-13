plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.compose)
    alias(libs.plugins.hilt)
    alias(libs.plugins.ksp)
}

// API endpoint is build-time configuration, not source code:
//   ./gradlew assembleRelease -PmealmapApiBaseUrl=https://api.your-domain.example/
// or set MEALMAP_API_BASE_URL in the environment (CI). The default is the
// live production backend so any CI artifact works on a real phone; pass
// -PmealmapApiBaseUrl=http://10.0.2.2:8000/ for emulator development.
val mealmapApiBaseUrl: String =
    listOfNotNull(
        project.findProperty("mealmapApiBaseUrl") as String?,
        System.getenv("MEALMAP_API_BASE_URL")
    ).firstOrNull { it.isNotBlank() } ?: "https://mealmap-api.vercel.app/"

// A release build must never ship pointing at a cleartext dev endpoint.
val buildingRelease = gradle.startParameter.taskNames.any { it.contains("Release") }
if (buildingRelease && !mealmapApiBaseUrl.startsWith("https://")) {
    throw GradleException(
        "Release builds require an HTTPS API URL. Pass " +
            "-PmealmapApiBaseUrl=https://api.your-domain.example/ " +
            "(got: $mealmapApiBaseUrl)"
    )
}

android {
    namespace = "com.mealmap.app"
    compileSdk = 36

    defaultConfig {
        applicationId = "com.mealmap.app"
        minSdk = 26
        targetSdk = 36
        versionCode = 1
        versionName = "0.1.0"

        buildConfigField("String", "API_BASE_URL", "\"$mealmapApiBaseUrl\"")
        buildConfigField("String", "DEMO_USER_ID", "\"00000000-0000-0000-0000-000000000001\"")
    }

    buildTypes {
        release {
            isMinifyEnabled = true
            isShrinkResources = true
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }

    buildFeatures {
        compose = true
        buildConfig = true
    }

    testOptions {
        unitTests.isReturnDefaultValues = true
    }
}

dependencies {
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.lifecycle.runtime.ktx)
    implementation(libs.androidx.lifecycle.viewmodel.compose)
    implementation(libs.androidx.activity.compose)
    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.ui)
    implementation(libs.androidx.ui.graphics)
    implementation(libs.androidx.ui.tooling.preview)
    implementation(libs.androidx.material3)
    implementation(libs.androidx.material.icons.extended)
    implementation(libs.androidx.navigation.compose)

    implementation(libs.hilt.android)
    ksp(libs.hilt.compiler)
    implementation(libs.hilt.navigation.compose)
    implementation(libs.hilt.work)
    ksp(libs.hilt.work.compiler)

    implementation(libs.room.runtime)
    implementation(libs.room.ktx)
    ksp(libs.room.compiler)

    implementation(libs.work.runtime.ktx)

    implementation(libs.retrofit)
    implementation(libs.retrofit.converter.gson)
    implementation(libs.okhttp)
    implementation(libs.okhttp.logging)
    implementation(libs.gson)
    implementation(libs.coil.compose)
    implementation(libs.kotlinx.coroutines.android)

    testImplementation(libs.junit)
    testImplementation(libs.mockk)
    testImplementation(libs.kotlinx.coroutines.test)
    testImplementation(libs.work.testing)

    debugImplementation(libs.androidx.ui.tooling)
}
