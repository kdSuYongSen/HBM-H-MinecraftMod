#!/usr/bin/env python3
"""把移植代码里指向「Space 独有」资源的 `hbm:` 引用改到 `hbmhashup:` 域，并拷贝资源。

判断依据：
    资源在 Space 的解包里存在，但在主分支解包里不存在 → Space 独有 → 必须自带。

主分支已有的资源（例如 hbm:block_steel）保持 hbm: 不动，运行时由 HBM 本体提供。

覆盖四种引用写法：
    1. new ResourceLocation("hbm", "textures/...")
    2. new ResourceLocation("hbm:textures/...")
    3. setTextureName / setBlockTextureName / registerIcon("hbm:名字")
       —— 名字是裸名，实际文件在 textures/{items,blocks,models}/ 下，
          还要考虑多图标变体（tea -> tea_1.png）与点变体（laythe_coral.fire.png）。
    4. 拷贝 *.png 时顺带拷同名 .mcmeta（动画帧），并回头补齐历史遗漏。
"""

from __future__ import annotations

import os
import re
import shutil

ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
SPACE_ASSETS = os.path.join(ROOT, "OriginalMod", "Space", "extracted", "assets", "hbm")
BASE_ASSETS = os.path.join(ROOT, "OriginalMod", "extracted", "assets", "hbm")
OUT_ASSETS = os.path.join(ROOT, "src", "main", "resources", "assets", "hbmhashup")

RE_RL_TWO = re.compile(r'new\s+ResourceLocation\(\s*"hbm"\s*,\s*"([^"]+)"\s*\)')
RE_RL_ONE = re.compile(r'new\s+ResourceLocation\(\s*"hbm:([^"]+)"\s*\)')
RE_ICON = re.compile(r'(setTextureName|setBlockTextureName|registerIcon)\s*\(\s*"hbm:([^"]+)"\s*\)')
# 字符串形式的贴图路径（不经过 new ResourceLocation，例如 withBlockTextures("hbm:textures/blocks/x.png")）
RE_STR_PATH = re.compile(r'"hbm:(textures/[^"]+)"')

# 不同注册方法查不同目录：方块贴图只可能在 blocks/，物品贴图只可能在 items/
KIND_DIRS = {
    "setBlockTextureName": ("textures/blocks",),
    "setTextureName": ("textures/items",),
    "registerIcon": ("textures/blocks", "textures/items"),
}

# 已经声明成 hbmhashup 的引用（历史遗留：域改了但文件没拷）
RE_OWN_RL = re.compile(r'new\s+ResourceLocation\(\s*"hbmhashup"\s*,\s*"([^"]+)"\s*\)')
RE_OWN_RL1 = re.compile(r'new\s+ResourceLocation\(\s*"hbmhashup:([^"]+)"\s*\)')
RE_OWN_ICON = re.compile(
    r'(?:setTextureName|setBlockTextureName|registerIcon)\s*\(\s*"hbmhashup:([^"]+)"\s*\)'
)

# 裸图标名可能落在这些目录
ICON_DIRS = ("textures/items", "textures/blocks", "textures/models")

copied: list[str] = []


def _exists(base: str, rel: str) -> bool:
    return os.path.exists(os.path.join(base, rel))


def is_space_only(rel: str) -> bool:
    return _exists(SPACE_ASSETS, rel) and not _exists(BASE_ASSETS, rel)


def variants(rel: str):
    """一个资源相对路径的可能实际文件名（顺序即优先级）。"""
    yield rel
    stem, ext = os.path.splitext(rel)
    if not ext:
        yield rel + ".png"
        yield rel + ".obj"


def ensure_asset(rel: str) -> bool:
    """把 Space 独有资源拷到 hbmhashup 域（含 .mcmeta），返回是否可用。"""
    dst = os.path.join(OUT_ASSETS, rel)
    src = os.path.join(SPACE_ASSETS, rel)
    if not os.path.exists(src):
        return os.path.exists(dst)
    os.makedirs(os.path.dirname(dst), exist_ok=True)
    if not os.path.exists(dst):
        shutil.copyfile(src, dst)
        copied.append(rel)
    # 动画贴图必须带 mcmeta，否则只显示第一帧
    if rel.endswith(".png"):
        mc = rel + ".mcmeta"
        smc = os.path.join(SPACE_ASSETS, mc)
        dmc = os.path.join(OUT_ASSETS, mc)
        if os.path.exists(smc) and not os.path.exists(dmc):
            shutil.copyfile(smc, dmc)
            copied.append(mc)
    return True


