"""补全各语言文件里缺失的界面文案键。

1.7.10 的 {@code Locale} 在加载时会先把 {@code en_US} 读进来，再读当前语言，
所以缺键的界面<b>不会</b>显示成裸键名，而是回退成英文 —— 但那意味着
中文用户看到的是英文提示，俄语用户看到的是英文设置项。

这个脚本把缺的那几条按语言补上：

* {@code zh_TW}：用繁体中文（从 {@code zh_CN} 逐条转写，并沿用文件里已有的译法）；
* 其它语言：按各语言现有��调补上对应条目。

用法::

    python tools/fill_missing_lang.py            # 写入
    python tools/fill_missing_lang.py --check    # 只报告缺哪些键
"""

from __future__ import annotations

import io
import os
import sys
from typing import Dict, List

LANG_DIR = os.path.join("src", "main", "resources", "assets", "hbmhashup", "lang")

# 各语言需要补的键 -> 文案
FILL: Dict[str, Dict[str, str]] = {
    "zh_TW": {
        "hbmhashup.notice.continue": "開始遊戲 (Continue)",
        "hbmhashup.notice.copyright": "© 2026 HBM-HashUP · 基於 HbMinecraft 的 Hbm's Nuclear Tech · GPL-3.0",
        "hbmhashup.notice.dontShowAgain": "不再提示 (Don't show again)",
        "hbmhashup.notice.line0": "新功能:實體渲染距離 -- 生物 / 掉落物 / 箱子 / 模組機器",
        "hbmhashup.notice.line1": "在設定中用滑桿可調到 256 格",
        "hbmhashup.notice.line2": "Neodymium 與 CoreTweaks 預設關閉,需要時在設定裡開啟",
        "hbmhashup.notice.line3": "另有區塊預載入,提前載入周圍區塊減少卡頓",
        "hbmhashup.notice.line4": "提示:實際可見範圍仍受世界載入的區塊範圍限制",
        "hbmhashup.notice.line5": "新功能:物品堆疊上限提升到 512(可在設定裡改,最大 32767)",
        "hbmhashup.notice.line6": "新功能:行動光源 -- 拿在手裡可以照亮周圍",
        "hbmhashup.notice.optifineDetected": "已偵測到 OptiFine，效能設定已自動套用",
        "hbmhashup.notice.optifineHint": "建議安裝 OptiFine 1.7.10 以獲得明顯效能提升",
        "hbmhashup.notice.settings": "開啟設定 (Settings)",
        "hbmhashup.notice.title": "HBM-HashUP",
        "hbmhashup.settings.applyOptiFine": "套用 OptiFine 效能設定",
        "hbmhashup.settings.benchResult": "最佳演算法：%s（%s ns/次）",
        "hbmhashup.settings.coreTweaks": "CoreTweaks 最佳化",
        "hbmhashup.settings.disableAnimations": "停用材質動畫",
        "hbmhashup.settings.done": "完成 / Done",
        "hbmhashup.settings.hintSliders": "渲染距離 / 區塊預載入:拖動後立即生效",
        "hbmhashup.settings.hintToggles": "Neodymium / CoreTweaks:需要重新啟動遊戲",
        "hbmhashup.settings.legacy": "開啟歷史產物",
        "hbmhashup.settings.legacyHint": "歷史產物在啟動時註冊，切換後需重新啟動遊戲",
        "hbmhashup.settings.mathAlgorithm": "三角運算演算法",
        "hbmhashup.settings.mathApplied": "已切換演算法：",
        "hbmhashup.settings.mathBenchmark": "測試並選擇最佳演算法",
        "hbmhashup.settings.neodymium": "Neodymium 渲染器",
        "hbmhashup.settings.off": "關閉",
        "hbmhashup.settings.on": "開啟",
        "hbmhashup.settings.optifineApplied": "已套用 OptiFine 效能設定",
        "hbmhashup.settings.optifineAuto": "OptiFine 自動設定",
        "hbmhashup.settings.optifineCompat": "OptiFine 相容模式",
        "hbmhashup.settings.optifineCompatHint": "相容模式會關閉 Fast Render 與 VBO，修復機器/方塊渲染異常（重新啟動生效）",
        "hbmhashup.settings.optifineMissing": "未偵測到 OptiFine",
        "hbmhashup.settings.pregen": "預生成區塊",
        "hbmhashup.settings.pregenOff": "已關閉預生成",
        "hbmhashup.settings.pregenOn": "已開啟：進入世界後從出生點向外生成",
        "hbmhashup.settings.pregenProgress": "預生成進度",
        "hbmhashup.settings.pregenRadius": "預生成半徑",
        "hbmhashup.settings.preloadOff": "關閉",
        "hbmhashup.settings.preloadRadius": "區塊預載入半徑",
        "hbmhashup.settings.showHidden": "顯示隱藏內容",
        "hbmhashup.settings.title": "HBM-HashUP 設定",
        "hbmhashup.settings.unitBlocks": "格",
        "hbmhashup.settings.unitChunks": "區塊",
        "hbmhashup.settings.viewDistance": "實體渲染距離",
    },
    "de_DE": {
        "hbmhashup.fusion.water": "Wasser",
        "hbmhashup.fusion.deuterium": "Deuterium",
        "hbmhashup.fusion.tritium": "Tritium",
        "hbmhashup.fusion.energy": "Energie",
        "hbmhashup.manual.title": "Reaktor-Handbuch",
        "hbmhashup.manual.prev": "Zurück",
        "hbmhashup.manual.next": "Weiter",
    },
    "fr_FR": {
        "hbmhashup.fusion.water": "Eau",
        "hbmhashup.fusion.deuterium": "Deutérium",
        "hbmhashup.fusion.tritium": "Tritium",
        "hbmhashup.fusion.energy": "Énergie",
        "hbmhashup.manual.title": "Manuel du réacteur",
        "hbmhashup.manual.prev": "Préc.",
        "hbmhashup.manual.next": "Suiv.",
    },
    "it_IT": {
        "hbmhashup.fusion.water": "Acqua",
        "hbmhashup.fusion.deuterium": "Deuterio",
        "hbmhashup.fusion.tritium": "Trizio",
        "hbmhashup.fusion.energy": "Energia",
        "hbmhashup.manual.title": "Manuale del reattore",
        "hbmhashup.manual.prev": "Prec.",
        "hbmhashup.manual.next": "Avanti",
    },
    "ja_JP": {
        "hbmhashup.fusion.water": "水",
        "hbmhashup.fusion.deuterium": "重水素",
        "hbmhashup.fusion.tritium": "三重水素",
        "hbmhashup.fusion.energy": "エネルギー",
        "hbmhashup.manual.title": "リアクターハンドブック",
        "hbmhashup.manual.prev": "前へ",
        "hbmhashup.manual.next": "次へ",
    },
    "pl_PL": {
        "hbmhashup.fusion.water": "Woda",
        "hbmhashup.fusion.deuterium": "Deuter",
        "hbmhashup.fusion.tritium": "Tryt",
        "hbmhashup.fusion.energy": "Energia",
        "hbmhashup.manual.title": "Podręcznik reaktora",
        "hbmhashup.manual.prev": "Poprzednia",
        "hbmhashup.manual.next": "Następna",
    },
    "pt_BR": {
        "hbmhashup.fusion.water": "Água",
        "hbmhashup.fusion.deuterium": "Deutério",
        "hbmhashup.fusion.tritium": "Trítio",
        "hbmhashup.fusion.energy": "Energia",
        "hbmhashup.manual.title": "Manual do reator",
        "hbmhashup.manual.prev": "Anterior",
        "hbmhashup.manual.next": "Próxima",
    },
    "ru_RU": {
        "hbmhashup.fusion.water": "Вода",
        "hbmhashup.fusion.deuterium": "Дейтерий",
        "hbmhashup.fusion.tritium": "Тритий",
        "hbmhashup.fusion.energy": "Энергия",
        "hbmhashup.manual.title": "Руководство по реактору",
        "hbmhashup.manual.prev": "Назад",
        "hbmhashup.manual.next": "Вперёд",
    },
    "uk_UA": {
        "hbmhashup.fusion.water": "Вода",
        "hbmhashup.fusion.deuterium": "Дейтерій",
        "hbmhashup.fusion.tritium": "Тритій",
        "hbmhashup.fusion.energy": "Енергія",
        "hbmhashup.manual.title": "Посібник з реактором",
        "hbmhashup.manual.prev": "Назад",
        "hbmhashup.manual.next": "Далі",
    },
}


