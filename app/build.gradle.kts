import com.google.protobuf.gradle.proto

plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
    id("com.google.devtools.ksp")
    id("com.google.protobuf")
}

val src = rootDir.resolve("upstream/launcher")
val code = listOf("src", "src_no_quickstep", "src_plugins", "src_build_config",
    "compose/facade/core", "compose/facade/disabled",
    "tests/multivalentTests/shared").map { src.resolve(it) } +
    rootDir.resolve("upstream/base/packages/SystemUI/plugin_core/src") +
    rootDir.resolve("generated/stubs") +
    rootDir.resolve("extra/java")

android {
    namespace = "com.android.launcher3"
    compileSdk = 35
    defaultConfig {
        // Id próprio, para não colidir com um launcher que já venha no sistema.
        applicationId = "io.github.daniel5335212.trebuchet"
        minSdk = 31
        targetSdk = 35
        versionCode = 2
        versionName = "0.2"
    }
    sourceSets["main"].apply {
        manifest.srcFile(rootDir.resolve("generated/manifest/launcher.xml"))
        java.setSrcDirs(code)
        kotlin.setSrcDirs(code)
        res.setSrcDirs(listOf(src.resolve("res"), rootDir.resolve("extra/res")))
        proto { srcDir(src.resolve("protos")); srcDir(src.resolve("protos_overrides")) }
    }
    // O segundo manifest entra na mesclagem como se fosse do build debug.
    sourceSets["debug"].manifest.srcFile(rootDir.resolve("generated/manifest/common.xml"))
    compileOptions { sourceCompatibility = JavaVersion.VERSION_17; targetCompatibility = JavaVersion.VERSION_17 }
}

kotlin { jvmToolchain(17) }

protobuf {
    protoc { artifact = "com.google.protobuf:protoc:3.25.5" }
    generateProtoTasks { all().forEach { it.builtins { create("java") { option("lite") } } } }
}

dependencies {
    listOf(":flags", ":iconloader", ":animation", ":education", ":msdl")
        .forEach { implementation(project(it)) }
    implementation(files(src.resolve("libs/libGoogleFeed.jar")))
    implementation("androidx.constraintlayout:constraintlayout:2.2.0")
    implementation("androidx.recyclerview:recyclerview:1.4.0")
    implementation("androidx.dynamicanimation:dynamicanimation:1.0.0")
    implementation("androidx.fragment:fragment-ktx:1.8.5")
    implementation("androidx.preference:preference-ktx:1.2.1")
    implementation("androidx.slice:slice-view:1.0.0")
    implementation("androidx.cardview:cardview:1.0.0")
    implementation("androidx.window:window:1.3.0")
    implementation("com.google.android.material:material:1.12.0")
    implementation("androidx.lifecycle:lifecycle-runtime-ktx:2.8.7")
    implementation("org.jetbrains.kotlinx:kotlinx-coroutines-android:1.9.0")
    implementation("com.google.protobuf:protobuf-javalite:3.25.5")
    implementation("com.google.dagger:dagger:2.55")
    ksp("com.google.dagger:dagger-compiler:2.55")
}