def icon_candidates(name: str, dirs: tuple[str, ...] | None = None) -> list[str]:
    """裸图标名 -> 候选相对路径（含多图标变体）。"""
    name = name.strip().lstrip("/")
    if not name:
        return []
    out: list[str] = []
    dirs = [""] if "/" in name else list(dirs or ICON_DIRS)
    for d in dirs:
        stem = f"{d}/{name}" if d else name
        out.append(stem + ".png")
        base = os.path.join(SPACE_ASSETS, os.path.dirname(stem))
        leaf = os.path.basename(stem)
        for root in (SPACE_ASSETS, BASE_ASSETS):
            probe_dir = os.path.join(root, os.path.dirname(stem)) if os.path.dirname(stem) else root
            if not os.path.isdir(probe_dir):
                continue
            for fn in sorted(os.listdir(probe_dir)):
                if not fn.endswith(".png"):
                    continue
                if re.fullmatch(re.escape(leaf) + r"(_\d+|\.[A-Za-z0-9_]+)\.png", fn):
                    rel = f"{os.path.dirname(stem)}/{fn}" if os.path.dirname(stem) else fn
                    if rel not in out:
                        out.append(rel)
    return out


def fix_icon(name: str, method: str = "registerIcon") -> tuple[bool, list[str]]:
    """返回 (是否需要改域, 需要拷贝的资源列表)。"""
    cands = icon_candidates(name, KIND_DIRS.get(method))
    if not cands:
        return False, []
    owned_by_base = [c for c in cands if _exists(BASE_ASSETS, c)]
    if owned_by_base:
        return False, []  # 本体已有（哪怕只是变体），保持 hbm:
    space_only = [c for c in cands if _exists(SPACE_ASSETS, c)]
    if not space_only:
        return False, []  # 上游也没有，交给扫描工具报告
    return True, space_only


def fix_text(text: str) -> str:
    def repl_icon(m: re.Match) -> str:
        need, files = fix_icon(m.group(2), m.group(1))
        if not need:
            return m.group(0)
        for f in files:
            ensure_asset(f)
        return f'{m.group(1)}("hbmhashup:{m.group(2)}")'

    def repl_two(m: re.Match) -> str:
        rel = m.group(1)
        if "+" in rel:
            return m.group(0)
        if is_space_only(rel) and ensure_asset(rel):
            return f'new ResourceLocation("hbmhashup", "{rel}")'
        return m.group(0)

    def repl_one(m: re.Match) -> str:
        rel = m.group(1)
        if "+" in rel:
            return m.group(0)
        if is_space_only(rel) and ensure_asset(rel):
            return f'new ResourceLocation("hbmhashup:{rel}")'
        return m.group(0)

    def repl_str(m: re.Match) -> str:
        rel = m.group(1)
        if is_space_only(rel) and ensure_asset(rel):
            return f'"hbmhashup:{rel}"'
        return m.group(0)

    text = RE_ICON.sub(repl_icon, text)
    text = RE_STR_PATH.sub(repl_str, text)
    text = RE_RL_TWO.sub(repl_two, text)
    text = RE_RL_ONE.sub(repl_one, text)
    return text


def fix_tree(java_root: str) -> int:
    changed = 0
    for dirpath, _, files in os.walk(java_root):
        for fn in files:
            if not fn.endswith(".java"):
                continue
            path = os.path.join(dirpath, fn)
            with open(path, encoding="utf-8", errors="replace") as f:
                old = f.read()
            new = fix_text(old)
            if new != old:
                with open(path, "w", encoding="utf-8", newline="\n") as f:
                    f.write(new)
                changed += 1
    return changed


