pluginManagement {
    repositories { google(); mavenCentral(); gradlePluginPortal() }
}
dependencyResolutionManagement {
    repositories { google(); mavenCentral() }
}
rootProject.name = "trebuchet-port"
include(":app", ":flags", ":iconloader", ":animation", ":viewcapture", ":education", ":msdl")

// As bibliotecas do SystemUI usam um script de build nosso, fora da pasta upstream.
mapOf(
    "iconloader" to "iconloaderlib",
    "animation" to "animationlib",
    "viewcapture" to "viewcapturelib",
    "education" to "contextualeducationlib",
    "msdl" to "msdllib",
).forEach { (module, dir) ->
    project(":$module").projectDir = file("modules/$module")
    gradle.extra["src_$module"] = file("upstream/libs/$dir")
}
