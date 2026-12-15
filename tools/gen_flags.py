#!/usr/bin/env python3
"""Gera a classe Java Flags a partir de arquivos .aconfig (todas as flags desligadas).

Uso: gen_flags.py DIR_SAIDA ARQUIVO.aconfig [...]
"""
import pathlib, re, sys


def camel(name):
    first, *rest = name.split("_")
    return first + "".join(p[:1].upper() + p[1:] for p in rest)


def main(out, files):
    packages = {}
    for path in files:
        text = pathlib.Path(path).read_text()
        package = re.search(r'^package:\s*"([^"]+)"', text, re.M).group(1)
        names = re.findall(r'^flag\s*\{\s*name:\s*"([^"]+)"', text, re.M)
        packages.setdefault(package, []).extend(names)

    for package, names in packages.items():
        lines = [f"package {package};", "", "public final class Flags {", "    private Flags() {}"]
        for name in sorted(set(names)):
            lines += [
                f'    public static final String FLAG_{name.upper()} = "{package}.{name}";',
                f"    public static boolean {camel(name)}() {{ return false; }}",
            ]
        lines.append("}")
        target = pathlib.Path(out, *package.split("."), "Flags.java")
        target.parent.mkdir(parents=True, exist_ok=True)
        target.write_text("\n".join(lines) + "\n")
        print(f"{target}: {len(set(names))} flags")


if __name__ == "__main__":
    main(sys.argv[1], sys.argv[2:])
