#!/usr/bin/env python3
"""从 Space 的 ModBlocks.java 生成方块注册类（SpacePlanetBlocks / 后续阶段可复用）。

用法：
    python tools/gen_space_blocks.py <清单文件>

清单每行一个方块字段名（如 moon_rock）。生成内容：
  1. 抽取 `NAME = new Cls(...)...;` 整条语句（跨行、链式调用都支持）；
  2. 经 tools/space_port.py 的 rewrite() 处理（类改名 + 成员重定向）；
  3. 贴图：`.setBlockTextureName("hbm:X")` 中主分支没有的资源，拷到
     src/main/resources/assets/hbmhashup/textures/blocks/X.png 并把域改成 hbmhashup；
  4. 输出带字段声明 + register() 的 Java 类。
"""

from __future__ import annotations

import os
import re
import shutil
import sys

ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
sys.path.insert(0, os.path.join(ROOT, "tools"))
import space_port as sp  # noqa: E402

SRC = os.path.join(ROOT, "OriginalMod/Space/decompiled/com/hbm/blocks/ModBlocks.java")
OUT_DIR = os.path.join(ROOT, "src/spacePort/java/com/hbm/hashup/space/content")
# 清单文件名 → 生成类名
CLASS_BY_LIST = {
    "space_blocks_all.txt": "SpacePlanetBlocks",
    "space_blocks_machines.txt": "SpaceMachineBlocks",
}
# 清单 → 依赖的主分支基类（生成类自己的 import 由 collect_imports 补）
BASE_CLASS = {
    "SpacePlanetBlocks": ("星球岩石、矿石与结构方块。", "SpacePlanetBlocks"),
    "SpaceMachineBlocks": ("机器方块（推进器、戴森球等）。", "SpaceMachineBlocks"),
}
BASE_ASSETS = os.path.join(ROOT, "OriginalMod/extracted/assets")
SPACE_ASSETS = os.path.join(ROOT, "OriginalMod/Space/extracted/assets")
OUT_ASSETS = os.path.join(ROOT, "src/main/resources/assets/hbmhashup")

TEX_RE = re.compile(r'\.setBlockTextureName\("hbm:([^"]+)"\)')
JAVA_KEYWORDS = {"meta"}


def statement(text: str, name: str) -> str:
    m = re.search(rf"^\s*{name} = new ", text, re.M)
    if not m:
        raise ValueError(f"找不到 {name}")
    i = m.start()
    depth = 0
    j = i
    while j < len(text):
        c = text[j]
        if c in "([":
            depth += 1
        elif c in ")]":
            depth -= 1
        elif c == ";" and depth == 0:
            break
        j += 1
    stmt = text[i:j + 1].strip()
    # 去掉开头的 "name = "，只保留右侧表达式
    return stmt.split("=", 1)[1].strip()


def resolve_texture(init: str, copied: list[str]) -> str:
    def repl(m: re.Match) -> str:
        rel = m.group(1)
        src = os.path.join(SPACE_ASSETS, "hbm", "textures/blocks", rel + ".png")
        in_base = os.path.exists(os.path.join(BASE_ASSETS, "hbm", "textures/blocks", rel + ".png"))
        if in_base or not os.path.exists(src):
            return m.group(0)
        dst = os.path.join(OUT_ASSETS, "textures/blocks", rel + ".png")
        os.makedirs(os.path.dirname(dst), exist_ok=True)
        if not os.path.exists(dst):
            shutil.copyfile(src, dst)
        copied.append(rel)
        return f'.setBlockTextureName("hbmhashup:{rel}")'

    return TEX_RE.sub(repl, init)


def class_index() -> dict[str, str]:
    """Space 源码里的 类名 → 全限定名（用来补 import）。"""
    idx = {}
    for root, _, files in os.walk(os.path.join(ROOT, "OriginalMod/Space/decompiled")):
        for f in files:
            if f.endswith(".java"):
                fq = os.path.relpath(os.path.join(root, f), os.path.join(ROOT, "OriginalMod/Space/decompiled"))
                fq = fq[:-5].replace(os.sep, "/").replace("/", ".")
                idx.setdefault(f.split(".")[0], fq)
    return idx


CLASS_INDEX = class_index()

# 原版/Forge 的常用类（Space 源码按简单名引用）
VANILLA = {
    "BlockFalling": "net.minecraft.block.BlockFalling",
    "Block": "net.minecraft.block.Block",
    "Material": "net.minecraft.block.material.Material",
    "Blocks": "net.minecraft.init.Blocks",
    "EntityPlayer": "net.minecraft.entity.player.EntityPlayer",
    "World": "net.minecraft.world.World",
    "ItemStack": "net.minecraft.item.ItemStack",
    "ItemSeedFood": "net.minecraft.item.ItemSeedFood",
    "AxisAlignedBB": "net.minecraft.util.AxisAlignedBB",
    "MathHelper": "net.minecraft.util.MathHelper",
}


