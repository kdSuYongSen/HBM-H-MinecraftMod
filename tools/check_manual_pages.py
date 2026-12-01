"""检查手册正文折行后是否还塞得进面板。

手册面板是 330×190 的固定尺寸，文字从 top+24 开始画，底部还要留出页码
（top+panelH-14），所以最多能放 ``(190 - 24 - 14) / 11 = 13`` 行。

脚本按 {@code GuiLegacyManual} 的实际逻辑（先按 | 分段，再按像素宽度折行）
算出每页的行数，超了就报出来。

用法::

    python tools/check_manual_pages.py
"""

from __future__ import annotations

import io
import os
import sys
from typing import List

sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))

from check_text_layout import wrap  # noqa: E402
from mc_font_metrics import FontMetrics, find_client_jar  # noqa: E402

LANG_DIR = os.path.join("src", "main", "resources", "assets", "hbmhashup", "lang")

# GuiLegacyManual 里的常量
PANEL_H = 190
TEXT_TOP = 24
LINE_PITCH = 11
BOTTOM_RESERVED = 14
TEXT_WIDTH = 330 - 24  # 面板 330，文字从 left+12 起，右侧留 12


def load(path: str) -> dict:
    out = {}
    with io.open(path, encoding="utf-8") as fh:
        for line in fh:
            line = line.strip()
            if line and not line.startswith("#") and "=" in line:
                k, v = line.split("=", 1)
                out[k.strip()] = v
    return out


def page_lines(fm: FontMetrics, body: str) -> List[str]:
    """复刻 GuiLegacyManual.pageLines：先按 | 分段，再按像素宽度折行。"""
    lines: List[str] = []
    for seg in body.split("|"):
        lines.extend(wrap(fm, seg, TEXT_WIDTH))
    return lines


def main() -> int:
    jar = find_client_jar()
    if not jar:
        print("找不到 MC 客户端 jar", file=sys.stderr)
        return 1
    fm = FontMetrics.load(client_jar=jar)

    max_lines = (PANEL_H - TEXT_TOP - BOTTOM_RESERVED) // LINE_PITCH
    print("手册面板 %dx%d，文字区宽 %dpx，最多 %d 行\n" % (330, PANEL_H, TEXT_WIDTH, max_lines))

    bad = 0
    for fname in sorted(os.listdir(LANG_DIR)):
        if not fname.endswith(".lang"):
            continue
        lang = fname[:-5]
        data = load(os.path.join(LANG_DIR, fname))
        rows = []
        for page in range(1, 5):
            key = "hbmhashup.manual.p%d" % page
            if key not in data:
                rows.append((page, None, 0, 0))
                continue
            lines = page_lines(fm, data[key])
            widest = max((fm.width(l) for l in lines), default=0)
            rows.append((page, len(lines), widest, 0))
        if all(r[1] is None for r in rows):
            continue
        worst = max(r[1] for r in rows if r[1] is not None)
        over = [r for r in rows if r[1] is not None and r[1] > max_lines]
        widest = max(r[2] for r in rows)
        flag = "OK " if not over else "OVER"
        print("  %s %-7s 每页行数 %s  最宽行 %dpx"
              % (flag, lang, [r[1] for r in rows], widest))
        for page, n, _w, _ in over:
            print("       第 %d 页 %d 行 > %d 行，放不下" % (page, n, max_lines))
            bad += 1
        if widest > TEXT_WIDTH:
            print("       有行超过 %dpx" % TEXT_WIDTH)
            bad += 1

    print()
    if bad:
        print("有 %d 处放不下，需要把译文再断短。" % bad)
        return 1
    print("所有语言的手册页都放得下。")
    return 0


if __name__ == "__main__":
    raise SystemExit(main())
