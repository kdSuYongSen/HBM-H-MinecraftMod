#!/usr/bin/env python3
# -*- coding: utf-8 -*-
"""逐格比对「大型聚变堆」的结构坐标表。

左边的权威来源是上游 GitHub 仓库 HbmMods/Hbm-s-Nuclear-Tech-GIT 在
删除大型聚变堆之前最后一次提交（7c75ae997a，1.0.27X4214 之后）的源码：

    src/main/java/com/hbm/tileentity/machine/TileEntityFusionMultiblock.java
        isStructureValid(World)  —— 手写的 569 条坐标判定
        isCoatingValid(World)    —— 手写的 116 条钨块判定

右边是本 mod 的移植版模板：

    src/main/java/com/hbm/hashup/legacy/fusion/FusionStructure.java
        LAYERS[layer][dx].charAt(dz) —— 5 层 × 17 × 17 的字符模板

两边都换算成「相对控制器的偏移量」后逐格比对，任何一格对不上就报错。

用法：
    python tools/verify_fusion_structure.py
"""

import os
import re
import sys

PROJECT_DIR = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
UPSTREAM = os.path.join(PROJECT_DIR, "reference", "hbm-fusion-src", "_commit",
                         "TileEntityFusionMultiblock.java")
PORT = os.path.join(PROJECT_DIR, "src", "main", "java", "com", "hbm", "hashup",
                    "legacy", "fusion", "FusionStructure.java")

# 上游方块 → 移植版模板字符
BLOCK_TO_CHAR = {
    "fusion_conductor": "M",
    "fusion_heater": "H",
    "fusion_motor": "R",
    "fusion_center": "C",
    "fusion_hatch": "A",
    "fusion_core": "#",
    "block_tungsten": "T",
}

CHECK_RE = re.compile(
    r"getBlock\(\s*this\.xCoord\s*(?:([+-])\s*(\d+))?\s*,\s*"
    r"this\.yCoord\s*(?:([+-])\s*(\d+))?\s*,\s*"
    r"this\.zCoord\s*(?:([+-])\s*(\d+))?\s*\)\s*==\s*ModBlocks\.(\w+)"
)

# 上游 isRunning() 里那 32 格等离子判定
PLASMA_RE = re.compile(
    r"getBlock\(\s*(?:this\.)?xCoord\s*(?:([+-])\s*(\d+))?\s*,\s*"
    r"(?:this\.)?yCoord\s*(?:([+-])\s*(\d+))?\s*,\s*"
    r"(?:this\.)?zCoord\s*(?:([+-])\s*(\d+))?\s*\)\s*==\s*ModBlocks\.plasma"
)


def method_body(src, name):
    """截取某个方法的源码块（按大括号配平）。"""
    start = src.index("public boolean %s(" % name)
    brace = src.index("{", start)
    depth = 0
    for i in range(brace, len(src)):
        if src[i] == "{":
            depth += 1
        elif src[i] == "}":
            depth -= 1
            if depth == 0:
                return src[brace:i + 1]
    raise ValueError("method %s not closed" % name)


def signed(sign, digits):
    """把 '+5' / '-2' / 缺省（0）转成整数偏移。"""
    if not digits:
        return 0
    value = int(digits)
    return -value if sign == "-" else value


def parse_upstream(path):
    with open(path, encoding="utf-8") as fh:
        src = fh.read()
    result = {}
    for method, key in (("isStructureValid", "structure"), ("isCoatingValid", "coating")):
        cells = {}
        body = method_body(src, method)
        for sx, nx, sy, ny, sz, nz, block in CHECK_RE.findall(body):
            cells[(signed(sx, nx), signed(sy, ny), signed(sz, nz))] = block
        result[key] = cells

    # 等离子环：上游 isRunning() 里逐格查 plasma
    ring = {}
    body = method_body(src, "isRunning")
    for sx, nx, sy, ny, sz, nz in PLASMA_RE.findall(body):
        ring[(signed(sx, nx), signed(sy, ny), signed(sz, nz))] = "plasma"
    result["ring"] = ring
    return result


