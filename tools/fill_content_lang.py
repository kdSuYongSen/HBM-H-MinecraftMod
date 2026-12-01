"""补全本模组「自建内容」的翻译键，避免物品显示成 xxx.xxx.xxx 裸键名。

背景
----
本模组注册了相当多的方块/物品（Space 移植那批导弹部件、植物、机器，以及历史物品），
但语言文件里只维护了其中一部分。MC 1.7.10 的缺键兜底只在 **en_US** 里有效，
所以 en_US 缺一条，全语言都会看到裸键名。

键的来源
--------
1. 扫源码里的 ``setBlockName(...)`` / ``setUnlocalizedName(...)`` / ``getName()`` 返回的
   ``container.*``，换算成实际查找键（方块 ``tile.X.name``、物品 ``X.name``）；
2. 已在 HBM 本体语言包里存在的键跳过（HBM 装了就有译文，而且本模组语言域后加载，
   重复写反而会覆盖掉 HBM 的正版翻译）。

译文来源
--------
1. ``OriginalMod/Space/decompiled/assets/hbm/lang/<lang>.lang``（Space 上游，键名带 ``item.`` 前缀）；
2. ``OriginalMod/extracted/assets/hbm/lang/<lang>.lang``（旧版 HBM 抽取包）；
3. 都没有的（Space 自己的 GUI 标题、本模组历史物品）用下面的 SPECIAL 手写。

用法::

    python tools/fill_content_lang.py --check   # 只报告
    python tools/fill_content_lang.py           # 写入
"""

from __future__ import annotations

import glob
import os
import re
import sys
import zipfile

ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
LANG_DIR = os.path.join(ROOT, "src", "main", "resources", "assets", "hbmhashup", "lang")
SPACE_LANG = os.path.join(ROOT, "OriginalMod", "Space", "decompiled", "assets", "hbm", "lang")
OLD_LANG = os.path.join(ROOT, "OriginalMod", "extracted", "assets", "hbm", "lang")
HBM_JAR = os.path.join(ROOT, "OriginalMod", "HBM-NTM-.1.0.27_X5863.jar")

LANGS = ["en_US", "zh_CN", "zh_TW", "de_DE", "fr_FR", "it_IT", "ja_JP", "pl_PL", "pt_BR", "ru_RU", "uk_UA"]

