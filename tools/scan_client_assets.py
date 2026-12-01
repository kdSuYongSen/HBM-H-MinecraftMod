#!/usr/bin/env python3
"""扫描移植代码里引用的客户端资源，检查是否真实存在。

三类落点：
    1. src/main/resources/assets/hbmhashup/**   —— 本项目自带（Space 独有）
    2. OriginalMod/extracted/assets/hbm/**      —— HBM 本体已提供（运行时由本体 jar 提供）
    3. OriginalMod/Space/extracted/assets/hbm/** —— Space 上游有，但没拷进本项目

对每个引用判定「应该在哪」：
    * 资源在本体里存在            -> 必须保持 hbm: 域
    * 资源只在 Space 上游存在      -> 必须改成 hbmhashup: 域且已拷贝
    * 哪里都没有                  -> 真缺失（上游也没有，需手绘或改引用）

用法：
    python tools/scan_client_assets.py            # 只报告
    python tools/scan_client_assets.py --json     # 机器可读
    python tools/scan_client_assets.py --all      # 连「已解析 OK」也列出来
"""

from __future__ import annotations

import json
import os
import re
import sys
from collections import defaultdict

ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))

SRC_JAVA = os.path.join(ROOT, "src", "main", "java", "com", "hbm", "hashup", "space")
OWN_ASSETS = os.path.join(ROOT, "src", "main", "resources", "assets", "hbmhashup")
BASE_ASSETS = os.path.join(ROOT, "OriginalMod", "extracted", "assets", "hbm")
SPACE_ASSETS = os.path.join(ROOT, "OriginalMod", "Space", "extracted", "assets", "hbm")

# 原版资源目录：本项目不提供、也不需要提供
VANILLA_PREFIXES = ("textures/environment/", "textures/blocks/", "textures/items/", "textures/particle/", "textures/entity/")

RE_RL_TWO = re.compile(r'new\s+ResourceLocation\(\s*"([a-z_]+)"\s*,\s*"([^"]+)"\s*\)')
RE_RL_ONE = re.compile(r'new\s+ResourceLocation\(\s*"([a-z_]+:[^"]*)"\s*\)')
RE_ICON = re.compile(
    r'(setTextureName|setBlockTextureName|registerIcon|setIconString)\s*\(\s*"([^"]+)"\s*\)'
)
RE_PATH_LIT = re.compile(
    r'"((?:textures|models|shaders|sounds|structures|manual|disks)[a-zA-Z0-9_./-]*)"'
)

ICON_DIRS = ("textures/items", "textures/blocks", "textures/models")
KIND_DIRS = {
    "setBlockTextureName": ("textures/blocks",),
    "setTextureName": ("textures/items",),
    "registerIcon": ("textures/blocks", "textures/items"),
}


def iter_java(root: str):
    for dirpath, _, files in os.walk(root):
        for fn in files:
            if fn.endswith(".java"):
                yield os.path.join(dirpath, fn)


def rel_java(path: str) -> str:
    return os.path.relpath(path, ROOT).replace(os.sep, "/")


def collect():
    """返回 [(引用串, 域, 相对路径, 来源文件, 行号, 类型)]"""
    refs = []
    for path in iter_java(SRC_JAVA):
        with open(path, encoding="utf-8", errors="replace") as f:
            for lineno, line in enumerate(f, 1):
                on_line = set()
                for m in RE_RL_TWO.finditer(line):
                    on_line.add(m.group(2))
                    refs.append((m.group(0), m.group(1), m.group(2), path, lineno, "rl2"))
                for m in RE_RL_ONE.finditer(line):
                    full = m.group(1)
                    dom, p = full.split(":", 1) if ":" in full else ("?", full)
                    on_line.add(p)
                    refs.append((m.group(0), dom, p, path, lineno, "rl1"))
                for m in RE_ICON.finditer(line):
                    val = m.group(2)
                    dom, p = val.split(":", 1) if ":" in val else ("?", val)
                    refs.append((m.group(0), dom, p, path, lineno,
                                 "icon:" + m.group(1)))
                for m in RE_PATH_LIT.finditer(line):
                    if m.group(1) in on_line:  # 已被上面的 RL/图标规则收走
                        continue
                    refs.append((m.group(0), "?", m.group(1), path, lineno, "lit"))
    return refs


# ---------- 解析 ----------


def _exists(base: str, rel: str) -> bool:
    return os.path.exists(os.path.join(base, rel))