def parse_port_ring(path):
    """移植版 FusionStructure.plasmaRing() 的 32 格环。

    环是用一个循环生成的（for d in -3..3 → {4,d} {-4,d} {d,4} {d,-4}），
    外面再补 4 个角，所以要把循环展开。
    """
    with open(path, encoding="utf-8") as fh:
        src = fh.read()
    start = src.index("public static int[][] plasmaRing()")
    body = src[start:src.index("\n    }", start)]

    ring = {}
    loop = re.search(r"for\s*\(\s*int\s+(\w+)\s*=\s*(-?\d+)\s*;\s*\1\s*<=\s*(-?\d+)\s*;", body)
    if loop:
        var, lo, hi = loop.group(1), int(loop.group(2)), int(loop.group(3))
        loop_body = body[body.index("{", body.index(loop.group(0))) + 1:]
        # 循环体到第一个右花括号为止
        depth = 1
        end = 0
        for i, ch in enumerate(loop_body):
            if ch == "{":
                depth += 1
            elif ch == "}":
                depth -= 1
                if depth == 0:
                    end = i
                    break
        loop_body = loop_body[:end]
        for a, b in re.findall(r"new int\[\]\s*\{\s*([^,]+?)\s*,\s*([^,]+?)\s*\}", loop_body):
            for d in range(lo, hi + 1):
                dx = d if a.strip() == var else int(a)
                dz = d if b.strip() == var else int(b)
                ring[(dx, 0, dz)] = "plasma"

    # 循环外面的固定格子（4 个角）
    outside = body[body.index("}", body.index(loop.group(0))) + 1:] if loop else body
    for a, b in re.findall(r"new int\[\]\s*\{\s*(-?\d+)\s*,\s*(-?\d+)\s*\}", outside):
        ring[(int(a), 0, int(b))] = "plasma"
    return ring


def parse_port_layers(path):
    with open(path, encoding="utf-8") as fh:
        src = fh.read()
    start = src.index("LAYERS = new String[][]")
    end = src.index("};", start)
    block = src[start:end]
    layers = []
    for group in re.findall(r"\{(.*?)\}", block, re.S):
        rows = re.findall(r'"([^"]*)"', group)
        if rows:
            layers.append(rows)
    return layers


def port_cells(path, core_x, core_z, core_layer):
    layers = parse_port_layers(path)
    cells = {}
    for layer, rows in enumerate(layers):
        for dx, row in enumerate(rows):
            for dz, ch in enumerate(row):
                if ch == " ":
                    continue
                cells[(dx - core_x, layer - core_layer, dz - core_z)] = ch
    return cells


def main():
    if not os.path.isfile(UPSTREAM):
        print("!! 找不到上游源码：%s" % UPSTREAM)
        print("   先跑 bash tools/fetch_upstream_fusion.sh 把上游源码抓下来。")
        return 2

    upstream = parse_upstream(UPSTREAM)
    port_all = port_cells(PORT, 8, 8, 2)
    port_structure = {k: v for k, v in port_all.items() if v != "T"}
    port_coating = {k: v for k, v in port_all.items() if v == "T"}
    port_ring = parse_port_ring(PORT)

    ok = True
    for key, up_cells, port_cells_map in (
        ("structure", upstream["structure"], port_structure),
        ("coating", upstream["coating"], port_coating),
    ):
        up_norm = {}
        for (dx, dy, dz), block in up_cells.items():
            ch = BLOCK_TO_CHAR.get(block)
            if ch is None:
                print("!! 上游出现未知方块 %s @ %s" % (block, (dx, dy, dz)))
                ok = False
                continue
            up_norm[(dx, dy, dz)] = ch

        missing = sorted(set(up_norm) - set(port_cells_map))
        extra = sorted(set(port_cells_map) - set(up_norm))
        wrong = sorted(k for k in set(up_norm) & set(port_cells_map) if up_norm[k] != port_cells_map[k])

        print("[%s] 上游 %d 格 / 移植版 %d 格" % (key, len(up_norm), len(port_cells_map)))
        for label, items in (("移植版缺少", missing), ("移植版多出", extra), ("方块类型不符", wrong)):
            if items:
                ok = False
                print("   %s %d 处: %s" % (label, len(items), items[:12]))
        if not (missing or extra or wrong):
            print("   逐格一致 ✓")

    # 等离子环：两边都是 plasma，直接比坐标
    up_ring = set(upstream["ring"])
    port_ring_set = set(port_ring)
    print("[等离子环] 上游 %d 格 / 移植版 %d 格" % (len(up_ring), len(port_ring_set)))
    if up_ring != port_ring_set:
        ok = False
        print("   上游有移植版没有: %s" % sorted(up_ring - port_ring_set)[:12])
        print("   移植版有上游没有: %s" % sorted(port_ring_set - up_ring)[:12])
    else:
        print("   逐格一致 ✓")

    print()
    print("结论：%s" % ("完全一致 ✓" if ok else "存在差异 ✗"))
    return 0 if ok else 1


if __name__ == "__main__":
    sys.exit(main())