def sync_mcmeta() -> list[str]:
    """给已拷贝的贴图补齐 mcmeta（历史上先拷图后补 mcmeta 的漏网）。"""
    added = []
    for dirpath, _, files in os.walk(OUT_ASSETS):
        for fn in files:
            if not fn.endswith(".png"):
                continue
            full = os.path.join(dirpath, fn)
            rel = os.path.relpath(full, OUT_ASSETS).replace(os.sep, "/")
            mc = rel + ".mcmeta"
            smc = os.path.join(SPACE_ASSETS, mc)
            dmc = os.path.join(OUT_ASSETS, mc)
            if os.path.exists(smc) and not os.path.exists(dmc):
                shutil.copyfile(smc, dmc)
                added.append(mc)
    return added


def sync_declared(java_root: str) -> list[str]:
    """把「已经写成 hbmhashup: 但文件没拷」的引用补上（历史遗留）。"""
    added = []
    for dirpath, _, files in os.walk(java_root):
        for fn in files:
            if not fn.endswith(".java"):
                continue
            with open(os.path.join(dirpath, fn), encoding="utf-8", errors="replace") as f:
                text = f.read()
            todo: list[str] = []
            for m in RE_OWN_RL.finditer(text):
                todo += list(variants(m.group(1)))
            for m in RE_OWN_RL1.finditer(text):
                todo += list(variants(m.group(1)))
            for m in RE_OWN_ICON.finditer(text):
                todo += icon_candidates(m.group(1))
            for rel in todo:
                if _exists(OUT_ASSETS, rel) or not _exists(SPACE_ASSETS, rel):
                    continue
                before = len(copied)
                ensure_asset(rel)
                if len(copied) > before:
                    added.append(rel)
    return added


# ---------- 动态拼接的引用（静态正则抓不到） ----------

# 代码里用「前缀 + 变量」拼资源名，没办法按字面量改域，只能按模式改前缀。
# 每条：(文件相对路径, 原文, 替换文)
DYNAMIC_PATCHES = [
    # 星球贴图：textures/misc/space/<名字>.png
    ("src/main/java/com/hbm/hashup/space/dim/CelestialBody.java",
     'new ResourceLocation("hbm", "textures/misc/space/" + name',
     'new ResourceLocation("hbmhashup", "textures/misc/space/" + name'),
    # VOTV 硬盘的物品覆盖层：votv.<天体名>
    ("src/main/java/com/hbm/hashup/space/items/ItemVOTVdrive.java",
     'iconRegister.registerIcon("hbm:votv." + name)',
     'iconRegister.registerIcon("hbmhashup:votv." + name)'),
    # 树苗：sapling_<枚举名>
    ("src/main/java/com/hbm/hashup/space/blocks/BlockNTSapling.java",
     'iconRegister.registerIcon("hbm:sapling_" + sapling.name().toLowerCase(Locale.US))',
     'iconRegister.registerIcon("hbmhashup:sapling_" + sapling.name().toLowerCase(Locale.US))'),
    # 混合贴图方块：hbm: + 构造参数里的名字
    ("src/main/java/com/hbm/hashup/space/blocks/generic/BlockTint.java",
     'reg.registerIcon("hbm:" + this.textureNames[i])',
     'reg.registerIcon("hbmhashup:" + this.textureNames[i])'),
    ("src/main/java/com/hbm/hashup/space/blocks/generic/BlockFallingTint.java",
     'reg.registerIcon("hbm:" + this.textureNames[i])',
     'reg.registerIcon("hbmhashup:" + this.textureNames[i])'),
]

