"""模拟启动提示页的排版，验证各种分辨率/语言下都不会重叠。

复刻 {@code GuiHashUPNotice} 的布局算法（折行 -> 缩放 -> 依次排布），
检查每一块的矩形两两不相交、也不出屏幕。

用法::

    python tools/check_notice_layout.py
"""

from __future__ import annotations

import io
import os
import sys
from typing import Dict, List, Tuple

sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))

from check_text_layout import wrap  # noqa: E402
from mc_font_metrics import FontMetrics, find_client_jar  # noqa: E402

LANG_DIR = os.path.join("src", "main", "resources", "assets", "hbmhashup", "lang")

MARGIN = 16
LINE_HEIGHT = 10
CHECKBOX_HEIGHT = 12
BUTTON_HEIGHT = 20
COPYRIGHT_HEIGHT = 14
GAP = 6

# MC 1.7.10 的界面缩放是整数倍，所以这些是实际会出现的分辨率组合
RESOLUTIONS: List[Tuple[int, int]] = [
    (640, 480), (854, 480), (1280, 720), (1920, 1080),
    (320, 240), (640, 360), (960, 540),
]


def load(path: str) -> Dict[str, str]:
    out: Dict[str, str] = {}
    with io.open(path, encoding="utf-8") as fh:
        for line in fh:
            line = line.strip()
            if line and not line.startswith("#") and "=" in line:
                k, v = line.split("=", 1)
                out[k.strip()] = v
    return out


def layout(fm: FontMetrics, data: Dict[str, str], width: int, height: int):
    """复刻 GuiHashUPNotice.initGui 的排版，返回 [(名称, x0, y0, x1, y1)]。"""
    cx = width // 2
    usable = max(80, width - MARGIN * 2)

    body: List[str] = []
    for i in range(8):
        key = "hbmhashup.notice.line%d" % i
        text = data.get(key)
        if text is None or text == key or not text:
            break
        body.extend(wrap(fm, text, usable))

    hint: List[str] = []
    hint_key = "hbmhashup.notice.optifineDetected"  # 有/无 OptiFine 长度不同，取长的算
    for key in ("hbmhashup.notice.optifineHint", "hbmhashup.notice.optifineDetected"):
        text = data.get(key)
        if text:
            hint = wrap(fm, text, usable)
            break

    fixed = CHECKBOX_HEIGHT + GAP + BUTTON_HEIGHT
    available = height - MARGIN - COPYRIGHT_HEIGHT
    scalable = LINE_HEIGHT + GAP + len(body) * LINE_HEIGHT + GAP + len(hint) * LINE_HEIGHT + GAP

    scale = 1.0
    if scalable + fixed > available and scalable > 0:
        scale = max(0.4, min(1.0, (available - fixed) / float(scalable)))

    line_step = max(1, round(LINE_HEIGHT * scale))
    scaled_title = round(LINE_HEIGHT * scale)
    scaled_body = len(body) * line_step
    scaled_hint = len(hint) * line_step
    scaled_gap = max(1, round(GAP * scale))

    total = scaled_title + scaled_gap + scaled_body + scaled_gap + scaled_hint + scaled_gap + fixed
    top = max(MARGIN, (height - COPYRIGHT_HEIGHT - total) // 2)

    title_y = top
    body_y = title_y + scaled_title + scaled_gap
    hint_y = body_y + scaled_body + scaled_gap
    checkbox_y = hint_y + scaled_hint + scaled_gap
    button_y = checkbox_y + CHECKBOX_HEIGHT + GAP

    button_gap = 8
    button_width = max(80, min(160, (width - MARGIN * 2 - button_gap) // 2))
    buttons_left = cx - button_width - button_gap // 2

    rects = [
        ("标题", cx - usable // 2, title_y, cx + usable // 2, title_y + round(9 * scale)),
        ("正文", 0, body_y, width, body_y + scaled_body),
        ("提示", 0, hint_y, width, hint_y + scaled_hint),
        ("勾选框", cx - 100, checkbox_y, cx + 100, checkbox_y + CHECKBOX_HEIGHT),
        ("按钮1", buttons_left, button_y, buttons_left + button_width, button_y + BUTTON_HEIGHT),
        ("按钮2", buttons_left + button_width + button_gap, button_y,
         buttons_left + button_width + button_gap + button_width, button_y + BUTTON_HEIGHT),
        ("版权", 0, height - COPYRIGHT_HEIGHT, width, height),
    ]
    return rects, scale, len(body), len(hint)


def overlaps(a, b) -> bool:
    return not (a[3] <= b[1] or b[3] <= a[1] or a[4] <= b[2] or b[4] <= a[2])


def main() -> int:
    jar = find_client_jar()
    if not jar:
        print("找不到 MC 客户端 jar", file=sys.stderr)
        return 1
    fm = FontMetrics.load(client_jar=jar)

    bad = 0
    for fname in sorted(os.listdir(LANG_DIR)):
        if not fname.endswith(".lang"):
            continue
        lang = fname[:-5]
        data = load(os.path.join(LANG_DIR, fname))
        if "hbmhashup.notice.line0" not in data:
            continue
        for width, height in RESOLUTIONS:
            rects, scale, nbody, nhint = layout(fm, data, width, height)
            problems = []
            for i in range(len(rects)):
                for j in range(i + 1, len(rects)):
                    if overlaps(rects[i], rects[j]):
                        problems.append("%s 与 %s 重叠" % (rects[i][0], rects[j][0]))
            for name, x0, y0, x1, y1 in rects:
                if x0 < 0 or x1 > width:
                    problems.append("%s 横向出界 (%d..%d / %d)" % (name, x0, x1, width))
                if y0 < 0 or y1 > height:
                    problems.append("%s 纵向出界 (%d..%d / %d)" % (name, y0, y1, height))
            # 勾选框标签从 x+18 起，标签本身也要在屏幕内
            label = data.get("hbmhashup.notice.dontShowAgain", "")
            lx0 = width // 2 - 100 + 18
            lx1 = lx0 + fm.width(label)
            if lx1 > width:
                problems.append("勾选框标签出界 (%d > %d)" % (lx1, width))
            if problems:
                print("  FAIL %-6s %dx%d scale=%.2f" % (lang, width, height, scale))
                for p in problems:
                    print("       " + p)
                bad += 1

    print()
    if bad:
        print("有 %d 组 (语言, 分辨率) 组合存在重叠或出界。" % bad)
        return 1
    print("所有语言 × 所有分辨率下都没有重叠或出界。")
    return 0


if __name__ == "__main__":
    raise SystemExit(main())