def icon_candidates(name: str, dirs: tuple[str, ...] | None = None) -> list[str]:
    """裸图标名 -> 候选相对路径（含 tea_1 / laythe_coral.fire 之类变体）。"""
    name = name.strip().lstrip("/")
    if not name or "+" in name:
        return []
    out: list[str] = []
    for d in ([""] if "/" in name else list(dirs or ICON_DIRS)):
        stem = f"{d}/{name}" if d else name
        out.append(stem + ".png")
        leaf = os.path.basename(stem)
        sub = os.path.dirname(stem)
        for root in (SPACE_ASSETS, BASE_ASSETS):
            probe = os.path.join(root, sub) if sub else root
            if not os.path.isdir(probe):
                continue
            for fn in sorted(os.listdir(probe)):
                if not fn.endswith(".png"):
                    continue
                # 只认「多图标变体」：name_1 / name.枚举名；不认 name_其他单词（steel_beam 之类）
                if re.fullmatch(re.escape(leaf) + r"(_\d+|\.[A-Za-z0-9_]+)\.png", fn):
                    rel = f"{sub}/{fn}" if sub else fn
                    if rel not in out:
                        out.append(rel)
    return out


def variants(rel: str):
    yield rel
    if not os.path.splitext(rel)[1]:
        yield rel + ".png"
        yield rel + ".obj"


def locate(dom: str, rel: str, kind: str):
    """返回 (状态, 说明, 命中)。状态: ok / need_own / wrong_domain / missing / vanilla"""
    rel = rel.replace("\\", "/").lstrip("/")
    cands = icon_candidates(rel, KIND_DIRS.get(kind.split(":", 1)[1])) if kind.startswith("icon") else [rel]

    for cand in cands:
        for v in variants(cand):
            in_own = _exists(OWN_ASSETS, v)
            in_base = _exists(BASE_ASSETS, v)
            in_space = _exists(SPACE_ASSETS, v)
            if in_own:
                if dom == "hbm":
                    return "wrong_domain", "本体无此资源，却用 hbm: 域", f"hbmhashup:{v}"
                return "ok", "自带资源", f"hbmhashup:{v}"
            if in_base:
                if dom == "hbmhashup":
                    return "wrong_domain", "本体已有，却用 hbmhashup: 域", f"hbm:{v}"
                return "ok", "本体资源", f"hbm:{v}"
            if in_space:
                if dom == "hbmhashup":
                    return "need_own", "Space 上游有但未拷贝", f"hbmhashup:{v}"
                return "need_own", "Space 独有但仍是 hbm: 域", f"hbm:{v}"

    if kind == "lit" and rel.startswith(VANILLA_PREFIXES):
        return "vanilla", "原版/动态路径", ""
    return "missing", "上游也没有", ""


def check_integrity() -> list[str]:
    """资源文件本身的健康检查：大小写、PNG 头、OBJ 顶点。"""
    problems: list[str] = []

    # 1. 大小写：Windows 不区分，Linux 区分；按精确名字逐级比对
    def exact_exists(base: str, rel: str) -> bool:
        cur = base
        for part in rel.split("/"):
            if not os.path.isdir(cur):
                return False
            try:
                entries = os.listdir(cur)
            except OSError:
                return False
            if part not in entries:
                return False
            cur = os.path.join(cur, part)
        return True

    refs = collect()
    seen = set()
    for _raw, dom, rel, path, lineno, kind in refs:
        if kind.startswith("icon") or "+" in rel or (dom, rel) in seen:
            continue
        if rel.endswith("/") or "//" in rel:  # 目录前缀（动态路径的一部分），不参与大小写校验
            continue
        seen.add((dom, rel))
        for base, label in ((OWN_ASSETS, "hbmhashup"), (BASE_ASSETS, "hbm"), (SPACE_ASSETS, "space")):
            for v in variants(rel):
                full = os.path.join(base, v)
                if os.path.exists(full) and not exact_exists(base, v):
                    problems.append(f"大小写不一致（{label}）: {v}  <- {rel_java(path)}:{lineno}")
                    break

    # 2/3. 文件健康
    for dirpath, _, files in os.walk(OWN_ASSETS):
        for fn in files:
            full = os.path.join(dirpath, fn)
            rel = os.path.relpath(full, OWN_ASSETS).replace(os.sep, "/")
            size = os.path.getsize(full)
            if size == 0:
                problems.append(f"空文件: {rel}")
                continue
            if fn.endswith(".png"):
                with open(full, "rb") as f:
                    if f.read(4) != b"\x89PNG":
                        problems.append(f"PNG 头损坏: {rel}")
            elif fn.endswith(".obj"):
                with open(full, encoding="utf-8", errors="replace") as f:
                    head = f.read(4096)
                if "\nv " not in head and not head.startswith("v "):
                    problems.append(f"OBJ 无顶点: {rel}")
    return problems


