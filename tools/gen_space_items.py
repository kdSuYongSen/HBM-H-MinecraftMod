#!/usr/bin/env python3
"""从 Space 的 ModItems.java 生成零散物品注册（SpaceMiscItems）。

用法：python tools/gen_space_items.py <清单文件>
与 gen_space_blocks.py 同一套路：抽语句 → rewrite → 补 import → 生成 register()。
"""

from __future__ import annotations

import os
import re
import sys

ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
sys.path.insert(0, os.path.join(ROOT, "tools"))
import space_port as sp  # noqa: E402
from gen_space_blocks import CLASS_INDEX, VANILLA, collect_imports  # noqa: E402

SRC = os.path.join(ROOT, "OriginalMod/Space/decompiled/com/hbm/items/ModItems.java")
OUT = os.path.join(ROOT, "src/spacePort/java/com/hbm/hashup/space/content/SpaceMiscItems.java")
TEX_RE = re.compile(r'\.setTextureName\("hbm:([^"]+)"\)')
BASE_ASSETS = os.path.join(ROOT, "OriginalMod/extracted/assets")
SPACE_ASSETS = os.path.join(ROOT, "OriginalMod/Space/extracted/assets")
OUT_ASSETS = os.path.join(ROOT, "src/main/resources/assets/hbmhashup")


def statement(text: str, name: str) -> str:
    m = re.search(rf"^\s*{name}\s*=\s*(?:\([^)]*\))?\s*new\s+", text, re.M)
    if not m:
        raise ValueError(name)
    i = m.start()
    depth = 0
    j = i
    while j < len(text):
        c = text[j]
        if c in "([":
            depth += 1
        elif c in ")]":
            depth -= 1
        elif c == ";" and depth == 0:
            break
        j += 1
    return text[i:j + 1].strip().split("=", 1)[1].strip()


def copy_texture(init: str, copied: list[str]) -> str:
    def repl(m: re.Match) -> str:
        rel = m.group(1)
        src = os.path.join(SPACE_ASSETS, "hbm", "textures/items", rel + ".png")
        if os.path.exists(os.path.join(BASE_ASSETS, "hbm", "textures/items", rel + ".png")) or not os.path.exists(src):
            return m.group(0)
        dst = os.path.join(OUT_ASSETS, "textures/items", rel + ".png")
        os.makedirs(os.path.dirname(dst), exist_ok=True)
        if not os.path.exists(dst):
            shutil_copy(src, dst)
        copied.append(rel)
        return f'.setTextureName("hbmhashup:{rel}")'

    return TEX_RE.sub(repl, init)


def shutil_copy(a: str, b: str) -> None:
    import shutil

    shutil.copyfile(a, b)


def main() -> int:
    if len(sys.argv) < 2:
        print("用法: gen_space_items.py <清单文件>", file=sys.stderr)
        return 2
    names = [l.strip() for l in open(sys.argv[1], encoding="utf-8") if l.strip() and not l.startswith("#")]
    text = open(SRC, encoding="utf-8", errors="replace").read()

    fields, body, copied = [], [], []
    for name in names:
        try:
            init = copy_texture(sp.rewrite(statement(text, name)), copied)
        except ValueError:
            print(f"!! 找不到 {name}", file=sys.stderr)
            continue
        fields.append(f"    public static Item {name};")
        body.append(f'        {name} = {init}\n        GameRegistry.registerItem({name}, "{name}");')

    imports = [i for i in collect_imports("\n".join(b for b in body)) if i != "com.hbm.main.MainRegistry"]
    out = (
        "// 由 tools/gen_space_items.py 从 HBM: Space 1.0.27_X5645_H261 的 com/hbm/items/ModItems.java 生成。\n"
        f"// 内容：{len(fields)} 个零散物品（叶子、种子、碎片等）。\n"
        "package com.hbm.hashup.space.content;\n\n"
        + "".join(f"import {i};\n" for i in imports)
        + "import com.hbm.main.MainRegistry;\n"
        "import cpw.mods.fml.common.registry.GameRegistry;\n"
        "import net.minecraft.item.Item;\n\n"
        "/** Space 的零散物品。 */\n"
        "public final class SpaceMiscItems {\n\n"
        + "\n".join(fields) + "\n\n"
        "    private static boolean registered;\n\n"
        "    private SpaceMiscItems() {}\n\n"
        "    public static void register() {\n"
        "        if (registered) {\n            return;\n        }\n"
        "        registered = true;\n\n"
        + "\n".join(body) + "\n"
        "    }\n}\n"
    )
    os.makedirs(os.path.dirname(OUT), exist_ok=True)
    with open(OUT, "w", encoding="utf-8", newline="\n") as f:
        f.write(out)
    print(f"生成 {OUT}：物品 {len(fields)} 个，拷贝贴图 {len(copied)} 张")
    return 0


if __name__ == "__main__":
    raise SystemExit(main())
