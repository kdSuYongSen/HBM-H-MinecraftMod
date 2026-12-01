#!/usr/bin/env python3
"""为移植过来的 Space 内容生成/补齐语言条目。

为什么需要它：1.7.10 的本地化键由 **unlocalizedName** 决定（`tile.<name>.name` /
`item.<name>.name`），而我们的方块/物品是脚本生成的，注册名用的是字段名 —— 两者在
上游并不总是一致（例如字段 `spike_cacti` 的 setBlockName 是 `rubber_tall`）。
所以这里统一按 `setBlockName` / `setUnlocalizedName` 收集。

取值优先级：上游同语言 → 上游 en_US → 人工兜底表（上游确实没有的少数条目）。

用法：
    python tools/gen_space_lang.py            # 写入 src/main/resources/assets/hbmhashup/lang
    python tools/gen_space_lang.py --check    # 只报告覆盖率
"""

from __future__ import annotations

import os
import re
import sys

ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
SRC_ROOT = os.path.join(ROOT, "src", "main", "java", "com", "hbm", "hashup", "space")
UP_LANG = os.path.join(ROOT, "OriginalMod", "Space", "extracted", "assets", "hbm", "lang")
# HBM 本体的语言文件：这些键已由 hbm 域提供，我们不重复定义（项目既有约定：不覆盖本体）
BASE_LANG = os.path.join(ROOT, "OriginalMod", "extracted", "assets", "hbm", "lang")
OUT_LANG = os.path.join(ROOT, "src", "main", "resources", "assets", "hbmhashup", "lang")

# 项目已有的语言文件（决定要产出哪些）
LANGS = ["en_US", "zh_CN", "zh_TW", "de_DE", "fr_FR", "it_IT", "ja_JP", "pl_PL", "pt_BR", "ru_RU", "uk_UA"]

# 上游确实没有的条目：英文 / 中文
MANUAL = {
    "tile.combat_drop.name": ("Combat Drop Pod", "战斗空投舱"),
    "tile.plant_tall_laythe.name": ("Tall Laythe Grass", "Laythe 高草"),
    "tile.sapling.name": ("Polymer Sapling", "聚合物树苗"),
    "tile.troll_disturber.name": ("Troll Disturber", "巨魔干扰器"),
    "tile.war_controller.name": ("War Controller", "战争控制台"),
    "item.divine_shard.name": ("Divine Shard", "神圣碎片"),
    "item.mp_s_20.name": ("20 Series Stability Fin", "20 型尾翼"),
    "item.sat_war.name": ("Military Satellite", "军用卫星"),
    # Forge Fluid（GenericFluid）的显示键是 fluid.<name>，上游也没提供
    "fluid.bromine_fluid": ("Bromine", "烷基溴"),
    "fluid.ccl_fluid": ("Carbon Tetrachloride", "四氯化碳"),
    "fluid.mercury_fluid": ("Mercury", "水银"),
}

RE_BLOCK_ENTRY = re.compile(r"^\s+(\w+) = (.*?);\n\s+GameRegistry\.registerBlock\(\1, \"\1\"\)", re.S | re.M)
RE_ITEM_ENTRY = re.compile(r"^\s+(\w+) = (.*?);\n\s+GameRegistry\.registerItem\(\1, \"\1\"\)", re.S | re.M)


def load(path: str) -> dict[str, str]:
    out: dict[str, str] = {}
    if not os.path.exists(path):
        return out
    with open(path, encoding="utf-8", errors="replace") as f:
        for line in f:
            line = line.strip()
            if not line or line.startswith("#") or "=" not in line:
                continue
            key, value = line.split("=", 1)
            out[key.strip()] = value.strip()
    return out


def collect_names() -> tuple[list[str], list[str], list[str]]:
    """返回 (方块 unlocalizedName, 物品 unlocalizedName, GUI 容器标题键, 流体名)。"""
    blocks: list[str] = []
    items: list[str] = []
    containers: list[str] = []
    fluids: list[str] = []
    forge_fluids: list[str] = []
    for dirpath, _, files in os.walk(SRC_ROOT):
        for fn in sorted(files):
            if not fn.endswith(".java"):
                continue
            text = open(os.path.join(dirpath, fn), encoding="utf-8", errors="replace").read()

            for m in RE_BLOCK_ENTRY.finditer(text):
                name = re.search(r'\.setBlockName\("([^"]+)"\)', m.group(2))
                if name:
                    blocks.append(name.group(1))
            for m in RE_ITEM_ENTRY.finditer(text):
                name = re.search(r'\.setUnlocalizedName\("([^"]+)"\)', m.group(2))
                if name:
                    items.append(name.group(1))

            # 手写类（SpaceBlocks / SpaceItems / SpaceCrateTemplate 等）
            for m in re.finditer(r'new\s+[\w.]+\([^;]*?\)\s*\n?\s*\.setBlockName\("([^"]+)"\)', text):
                blocks.append(m.group(1))
            for m in re.finditer(r'\.setUnlocalizedName\("([^"]+)"\)', text):
                items.append(m.group(1))
            containers += re.findall(r'"(container\.[A-Za-z0-9_.]+)"', text)
            # 流体：FluidType 的本地化键是 hbmfluid.<name.toLowerCase()>
            fluids += re.findall(r'= new FluidType\("([A-Za-z0-9_]+)"', text)
            # Forge 的 Fluid / GenericFluid 用 fluid.<name> 作为显示键
            forge_fluids += re.findall(r'= new Generic(?:Finite)?Fluid\("([A-Za-z0-9_]+)"', text)

    def uniq(seq: list[str]) -> list[str]:
        return sorted(dict.fromkeys(seq))

    return uniq(blocks), uniq(items), uniq(containers), uniq(fluids), uniq(forge_fluids)