def collect_imports(body: str) -> list[str]:
    used = set(re.findall(r"\b([A-Z][A-Za-z0-9_]*)\b", body))
    # 类改名后（BlockOre → SpaceBlockOre）要按新名字找回全限定名
    rename = {new: old for old, new in sp.CLASS_RENAMES.items()}
    out = set()
    for name in used:
        fq = CLASS_INDEX.get(name) or CLASS_INDEX.get(rename.get(name, "")) or VANILLA.get(name)
        if not fq:
            continue
        out.add(sp.map_class(fq))  # 新增类与整类复制的类都会映射到我们自己的包
    return sorted(out)


def main() -> int:
    if len(sys.argv) < 2:
        print("用法: gen_space_blocks.py <清单文件>", file=sys.stderr)
        return 2

    list_name = os.path.basename(sys.argv[1])
    cls_name = CLASS_BY_LIST.get(list_name, "SpacePlanetBlocks")
    out_path = os.path.join(OUT_DIR, cls_name + ".java")
    doc, _ = BASE_CLASS.get(cls_name, ("机器方块。", cls_name))
    names = [l.strip() for l in open(sys.argv[1], encoding="utf-8") if l.strip() and not l.startswith("#")]
    # GenericFluid 是 Fluid 不是 Block：不注册方块，且必须先生成（其它方块引用它）
    text_ = open(SRC, encoding="utf-8", errors="replace").read()
    fluids = [n for n in names if re.search(rf"^\s*{n} = new GenericFluid\(", text_, re.M)]
    names = fluids + [n for n in names if n not in fluids]
    text = open(SRC, encoding="utf-8", errors="replace").read()

    body, fields, copied = [], [], []
    for name in names:
        if name in JAVA_KEYWORDS:
            continue
        try:
            init = resolve_texture(sp.rewrite(statement(text, name)), copied)
        except ValueError as e:
            print(f"!! {e}", file=sys.stderr)
            continue
        if "new GenericFluid(" in init:
            # Fluid 必须先注册到 FluidRegistry：GenericFluidBlock 的构造器会 new FluidStack(fluid, ...)，
            # 未注册的 Fluid 直接抛 IllegalArgumentException。上游 ModBlocks 里紧跟一行 registerFluid，
            # 这里是按名字抽语句，抽不到那行，必须自己补。
            reg = f"\n        net.minecraftforge.fluids.FluidRegistry.registerFluid({name});"
        else:
            reg = f'\n        GameRegistry.registerBlock({name}, "{name}");'
        body.append(f"        {name} = {init}{reg}")
        fields.append(f"    public static {'Fluid' if 'new GenericFluid(' in init else 'Block'} {name};")

    all_body = "\n".join(b for b in body)
    imports = [i for i in collect_imports(all_body) if i != "com.hbm.main.MainRegistry"]
    out = (
        "// 由 tools/gen_space_blocks.py 从 HBM: Space 1.0.27_X5645_H261 的 com/hbm/blocks/ModBlocks.java 生成。\n"
        f"// 内容：{len(fields)} 个星球方块，定义与上游逐字一致；主分支没有的贴图已拷到 assets/hbmhashup。\n"
        "package com.hbm.hashup.space.content;\n\n"
        + "".join(f"import {i};\n" for i in imports)
        + "import com.hbm.main.MainRegistry;\n"
        "import cpw.mods.fml.common.registry.GameRegistry;\n"
        "import net.minecraft.block.Block;\n"
        "import net.minecraft.block.material.Material;\n"
        "import net.minecraft.init.Blocks;\n"
        "import net.minecraftforge.fluids.Fluid;\n\n"
        f"/** {doc} */\n"
        f"public final class {cls_name} {{\n\n"
        + "\n".join(fields) + "\n\n"
        "    private static boolean registered;\n\n"
        f"    private {cls_name}() {{}}\n\n"
        "    public static void register() {\n"
        "        if (registered) {\n            return;\n        }\n"
        "        registered = true;\n\n"
        + "\n".join(body) + "\n"
        "    }\n}\n"
    )
    os.makedirs(OUT_DIR, exist_ok=True)
    with open(out_path, "w", encoding="utf-8", newline="\n") as f:
        f.write(out)
    print(f"生成 {out_path}：方块 {len(fields)} 个，拷贝贴图 {len(copied)} 张")
    return 0


if __name__ == "__main__":
    raise SystemExit(main())
