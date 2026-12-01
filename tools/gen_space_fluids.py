#!/usr/bin/env python3
"""从 Space 的 Fluids.java 里抽出「新增流体」的定义，生成 SpaceFluids.java。

只做三件事：
 1. 找出 Space 有、主分支没有的 FluidType 字段（按源码出现顺序）；
 2. 把那一段 `NAME = new FluidType(...);` 语句原样搬过来（含链式 addTraits/addContainers）；
 3. 把语句里对「Fluids 内静态字段」的裸引用（GASEOUS/LIQUID/VISCOUS…）改成 `Fluids.X`。

流体特性类仍用 HBM 本体的（FT_Corrosive/FT_Flammable…），只有 Space 自己新增的
FT_Rocket 走本项目已移植的同名类。
"""

from __future__ import annotations

import os
import re
import sys

ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
BASE = os.path.join(ROOT, "OriginalMod", "decompiled", "com/hbm/inventory/fluid/Fluids.java")
SPACE = os.path.join(ROOT, "OriginalMod", "Space", "decompiled", "com/hbm/inventory/fluid/Fluids.java")
VERSION = "1.0.27_X5645_H261"
OUT = os.path.join(ROOT, "src/spacePort/java/com/hbm/hashup/space/content/SpaceFluids.java")

# Fluids 里的静态特性常量（裸名 → 限定名）
STATIC_TRAITS = ["GASEOUS", "LIQUID", "VISCOUS", "EVAP", "DELICIOUS", "SMOKELESS", "PLASMA", "ANTI", "LEADCON", "NOCON", "NOID", "UNSIPHONABLE"]


def fluid_fields(path: str) -> list[str]:
    """按出现顺序返回 FluidType 字段名。"""
    text = open(path, encoding="utf-8", errors="replace").read()
    return re.findall(r"^\s*(?:public\s+static\s+)?(?:final\s+)?FluidType (\w+);", text, re.M) or re.findall(
        r"public static FluidType (\w+);", text
    )


def statement(text: str, name: str) -> str:
    """截取 `name = new FluidType(...)...;` 整条语句（按括号深度找分号）。"""
    m = re.search(rf"^\s*{name} = new FluidType\(", text, re.M)
    if not m:
        raise ValueError(f"找不到 {name} 的定义")
    i = m.start()
    depth = 0
    j = i
    while j < len(text):
        c = text[j]
        if c == "(":
            depth += 1
        elif c == ")":
            depth -= 1
        elif c == ";" and depth == 0:
            break
        j += 1
    body = text[i:j + 1].strip()
    return body


def main() -> int:
    base = set(fluid_fields(BASE))
    space_order = fluid_fields(SPACE)
    new = [n for n in space_order if n not in base]

    text = open(SPACE, encoding="utf-8", errors="replace").read()
    stmts = []
    for name in new:
        try:
            stmts.append((name, statement(text, name)))
        except ValueError as e:
            print(f"!! {e}", file=sys.stderr)

    used_traits = set()
    used_containers = set()
    for _, s in stmts:
        used_traits |= set(re.findall(r"\bFT_\w+", s))
        used_containers |= set(re.findall(r"Fluids\.(CD_\w+)", s))

    # FluidType 的构造器只把自己加进 idMapping/registerOrder，metaOrder 必须手动补：
    # Fluids.getInNiceOrder() 会按 idMapping.size() 遍历 metaOrder，漏加会越界。
    body = "\n".join(s + "\n" + f"Fluids.metaOrder.add({n});" + "\n" for n, s in stmts)

    extra_imports = []
    if "PollutionHandler" in body or "PollutionHandler" in "".join(x for _, x in stmts):
        extra_imports.append("com.hbm.handler.pollution.PollutionHandler")

    imports = sorted(
        ["com.hbm.inventory.fluid.FluidType", "com.hbm.inventory.fluid.Fluids", "com.hbm.render.util.EnumSymbol"]
        + [f"com.hbm.inventory.fluid.trait.{t}" for t in used_traits if t != "FT_Rocket"]
        + (["com.hbm.hashup.space.inventory.fluid.trait.FT_Rocket"] if "FT_Rocket" in used_traits else [])
        + extra_imports
    )

    for t in STATIC_TRAITS:
        body = re.sub(rf"(?<![\w.]){t}\b", f"Fluids.{t}", body)

    fields = "\n".join(f"    public static FluidType {n};" for n, _ in stmts)
    stmt_lines = "\n".join("        " + line for line in body.rstrip().split("\n"))

    header = (
        "// 由 tools/gen_space_fluids.py 从 HBM: Space " + VERSION + " 的 com/hbm/inventory/fluid/Fluids.java 生成。\n"
        "// 内容：Space 分支新增的 " + str(len(stmts)) + " 个流体类型，定义与上游逐字一致（仅把 Fluids 内静态常量的裸引用改成 Fluids.X）。\n"
        "package com.hbm.hashup.space.content;\n\n"
        + "\n".join("import " + i + ";" for i in imports) + "\n\n"
    )
    doc = (
        "/**\n"
        " * Space 独有的流体类型。\n"
        " *\n"
        " * <p>FluidType 的构造器内部会调用 Fluids.registerSelf(this) 自行注册，所以只要在 HBM 注册完\n"
        " * 自己的流体之后调用一次 register()，这些流体就进入全局流体表。注册顺序与上游一致\n"
        " * （ID 与上游不保证相同，因为主分支的流体表本来就不同）。</p>\n"
        " */\n"
        "public final class SpaceFluids {\n\n"
    )
    tail = (
        "\n\n    private static boolean registered;\n\n"
        "    private SpaceFluids() {}\n\n"
        "    public static void register() {\n"
        "        if (registered) {\n"
        "            return;\n"
        "        }\n"
        "        registered = true;\n\n"
        "        registerSpaceTraits();\n\n"
        + stmt_lines + "\n"
        "    }\n\n"
        "    /**\n"
        "     * Space 新增的流体特性类（如 FT_Rocket）不在 HBM 本体 FluidTrait 的静态表里。\n"
        "     * Fluids.writeDefaultTraits 会用 traitNameMap.inverse() 反查名字，缺了会 NPE；\n"
        "     * 本体的 registerTrait 是 private，所以直接往两个 public 静态表里塞。\n"
        "     */\n"
        "    private static void registerSpaceTraits() {\n"
        "        if (!com.hbm.inventory.fluid.trait.FluidTrait.traitNameMap.containsValue(FT_Rocket.class)) {\n"
        "            com.hbm.inventory.fluid.trait.FluidTrait.traitNameMap.put(\"rocket\", FT_Rocket.class);\n"
        "            com.hbm.inventory.fluid.trait.FluidTrait.traitList.add(FT_Rocket.class);\n"
        "        }\n"
        "    }\n"
        "}\n"
    )
    out = header + doc + fields + tail

    os.makedirs(os.path.dirname(OUT), exist_ok=True)
    with open(OUT, "w", encoding="utf-8", newline="\n") as f:
        f.write(out)
    print(f"生成 {OUT}")
    print(f"  流体 {len(stmts)} 个，特质 {len(used_traits)} 种，容器 {sorted(used_containers)}")
    return 0


if __name__ == "__main__":
    raise SystemExit(main())
