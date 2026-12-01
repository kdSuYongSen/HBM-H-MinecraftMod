#!/usr/bin/env python3
"""统计 Space 新增的机器相关类（按行数排序），用于规划 P3 的批次。"""
import os
import sys

ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
idx = set(l.strip() for l in open(os.path.join(ROOT, "tools/space_port_index.txt"), encoding="utf-8")
          if l.strip() and not l.startswith("#"))
root = os.path.join(ROOT, "OriginalMod/Space/decompiled")

KEYS = ("/machine/", "/machine", "/bomb/", "/storage/")
rows = []
for r, _, fs in os.walk(root):
    for fn in fs:
        if not fn.endswith(".java"):
            continue
        rel = os.path.relpath(os.path.join(r, fn), root).replace("\\", "/")
        fq = rel[:-5].replace("/", ".")
        if fq not in idx:
            continue
        if any(k in rel for k in KEYS):
            n = sum(1 for _ in open(os.path.join(r, fn), encoding="utf-8", errors="replace"))
            rows.append((n, rel))

rows.sort(reverse=True)
print("机器相关新增类:", len(rows), " 行数合计:", sum(n for n, _ in rows))
limit = int(sys.argv[1]) if len(sys.argv) > 1 else 30
for n, rel in rows[:limit]:
    print("%6d  %s" % (n, rel))
