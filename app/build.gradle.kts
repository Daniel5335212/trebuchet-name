import com.google.protobuf.gradle.proto

plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
    id("com.google.devtools.ksp")
    id("org.jetbrains.kotlin.plugin.compose")
    id("org.jetbrains.kotlin.plugin.parcelize")
    id("com.google.protobuf")
}

val src = rootDir.resolve("upstream/launcher")
val code = listOf("src", "src_no_quickstep", "src_plugins", "shared/src", "dagger/src",
    "modules/appfunctions/src", "modules/concurrent/src").map { src.resolve(it) } +
    rootDir.resolve("upstream/base/packages/SystemUI/plugin_core/src") +
    rootDir.resolve("upstream/base/packages/SystemUI/plugin_core/annotations/src") +
    rootDir.resolve("upstream/base/packages/SystemUI/log/core/src") +
    rootDir.resolve("generated/stubs")

android {
    namespace = "com.android.launcher3"
    compileSdkVersion("android-37.0")
    defaultConfig {
        // Id próprio, para não colidir com um launcher que já venha no sistema.
        applicationId = "io.github.daniel5335212.trebuchet.l24"
        // Android 16 ou mais novo; a versão para Android 12+ está na branch main.
        minSdk = 36
        targetSdk = 36
        versionCode = 1
        versionName = "0.1-24.0"
    }
    sourceSets["main"].apply {
        manifest.srcFile(rootDir.resolve("generated/manifest/launcher.xml"))
        java.setSrcDirs(code)
        kotlin.setSrcDirs(code)
        res.setSrcDirs(listOf(src.resolve("res")))
        proto { srcDir(src.resolve("protos")); srcDir(src.resolve("protos_overrides")) }
    }
    // O segundo manifest entra na mesclagem como se fosse do build debug.
    sourceSets["debug"].manifest.srcFile(rootDir.resolve("generated/manifest/common.xml"))
    buildFeatures { compose = true }
    compileOptions { sourceCompatibility = JavaVersion.VERSION_21; targetCompatibility = JavaVersion.VERSION_21 }
}

kotlin { jvmToolchain(21) }

protobuf {
    protoc { artifact = "com.google.protobuf:protoc:3.25.5" }
    generateProtoTasks { all().forEach { it.builtins { create("java") { option("lite") } } } }
}

dependencies {
    listOf(":flags", ":iconloader", ":animation", ":education", ":msdl", ":widgetpicker", ":colors", ":settingstheme")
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
    implementation("com.google.android.material:material:1.14.0")
    implementation("androidx.lifecycle:lifecycle-runtime-ktx:2.8.7")
    implementation("org.jetbrains.kotlinx:kotlinx-coroutines-android:1.9.0")
    implementation("com.google.protobuf:protobuf-javalite:3.25.5")
    val composeBom = platform("androidx.compose:compose-bom:2026.04.01")
    implementation(composeBom)
    implementation("androidx.compose.runtime:runtime")
    implementation("androidx.compose.material3:material3:1.5.0-alpha10")
    implementation("androidx.compose.ui:ui-tooling-preview")
    implementation("androidx.navigation:navigation-compose:2.9.6")
    implementation("androidx.activity:activity-compose:1.11.0")
    implementation("androidx.compose.material:material-icons-extended")
    implementation("com.google.guava:guava:33.3.1-android")
    implementation("androidx.core:core-animation:1.0.0")
    implementation("androidx.graphics:graphics-shapes:1.1.0")
    implementation("androidx.appcompat:appcompat:1.7.1")
    implementation("androidx.appfunctions:appfunctions:1.0.0-alpha08")
    implementation("androidx.appfunctions:appfunctions-service:1.0.0-alpha08")
    ksp("androidx.appfunctions:appfunctions-compiler:1.0.0-alpha08")
    implementation("com.google.dagger:dagger:2.55")
    ksp("com.google.dagger:dagger-compiler:2.55")
}
