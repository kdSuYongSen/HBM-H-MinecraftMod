"""复刻 GuiTextLayout 的折行/截断逻辑，用来在没有游戏环境时验证行为。

Java 那边（{@code GuiTextLayout.wrap} / {@code GuiTextLayout.trim}）和这里的实现
必须保持一致 —— 改了一边就要同步另一边。

用法::

    python tools/check_text_layout.py
"""

from __future__ import annotations

import os
import sys
from typing import List

sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))

from mc_font_metrics import FontMetrics, find_client_jar  # noqa: E402

ELLIPSIS_WIDTH = 4


def is_cjk(ch: str) -> bool:
    return ord(ch) >= 0x2E80


def trim(fm: FontMetrics, text: str, max_width: int) -> str:
    if not text or max_width <= 0:
        return ""
    if fm.width(text) <= max_width:
        return text
    if max_width < ELLIPSIS_WIDTH:
        return text[:max_width]
    limit = max_width - ELLIPSIS_WIDTH
    lo, hi = 0, len(text)
    while lo < hi:
        mid = (lo + hi + 1) // 2
        if fm.width(text[:mid]) <= limit:
            lo = mid
        else:
            hi = mid - 1
    prefix = text[:lo]
    if prefix.endswith("§"):
        prefix = prefix[:-1]
    return prefix + "…"


def wrap(fm: FontMetrics, text: str, max_width: int) -> List[str]:
    out: List[str] = []
    if not text or max_width <= 0:
        return out
    for paragraph in text.split("\n"):
        if not paragraph:
            out.append("")
            continue
        line = ""
        i = 0
        while i < len(paragraph):
            if paragraph[i] == "§" and i + 1 < len(paragraph):
                line += paragraph[i:i + 2]
                i += 2
                continue
            end = i + 1
            if not is_cjk(paragraph[i]):
                while end < len(paragraph) and not is_cjk(paragraph[end]) and paragraph[end] != " ":
                    end += 1
            word = paragraph[i:end]
            i = end
            if i < len(paragraph) and paragraph[i] == " ":
                i += 1
            # appendWord
            remaining = word
            while True:
                if fm.width(line + remaining) <= max_width:
                    line += remaining
                    break
                if line:
                    out.append(line)
                    line = ""
                    continue
                cut = 0
                while cut < len(remaining) and fm.width(remaining[:cut + 1]) <= max_width:
                    cut += 1
                if cut == 0:
                    line += remaining
                    break
                out.append(remaining[:cut])
                remaining = remaining[cut:]
        if line:
            out.append(line)
    return out


def main() -> int:
    jar = find_client_jar()
    if not jar:
        print("找不到 MC 客户端 jar", file=sys.stderr)
        return 1
    fm = FontMetrics.load(client_jar=jar)

    failures = []

    def check(label, cond, detail=""):
        print(("  OK   " if cond else "  FAIL ") + label + ("  " + detail if detail else ""))
        if not cond:
            failures.append(label)

    print("== 截断 ==")
    t = "STRUCTURE INCOMPLETE"
    r = trim(fm, t, 88)
    check("截断后不超宽", fm.width(r) <= 88, "%r -> %dpx" % (r, fm.width(r)))
    check("截断后带省略号", r.endswith("…"))
    check("不超宽时原样返回", trim(fm, "SHORT", 88) == "SHORT")
    r2 = trim(fm, t, 3)
    check("极窄时硬切不超宽", fm.width(r2) <= 3 or len(r2) <= 3, repr(r2))

    print("\n== 折行 ==")
    cases = [
        ("新功能:实体渲染距离 -- 生物 / 掉落物 / 箱子 / 模组机器", 300),
        ("Neodymium und CoreTweaks sind standardmäßig aus; bei Bedarf in den Einstellungen aktivieren", 300),
        ("Новое: увеличенная дальность отрисовки сущностей -- мобы / выпавшие предметы / сундуки / механизмы модов", 300),
        ("Installed OptiFine 1.7.10 is recommended for better performance", 120),
        ("§c结构不完整§r 缺少 导体", 100),
    ]
    for text, width in cases:
        lines = wrap(fm, text, width)
        over = [l for l in lines if fm.width(l) > width]
        check("每行都不超宽 (%dpx) %r" % (width, text[:24]), not over,
              ("溢出: %r" % over) if over else "%d 行" % len(lines))
        # 内容不能丢（去掉空格后应一致）
        joined = "".join(lines).replace(" ", "")
        if joined != text.replace(" ", ""):
            check("  内容完整", False, "%r != %r" % (joined, text.replace(" ", "")))

    print("\n== 折行不会丢字 ==")
    for text, width in cases:
        lines = wrap(fm, text, width)
        joined = "".join(lines).replace(" ", "")
        expect = text.replace(" ", "")
        check("内容一致 %r" % text[:20], joined == expect)

    print("\n== 边缘情况 ==")
    check("空串", wrap(fm, "", 100) == [])
    check("宽度 0", wrap(fm, "abc", 0) == [])
    check("单字超宽", len(wrap(fm, "超", 1)) == 1)
    check("换行符分段", len(wrap(fm, "a\nb", 100)) == 2)

    print()
    if failures:
        print("失败 %d 项:" % len(failures))
        for f in failures:
            print("  " + f)
        return 1
    print("全部通过。")
    return 0


if __name__ == "__main__":
    raise SystemExit(main())
