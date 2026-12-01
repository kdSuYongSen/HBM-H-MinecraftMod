#!/usr/bin/env python3
"""把移植代码用到的「Space 独有」音效搬到 hbmhashup 域。

背景：1.7.10 的音效事件名带域前缀（`hbm:item.upgradePlug`），
资源在 `assets/<域>/sounds.json` + `assets/<域>/sounds/*.ogg`。
Space 版本比本分支多 75 条音效键，其中若干被移植代码直接播放；
不留就完全静音。

做法：
    1. 代码里出现 `"hbm:<key>"` 且 <key> 只存在于 Space 的 sounds.json -> 需要搬；
    2. 拷 ogg 到 assets/hbmhashup/sounds/；
    3. 在 assets/hbmhashup/sounds.json 里登记（合并，不覆盖）；
    4. 调用点改写成 `"hbmhashup:<key>"`。

幂等：重复执行不会重复登记、不会重复改写。

用法：
    python tools/gen_space_sounds.py
    python tools/gen_space_sounds.py --check   # 只报告
"""

from __future__ import annotations

import json
import os
import re
import shutil
import sys

ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
SRC_JAVA = os.path.join(ROOT, "src", "main", "java", "com", "hbm", "hashup", "space")
OUT_ASSETS = os.path.join(ROOT, "src", "main", "resources", "assets", "hbmhashup")
SPACE_ASSETS = os.path.join(ROOT, "OriginalMod", "Space", "extracted", "assets", "hbm")
BASE_SOUNDS = os.path.join(ROOT, "OriginalMod", "extracted", "assets", "hbm", "sounds.json")
SPACE_SOUNDS = os.path.join(ROOT, "OriginalMod", "Space", "extracted", "assets", "hbm", "sounds.json")

OUT_SOUNDS = os.path.join(OUT_ASSETS, "sounds.json")


def load(path: str) -> dict:
    with open(path, encoding="utf-8") as f:
        return json.load(f)


def iter_java():
    for dirpath, _, files in os.walk(SRC_JAVA):
        for fn in files:
            if fn.endswith(".java"):
                yield os.path.join(dirpath, fn)


def sound_files(entry) -> list[str]:
    """sounds.json 条目 -> 文件名列表（不含扩展名）。"""
    raw = entry.get("sounds", []) if isinstance(entry, dict) else entry
    out = []
    for item in raw:
        out.append(item["name"] if isinstance(item, dict) else item)
    return out


def main() -> None:
    check = "--check" in sys.argv
    base = load(BASE_SOUNDS)
    space = load(SPACE_SOUNDS)

    # 1. 代码里用到的、Space 新增的音效键
    used: dict[str, list[str]] = {}
    for path in iter_java():
        with open(path, encoding="utf-8", errors="replace") as f:
            for lineno, line in enumerate(f, 1):
                for m in re.finditer(r'"hbm:([A-Za-z0-9_.]+)"', line):
                    key = m.group(1)
                    if key in space and key not in base:
                        rel = os.path.relpath(path, ROOT).replace(os.sep, "/")
                        used.setdefault(key, []).append(f"{rel}:{lineno}")

    if not used:
        print("没有需要搬的音效（代码里已全部指向 hbmhashup: 或本体已有）")
        return

    print(f"需要搬的音效 {len(used)} 条：")
    for k in sorted(used):
        print(f"  {k}  (调用 {len(used[k])} 处)")

    if check:
        return

    # 2. 拷 ogg + 3. 登记 sounds.json
    os.makedirs(os.path.join(OUT_ASSETS, "sounds"), exist_ok=True)
    out = load(OUT_SOUNDS) if os.path.exists(OUT_SOUNDS) else {}
    copied = 0
    for key in sorted(used):
        entry = space[key]
        for name in sound_files(entry):
            src = os.path.join(SPACE_ASSETS, "sounds", name + ".ogg")
            dst = os.path.join(OUT_ASSETS, "sounds", name + ".ogg")
            if not os.path.exists(src):
                print(f"  !! 缺文件 {name}.ogg")
                continue
            if not os.path.exists(dst):
                os.makedirs(os.path.dirname(dst), exist_ok=True)
                shutil.copyfile(src, dst)
                copied += 1
        out[key] = entry

    with open(OUT_SOUNDS, "w", encoding="utf-8", newline="\n") as f:
        json.dump(out, f, indent=4, ensure_ascii=False)
        f.write("\n")

    # 4. 调用点改域
    changed = 0
    for path in iter_java():
        with open(path, encoding="utf-8", errors="replace") as f:
            old = f.read()
        new = old
        for key in used:
            new = new.replace(f'"hbm:{key}"', f'"hbmhashup:{key}"')
        if new != old:
            with open(path, "w", encoding="utf-8", newline="\n") as f:
                f.write(new)
            changed += 1

    print(f"\n拷贝 {copied} 个 ogg，sounds.json 现 {len(out)} 条，改写 {changed} 个文件")


if __name__ == "__main__":
    main()
