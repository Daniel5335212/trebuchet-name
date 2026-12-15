plugins { id("com.android.library") }
android {
    namespace = "com.android.launcher3.flags"
    compileSdk = 35
    defaultConfig { minSdk = 31 }
    sourceSets["main"].java.setSrcDirs(listOf(rootDir.resolve("generated/flags")))
}
