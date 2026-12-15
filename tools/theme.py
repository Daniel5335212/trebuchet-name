#!/usr/bin/env python3
"""Cores dinâmicas (Material You / Expressive) só no Android 16+.

Os recursos v31/v33/v34 do launcher usam as cores do sistema em qualquer Android 12+.
Aqui elas passam a valer só a partir da API 36 (qualificador -v36), e o resto recebe
versões estáticas em preto e branco. A separação 16 QPR0 x QPR1 é feita em código
(Capability.java), mas só o blur e o painel de opções dependem dela.
"""
import pathlib, re

res = pathlib.Path("upstream/launcher/res")
V = "v36"


def gray(tone):
    g = round(255 * (1 - int(tone) / 1000))
    return "#%02X%02X%02X" % (g, g, g)


def static_hex(name):
    m = re.match(r"system_(?:neutral|accent)\d_(\d+)$", name)
    if m:
        return gray(m.group(1))
    dark = name.endswith("_dark") or "_dark_" in name
    if name.startswith(("system_on_", "system_text_")):
        return "#E3E2E6" if dark else "#1B1B1F"
    if "error" in name:
        return "#F2B8B5" if dark else "#B3261E"
    if "fixed" in name:
        return "#CCCCCC"
    if re.search(r"(primary|secondary|tertiary|outline|control|palette_key)", name):
        return "#C8C8C8" if dark else "#444444"
    if "bright" in name or "container_high" in name or "variant" in name:
        return "#2B2B2B" if dark else "#ECECEC"
    return "#121212" if dark else "#FFFFFF"


def to_static(text):
    return re.sub(r"@android:color/(\w+)", lambda m: static_hex(m.group(1)), text)


known_by, merged_by = {}, {}

# 1) values: cores que só existiam nos qualificadores v31/v34.
for base in ("values", "values-night"):
    known = set()
    for f in (res / base).glob("*.xml"):
        known.update(re.findall(r'<color name="(\w+)"', f.read_text()))
    merged, added = {}, []
    for ver in ("31", "34"):
        src = res / f"{base}-v{ver}" / "colors.xml"
        if not src.exists():
            continue
        for name, value in re.findall(r'<color name="(\w+)"[^>]*>([^<]*)</color>', src.read_text()):
            merged[name] = value
            if name not in known:
                added.append((name, to_static(value)))
                known.add(name)
        src.unlink()
    if added:
        body = "".join(f'    <color name="{n}">{v}</color>\n' for n, v in added)
        (res / base / "colors_static.xml").write_text(f"<resources>\n{body}</resources>\n")
    known_by[base], merged_by[base] = known, set(merged)
    body = "".join(f'    <color name="{n}">{v}</color>\n' for n, v in merged.items())
    out = res / f"{base}-{V}"
    out.mkdir(exist_ok=True)
    (out / "colors.xml").write_text(f"<resources>\n{body}</resources>\n")

# 2) color/: listas de estado.
for ver, src_dir, night in (("31", "color-v31", False), ("31", "color-night-v31", True), ("33", "color-v33", False)):
    base = res / ("color-night" if night else "color")
    dest = res / ("color-night-" + V if night else "color-" + V)
    if not (res / src_dir).exists():
        continue
    dest.mkdir(exist_ok=True)
    for f in sorted((res / src_dir).glob("*.xml")):
        text = f.read_text()
        vbase = "values-night" if night else "values"
        if f.stem in merged_by[vbase]:  # a versão em colors.xml (v34) tem precedência
            f.unlink()
            continue
        if not (base / f.name).exists() and f.stem not in known_by[vbase]:
            base.mkdir(exist_ok=True)
            (base / f.name).write_text(to_static(text))
        (dest / f.name).write_text(text)
        f.unlink()