def sound_keys() -> set[str]:
    keys: set[str] = set()
    for path in (os.path.join(BASE_ASSETS, "sounds.json"), os.path.join(SPACE_ASSETS, "sounds.json")):
        if os.path.exists(path):
            with open(path, encoding="utf-8") as f:
                keys |= set(json.load(f))
    return keys


SOUND_KEYS = sound_keys()


def check_generic_strings() -> list[str]:
    """兜底：构造函数参数里的贴图名（new BlockLogNT("hbm:pvc_log_side", ...)）等
    非 registerIcon 场景，静态规则抓不到，这里按「hbm:裸名」全量再扫一遍。
    """
    sounds = set()
    for path in (os.path.join(BASE_ASSETS, "sounds.json"), os.path.join(SPACE_ASSETS, "sounds.json")):
        if os.path.exists(path):
            with open(path, encoding="utf-8") as f:
                sounds |= set(json.load(f))
    problems: list[str] = []
    seen = set()
    for path in iter_java(SRC_JAVA):
        with open(path, encoding="utf-8", errors="replace") as f:
            for lineno, line in enumerate(f, 1):
                for m in re.finditer(r'"((?:hbm|hbmhashup):([A-Za-z0-9_.]+))"', line):
                    dom, name = m.group(1), m.group(2)
                    if name in sounds or name in seen:
                        continue
                    seen.add(name)
                    status, why, _hit = locate(dom, name, "icon:registerIcon")
                    if status == "need_own":
                        problems.append(f"{why}: {dom}:{name}  <- {rel_java(path)}:{lineno}")
    return problems


def main():
    refs = collect()
    buckets = defaultdict(list)
    seen = set()
    for raw, dom, rel, path, lineno, kind in refs:
        # 单参 ResourceLocation 也可能是音效名（hbm:item.techBleep），不参与贴图判定
        if kind in ("rl1", "lit") and rel in SOUND_KEYS:
            continue
        key = (dom, rel, kind)
        if key in seen:
            continue
        seen.add(key)
        status, why, hit = locate(dom, rel, kind)
        buckets[status].append(
            {"domain": dom, "path": rel, "kind": kind, "why": why, "hit": hit,
             "file": rel_java(path), "line": lineno, "raw": raw}
        )

    if "--json" in sys.argv:
        print(json.dumps({k: v for k, v in buckets.items() if k != "ok"}, indent=2, ensure_ascii=False))
        return

    print(f"共扫描 {len(refs)} 处引用，去重 {sum(len(v) for v in buckets.values())} 条")
    order = [
        ("need_own", "① Space 独有 —— 必须自带（改域 + 拷贝）"),
        ("wrong_domain", "② 域用错 —— 能跑但域不对"),
        ("missing", "③ 真缺失 —— 上游也没有"),
    ]
    total = 0
    for status, title in order:
        items = buckets.get(status, [])
        total += len(items)
        print(f"\n=== {title}：{len(items)} 条 ===")
        for it in items:
            print(f"  [{it['domain']}] {it['path']}   ({it['kind']})")
            print(f"      {it['why']}  <- {it['file']}:{it['line']}")
    generic = check_generic_strings()
    print(f"\n=== ⑤ 字面量兜底（构造参数等）：{len(generic)} 条 ===")
    for g in generic:
        print("  ", g)

    if "--integrity" in sys.argv:
        probs = check_integrity()
        print(f"\n=== ④ 文件健康检查：{len(probs)} 条 ===")
        for p in probs:
            print("  ", p)

    ok = buckets.get("ok", [])
    print(f"\n已解析 OK：{len(ok)} 条；原版/动态路径：{len(buckets.get('vanilla', []))} 条")
    print(f"合计待处理：{total} 条")
    if "--all" in sys.argv:
        for it in ok:
            print(f"  ok {it['hit']}  ({it['file']}:{it['line']})")


if __name__ == "__main__":
    main()
