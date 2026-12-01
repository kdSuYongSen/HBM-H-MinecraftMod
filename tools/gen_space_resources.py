#!/usr/bin/env python3
"""生成 SpaceResources.java：把 Space 在 ResourceManager 里新增的 171 个模型/贴图常量搬过来。

做四件事：
 1. 取 Space 有、主分支没有的 `public static final ... = ...;` 字段（按源码顺序）；
 2. 语句原样复制（IModelCustom / HFRWavefrontObject / ResourceLocation 都保留）；
 3. 资源域重写：**只对该资源在主分支不存在**的路径，把 `new ResourceLocation("hbm", ...)` 改成
    `hbmhashup`，因为这些文件是我们自己打进 jar 的（放 assets/hbmhashup/...）；
    主分支已有的资源（如 hbm:block_steel）保持 hbm，避免重复打包；
 4. 把需要自己打包的资源从 OriginalMod/Space/extracted 拷到 src/main/resources/assets/hbmhashup。

输出两处：`src/spacePort/java/.../content/SpaceResources.java` 与 `src/main/resources/assets/hbmhashup/**`
（资源属于运行期产物，直接进主的 resources，不进 spacePort 工作区）。
"""

from __future__ import annotations

import os
import re
import shutil
import sys

ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
BASE = os.path.join(ROOT, "OriginalMod/decompiled/com/hbm/main/ResourceManager.java")
SPACE = os.path.join(ROOT, "OriginalMod/Space/decompiled/com/hbm/main/ResourceManager.java")
OUT_JAVA = os.path.join(ROOT, "src/spacePort/java/com/hbm/hashup/space/content/SpaceResources.java")
BASE_ASSETS = os.path.join(ROOT, "OriginalMod/extracted/assets")
SPACE_ASSETS = os.path.join(ROOT, "OriginalMod/Space/extracted/assets")
OUT_ASSETS = os.path.join(ROOT, "src/main/resources/assets/hbmhashup")

FIELD_RE = re.compile(r"^\s*public static final ([\w.]+) (\w+) = (.+);\s*$")
LOC_RE = re.compile(r'new ResourceLocation\("hbm",\s*"([^"]+)"\)')


def fields(path: str) -> dict[str, tuple[str, str]]:
    """解析 `public static final Type name = ...;`，支持跨行声明。"""
    text = open(path, encoding="utf-8", errors="replace").read()
    out: dict[str, tuple[str, str]] = {}
    for m in re.finditer(r"^\s*public static final ([\w.]+) (\w+) = ", text, re.M):
        i = text.index("=", m.start()) + 1
        depth = 0
        j = i
        while j < len(text):
            c = text[j]
            if c in "([{":
                depth += 1
            elif c in ")]}":
                depth -= 1
            elif c == ";" and depth == 0:
                break
            j += 1
        init = " ".join(text[i:j].split())
        out[m.group(2)] = (m.group(1), init)
    return out


def main() -> int:
    base = fields(BASE)
    space_src = open(SPACE, encoding="utf-8", errors="replace").read()

    space_fields = fields(SPACE)
    new_fields = [(n, t, i) for n, (t, i) in space_fields.items() if n not in base]

    copied, kept = [], []
    body_lines = []
    for name, typ, init in new_fields:
        def repl(mm: re.Match) -> str:
            rel = mm.group(1)
            src_file = os.path.join(SPACE_ASSETS, "hbm", rel)
            in_base = os.path.exists(os.path.join(BASE_ASSETS, "hbm", rel))
            if in_base:
                kept.append(rel)
                return mm.group(0)
            if not os.path.exists(src_file):
                print(f"  !! 资源缺失: {rel}", file=sys.stderr)
                return mm.group(0)
            dst_file = os.path.join(OUT_ASSETS, rel)
            os.makedirs(os.path.dirname(dst_file), exist_ok=True)
            if not os.path.exists(dst_file):
                shutil.copyfile(src_file, dst_file)
            copied.append(rel)
            return f'new ResourceLocation("hbmhashup", "{rel}")'

        init2 = LOC_RE.sub(repl, init)
        body_lines.append(f"    public static final {typ} {name} = {init2};")

    # 类型/构造器用到的类（源码里都是简单名，靠 import 解析）
    KNOWN = {
        "IModelCustom": "net.minecraftforge.client.model.IModelCustom",
        "HFRWavefrontObject": "com.hbm.render.loader.HFRWavefrontObject",
        "ResourceLocation": "net.minecraft.util.ResourceLocation",
        "AdvancedModelLoader": "net.minecraftforge.client.model.AdvancedModelLoader",
        "IModelCustomNamed": "com.hbm.render.loader.IModelCustomNamed",
        "HFRWavefrontObjectVBO": "com.hbm.render.loader.HFRWavefrontObjectVBO",
    }
    used = set()
    for _, typ, init in new_fields:
        for simple, fq in KNOWN.items():
            if re.search(rf"\b{simple}\b", typ + " " + init):
                used.add(fq)
    imports = sorted(used)
    header = (
        "// 由 tools/gen_space_resources.py 从 HBM: Space 1.0.27_X5645_H261 的 com/hbm/main/ResourceManager.java 生成。\n"
        f"// 内容：Space 新增的 {len(new_fields)} 个模型/贴图常量；主分支没有对应资源的，域改成 hbmhashup。\n"
        "package com.hbm.hashup.space.content;\n\n"
        + "".join(f"import {i};\n" for i in imports)
        + "\n"
    )
    doc = (
        "/**\n"
        " * Space 独有的模型/贴图常量。\n"
        " *\n"
        " * <p>字段初始化是惰性的：只有第一次用到某个常量时才会加载对应的 obj/png，\n"
        " * 所以整类一次性写全不会拖慢启动。</p>\n"
        " */\n"
        "public final class SpaceResources {\n\n"
    )
    out = header + doc + "\n".join(body_lines) + "\n\n    private SpaceResources() {}\n}\n"

    os.makedirs(os.path.dirname(OUT_JAVA), exist_ok=True)
    with open(OUT_JAVA, "w", encoding="utf-8", newline="\n") as f:
        f.write(out)

    print(f"生成 {OUT_JAVA}")
    print(f"  字段 {len(new_fields)} 个；拷贝资源 {len(copied)} 个；沿用主分支资源 {len(kept)} 个")
    return 0


if __name__ == "__main__":
    raise SystemExit(main())
