#!/usr/bin/env python3
"""从编译日志里反推「还缺哪些 Space 类」，输出可直接追加到清单里的路径。

用法：python tools/suggest_missing.py build/spaceport-compile.log
"""
import os
import re
import sys

ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
SPACE = os.path.join(ROOT, "OriginalMod/Space/decompiled")
BASE = os.path.join(ROOT, "OriginalMod/decompiled")

log = open(sys.argv[1], encoding="utf-8", errors="replace").read().split("\n")

wanted = set()
for i, line in enumerate(log):
    if "error:" not in line and "错误" not in line:
        continue
    for j in range(i, min(i + 4, len(log))):
        m = re.search(r"symbol:\s+class (\w+)", log[j])
        if m:
            wanted.add(m.group(1))
    m = re.search(r"package ([\w.]+) does not exist", line) or re.search(r"程序包([\w.]+)不存在", line)
    if m:
        wanted.add(m.group(1).rsplit(".", 1)[-1])

# Space 源码里按类名索引
index = {}
for r, _, fs in os.walk(SPACE):
    for fn in fs:
        if fn.endswith(".java"):
            index.setdefault(fn[:-5], []).append(os.path.relpath(os.path.join(r, fn), SPACE).replace("\\", "/"))

print("# 反推出的缺失类（人工确认后加入清单）")
for name in sorted(wanted):
    hits = index.get(name, [])
    for h in hits:
        base_hit = os.path.exists(os.path.join(BASE, h))
        print("%-34s %s%s" % (h, "（主分支也有，需整类复制）" if base_hit else "", ""))
    if not hits:
        print("%-34s %s" % (name, "?? 在 Space 源码里没找到同名文件"))
