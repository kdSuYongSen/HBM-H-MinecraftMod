"""分析聚变堆界面贴图，找出可以安全放文字的空矩形。

``gui_fusion_multiblock.png`` 是一张 256×256 的贴图，其中左上角 176×222 是面板本体，
其余是贴图里自带的其它图元（能量条、运行指示灯等）。MC 1.7.10 的界面贴图把槽位边框
直接画在 PNG 里，所以「哪里能放字」只能靠像素分析确定，不能靠肉眼看图猜。

判定规则：

* 面板本体区域（0,0)-(176,222) 之外的像素不算；
* 背景色（机器面板 198/198/198、边框 139/139/139）算空；
* 容器槽位（18×18 的凹槽边框）算占位；
* 上游的「运行中」指示灯插座（贴图里烘死的白框）算占位。

脚本会输出所有够放一行文字（宽 ≥ 50、高 ≥ 9）的空矩形。

用法::

    python tools/analyze_fusion_gui_space.py
"""

from __future__ import annotations

import os
import sys
from typing import List, Optional, Tuple

try:
    from PIL import Image
except ImportError:  # pragma: no cover
    Image = None  # type: ignore

TEXTURE = os.path.join(
    "src", "main", "resources", "assets", "hbmhashup", "textures", "gui", "gui_fusion_multiblock.png"
)

PANEL_W = 176
PANEL_H = 222

# 机器面板底色 / 外框色
BACKGROUNDS = {(198, 198, 198, 255), (139, 139, 139, 255)}

# 容器槽位原点（ContainerLegacyFusion 里的槽位 + 玩家背包）
SLOT_ORIGINS: List[Tuple[int, int]] = [
    (8, 90), (26, 90), (134, 90), (152, 90),      # 氘/氚罐下方的小槽
    (53, 45), (107, 45),                         # 上排聚变核心
    (53, 81), (107, 81),                         # 下排聚变核心
    (80, 63),                                    # 中央保险丝
    (8, 108), (134, 108), (152, 108),            # 电池槽
]

# 上游「运行中」指示灯的插座（贴图里烘死的白框），灯本身画在 (80,18)
LAMP_SOCKET = (79, 17, 96, 34)


def slot_rects() -> List[Tuple[int, int, int, int]]:
    """所有槽位占用的矩形（含 18×18 边框）。"""
    rects = []
    for x, y in SLOT_ORIGINS:
        rects.append((x, y, x + 17, y + 17))
    # 玩家背包 3 行 + 快捷栏
    for y in (140, 158, 176, 198):
        for x in range(8, 8 + 9 * 18, 18):
            rects.append((x, y, x + 17, y + 17))
    return rects


def build_mask(path: str):
    """返回 blocked[y][x]：该像素是否被占用。"""
    if Image is None:
        raise RuntimeError("需要 Pillow")
    img = Image.open(path).convert("RGBA")
    px = img.load()

    blocked = [[False] * PANEL_W for _ in range(PANEL_H)]
    for y in range(PANEL_H):
        for x in range(PANEL_W):
            if px[x, y] not in BACKGROUNDS:
                blocked[y][x] = True

    for (x0, y0, x1, y1) in slot_rects() + [LAMP_SOCKET]:
        for y in range(max(0, y0), min(PANEL_H, y1 + 1)):
            for x in range(max(0, x0), min(PANEL_W, x1 + 1)):
                blocked[y][x] = True

    return blocked


def row_runs(blocked, min_w: int = 50) -> List[Tuple[int, int, int, int]]:
    """逐行找出整行都空的极大横向区间，返回 (x0, y, x1, y)。"""
    out: List[Tuple[int, int, int, int]] = []
    for y in range(PANEL_H):
        x = 0
        while x < PANEL_W:
            if blocked[y][x]:
                x += 1
                continue
            x0 = x
            while x < PANEL_W and not blocked[y][x]:
                x += 1
            x1 = x - 1
            if x1 - x0 + 1 >= min_w:
                out.append((x0, y, x1, y))
    return out


def band_rects(blocked, min_w: int = 50, min_h: int = 9) -> List[Tuple[int, int, int, int]]:
    """把「连续若干行都有同样宽度的空区间」合并成矩形。

    只在同一 x0 起始、宽度不小于 min_w 的行之间合并 —— 也就是找出真正能放
    一整块文字的空白带，而不是一堆互相重叠的小碎片。
    """
    runs = row_runs(blocked, min_w)
    rects: List[Tuple[int, int, int, int]] = []
    used = [False] * len(runs)
    for i, (x0, y, x1, _) in enumerate(runs):
        if used[i]:
            continue
        y1 = y
        for j in range(i + 1, len(runs)):
            if used[j]:
                continue
            rx0, ry, rx1, _ = runs[j]
            if rx0 != x0 or ry != y1 + 1:
                break
            used[j] = True
            y1 = ry
        if y1 - y + 1 >= min_h:
            rects.append((x0, y, x1, y1))
        used[i] = True
    rects.sort(key=lambda r: (-(r[2] - r[0] + 1), r[1]))
    return rects


def main() -> int:
    if not os.path.isfile(TEXTURE):
        print(f"找不到贴图：{TEXTURE}", file=sys.stderr)
        return 1
    blocked = build_mask(TEXTURE)

    print("整行皆空的横向区间（宽≥50）：")
    prev = None
    for (x0, y, x1, _) in row_runs(blocked):
        if prev is not None and prev[1] == y - 1 and prev[0] == x0 and prev[2] == x1:
            prev = (x0, y, x1, y)
            continue
        if prev is not None:
            print(f"  x {prev[0]:3d}..{prev[2]:3d} (w={prev[2] - prev[0] + 1:3d})  y {prev[1]:3d}..{prev[3]:3d} (h={prev[3] - prev[1] + 1:3d})")
        prev = (x0, y, x1, y)
    if prev is not None:
        print(f"  x {prev[0]:3d}..{prev[2]:3d} (w={prev[2] - prev[0] + 1:3d})  y {prev[1]:3d}..{prev[3]:3d} (h={prev[3] - prev[1] + 1:3d})")

    print("\n可放文字的空矩形 (宽≥50, 高≥9)：")
    for (x0, y0, x1, y1) in band_rects(blocked):
        print(f"  x {x0:3d}..{x1:3d} (w={x1 - x0 + 1:3d})  y {y0:3d}..{y1:3d} (h={y1 - y0 + 1:3d})")
    return 0


if __name__ == "__main__":
    raise SystemExit(main())
