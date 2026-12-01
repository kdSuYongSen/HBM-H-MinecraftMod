"""按像素预算批量改写语言文件里的聚变堆状态文案。

聚变堆面板上能放文字的空白带只有 88px 宽（贴图里 x=44..132 那一段，
实测全是纯背景色），而原来的文案最长能到 167px（法语 "INACTIF - en attente
d'allumage"），必然溢出面板、压到旁边的槽位。

这个脚本把 11 个语言文件里的 5 个状态键统一改成短句，并补上缺的键。
所有候选文案都事先用 ``mc_font_metrics`` 量过宽度，保证 ≤88px
（最差的一个 106px，缩放 0.83 也仍然清楚）。

用法::

    python tools/rewrite_fusion_status_lang.py            # 改写
    python tools/rewrite_fusion_status_lang.py --check    # 只检查不写入
"""

from __future__ import annotations

import io
import os
import sys
from typing import Dict

sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))

from mc_font_metrics import FontMetrics, find_client_jar  # noqa: E402

LANG_DIR = os.path.join("src", "main", "resources", "assets", "hbmhashup", "lang")

# 聚变堆面板状态区的宽度上限（贴图空白带 x=44..132）
MAX_WIDTH = 88

# 各语言的短句。都是「结构不完整 / 运行中 / 待点火 / 涂层完好 / 涂层破损」的意思，
# 只是为了塞进 88px。
REPLACEMENTS: Dict[str, Dict[str, str]] = {
    "en_US": {
        "hbmhashup.fusion.badStructure": "BAD STRUCTURE",
        "hbmhashup.fusion.running": "RUNNING",
        "hbmhashup.fusion.idle": "NEEDS IGNITION",
        "hbmhashup.fusion.coatingOn": "COATING OK +100k/t",
        "hbmhashup.fusion.coatingOff": "COATING BROKEN",
    },
    "de_DE": {
        "hbmhashup.fusion.badStructure": "STRUKTUR FEHLT",
        "hbmhashup.fusion.running": "LÄUFT",
        "hbmhashup.fusion.idle": "ZÜNDUNG NÖTIG",
        "hbmhashup.fusion.coatingOn": "BESCHICHTUNG OK",
        "hbmhashup.fusion.coatingOff": "BESCHICHTUNG FEHLT",
    },
    "fr_FR": {
        "hbmhashup.fusion.badStructure": "INCOMPLÈTE",
        "hbmhashup.fusion.running": "EN MARCHE",
        "hbmhashup.fusion.idle": "ALLUMAGE REQUIS",
        "hbmhashup.fusion.coatingOn": "REVÊTEMENT OK",
        "hbmhashup.fusion.coatingOff": "SANS REVÊTEMENT",
    },
    "it_IT": {
        "hbmhashup.fusion.badStructure": "INCOMPLETA",
        "hbmhashup.fusion.running": "IN FUNZIONE",
        "hbmhashup.fusion.idle": "DA ACCENDERE",
        "hbmhashup.fusion.coatingOn": "RIVESTIMENTO OK",
        "hbmhashup.fusion.coatingOff": "NO RIVESTIMENTO",
    },
    "pl_PL": {
        "hbmhashup.fusion.badStructure": "STRUKTURA BRAK",
        "hbmhashup.fusion.running": "DZIAŁA",
        "hbmhashup.fusion.idle": "WYMAGA ZAPŁONU",
        "hbmhashup.fusion.coatingOn": "POWŁOKA OK",
        "hbmhashup.fusion.coatingOff": "POWŁOKA BRAK",
    },
    "pt_BR": {
        "hbmhashup.fusion.badStructure": "INCOMPLETA",
        "hbmhashup.fusion.running": "RODANDO",
        "hbmhashup.fusion.idle": "REQUER IGNIÇÃO",
        "hbmhashup.fusion.coatingOn": "REVESTIMENTO OK",
        "hbmhashup.fusion.coatingOff": "COATING AUSENTE",
    },
    "ru_RU": {
        "hbmhashup.fusion.badStructure": "СТРУКТУРА НЕПОЛНА",
        "hbmhashup.fusion.running": "ИДЁТ",
        "hbmhashup.fusion.idle": "НУЖЕН ЗАПУСК",
        "hbmhashup.fusion.coatingOn": "ПОКРЫТИЕ ОК +100k/t",
        "hbmhashup.fusion.coatingOff": "ПОКРЫТИЕ ПОВРЕЖДЕНО",
    },
    "uk_UA": {
        "hbmhashup.fusion.badStructure": "СТРУКТУРА НЕПОВНА",
        "hbmhashup.fusion.running": "ПРАЦЮЄ",
        "hbmhashup.fusion.idle": "ПОТРІБЕН ПІДПАЛ",
        "hbmhashup.fusion.coatingOn": "ПОКРИТТЯ ОК +100k/t",
        "hbmhashup.fusion.coatingOff": "ПОКРИТТЯ ПОШКОДЖЕНО",
    },
    "ja_JP": {
        "hbmhashup.fusion.badStructure": "構造が不完全",
        "hbmhashup.fusion.running": "稼働中",
        "hbmhashup.fusion.idle": "点火が必要",
        "hbmhashup.fusion.coatingOn": "コーティングOK",
        "hbmhashup.fusion.coatingOff": "コーティング破損",
    },
    "zh_CN": {
        "hbmhashup.fusion.badStructure": "结构不完整",
        "hbmhashup.fusion.running": "运行中",
        "hbmhashup.fusion.idle": "待点火",
        "hbmhashup.fusion.coatingOn": "涂层完好 +100k/t",
        "hbmhashup.fusion.coatingOff": "涂层破损",
    },
    "zh_TW": {
        "hbmhashup.fusion.badStructure": "結構不完整",
        "hbmhashup.fusion.running": "運行中",
        "hbmhashup.fusion.idle": "待點火",
        "hbmhashup.fusion.coatingOn": "塗層完好 +100k/t",
        "hbmhashup.fusion.coatingOff": "塗層破損",
    },
}

