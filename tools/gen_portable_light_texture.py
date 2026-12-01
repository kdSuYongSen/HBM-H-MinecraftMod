#!/usr/bin/env python3
# -*- coding: utf-8 -*-
"""生成「移动光源」物品贴图 assets/hbmhashup/textures/items/portable_light.png。

用法：
    python tools/gen_portable_light_texture.py

画面是一盏 16x16 的手持小提灯：上下是深色金属灯罩，中间是发光的灯芯，
灯芯用接近白色的暖黄渐变，边缘留一圈橙色光晕，这样在暗处也看得出在发光。
"""

import os

from PIL import Image

SIZE = 16
OUT = os.path.join(
    os.path.dirname(os.path.dirname(os.path.abspath(__file__))),
    "src", "main", "resources", "assets", "hbmhashup", "textures", "items",
    "portable_light.png",
)

# 调色板：. = 透明，# = 金属，d = 金属暗部，g = 玻璃，o = 光晕，w = 灯芯，c = 灯芯最亮处
PALETTE = {
    ".": (0, 0, 0, 0),
    "#": (74, 76, 84, 255),
    "d": (44, 45, 50, 255),
    "g": (176, 124, 44, 255),
    "o": (255, 196, 86, 255),
    "w": (255, 244, 190, 255),
    "c": (255, 255, 236, 255),
}

ROWS = [
    "................",
    "................",
    ".....#######....",
    "....#ddddddd#...",
    "...#ggggggggg#..",
    "..#ggooooogg#...",
    "..#ggoowwogg#...",
    "..#ggoowccog#...",
    "..#ggoowwogg#...",
    "..#ggooooogg#...",
    "...#ggggggggg#..",
    "....#ddddddd#...",
    ".....#######....",
    ".......###......",
    ".......#d#......",
    "................",
]


def build() -> Image.Image:
    img = Image.new("RGBA", (SIZE, SIZE), (0, 0, 0, 0))
    px = img.load()
    for y, row in enumerate(ROWS):
        assert len(row) == SIZE, "row %d has %d chars, expected %d" % (y, len(row), SIZE)
        for x, ch in enumerate(row):
            if ch == ".":
                continue
            px[x, y] = PALETTE[ch]
    return img


def main() -> None:
    img = build()
    os.makedirs(os.path.dirname(OUT), exist_ok=True)
    img.save(OUT)
    print("wrote %s" % OUT)


if __name__ == "__main__":
    main()
