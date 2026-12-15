import com.google.protobuf.gradle.proto

plugins {
    id("com.android.library")
    id("org.jetbrains.kotlin.android")
    id("com.google.protobuf")
}
val src = gradle.extra["src_viewcapture"] as File
android {
    namespace = "com.android.app.viewcapture"
    compileSdk = 35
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
    implementation("androidx.core:core-ktx:1.15.0")
    implementation("com.google.protobuf:protobuf-javalite:3.25.5")
}
android.sourceSets["main"].proto { srcDir(src.resolve("src/com/android/app/viewcapture/proto")) }
protobuf {
    protoc { artifact = "com.google.protobuf:protoc:3.25.5" }
    generateProtoTasks { all().forEach { it.builtins { create("java") { option("lite") } } } }
}
