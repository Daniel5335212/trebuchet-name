#!/usr/bin/env python3
"""Substitui o que só existe dentro do sistema ou do LineageOS."""
import pathlib, re

src = pathlib.Path("upstream/launcher/src")

# 1) SysUiStatsLog é gerado pelo build do AOSP; aqui bastam as constantes.
names = set()
for path in src.rglob("*.java"):
    names.update(re.findall(r"SysUiStatsLog\.([A-Z0-9_]+)", path.read_text()))
stub = pathlib.Path("generated/stubs/com/android/systemui/shared/system/SysUiStatsLog.java")
stub.parent.mkdir(parents=True, exist_ok=True)
fields = "".join(f"    public static final int {n} = {i};\n" for i, n in enumerate(sorted(names)))
stub.write_text(f"package com.android.systemui.shared.system;\n\npublic final class SysUiStatsLog {{\n{fields}}}\n")

# 2) Sem o SDK do LineageOS: lê as configurações direto pelo endereço delas.
cache = src / "com/android/launcher3/util/SettingsCache.java"
text = cache.read_text()
text = text.replace("import lineageos.providers.LineageSettings;\n", "")
text = text.replace("LineageSettings.System.CONTENT_URI.toString()", '"content://lineagesettings/system"')
text = text.replace("LineageSettings.System.getInt(mResolver, key, defaultValue)", "defaultValue")
cache.write_text(text)



# Cores privadas do sistema (androidprv) viram cores dinâmicas públicas parecidas.
def public_color(match):
    name, mode = match.group(1), match.group(2)
    light = mode == "light"
    if name.startswith("on_"):
        return "@android:color/system_neutral1_" + ("900" if light else "100")
    if re.match(r"(surface|shade|overview|under)", name):
        return "@android:color/system_neutral1_" + ("50" if light else "900")
    return "@android:color/system_accent1_" + ("600" if light else "200")


colors = pathlib.Path("upstream/libs/dynamiccolors/res")
for path in colors.rglob("*.xml"):
    out = pathlib.Path("generated/colors") / path.relative_to(colors)
    out.parent.mkdir(parents=True, exist_ok=True)
    out.write_text(re.sub(r"@androidprv:color/system_(\w+?)_(light|dark)\b", public_color, path.read_text()))


def sub(file, old, new):
    """Troca um trecho e falha se o código do LineageOS tiver mudado."""
    path = src / "com/android/launcher3" / file
    content = path.read_text()
    if old in content:
        path.write_text(content.replace(old, new))
    elif new not in content:
        raise SystemExit(f"patch não aplicou em {file}: {old!r}")


# Barra de tarefas (Quickstep), App Lock e lixeira de arquivos são internos do sistema.
sm = "dagger/SettingsModule.kt"
for const, func in [("ENABLE_TASKBAR_URI", "provideEnableTaskbarDefaults"),
                    ("NAVIGATION_BAR_HINT_URI", "provideNavigationBarHintDefaults")]:
    sub(sm, f"import com.android.launcher3.taskbar.TaskbarManagerImpl.{const}\n", "")
    sub(sm, f'''    @Provides
    @IntoSet
    @Named("SETTINGS_ENABLED_BY_DEFAULT")
    fun {func}(): Uri = {const}

''', "")

files = "homescreenfiles/HomeScreenFilesUtils.kt"
sub(files, "import com.android.providers.media.flags.Flags.enableTrashAndRestoreByFilePathApi\n", "")
sub(files, "enableHomeScreenFilesTrashing() && enableTrashAndRestoreByFilePathApi()", "false")

info = "util/ApplicationInfoWrapper.kt"
for prop in ("isAppLockSupported", "isAppLockEnabled"):
    sub(info, f"android.security.Flags.appLockApis() && appInfo?.{prop} ?: false", "false")
sub("popup/AppLockShortcut.kt", """mTarget
                            .asContext()
                            .packageManager
                            .getEnableAppLockIntentForPackage(packageName, newAppLockEnabled)""",
    "null as android.app.PendingIntent?")


# O compilador do Kotlin falha com uma constante Kotlin dentro de anotação Java.
comp = "dagger/LauncherBaseAppComponent.java"
sub(comp, "import static com.android.launcher3.util.WindowBlurState.WINDOW_BLUR_STATE;\n", "")
sub(comp, "@Named(WINDOW_BLUR_STATE)", '@Named("window_blur_state")')


# APIs internas usadas pelo Java (mesma ideia dos itens acima).
for f in ("DeviceProfile.java", "util/window/WindowManagerProxy.java"):
    sub(f, "import static com.android.launcher3.taskbar.TaskbarManagerImpl.ENABLE_TASKBAR_URI;\n", "")
sub("DeviceProfile.java", """isTaskbarPresent() &&
                SettingsCache.INSTANCE.get(context).getValue(ENABLE_TASKBAR_URI);""", "isTaskbarPresent();")
sub("util/window/WindowManagerProxy.java",
    "return SettingsCache.INSTANCE.get(context).getValue(ENABLE_TASKBAR_URI);", "return false;")
apps = "allapps/AlphabeticalAppsList.java"
sub(apps, "import static android.multiuser.Flags.enableMovingContentIntoPrivateSpace;\n", "")
sub(apps, "enableMovingContentIntoPrivateSpace()", "false")
sub("popup/SystemShortcut.java", "!android.security.Flags.appLockApis()", "true")
info = "model/data/AppInfo.java"
sub(info, "android.security.Flags.appLockApis()", "false")
sub(info, "appInfo.isAppLockSupported()", "false")
sub(info, "appInfo.isAppLockEnabled()", "false")
sub("widget/WidgetManagerHelper.java", "android.appwidget.flags.Flags.generatedPreviews()", "false")
sub("lineage/trust/LoadTrustComponentsTask.java", "app.activityInfo.getComponentName()",
    "new android.content.ComponentName(app.activityInfo.packageName, app.activityInfo.name)")
sub("allapps/search/DefaultAppSearchAlgorithm.java", "UserManager.get(context)",
    "context.getSystemService(UserManager.class)")

bubble = pathlib.Path("generated/stubs/com/android/wm/shell/shared/bubbles/BubbleFlagHelper.java")
bubble.write_text(bubble.read_text().replace("com.android.window.flags.Flags.enableBubbleRootTask()", "false"))
