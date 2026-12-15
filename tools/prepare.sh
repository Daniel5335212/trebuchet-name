#!/usr/bin/env bash
# Baixa o código do LineageOS e gera o que o build do AOSP geraria sozinho.
set -euo pipefail
cd "$(dirname "$0")/.."
BRANCH=lineage-22.2

fetch() { [ -d "upstream/$2" ] || git clone --depth 1 -b "$BRANCH" "https://github.com/LineageOS/$1" "upstream/$2"; }
fetch android_packages_apps_Trebuchet launcher
fetch android_frameworks_libs_systemui libs

rm -rf generated
python3 tools/gen_flags.py generated/flags upstream/launcher/aconfig/*.aconfig

# Junta os dois manifests e tira o que o Android Gradle Plugin não aceita.
python3 - <<'PY'
import pathlib, re
src, out = pathlib.Path("upstream/launcher"), pathlib.Path("generated/manifest")
out.mkdir(parents=True)
for name, target in [("AndroidManifest-common.xml", "common.xml"), ("AndroidManifest.xml", "launcher.xml")]:
    text = (src / name).read_text()
    text = re.sub(r'\s+package="[^"]*"', "", text, count=1)
    text = re.sub(r"<uses-sdk[^>]*/>", "", text)
    (out / target).write_text(text)
PY
