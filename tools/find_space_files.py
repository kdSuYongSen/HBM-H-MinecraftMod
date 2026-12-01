#!/usr/bin/env python3
"""按关键词列出 Space 源码文件（用于挑选批次）。"""
import os
import sys

ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
root = os.path.join(ROOT, "OriginalMod/Space/decompiled")
pats = [p.lower() for p in sys.argv[1:]] or ["atmo"]

rows = []
for r, _, fs in os.walk(root):
    for fn in fs:
        if not fn.endswith(".java"):
            continue
        rel = os.path.relpath(os.path.join(r, fn), root).replace("\\", "/")
        low = rel.lower()
        if any(p in low for p in pats):
            n = sum(1 for _ in open(os.path.join(r, fn), encoding="utf-8", errors="replace"))
            rows.append((rel, n))

for rel, n in sorted(rows):
    print("%5d  %s" % (n, rel))
