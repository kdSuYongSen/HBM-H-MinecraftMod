"""量一遍所有语言文件里界面文案的实际像素宽度，找出会越界的那些。

配合 ``mc_font_metrics`` 使用。宽度用 1.7.10 的 FontRenderer 语义算：

* 默认设置（forceUnicodeFont=false）：ASCII 走 ascii.png，CJK/西里尔走 unicode 页；
* 玩家开了「强制 Unicode 字体」时：全部走 unicode 页。

两种模式都算一遍，取大的那个 —— 布局要保证在哪种设置下都不越界。

用法::

    python tools/measure_gui_text.py
"""

from __future__ import annotations

import io
import os
import sys
from typing import Dict, List, Tuple

sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))

from mc_font_metrics import FontMetrics, find_client_jar  # noqa: E402

LANG_DIR = os.path.join("src", "main", "resources", "assets", "hbmhashup", "lang")

# 需要检查的键（按界面分组）
GROUPS: Dict[str, List[str]] = {
    "fusion": [
        "hbmhashup.fusion.badStructure",
        "hbmhashup.fusion.running",
        "hbmhashup.fusion.idle",
        "hbmhashup.fusion.coatingOn",
        "hbmhashup.fusion.coatingOff",
    ],
    "notice": [
        "hbmhashup.notice.line0",
        "hbmhashup.notice.line1",
        "hbmhashup.notice.line2",
        "hbmhashup.notice.line3",
        "hbmhashup.notice.line4",
        "hbmhashup.notice.line5",
        "hbmhashup.notice.line6",
        "hbmhashup.notice.optifineHint",
        "hbmhashup.notice.optifineDetected",
        "hbmhashup.notice.dontShowAgain",
        "hbmhashup.notice.continue",
        "hbmhashup.notice.settings",
    ],
    "settings": [
        "hbmhashup.settings.viewDistance",
        "hbmhashup.settings.preloadRadius",
        "hbmhashup.settings.pregenRadius",
        "hbmhashup.settings.neodymium",
        "hbmhashup.settings.coreTweaks",
        "hbmhashup.settings.showHidden",
        "hbmhashup.settings.disableAnimations",
        "hbmhashup.settings.legacy",
        "hbmhashup.settings.pregen",
        "hbmhashup.settings.optifineAuto",
        "hbmhashup.settings.optifineCompat",
        "hbmhashup.settings.mathAlgorithm",
        "hbmhashup.settings.mathBenchmark",
        "hbmhashup.settings.applyOptiFine",
    ],
}


def read_lang(path: str) -> Dict[str, str]:
    out: Dict[str, str] = {}
    with io.open(path, encoding="utf-8") as fh:
        for line in fh:
            line = line.strip()
            if not line or line.startswith("#") or "=" not in line:
                continue
            key, value = line.split("=", 1)
            out[key.strip()] = value
    return out


def main() -> int:
    jar = find_client_jar()
    if not jar:
        print("找不到 MC 客户端 jar，无法测量", file=sys.stderr)
        return 1
    fm = FontMetrics.load(client_jar=jar)

    files = sorted(f for f in os.listdir(LANG_DIR) if f.endswith(".lang"))
    for fname in files:
        lang = fname[:-5]
        data = read_lang(os.path.join(LANG_DIR, fname))
        print(f"\n=== {lang} ===")
        for group, keys in GROUPS.items():
            rows = []
            for key in keys:
                if key not in data:
                    rows.append((key, None, None, None))
                    continue
                text = data[key]
                a = fm.width(text)
                u = fm.width_unicode_font(text)
                rows.append((key, text, a, u))
            widest = max((max(a or 0, u or 0) for _, _, a, u in rows), default=0)
            print(f"  [{group}] 最宽 {widest}px")
            for key, text, a, u in rows:
                if text is None:
                    print(f"    MISSING {key}")
                else:
                    print(f"    {key:44s} {max(a, u):4d}px  {text!r}")
    return 0


if __name__ == "__main__":
    raise SystemExit(main())