# 上面这些动态前缀背后会用到哪些文件（相对 assets/hbm 的路径 glob 由 fnmatch 处理）
DYNAMIC_ASSETS = [
    "textures/items/votv.*.png",
    "textures/blocks/sapling_*.png",
    "textures/blocks/ike_regolith[2-5].png",
    "textures/blocks/tumor_base[23].png",
    "textures/blocks/fleshv2.png",
    "textures/blocks/pvc_log_side.png",
    "textures/blocks/pvc_log_top.png",
    "textures/blocks/rad_log_side.png",
    "textures/blocks/rad_log_top.png",
    "textures/blocks/vinyl_log_side.png",
    "textures/blocks/vinyl_log_top.png",
    # CelestialBody 用到的 20 个天体贴图（gilly/hale/kerbol/nissee 上游也没有）
    "textures/misc/space/bop.png",
    "textures/misc/space/dres.png",
    "textures/misc/space/duna.png",
    "textures/misc/space/eeloo.png",
    "textures/misc/space/eve.png",
    "textures/misc/space/ike.png",
    "textures/misc/space/jool.png",
    "textures/misc/space/kerbin.png",
    "textures/misc/space/laythe.png",
    "textures/misc/space/minmus.png",
    "textures/misc/space/moho.png",
    "textures/misc/space/mun.png",
    "textures/misc/space/neidon.png",
    "textures/misc/space/ovok.png",
    "textures/misc/space/pol.png",
    "textures/misc/space/sarnus.png",
    "textures/misc/space/slate.png",
    "textures/misc/space/tekto.png",
    "textures/misc/space/thatmo.png",
    "textures/misc/space/tylo.png",
    "textures/misc/space/vall.png",
    # P5 生物贴图（RenderEntityMulti 按「枚举类名_枚举值」动态拼，静态扫描抓不到）
    "textures/entity/scuttlecrab_*.png",
    "textures/entity/depthsquid_*.png",
    "textures/entity/depthSquid_*.png",
    "textures/entity/scrapfish_*.png",
    "textures/entity/siftereel_*.png",
    "textures/entity/creeper_flesh.png",
    "textures/entity/ufo_siege_*.png",
    # 植物多变体贴图（name.枚举名.upper/lower 之类）
    "textures/blocks/plant_tall_laythe.*.png",
    "textures/blocks/rubber_tall.*.png",
    "textures/blocks/rubber_plant.*.png",
    # Space 流体块贴图（本体 GenericFluidBlock 写死 hbm: 域，改用 SpaceGenericFluidBlock）
    "textures/blocks/bromine_*.png",
    "textures/blocks/mercury_*.png",
    "textures/blocks/ccl*.png",
]


def fix_dynamic() -> tuple[int, list[str]]:
    """改动态前缀，并把对应文件拷进来。返回 (改动文件数, 新增文件)。"""
    changed = 0
    for rel, old, new in DYNAMIC_PATCHES:
        path = os.path.join(ROOT, rel)
        if not os.path.exists(path):
            continue
        with open(path, encoding="utf-8", errors="replace") as f:
            text = f.read()
        if old in text:
            with open(path, "w", encoding="utf-8", newline="\n") as f:
                f.write(text.replace(old, new))
            changed += 1

    import fnmatch

    added: list[str] = []
    # 收集 space 解包里所有文件，按 glob 匹配
    all_files = []
    for dirpath, _, files in os.walk(SPACE_ASSETS):
        for fn in files:
            rel = os.path.relpath(os.path.join(dirpath, fn), SPACE_ASSETS).replace(os.sep, "/")
            all_files.append(rel)
    for pattern in DYNAMIC_ASSETS:
        matched = [r for r in all_files if fnmatch.fnmatch(r, pattern)]
        for rel in sorted(matched):
            if not os.path.exists(os.path.join(OUT_ASSETS, rel)):
                ensure_asset(rel)
                added.append(rel)
    return changed, added


if __name__ == "__main__":
    import sys

    target = sys.argv[1] if len(sys.argv) > 1 else os.path.join(ROOT, "src", "main", "java", "com", "hbm", "hashup", "space")
    n = fix_tree(target)
    mc = sync_mcmeta()
    synced = sync_declared(target)
    dyn_n, dyn_added = fix_dynamic()
    print(f"改动 {n} 个文件，拷贝 {len(copied)} 个资源，补 mcmeta {len(mc)} 个，补声明 {len(synced)} 个，"
          f"动态前缀 {dyn_n} 个文件 / {len(dyn_added)} 个资源")
    for c in copied:
        print("  +", c)
    for c in mc:
        print("  ~", c)
