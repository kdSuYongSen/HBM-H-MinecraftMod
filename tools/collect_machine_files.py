#!/usr/bin/env python3
"""按机器名收集「配套文件」（方块 / TE / 容器 / GUI / 配方），生成移植清单。

用法：
    python tools/collect_machine_files.py alkylation cryo_distill ... > tools/space_port_p6.txt

每条机器名会匹配：
    com/hbm/blocks/machine/*<Name>*.java
    com/hbm/tileentity/machine/**/*<Name>*.java
    com/hbm/inventory/{container,gui,recipes}/*<Name>*.java

只输出**未移植**（目标路径不存在）且确实存在于 Space 源码里的文件。
"""
import os
import re
import sys

ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
SPACE = os.path.join(ROOT, "OriginalMod", "Space", "decompiled")
MAIN = os.path.join(ROOT, "src", "main", "java")
PORT = os.path.join(ROOT, "src", "spacePort", "java")

SCAN = [
    "com/hbm/blocks/machine",
    "com/hbm/blocks/generic",
    "com/hbm/blocks",
    "com/hbm/tileentity/machine",
    "com/hbm/tileentity/machine/storage",
    "com/hbm/tileentity/machine/oil",
    "com/hbm/inventory/container",
    "com/hbm/inventory/gui",
    "com/hbm/inventory/recipes",
    "com/hbm/inventory",
]


def camel(name: str) -> str:
    return "".join(p.capitalize() for p in re.split(r"[_\W]+", name) if p)


def candidates(name: str) -> list[str]:
    """把 snake_case 机器名转成可能的类名片段。"""
    c = camel(name)
    out = {c, "Machine" + c}
    # 上游命名并不统一：MachineXxx / TileEntityMachineXxx / TileEntityXxx /
    # ContainerMachineXxx / GUIMachineXxx / XxxRecipes
    for prefix in (
        "Machine", "TileEntityMachine", "TileEntity", "Block", "GUI", "Gui",
        "GUIMachine", "Container", "ContainerMachine", "Render", "RenderMachine",
    ):
        out.add(prefix + c)
    out.add(c + "Recipes")
    out.add("Machine" + c + "Recipes")
    return sorted(out)


def main() -> int:
    if len(sys.argv) < 2:
        print(__doc__)
        return 2

    picks: set[str] = set()
    for arg in sys.argv[1:]:
        for c in candidates(arg):
            picks.add(c)

    found: list[str] = []
    for sub in SCAN:
        base = os.path.join(SPACE, sub)
        if not os.path.isdir(base):
            continue
        for fn in sorted(os.listdir(base)):
            if not fn.endswith(".java"):
                continue
            stem = fn[:-5]
            if stem not in picks:
                continue
            rel = f"{sub}/{fn}"
            dst_main = os.path.join(MAIN, "com", "hbm", "hashup", "space", rel[len("com/hbm/"):])
            dst_port = os.path.join(PORT, "com", "hbm", "hashup", "space", rel[len("com/hbm/"):])
            if os.path.exists(dst_main) or os.path.exists(dst_port):
                continue
            found.append(rel)

    found = list(dict.fromkeys(found))
    print(f"# 工业批：{', '.join(sys.argv[1:])}")
    print(f"# 共 {len(found)} 个文件\n")
    print("\n".join(found))
    return 0


if __name__ == "__main__":
    sys.exit(main())