def read_keys(path: str) -> List[str]:
    """返回文件里已有的键（保持文件原样，用来判断缺哪些）。"""
    keys = []
    with io.open(path, encoding="utf-8") as fh:
        for line in fh:
            line = line.strip()
            if not line or line.startswith("#") or "=" not in line:
                continue
            keys.append(line.split("=", 1)[0].strip())
    return keys


def main() -> int:
    check_only = "--check" in sys.argv
    total_added = 0
    for lang, mapping in sorted(FILL.items()):
        path = os.path.join(LANG_DIR, lang + ".lang")
        if not os.path.isfile(path):
            print("跳过 %s（没有语言文件）" % lang)
            continue
        existing = set(read_keys(path))
        missing = [(k, v) for k, v in sorted(mapping.items()) if k not in existing]
        if not missing:
            print("%-6s 已齐全" % lang)
            continue
        print("%-6s 缺 %d 条：" % (lang, len(missing)))
        for k, v in missing:
            print("    + %s = %s" % (k, v))
        total_added += len(missing)
        if check_only:
            continue
        with io.open(path, encoding="utf-8") as fh:
            text = fh.read()
        if not text.endswith("\n"):
            text += "\n"
        text += "\n# ===== 界面文案（notice / settings） =====\n"
        for k, v in missing:
            text += "%s=%s\n" % (k, v)
        with io.open(path, "w", encoding="utf-8", newline="\n") as fh:
            fh.write(text)
    print()
    print("共补 %d 条%s。" % (total_added, "（--check 模式未写入）" if check_only else ""))
    return 0


if __name__ == "__main__":
    raise SystemExit(main())