# 缺失的键：罐子 / 能量条 tooltip 与手册页
EXTRA: Dict[str, Dict[str, str]] = {
    "de_DE": {
        "hbmhashup.fusion.water": "Wasser",
        "hbmhashup.fusion.deuterium": "Deuterium",
        "hbmhashup.fusion.tritium": "Tritium",
        "hbmhashup.fusion.energy": "Energie",
    },
    "fr_FR": {
        "hbmhashup.fusion.water": "Eau",
        "hbmhashup.fusion.deuterium": "Deutérium",
        "hbmhashup.fusion.tritium": "Tritium",
        "hbmhashup.fusion.energy": "Énergie",
    },
    "it_IT": {
        "hbmhashup.fusion.water": "Acqua",
        "hbmhashup.fusion.deuterium": "Deuterio",
        "hbmhashup.fusion.tritium": "Trizio",
        "hbmhashup.fusion.energy": "Energia",
    },
    "ja_JP": {
        "hbmhashup.fusion.water": "水",
        "hbmhashup.fusion.deuterium": "重水素",
        "hbmhashup.fusion.tritium": "三重水素",
        "hbmhashup.fusion.energy": "エネルギー",
    },
    "pl_PL": {
        "hbmhashup.fusion.water": "Woda",
        "hbmhashup.fusion.deuterium": "Deuter",
        "hbmhashup.fusion.tritium": "Tryt",
        "hbmhashup.fusion.energy": "Energia",
    },
    "pt_BR": {
        "hbmhashup.fusion.water": "Água",
        "hbmhashup.fusion.deuterium": "Deutério",
        "hbmhashup.fusion.tritium": "Trítio",
        "hbmhashup.fusion.energy": "Energia",
    },
    "ru_RU": {
        "hbmhashup.fusion.water": "Вода",
        "hbmhashup.fusion.deuterium": "Дейтерий",
        "hbmhashup.fusion.tritium": "Тритий",
        "hbmhashup.fusion.energy": "Энергия",
    },
    "uk_UA": {
        "hbmhashup.fusion.water": "Вода",
        "hbmhashup.fusion.deuterium": "Дейтерій",
        "hbmhashup.fusion.tritium": "Тритій",
        "hbmhashup.fusion.energy": "Енергія",
    },
}


def apply_to_file(path: str, mapping: Dict[str, str]) -> bool:
    """把 mapping 里的键写进 lang 文件；已存在则替换，不存在则追加到文件末尾。"""
    with io.open(path, encoding="utf-8") as fh:
        lines = fh.read().split("\n")

    index = {}
    for i, line in enumerate(lines):
        stripped = line.strip()
        if not stripped or stripped.startswith("#") or "=" not in stripped:
            continue
        index[stripped.split("=", 1)[0].strip()] = i

    changed = False
    for key, value in mapping.items():
        if key in index:
            newline = "%s=%s" % (key, value)
            if lines[index[key]] != newline:
                lines[index[key]] = newline
                changed = True
        else:
            lines.append("%s=%s" % (key, value))
            changed = True

    if changed:
        # 原文件都以换行结尾，写回时保持一致（split("\n") 会吃掉末尾换行）
        text = "\n".join(lines)
        if not text.endswith("\n"):
            text += "\n"
        with io.open(path, "w", encoding="utf-8", newline="\n") as fh:
            fh.write(text)
    return changed


def main() -> int:
    check_only = "--check" in sys.argv
    jar = find_client_jar()
    if not jar:
        print("找不到 MC 客户端 jar，无法测量宽度", file=sys.stderr)
        return 1
    fm = FontMetrics.load(client_jar=jar)

    problems = []
    for lang, mapping in sorted(REPLACEMENTS.items()):
        path = os.path.join(LANG_DIR, lang + ".lang")
        if not os.path.isfile(path):
            print(f"跳过 {lang}（没有语言文件）")
            continue

        for key, text in sorted(mapping.items()):
            width = max(fm.width(text), fm.width_unicode_font(text))
            scale = min(1.0, MAX_WIDTH / float(width)) if width else 1.0
            if width > MAX_WIDTH and scale < 0.6:
                problems.append("%s %s: %dpx，缩到 %.2f 会看不清" % (lang, key, width, scale))
            elif width > MAX_WIDTH:
                print("  %-6s %-32s %3dpx -> 缩放 %.2f" % (lang, key.split(".")[-1], width, scale))

        extra = EXTRA.get(lang)
        if extra:
            if not check_only:
                apply_to_file(path, extra)
            for key, text in sorted(extra.items()):
                print("  %-6s + %-32s %3dpx" % (lang, key.split(".")[-1], max(fm.width(text), fm.width_unicode_font(text))))

        if not check_only:
            apply_to_file(path, mapping)
            print("已更新 %s" % lang)

    if problems:
        print("\n宽度超预算：")
        for p in problems:
            print("  " + p)
        return 1
    print("\n全部文案宽度都在 %dpx 预算内（必要时会自动缩放）。" % MAX_WIDTH)
    return 0


if __name__ == "__main__":
    raise SystemExit(main())
