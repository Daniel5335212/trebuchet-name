plugins {
    id("com.android.library")
    id("org.jetbrains.kotlin.android")
}
val src = gradle.extra["src_iconloader"] as File
android {
    namespace = "com.android.launcher3.icons"
    compileSdk = 36
    defaultConfig { minSdk = 31 }
    sourceSets["main"].apply {
        manifest.srcFile("AndroidManifest.xml")
        java.setSrcDirs(listOf(src.resolve("src"), src.resolveSibling("usertypelib/src")))
        kotlin.setSrcDirs(listOf(src.resolve("src"), src.resolveSibling("usertypelib/src")))
        res.setSrcDirs(listOf(src.resolve("res")))
    }
    compileOptions { sourceCompatibility = JavaVersion.VERSION_17; targetCompatibility = JavaVersion.VERSION_17 }
}
kotlin { jvmToolchain(17) }
dependencies {
    implementation(project(":flags"))
    implementation("androidx.core:core-ktx:1.15.0")
}
