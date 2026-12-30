plugins { id("com.android.application"); id("org.jetbrains.kotlin.android") }
android {
    namespace = "__ID__"
    compileSdk = 35
    defaultConfig { applicationId = "__ID__"; minSdk = 24; targetSdk = 34; versionCode = 1; versionName = "1.0" }
    compileOptions { sourceCompatibility = JavaVersion.VERSION_17; targetCompatibility = JavaVersion.VERSION_17 }
    kotlinOptions { jvmTarget = "17" }
}
