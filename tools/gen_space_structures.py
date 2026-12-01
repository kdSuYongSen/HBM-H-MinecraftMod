#!/usr/bin/env python3
"""生成 SpaceStructures.java：Space 在 StructureManager 里新增的结构定义。

与 ResourceManager 同套路：
  * 抽取主分支没有的 `public static final NBTStructure xxx = new NBTStructure(new ResourceLocation("hbm", "structures/..."))`；
  * 结构 nbt 在 assets/hbm/structures 下、主分支没有的，拷到 assets/hbmhashup 并改域名。
"""

from __future__ import annotations

import os
import re
import shutil
import sys

ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
BASE = os.path.join(ROOT, "OriginalMod/decompiled/com/hbm/main/StructureManager.java")
SPACE = os.path.join(ROOT, "OriginalMod/Space/decompiled/com/hbm/main/StructureManager.java")
OUT = os.path.join(ROOT, "src/spacePort/java/com/hbm/hashup/space/content/SpaceStructures.java")
BASE_ASSETS = os.path.join(ROOT, "OriginalMod/extracted/assets")
SPACE_ASSETS = os.path.join(ROOT, "OriginalMod/Space/extracted/assets")
OUT_ASSETS = os.path.join(ROOT, "src/main/resources/assets/hbmhashup")

FIELD_RE = re.compile(r"^\s*public static final ([\w.]+) (\w+) = (.+);\s*$")
LOC_RE = re.compile(r'new ResourceLocation\("hbm",\s*"([^"]+)"\)')


def fields(path: str) -> dict[str, tuple[str, str]]:
    out = {}
    for line in open(path, encoding="utf-8", errors="replace"):
        m = FIELD_RE.match(line)
        if m:
            out[m.group(2)] = (m.group(1), m.group(3))
    return out


def main() -> int:
    base = fields(BASE)
    new_fields = [(n, t, i) for n, (t, i) in fields(SPACE).items() if n not in base]
    copied = []
    lines = []
    for name, typ, init in new_fields:
        def repl(m: re.Match) -> str:
            rel = m.group(1)
            src = os.path.join(SPACE_ASSETS, "hbm", rel)
            if os.path.exists(os.path.join(BASE_ASSETS, "hbm", rel)) or not os.path.exists(src):
                return m.group(0)
            dst = os.path.join(OUT_ASSETS, rel)
            os.makedirs(os.path.dirname(dst), exist_ok=True)
            if not os.path.exists(dst):
                shutil.copyfile(src, dst)
            copied.append(rel)
            return f'new ResourceLocation("hbmhashup", "{rel}")'

        lines.append(f"    public static final {typ} {name} = {LOC_RE.sub(repl, init)};")

    out = (
        "// 由 tools/gen_space_structures.py 从 HBM: Space 1.0.27_X5645_H261 的 com/hbm/main/StructureManager.java 生成。\n"
        f"// 内容：Space 新增的 {len(new_fields)} 个结构定义；主分支没有的 nbt 已拷到 assets/hbmhashup。\n"
        "package com.hbm.hashup.space.content;\n\n"
        "import com.hbm.world.gen.nbt.NBTStructure;\n\n"
        "import net.minecraft.util.ResourceLocation;\n\n"
        "/** Space 独有的结构定义（月球基地等）。 */\n"
        "public final class SpaceStructures {\n\n"
        + "\n".join(lines) + "\n\n"
        "    private SpaceStructures() {}\n}\n"
    )
    os.makedirs(os.path.dirname(OUT), exist_ok=True)
    with open(OUT, "w", encoding="utf-8", newline="\n") as f:
        f.write(out)
    print(f"生成 {OUT}：结构 {len(new_fields)} 个，拷贝 nbt {len(copied)} 个")
    return 0


if __name__ == "__main__":
    raise SystemExit(main())
