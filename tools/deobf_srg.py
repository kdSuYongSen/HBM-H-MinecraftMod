#!/usr/bin/env python3
"""SRG -> MCP 名称还原工具。

InventoryTweaks 的 1.7.10 发布 jar 是用 SRG 名（func_/field_）编译的，
Vineflower 只能原样保留这些名字。这个脚本把反编译源码里的 SRG 标识符
按 MCP 映射表（methods.csv / fields.csv，stable_12）替换成可读名字，
输出到另一个目录，作为移植参考源。

用法：
    python tools/deobf_srg.py <src_dir> <out_dir> [--mcp-dir DIR]

映射表默认取 ForgeGradle 1.2 的缓存路径，找不到可以 --mcp-dir 指定。
"""
from __future__ import annotations

import csv
import os
import re
import shutil
import sys

DEFAULT_MCP_DIRS = [
    os.path.expanduser("~/.gradle/caches/minecraft/de/oceanlabs/mcp/mcp_stable/12"),
    os.path.expanduser(
        "~/.gradle/caches/minecraft/net/minecraftforge/forge/1.7.10-10.13.4.1614-1.7.10/unpacked/conf"
    ),
]

SRG_RE = re.compile(r"\b(?:func|field)_\d+_[a-zA-Z]+\b")


def load_map(csv_path: str) -> dict[str, str]:
    mapping: dict[str, str] = {}
    with open(csv_path, newline="", encoding="utf-8") as fh:
        for row in csv.DictReader(fh):
            srg = (row.get("searge") or "").strip()
            name = (row.get("name") or "").strip()
            if srg and name and name != srg:
                mapping[srg] = name
    return mapping


def resolve_mcp_dir(explicit: str | None) -> str:
    if explicit:
        return explicit
    for candidate in DEFAULT_MCP_DIRS:
        if os.path.isfile(os.path.join(candidate, "methods.csv")):
            return candidate
    raise SystemExit("找不到 MCP 映射表，请用 --mcp-dir 指定含 methods.csv/fields.csv 的目录")


def main() -> None:
    args = [a for a in sys.argv[1:] if not a.startswith("--")]
    explicit = None
    for i, a in enumerate(sys.argv):
        if a == "--mcp-dir" and i + 1 < len(sys.argv):
            explicit = sys.argv[i + 1]
    if len(args) < 2:
        raise SystemExit(__doc__)
    src_dir, out_dir = args[0], args[1]

    mcp_dir = resolve_mcp_dir(explicit)
    mapping = load_map(os.path.join(mcp_dir, "methods.csv"))
    mapping.update(load_map(os.path.join(mcp_dir, "fields.csv")))

    replaced = 0
    unmapped: set[str] = set()

    def repl(match: re.Match[str]) -> str:
        nonlocal replaced
        token = match.group(0)
        target = mapping.get(token)
        if target is None:
            unmapped.add(token)
            return token
        replaced += 1
        return target

    for root, _dirs, files in os.walk(src_dir):
        for name in files:
            if not name.endswith(".java"):
                continue
            src_path = os.path.join(root, name)
            rel = os.path.relpath(src_path, src_dir)
            dst_path = os.path.join(out_dir, rel)
            os.makedirs(os.path.dirname(dst_path), exist_ok=True)
            with open(src_path, encoding="utf-8") as fh:
                text = fh.read()
            with open(dst_path, "w", encoding="utf-8", newline="\n") as fh:
                fh.write(SRG_RE.sub(repl, text))

    print(f"MCP 映射目录: {mcp_dir}")
    print(f"替换标识符: {replaced}")
    if unmapped:
        print(f"未映射（保留原样）: {len(unmapped)} -> {' '.join(sorted(unmapped))}")


if __name__ == "__main__":
    main()