# 上游没有的键：Space 自己的 GUI 标题 + 本模组历史物品
SPECIAL = {
    "container.air": ("Atmospheric Compressor", "大气压缩机", "大氣壓縮機"),
    "container.airScrubber": ("CO2 Scrubber", "二氧化碳洗涤器", "二氧化碳洗滌器"),
    "container.algaeFilm": ("Algae Film", "藻膜", "藻膜"),
    "container.alkylation": ("Alkylation Unit", "烷基化装置", "烷基化裝置"),
    "container.atmosphereVent": ("Air Pump", "空气泵", "空氣泵"),
    "container.dishControl": ("Dish Control", "天线控制台", "天線控制台"),
    "container.dysonConverterAnatmogenesis": ("Dyson Converter (Anatmogenesis)", "戴森转换器（Anatmogenesis）", "戴森轉換器（Anatmogenesis）"),
    "container.gasDock": ("Gas Dock", "气体对接坞", "氣體對接塢"),
    "container.htr": ("LPW-3N Station Thruster", "LPW-3N 空间站推进器", "LPW-3N 太空站推進器"),
    "container.htrf4": ("HTR-F4 Station Thruster (LEGACY)", "HTR-F4 空间站推进器（旧版）", "HTR-F4 太空站推進器（舊版）"),
    "container.htrfneo": ("HTR-F4 NEO Station Thruster", "HTR-F4 NEO 空间站推进器", "HTR-F4 NEO 太空站推進器"),
    "container.launchPadRocket": ("Rocket Launch Pad", "火箭发射台", "火箭發射台"),
    "container.machineDriveProcessor": ("Drive Processor", "驱动处理器", "驅動處理器"),
    "container.machineDysonConverterHE": ("Dyson Converter (HE)", "戴森转换器（HE）", "戴森轉換器（HE）"),
    "container.machineDysonConverterTU": ("Dyson Converter (TU)", "戴森转换器（TU）", "戴森轉換器（TU）"),
    "container.machineDysonLauncher": ("Dyson Swarm Launcher", "戴森云发射器", "戴森雲發射器"),
    "container.machineDysonReceiver": ("Dyson Receiver", "戴森接收器", "戴森接收器"),
    "container.machineMagma": ("Magma Drill", "岩浆钻机", "岩漿鑽機"),
    "container.machineRocketAssembly": ("Rocket Assembly", "火箭组装台", "火箭組裝台"),
    "container.machineStardar": ("Stardar", "星雷达", "星雷達"),
    "container.milkreformer": ("Milk Reformer", "牛奶重整机", "牛奶重組機"),
    "container.orbitalStation": ("Orbital Station", "轨道空间站", "軌道太空站"),
    "container.orbitalStationComputer": ("Orbital Station Computer", "空间站计算机", "太空站電腦"),
    "container.orbitalStationLauncher": ("Orbital Station Launcher", "空间站发射器", "太空站發射器"),
    "container.transporter": ("Transporter", "传送器", "傳送器"),
    "container.warController": ("War Controller", "战争控制器", "戰爭控制器"),
    "container.xenonThruster": ("Xenon Thruster", "氙推进器", "氙推進器"),
    "hbmhashup.energy_core.name": ("Energy Core", "能量核心", "能量核心"),
    "hbmhashup.fusion_projector.name": ("Fusion Reactor Projector", "聚变反应堆投影器", "聚變反應爐投影器"),
    "hbmhashup.legacy_manual.name": ("Field Manual", "操作手册", "操作手冊"),
    "hbmhashup.portable_light.name": ("Portable Floodlight", "便携式照明灯", "攜帶式照明燈"),
    "hbmhashup.tritium_deuterium_cake.name": ("Tritium-Deuterium Cake", "氚氘蛋糕", "氚氘蛋糕"),
    "tile.hbmhashup.legacy_fusion_plasma.name": ("Fusion Plasma", "聚变等离子体", "聚變電漿"),
    # 上游把这个名字后来改成了「Gas Giant Harvester」，我们这台是卫星对接坞，不能照抄
    "tile.gas_dock.name": ("Gas Dock", "气体对接坞", "氣體對接塢"),
    "mp_s_20.name": ("Size 20 Stability Unit", "20 号稳定翼", "20 號穩定翼"),
    "sat_war.name": ("War Satellite", "军用卫星", "軍用衛星"),
}


def load_file(path: str) -> dict:
    data = {}
    if not os.path.exists(path):
        return data
    with open(path, encoding="utf-8", errors="replace") as f:
        for line in f:
            line = line.strip()
            if not line or line.startswith("#") or "=" not in line:
                continue
            k, v = line.split("=", 1)
            data[k] = v
    return data


def load_hbm_jar(lang: str) -> dict:
    data = {}
    if not os.path.exists(HBM_JAR):
        return data
    with zipfile.ZipFile(HBM_JAR) as z:
        name = "assets/hbm/lang/%s.lang" % lang
        if name not in z.namelist():
            return data
        for line in z.read(name).decode("utf-8", "replace").splitlines():
            line = line.strip()
            if not line or line.startswith("#") or "=" not in line:
                continue
            k, v = line.split("=", 1)
            data[k] = v
    return data


