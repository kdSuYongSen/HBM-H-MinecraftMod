#!/usr/bin/env python3
"""把 `this.trySubscribe/tryProvide/sendFluid/sendFluidToAll` 调用重定向到兼容层。

背景：Space 把这批方法做成 `api.hbm.fluid` / `api.hbm.fluidmk2` / `api.hbm.energymk2`
接口里的 default 方法，主分支没有。移植过来的机器有的继承 HBM 现成基类，
拿不到这些 default，只能改走静态工具。

按**第一个实参**区分能量与流体：
    trySubscribe(this.worldObj, ...)   → 能量  SpaceEnergyCompat.trySubscribe(this, ...)
    trySubscribe(<其他>, this.worldObj, ...) → 流体 SpaceFluidCompat.subscribe(this, ...)
    tryProvide 同理，能量走 SpaceEnergyCompat.provide，流体走 SpaceFluidCompat.provideAny
    sendFluid / sendFluidToAll         → SpaceFluidCompat
"""
import re

ENERGY = "com.hbm.hashup.space.api.SpaceEnergyCompat"
FLUID = "com.hbm.hashup.space.api.SpaceFluidCompat"

CALL_RE = re.compile(r"this\.(trySubscribe|tryProvide|sendFluid|sendFluidToAll)\(")


def _split_args(body: str, start: int) -> tuple[list[str], int]:
    """从 '(' 之后开始解析实参，返回 (参数列表, 右括号位置)。"""
    depth = 1
    args: list[str] = []
    cur: list[str] = []
    i = start
    while i < len(body):
        c = body[i]
        if c in "([{":
            depth += 1
        elif c in ")]}":
            depth -= 1
            if depth == 0:
                break
        if c == "," and depth == 1:
            args.append("".join(cur).strip())
            cur = []
        else:
            cur.append(c)
        i += 1
    tail = "".join(cur).strip()
    if tail or args:
        args.append(tail)
    return args, i


def rewrite(body: str) -> tuple[str, bool]:
    """返回 (改写后的源码, 是否发生了替换)。"""
    out: list[str] = []
    i = 0
    changed = False
    while True:
        m = CALL_RE.search(body, i)
        if not m:
            out.append(body[i:])
            break
        out.append(body[i:m.start()])
        args, close = _split_args(body, m.end())
        fn = m.group(1)
        joined = ", ".join(args)

        if fn == "sendFluid":
            repl = f"{FLUID}.sendFluid(this, {joined})"
        elif fn == "sendFluidToAll":
            repl = f"{FLUID}.sendFluidToAll(this, {joined})"
        elif args and args[0].startswith("this.worldObj"):
            name = "trySubscribe" if fn == "trySubscribe" else "provide"
            repl = f"{ENERGY}.{name}(this, {joined})"
        else:
            name = "subscribe" if fn == "trySubscribe" else "provideAny"
            repl = f"{FLUID}.{name}(this, {joined})"

        out.append(repl)
        changed = True
        i = close + 1
    return "".join(out), changed


def imports_for(body: str) -> list[str]:
    found = []
    if ENERGY in body:
        found.append(ENERGY)
    if FLUID in body:
        found.append(FLUID)
    return found
