plugins {
    id("com.android.library")
    id("org.jetbrains.kotlin.android")
}
val src = gradle.extra["src_msdl"] as File
android {
    namespace = "com.google.android.msdl"
    compileSdkVersion("android-37.0")
    defaultConfig { minSdk = 31 }
    sourceSets["main"].apply {
        manifest.srcFile("AndroidManifest.xml")
        java.setSrcDirs(listOf(src.resolve("src")))
        kotlin.setSrcDirs(listOf(src.resolve("src")))
        res.setSrcDirs(listOf(src.resolve("res")))
    }
    compileOptions { sourceCompatibility = JavaVersion.VERSION_17; targetCompatibility = JavaVersion.VERSION_17 }
}
kotlin { jvmToolchain(17) }
dependencies {
    implementation("androidx.annotation:annotation:1.9.1")
    implementation("org.jetbrains.kotlinx:kotlinx-coroutines-android:1.9.0")
}