def key_of_item(name: str) -> str:
    return name if name.startswith("item.") else f"item.{name}.name"


# Space 新增生物：注册名（= EntityRegistry 的 name）→ (英文兜底, 中文兜底)
# 键格式是 entity.<modid>.<name>.name，FML 注册模组实体会自动加 <modid>. 前缀，
# 本项目的 modid 是 hbmhashup，所以不能用上游的 entity.hbm.* 键。
MOB_KEYS = {
    "entity_moon_cow": ("Mun Cow", "月球牛"),
    "entity_scutterfish": ("Scutterfish", "甲壳鱼"),
    "entity_scuttlecrab": ("Scuttlecrab", "甲壳蟹"),
    "entity_scrapfish": ("Scrapfish", "废铁鱼"),
    "entity_siftereel": ("Sifter Eel", "滤食鳗"),
    "entity_depthsquid": ("Depth Squid", "深海鱿鱼"),
    "entity_mob_flesh_creeper": ("Flesh Creeper", "血肉苦力怕"),
    "entity_tankbot": ("Tankbot", "坦克机器人"),
    "entity_war_behemoth": ("War Behemoth", "战争巨兽"),
    "entity_ntm_bfa": ("Radioactive Angel", "辐射天使"),
    "entity_meme_ufo": ("Mini UFO", "迷你飞碟"),
}


def build(
    lang: str,
    up_en: dict[str, str],
    up: dict[str, str],
    base: dict[str, str],
    blocks: list[str],
    items: list[str],
    containers: list[str],
    fluids: list[str],
    forge_fluids: list[str],
) -> dict[str, str]:
    """生成该语言应有的 key→value（只包含 name 与上游存在的 desc）。"""
    entries: dict[str, str] = {}
    keys = (
        [f"tile.{n}.name" for n in blocks]
        + [key_of_item(n) for n in items]
        + list(containers)
        + [f"hbmfluid.{n.lower()}" for n in fluids]
        + [f"fluid.{n}" for n in forge_fluids]
    )

    for key in keys:
        if key in base:  # HBM 本体已有翻译，不重复定义
            continue
        value = up.get(key) or up_en.get(key)
        if value is None and key in MANUAL:
            value = MANUAL[key][1] if lang == "zh_CN" else MANUAL[key][0]
        if value is None:
            continue
        entries[key] = value
        # 描述（上游有就带上，tooltip 需要）
        desc = up.get(key.replace(".name", ".desc")) or up_en.get(key.replace(".name", ".desc"))
        if desc:
            entries[key.replace(".name", ".desc")] = desc

    # 生物名：键在本项目自己的域下（上游是 entity.hbm.*，不能直接复用）
    for name, (en, zh) in MOB_KEYS.items():
        key = f"entity.hbmhashup.{name}.name"
        if key in base:
            continue
        src = up.get(f"entity.hbm.{name}.name") or up_en.get(f"entity.hbm.{name}.name")
        entries[key] = src or (zh if lang == "zh_CN" else en)
    return entries


def main() -> int:
    check = "--check" in sys.argv
    blocks, items, containers, fluids, forge_fluids = collect_names()

    up_en = load(os.path.join(UP_LANG, "en_US.lang"))
    base_en = load(os.path.join(BASE_LANG, "en_US.lang"))
    if not check:
        os.makedirs(OUT_LANG, exist_ok=True)

    total_missing = 0
    for lang in LANGS:
        up = load(os.path.join(UP_LANG, f"{lang}.lang")) if lang != "en_US" else up_en
        # 1.7.10 的 locale fallback 最终落到 HBM 的 en_US，所以统一以它为过滤基准：
        # HBM en_US 里已有的键，任何语言都不需要我们补（缺翻译时客户端会回退到它）。
        base = base_en
        wanted = build(lang, up_en, up, base, blocks, items, containers, fluids, forge_fluids)
        path = os.path.join(OUT_LANG, f"{lang}.lang")
        existing = load(path)

        missing = [k for k in wanted if k not in existing]
        total_missing += len(missing)
        # 覆盖率：以 en_US 应有的键为基准，统计本语言最终能提供多少
        covered = sum(1 for k in wanted if k in existing or k in wanted)
        print(f"{lang:6} 应有 {len(wanted):3d}  已有 {len(existing):3d}  需补 {len(missing):3d}")

        if check or not missing:
            continue

        # 追加缺失条目（保留原文件内容与顺序）
        lines = []
        if os.path.exists(path):
            with open(path, encoding="utf-8") as f:
                lines = f.read().split("\n")
            while lines and lines[-1] == "":
                lines.pop()
            lines.append("")
        lines.append(f"# ===== HBM: Space 移植内容（由 tools/gen_space_lang.py 生成）=====")
        for key in sorted(missing):
            lines.append(f"{key}={wanted[key]}")
        with open(path, "w", encoding="utf-8", newline="\n") as f:
            f.write("\n".join(lines) + "\n")

    if check:
        print(f"\n合计需补 {total_missing} 条")
    return 0


if __name__ == "__main__":
    sys.exit(main())
