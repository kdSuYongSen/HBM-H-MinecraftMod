#!/usr/bin/env python3
"""生成 SpaceWorldOptions.java：Space 在 WorldConfig / MobConfig 里新增的字段。

这些是矿石生成率、结构开关一类的数字/布尔配置。主分支没有，不能改 HBM 本体，
所以按上游的默认值原样生成一份，成员映射把 WorldConfig.xxx / MobConfig.xxx 指过来。
"""

from __future__ import annotations

import os
import re

ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
OUT = os.path.join(ROOT, "src/spacePort/java/com/hbm/hashup/space/content/SpaceWorldOptions.java")

TARGETS = [
    ("WorldConfig", "com/hbm/config/WorldConfig.java"),
    ("MobConfig", "com/hbm/config/MobConfig.java"),
]

FIELD_RE = re.compile(r"^\s*public static (int|boolean|double) (\w+) = ([^;]+);", re.M)


def fields(path: str) -> dict[str, tuple[str, str]]:
    out = {}
    text = open(path, encoding="utf-8", errors="replace").read()
    for m in FIELD_RE.finditer(text):  # noqa: E501  (下面是 re.M 编译)
        out[m.group(2)] = (m.group(1), m.group(3).strip())
    return out


def main() -> int:
    lines, total = [], 0
    for cls, rel in TARGETS:
        base = fields(os.path.join(ROOT, "OriginalMod/decompiled", rel))
        space = fields(os.path.join(ROOT, "OriginalMod/Space/decompiled", rel))
        new = {n: v for n, v in space.items() if n not in base}
        lines.append(f"    // ===== 来自上游 {cls}（{len(new)} 项）=====")
        for n, (t, v) in new.items():
            lines.append(f"    public static {t} {n} = {v};")
        total += len(new)

    out = (
        "// 由 tools/gen_space_world_options.py 从 HBM: Space 1.0.27_X5645_H261 的\n"
        "// com/hbm/config/WorldConfig.java 与 MobConfig.java 生成；数值与上游默认值一致。\n"
        "package com.hbm.hashup.space.content;\n\n"
        "/** Space 新增的世界生成 / 生物开关（矿石生成率、结构开关等）。 */\n"
        "public final class SpaceWorldOptions {\n\n"
        + "\n".join(lines) + "\n\n"
        "    private SpaceWorldOptions() {}\n}\n"
    )
    os.makedirs(os.path.dirname(OUT), exist_ok=True)
    with open(OUT, "w", encoding="utf-8", newline="\n") as f:
        f.write(out)
    print(f"生成 {OUT}：{total} 个字段")
    return 0


if __name__ == "__main__":
    raise SystemExit(main())
