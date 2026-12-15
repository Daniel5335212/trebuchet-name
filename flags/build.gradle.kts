plugins { id("com.android.library") }
android {
    namespace = "com.android.launcher3.flags"
    compileSdkVersion("android-37.0")
    defaultConfig { minSdk = 31 }
    sourceSets["main"].java.setSrcDirs(listOf(rootDir.resolve("generated/flags")))
}
