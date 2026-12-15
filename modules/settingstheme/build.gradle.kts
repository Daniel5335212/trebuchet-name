plugins {
    id("com.android.library")
    id("org.jetbrains.kotlin.android")
}
val src = rootDir.resolve("upstream/base/packages/SettingsLib/SettingsTheme")
android {
    namespace = "com.android.settingslib.widget.theme"
    compileSdkVersion("android-37.0")
    defaultConfig { minSdk = 36 }
    sourceSets["main"].apply {
        manifest.srcFile("AndroidManifest.xml")
        java.setSrcDirs(listOf(src.resolve("src")))
        kotlin.setSrcDirs(listOf(src.resolve("src")))
        res.setSrcDirs(listOf(src.resolve("res")))
    }
    compileOptions { sourceCompatibility = JavaVersion.VERSION_21; targetCompatibility = JavaVersion.VERSION_21 }
}
kotlin { jvmToolchain(21) }
dependencies {
    implementation(project(":flags"))
    implementation("androidx.preference:preference-ktx:1.2.1")
    implementation("androidx.recyclerview:recyclerview:1.4.0")
    implementation("com.google.android.material:material:1.14.0")
}
