#!/usr/bin/env python3
"""生成 tools/space_member_index.txt：Space 分支新增的 FluidType / 物品 / 方块字段。

格式每行 `类名.字段名`，供 tools/space_port.py 做成员级重定向：
  Fluids.EVEAIR      → SpaceFluids.EVEAIR
  ModItems.rocket_custom → SpaceItems.rocket_custom
  ModBlocks.orbital_station → SpaceBlocks.orbital_station

只收录「主分支没有」的字段，因此 HBM 原有成员仍然指向 HBM 本体。
"""

from __future__ import annotations

import os
import re

ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))

TARGETS = [
    ("Fluids", "com/hbm/inventory/fluid/Fluids.java", r"public static\s+(?:final\s+)?FluidType\s+(\w+)"),
    ("ModItems", "com/hbm/items/ModItems.java", r"public static\s+(?:final\s+)?[\w.<>\[\]]+\s+(\w+);"),
    ("ModBlocks", "com/hbm/blocks/ModBlocks.java", r"public static\s+(?:final\s+)?[\w.<>\[\]]+\s+(\w+);"),
    # 模型/贴图常量容器，Space 往里加了 171 个字段
    ("ResourceManager", "com/hbm/main/ResourceManager.java", r"public static final\s+[\w.]+\s+(\w+)"),
    # 结构定义容器
    ("StructureManager", "com/hbm/main/StructureManager.java", r"public static final\s+[\w.]+\s+(\w+)"),
    # 月球牛开关 / 月球卤水生成率
    ("MobConfig", "com/hbm/config/MobConfig.java", r"public static\s+(?:final\s+)?[\w.<>\[\]]+\s+(\w+)\s*="),
    ("WorldConfig", "com/hbm/config/WorldConfig.java", r"public static\s+(?:final\s+)?[\w.<>\[\]]+\s+(\w+)\s*="),
    # 成就：Space 往 MainRegistry 里加了 3 个 Achievement
    ("MainRegistry", "com/hbm/main/MainRegistry.java", r"public static\s+Achievement\s+(\w+)"),
    # 配置开关：Space 往 GeneralConfig 里加了天体相关的开关
    ("GeneralConfig", "com/hbm/config/GeneralConfig.java", r"public static\s+(?:final\s+)?[\w.<>\[\]]+\s+(\w+)\s*="),
]

OUT = os.path.join(ROOT, "tools", "space_member_index.txt")


def decls(path: str, pattern: str) -> set[str]:
    text = open(path, encoding="utf-8", errors="replace").read()
    return set(re.findall(pattern, text))


def main() -> int:
    lines = ["# HBM: Space 相对 X5863 新增的静态字段（Fluids/ModItems/ModBlocks），由 tools/gen_space_members.py 生成"]
    total = 0
    for cls, rel, pattern in TARGETS:
        base = decls(os.path.join(ROOT, "OriginalMod/decompiled", rel), pattern)
        space = decls(os.path.join(ROOT, "OriginalMod/Space/decompiled", rel), pattern)
        new = sorted(space - base)
        lines.append(f"# {cls}: {len(new)} 个新增字段")
        lines += [f"{cls}.{n}" for n in new]
        total += len(new)
        print(f"{cls}: +{len(new)}")
    with open(OUT, "w", encoding="utf-8", newline="\n") as f:
        f.write("\n".join(lines) + "\n")
    print(f"写出 {OUT}（共 {total} 条）")
    return 0


if __name__ == "__main__":
    raise SystemExit(main())
