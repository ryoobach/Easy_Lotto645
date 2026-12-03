plugins { id("com.android.application"); id("org.jetbrains.kotlin.android"); id("org.jetbrains.kotlin.plugin.compose") }
android {
 namespace="com.ryoobach.easylotto645"; compileSdk=35
 defaultConfig { applicationId="com.ryoobach.easylotto645"; minSdk=26; targetSdk=35; versionCode=26; versionName="1.25" }
 signingConfigs {
  create("persistent") {
   storeFile = file("${System.getProperty("user.home")}/.android/debug.keystore")
   storePassword = "android"
   keyAlias = "androiddebugkey"
   keyPassword = "android"
  }
 }
 buildTypes {
  getByName("debug") { signingConfig = signingConfigs.getByName("persistent") }
  getByName("release") { isMinifyEnabled=false; signingConfig = signingConfigs.getByName("persistent") }
 }
 buildFeatures { compose=true }
 compileOptions { sourceCompatibility=JavaVersion.VERSION_17; targetCompatibility=JavaVersion.VERSION_17 }
 kotlinOptions { jvmTarget="17" }
}
dependencies {
 implementation(platform("androidx.compose:compose-bom:2024.12.01"))
 implementation("androidx.activity:activity-compose:1.10.0")
 implementation("androidx.compose.ui:ui")
 implementation("androidx.compose.material3:material3")
 implementation("androidx.compose.material:material-icons-extended")
 implementation("org.jetbrains.kotlinx:kotlinx-coroutines-android:1.9.0")
}
