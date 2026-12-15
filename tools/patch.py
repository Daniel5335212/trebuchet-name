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


def sub(file, old, new):
    """Troca um trecho e falha se o código do LineageOS tiver mudado."""
    path = src / "com/android/launcher3" / file
    content = path.read_text()
    if old in content:
        path.write_text(content.replace(old, new))
    elif new not in content:
        raise SystemExit(f"patch não aplicou em {file}: {old!r}")


# 3) Sem barra de tarefas (é do Quickstep).
sub("DeviceProfile.java", "import static com.android.launcher3.taskbar.TaskbarManager.ENABLE_TASKBAR;\n", "")
sub("DeviceProfile.java", """this.isTaskbarPresent &&
                SettingsCache.INSTANCE.get(context).getValue(ENABLE_TASKBAR, 1);""", "this.isTaskbarPresent;")

# 4) APIs escondidas trocadas por equivalentes públicas.
sub("widget/WidgetManagerHelper.java", "android.appwidget.flags.Flags.generatedPreviews()", "false")
sub("lineage/trust/LoadTrustComponentsTask.java", "app.activityInfo.getComponentName()",
    "new android.content.ComponentName(app.activityInfo.packageName, app.activityInfo.name)")
sub("allapps/search/DefaultAppSearchAlgorithm.java", "UserManager.get(context)",
    "context.getSystemService(UserManager.class)")
sub("settings/SettingsActivity.java", "com.android.internal.R.bool.config_supportAutoRotation",
    'android.content.res.Resources.getSystem().getIdentifier("config_supportAutoRotation", "bool", "android")')


# Blur do papel de parede ao abrir a gaveta (opção nas configurações, pode ser desligada).
sub("allapps/AllAppsTransitionController.java", "mLauncher.onAllAppsTransition(1 - progress);",
    "mLauncher.onAllAppsTransition(1 - progress);\n"
    "        io.github.daniel5335212.trebuchet.WindowBlur.apply(mLauncher, 1 - progress);")
prefs = pathlib.Path("upstream/launcher/res/xml/launcher_preferences.xml")
text = prefs.read_text()
marker = "    <com.android.launcher3.settings.NotificationDotsPreference"
block = '''    <SwitchPreferenceCompat
        android:key="pref_blur_enabled"
        android:title="@string/pref_blur_title"
        android:summary="@string/pref_blur_summary"
        android:defaultValue="true"
        android:persistent="true" />

    <SeekBarPreference
        android:key="pref_blur_strength"
        android:title="@string/pref_blur_strength_title"
        android:defaultValue="50"
        android:max="100"
        android:dependency="pref_blur_enabled"
        android:persistent="true" />

'''
if "pref_blur_enabled" not in text:
    assert marker in text
    prefs.write_text(text.replace(marker, block + marker, 1))


# As opções de blur só aparecem onde o blur é permitido.
sub("settings/SettingsActivity.java", "switch (preference.getKey()) {\n",
    "switch (preference.getKey()) {\n"
    "                case \"pref_blur_enabled\":\n"
    "                case \"pref_blur_strength\":\n"
    "                    return io.github.daniel5335212.trebuchet.Capability.supportsBlur();\n")
