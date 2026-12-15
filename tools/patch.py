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

