plugins {
    id("com.android.library")
    id("org.jetbrains.kotlin.android")
}
val src = gradle.extra["src_animation"] as File
android {
    namespace = "com.android.app.animation"
    compileSdkVersion("android-37.0")
    defaultConfig { minSdk = 31 }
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
    implementation("androidx.core:core-animation:1.0.0")
    implementation("androidx.core:core-ktx:1.15.0")
}
