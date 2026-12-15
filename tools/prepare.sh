#!/usr/bin/env bash
# Baixa o código do LineageOS e gera o que o build do AOSP geraria sozinho.
set -euo pipefail
cd "$(dirname "$0")/.."
BRANCH=lineage-24.0

fetch() { [ -d "upstream/$2" ] || git clone --depth 1 -b "$BRANCH" "https://github.com/LineageOS/$1" "upstream/$2"; }
# A partir da LineageOS 23 o Trebuchet vive no repositório Launcher3.
fetch android_packages_apps_Launcher3 launcher
fetch android_frameworks_libs_systemui libs

if [ ! -d upstream/base ]; then
  git clone --depth 1 -b "$BRANCH" --filter=blob:none --sparse https://github.com/LineageOS/android_frameworks_base upstream/base
  git -C upstream/base sparse-checkout set packages/SystemUI/plugin_core libs/WindowManager/Shell/shared libs/WindowManager/Shell/aconfig core/java/android/window/flags \
    packages/SystemUI/log/core packages/SettingsLib/SettingsTheme
fi

rm -rf generated
mkdir -p generated/stubs/com/android/launcher3
# Só as duas classes do Window Manager que o launcher usa.
for f in bubbles/BubbleFlagHelper.java bubbles/logging/EntryPoint.kt; do
  install -D "upstream/base/libs/WindowManager/Shell/shared/src/com/android/wm/shell/shared/$f" "generated/stubs/com/android/wm/shell/shared/$f"
done
bash upstream/launcher/tools/buildconfig.sh --pkg com.android.launcher3 > generated/stubs/com/android/launcher3/BuildConfig.java
python3 tools/gen_flags.py generated/flags upstream/launcher/aconfig/*.aconfig \
  upstream/libs/aconfig/*.aconfig \
  upstream/base/libs/WindowManager/Shell/aconfig/*.aconfig \
  upstream/base/core/java/android/window/flags/*.aconfig \
  upstream/base/packages/SettingsLib/SettingsTheme/aconfig/*.aconfig

# Junta os dois manifests e tira o que o Android Gradle Plugin não aceita.
python3 - <<'PY'
import pathlib, re
src, out = pathlib.Path("upstream/launcher"), pathlib.Path("generated/manifest")
out.mkdir(parents=True)
for name, target in [("AndroidManifest-common.xml", "common.xml"), ("AndroidManifest.xml", "launcher.xml")]:
    text = (src / name).read_text()
    text = re.sub(r'\s+package="[^"]*"', "", text, count=1)
    text = re.sub(r"<uses-sdk[^>]*/>", "", text)
    text = re.sub(r'\s+android:featureFlag="[^"]*"', "", text)
    (out / target).write_text(text)
PY

python3 tools/patch.py
