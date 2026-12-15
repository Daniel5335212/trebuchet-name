plugins { id("com.android.library") }
android {
    namespace = "com.android.systemui.dynamiccolors"
    compileSdkVersion("android-37.0")
    defaultConfig { minSdk = 36 }
    sourceSets["main"].apply {
        manifest.srcFile("AndroidManifest.xml")
        res.setSrcDirs(listOf(rootDir.resolve("upstream/libs/dynamiccolors/res")))
    }
}
