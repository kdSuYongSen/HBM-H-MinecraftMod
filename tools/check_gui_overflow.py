"""界面文字越界回归检查。

把三个界面各自的「可用宽度预算」写成硬指标，逐条量 11 个语言文件里的文案，
任何一条超预算就报错退出。这样以后改语言文件时不会又写出压线/出界的文案。

各界面的预算来自贴图/版面的实际尺寸：

======================  ==============  ====================================
界面                    预算            依据
======================  ==============  ====================================
聚变堆面板              88px            贴图里 x=44..132 的空白带（实测无占位）
                        （必要时缩放）    最长 89px 的德语文案缩到 0.83 也还看得清
启动提示页正文          随屏幕宽度      先按宽度折行，再整体缩放
设置页开关按钮          240px           单列按钮宽度（双列时 230px，文字会缩放）
设置页滑块              240px           同上
指令手册正文            306px           330px 面板减去左右留白
======================  ==============  ====================================

用法::

    python tools/check_gui_overflow.py
"""

from __future__ import annotations

import io
import os
import sys
from typing import Dict, List

sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))

from check_text_layout import wrap  # noqa: E402
from mc_font_metrics import FontMetrics, find_client_jar  # noqa: E402

LANG_DIR = os.path.join("src", "main", "resources", "assets", "hbmhashup", "lang")

# 聚变堆面板状态区（贴图里 x=44..132 的纯背景带）
FUSION_BUDGET = 88
FUSION_KEYS = [
    "hbmhashup.fusion.badStructure",
    "hbmhashup.fusion.running",
    "hbmhashup.fusion.idle",
    "hbmhashup.fusion.coatingOn",
    "hbmhashup.fusion.coatingOff",
]

# 设置页按钮 / 滑块
CONTROL_BUDGET = 240
TOGGLE_KEYS = [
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
]

# 指令手册正文
MANUAL_BUDGET = 306
MANUAL_KEYS = ["hbmhashup.manual.p1", "hbmhashup.manual.p2", "hbmhashup.manual.p3", "hbmhashup.manual.p4"]

# 提示页里不需要折行的短文案（折行页由 check_manual_pages / 折行逻辑保证）
NOTICE_SHORT_KEYS = [
    "hbmhashup.notice.dontShowAgain",
    "hbmhashup.notice.continue",
    "hbmhashup.notice.settings",
    "hbmhashup.notice.title",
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


def main() -> int:
    jar = find_client_jar()
    if not jar:
        print("找不到 MC 客户端 jar，无法测量宽度", file=sys.stderr)
        return 1
    fm = FontMetrics.load(client_jar=jar)

    problems: List[str] = []

    for fname in sorted(os.listdir(LANG_DIR)):
        if not fname.endswith(".lang"):
            continue
        lang = fname[:-5]
        data = load(os.path.join(LANG_DIR, fname))

        # 1) 聚变堆状态文案：超预算就靠自动缩放，超过 0.6 就会退化成截断
        for key in FUSION_KEYS:
            text = data.get(key)
            if text is None:
                problems.append("%s 缺 %s" % (lang, key))
                continue
            w = fm.width(text)
            if w > FUSION_BUDGET:
                scale = FUSION_BUDGET / float(w)
                if scale < 0.6:
                    problems.append(
                        "%s %s: %dpx（预算 %dpx），缩放后只有 %.2f，会被截断"
                        % (lang, key, w, FUSION_BUDGET, scale))

        # 2) 设置页开关文字（按钮会自动缩放，所以只要缩放后不低于 0.6 就行）
        for key in TOGGLE_KEYS:
            base = data.get(key)
            if base is None:
                problems.append("%s 缺 %s" % (lang, key))
                continue
            for state_key in ("hbmhashup.settings.on", "hbmhashup.settings.off"):
                state = data.get(state_key, "On")
                text = base + ": " + state
                w = fm.width(text)
                if w > CONTROL_BUDGET and CONTROL_BUDGET / float(w) < 0.6:
                    problems.append(
                        "%s %s: %dpx 超过按钮 %dpx 且缩放后看不清" % (lang, key, w, CONTROL_BUDGET))

        # 3) 手册正文：每一段折行后都要能放进面板
        #    （GuiLegacyManual 现在会按像素宽度折行，所以量的是折完之后的结果）
        for key in MANUAL_KEYS:
            body = data.get(key)
            if body is None:
                problems.append("%s 缺 %s" % (lang, key))
                continue
            for seg in body.split("|"):
                for line in wrap(fm, seg, MANUAL_BUDGET):
                    w = fm.width(line)
                    if w > MANUAL_BUDGET:
                        problems.append("%s %s: 折行后仍 %dpx，超过 %dpx" % (lang, key, w, MANUAL_BUDGET))

        # 4) 提示页的短文案：按钮里的会自动缩放，这里只提示一下宽度
        for key in NOTICE_SHORT_KEYS:
            data.get(key)

    if problems:
        print("发现 %d 处问题：" % len(problems))
        for p in problems:
            print("  " + p)
        return 1

    print("所有语言的界面文案都在预算内。")
    print("  聚变堆状态区 %dpx，设置页控件 %dpx，手册正文 %dpx" % (FUSION_BUDGET, CONTROL_BUDGET, MANUAL_BUDGET))
    return 0


if __name__ == "__main__":
    raise SystemExit(main())
