#!/usr/bin/env python3
"""生成 SpaceMissileParts.java：Space 在 ModItems 里定义的 79 个火箭部件物品。

这些条目在主分支完全不存在（主分支没有 ItemCustomRocket / 可组装火箭体系），
逐个手抄容易错，所以直接从上游 ModItems.java 抽取语句：
  * 只取 `mp_*` / `rp_*` 开头的 `new ItemCustomMissilePart()` 定义；
  * 语句经 tools/space_port.py 的 rewrite() 处理（类改名 + 成员重定向），与其它移植代码保持一致；
  * 统一在 register() 里注册，注册名沿用上游字段名。
"""

from __future__ import annotations

import os
import re
import sys

ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
sys.path.insert(0, os.path.join(ROOT, "tools"))
import space_port as sp  # noqa: E402

SRC = os.path.join(ROOT, "OriginalMod/Space/decompiled/com/hbm/items/ModItems.java")
OUT = os.path.join(ROOT, "src/spacePort/java/com/hbm/hashup/space/content/SpaceMissileParts.java")


def statement(text: str, name: str) -> str:
    m = re.search(rf"^\s*{name} = new ItemCustomMissilePart\(", text, re.M)
    if not m:
        raise ValueError(name)
    i = m.start()
    depth = 0
    j = i
    while j < len(text):
        c = text[j]
        if c == "(":
            depth += 1
        elif c == ")":
            depth -= 1
        elif c == ";" and depth == 0:
            break
        j += 1
    return text[i:j + 1].strip()


def main() -> int:
    text = open(SRC, encoding="utf-8", errors="replace").read()
    names = re.findall(r"^\s*((?:mp|rp)_\w+) = new ItemCustomMissilePart\(\)", text, re.M)
    print(f"找到 {len(names)} 个部件")

    stmts = [(n, sp.rewrite(statement(text, n))) for n in names]

    fields = "\n".join(f"    public static Item {n};" for n, _ in stmts)
    body = "\n".join(f"        {n} = {s}\n        GameRegistry.registerItem({n}, \"{n}\");\n" for n, s in stmts)

    header = (
        "// 由 tools/gen_space_parts.py 从 HBM: Space 1.0.27_X5645_H261 的 com/hbm/items/ModItems.java 生成。\n"
        f"// 内容：{len(stmts)} 个可组装火箭部件（mp_* 推进器/燃料箱/整流罩、rp_* 部件），定义与上游逐字一致。\n"
        "package com.hbm.hashup.space.content;\n\n"
        "import com.hbm.hashup.space.items.weapon.SpaceItemCustomMissilePart;\n"
        "import com.hbm.main.MainRegistry;\n\n"
        "import cpw.mods.fml.common.registry.GameRegistry;\n"
        "import net.minecraft.item.Item;\n"
        "import net.minecraft.util.ResourceLocation;\n\n"
    )
    doc = (
        "/**\n"
        " * 可组装火箭的部件物品。\n"
        " *\n"
        " * <p>主分支只有 ItemCustomMissilePart 的简化版（没有 APOLLO/SATELLITE 弹头、没有部件尺寸分级），\n"
        " * 整类复制见 SpaceItemCustomMissilePart。这里把上游 ModItems 里的部件条目 1:1 搬过来，\n"
        " * 注册名沿用字段名。</p>\n"
        " */\n"
        "public final class SpaceMissileParts {\n\n"
    )
    tail = (
        "\n    private static boolean registered;\n\n"
        "    private SpaceMissileParts() {}\n\n"
        "    public static void register() {\n"
        "        if (registered) {\n"
        "            return;\n"
        "        }\n"
        "        registered = true;\n\n"
        + body +
        "    }\n"
        "}\n"
    )
    out = header + doc + fields + tail

    os.makedirs(os.path.dirname(OUT), exist_ok=True)
    with open(OUT, "w", encoding="utf-8", newline="\n") as f:
        f.write(out)
    print(f"生成 {OUT}")
    return 0


if __name__ == "__main__":
    raise SystemExit(main())