def scan_required_keys() -> dict:
    """扫源码得到「应该存在的键」-> 来源文件名。"""
    need = {}
    for path in glob.glob(os.path.join(ROOT, "src/main/java/com/hbm/hashup/**/*.java"), recursive=True):
        if os.sep + "mixin" + os.sep in path:
            continue
        with open(path, encoding="utf-8", errors="replace") as f:
            text = f.read()
        for m in re.finditer(r'setUnlocalizedName\("([^"]+)"\)', text):
            need.setdefault(m.group(1) + ".name", os.path.basename(path))
        for m in re.finditer(r'setBlockName\("([^"]+)"\)', text):
            need.setdefault("tile." + m.group(1) + ".name", os.path.basename(path))
        for m in re.finditer(r'return "(container\.[A-Za-z0-9_.]+)"', text):
            need.setdefault(m.group(1), os.path.basename(path))
    return need


def resolve_upstream(tables: dict, key: str, lang: str):
    """按 Space -> 旧版 HBM 的顺序查；物品键还要试上游的 ``item.`` 前缀。"""
    for table in (tables["space"].get(lang), tables["old"].get(lang)):
        if not table:
            continue
        if key in table:
            return table[key]
        if key.endswith(".name") and ("item." + key) in table:
            return table["item." + key]
    return None


def special_value(key: str, lang: str):
    entry = SPECIAL.get(key)
    if not entry:
        return None
    if lang == "zh_CN":
        return entry[1]
    if lang == "zh_TW":
        return entry[2]
    return entry[0]


def main() -> int:
    check_only = "--check" in sys.argv
    required = scan_required_keys()

    tables = {"space": {}, "old": {}}
    for lang in LANGS:
        tables["space"][lang] = load_file(os.path.join(SPACE_LANG, "%s.lang" % lang))
        tables["old"][lang] = load_file(os.path.join(OLD_LANG, "%s.lang" % lang))

    # 只有 en_US 是兜底语言：其它语言缺键会自动回退到 en_US，所以只需保证
    # en / zh_CN / zh_TW 三份齐全（本仓库一直只维护这三种）。
    total_added = 0
    for lang in LANGS:
        path = os.path.join(LANG_DIR, "%s.lang" % lang)
        ours = load_file(path)
        hbm = load_hbm_jar(lang)

        if lang in ("en_US", "zh_CN"):
            missing = [k for k in required if k not in ours and k not in hbm]
        elif lang == "zh_TW":
            # 繁体没有上游语言包，只写我们手写过的条目，其余回退英文
            missing = [k for k in required if k not in ours and k not in hbm and k in SPECIAL]
        else:
            # 其它语言不写：MC 1.7.10 会先用 en_US 托底，再叠加当前语言，
            # 所以 en_US 补齐后这些语言显示英文而不是裸键名（本仓库一直这么维护）。
            missing = []
        if not missing:
            print("%-6s 无缺失" % lang)
            continue

        entries = []
        unresolved = []
        for key in sorted(missing):
            value = special_value(key, lang)
            if value is None:
                value = resolve_upstream(tables, key, lang)
            if value is None and lang == "zh_TW":
                # 上游没有繁体包：先用英文，至少不是裸键名
                value = special_value(key, "en_US") or resolve_upstream(tables, key, "en_US")
            if value is None:
                value = resolve_upstream(tables, key, "en_US") or special_value(key, "en_US")
            if value is None:
                unresolved.append(key)
                continue
            entries.append("%s=%s" % (key, value))

        print("%-6s 缺 %d，可补 %d，仍无来源 %d" % (lang, len(missing), len(entries), len(unresolved)))
        for key in unresolved:
            print("        无来源:", key, "(%s)" % required[key])

        if entries and not check_only:
            with open(path, "a", encoding="utf-8") as f:
                f.write("\n# ---- Space / 历史物品补全（tools/fill_content_lang.py 生成） ----\n")
                f.write("\n".join(entries) + "\n")
            total_added += len(entries)

    if check_only:
        return 0
    print("共写入 %d 条" % total_added)
    return 0


if __name__ == "__main__":
    raise SystemExit(main())
