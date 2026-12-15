pluginManagement {
    repositories { google(); mavenCentral(); gradlePluginPortal() }
}
dependencyResolutionManagement {
    repositories { google(); mavenCentral() }
}
rootProject.name = "trebuchet-port"
include(":app", ":flags", ":iconloader", ":animation", ":education", ":msdl", ":widgetpicker", ":colors", ":settingstheme")
project(":widgetpicker").projectDir = file("modules/widgetpicker")
project(":colors").projectDir = file("modules/colors")
project(":settingstheme").projectDir = file("modules/settingstheme")

// As bibliotecas do SystemUI usam um script de build nosso, fora da pasta upstream.
mapOf(
    "iconloader" to "iconloaderlib",
    "animation" to "animationlib",
    "education" to "contextualeducationlib",
    "msdl" to "msdllib",
).forEach { (module, dir) ->
    project(":$module").projectDir = file("modules/$module")
    gradle.extra["src_$module"] = file("upstream/libs/$dir")
}
