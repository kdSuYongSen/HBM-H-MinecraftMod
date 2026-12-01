#!/usr/bin/env python3
"""给 FPLib 的运行时依赖做"消毒"，让 1.7.10 的 FML 能正常读它们。

背景：GTNHLib 0.11.48 在 META-INF/gtnhlib_deps.json 里要求 org.joml:joml:1.10.8，
而 joml 1.10.8 的 jar 根目录带 module-info.class（Java 9+ 模块描述符）。
FML 1.7.10 扫 jar 时会去读它，抛：
    LoaderException: There was a problem reading the entry module-info.class ...
客户端直接起不来。

FPLib 的 DepLoader 每次启动都会校验 run/client/falsepattern/*.jar 的 sha512，
不一致就从网上下回原版 —— 所以手工删掉 module-info 会被还原。

本脚本的做法：
    1. 准备好 run/client/falsepattern/ 下的 jar（缺失时从 Gradle 缓存取）；
    2. 去掉 jar 里的 module-info.class；
    3. 按"消毒后"的内容重写同名 .sha512（DepLoader 只校验本地文件与校验文件是否一致）；
    4. 写 config/falsepatternlib-early.json，关掉运行时下载
       —— 否则它会在校验失败后尝试重下，又把原件换回来。

用法：
    python tools/sanitize_fplib_libs.py            # 消毒 run/client
    python tools/sanitize_fplib_libs.py --root run/client
    python tools/sanitize_fplib_libs.py --keep-downloads   # 只消毒，不禁用下载

注意：`run/` 被清掉后需要重新执行（`runClient` 已在 build.gradle.kts 里挂钩自动执行）。
"""

from __future__ import annotations

import argparse
import glob
import hashlib
import json
import os
import shutil
import zipfile

ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
CACHE_GLOB = os.path.expanduser("~/.gradle/caches/modules-2/files-2.1")
MODULE_INFO = ("module-info.class",)


def sanitize_jar(path: str) -> bool:
    """去掉 jar 根目录的 module-info.class，返回是否有改动。"""
    try:
        with zipfile.ZipFile(path) as z:
            names = z.namelist()
            if not any(n in MODULE_INFO for n in names):
                return False
            tmp = path + ".tmp"
            with zipfile.ZipFile(tmp, "w", zipfile.ZIP_DEFLATED) as out:
                for item in z.infolist():
                    if item.filename in MODULE_INFO:
                        continue
                    out.writestr(item, z.read(item.filename))
        shutil.move(tmp, path)
        return True
    except (zipfile.BadZipFile, OSError):
        return False


def write_checksums(path: str) -> bool:
    """按当前内容重写 sha512（DepLoader 只比对本地文件与校验文件）。返回是否写过。"""
    data = open(path, "rb").read()
    digest = hashlib.sha512(data).hexdigest()
    target = path + ".sha512"
    if os.path.exists(target):
        try:
            if open(target, encoding="ascii").read().strip() == digest:
                return False
        except OSError:
            pass
    with open(target, "w", encoding="ascii", newline="\n") as f:
        f.write(digest)
    return True


def from_cache(pattern: str) -> str | None:
    hits = glob.glob(os.path.join(CACHE_GLOB, pattern), recursive=True)
    return hits[0] if hits else None


def main() -> int:
    ap = argparse.ArgumentParser()
    ap.add_argument("--root", default=os.path.join(ROOT, "run", "client"))
    ap.add_argument("--keep-downloads", action="store_true")
    args = ap.parse_args()

    libdir = os.path.join(args.root, "falsepattern")
    cfgdir = os.path.join(args.root, "config")
    os.makedirs(cfgdir, exist_ok=True)

    # joml 缺失时从 Gradle 缓存补一份（首次进 dev 环境 run/ 还是空的时候）
    joml = os.path.join(libdir, "org.joml-joml-1.10.8.jar")
    if not os.path.exists(joml):
        src = from_cache("org.joml/joml/1.10.8/*/joml-1.10.8.jar")
        if src:
            os.makedirs(libdir, exist_ok=True)
            shutil.copyfile(src, joml)
            print(f"  从缓存补入 {os.path.basename(joml)}")

    changed = []
    if os.path.isdir(libdir):
        for jar in sorted(glob.glob(os.path.join(libdir, "*.jar"))):
            stripped = sanitize_jar(jar)
            # 无论是否刚被剥离，都保证 sha512 与磁盘内容一致（否则 DepLoader 会尝试重下）
            write_checksums(jar)
            if stripped:
                changed.append(os.path.basename(jar))

    cfg = os.path.join(cfgdir, "falsepatternlib-early.json")
    if not args.keep_downloads:
        data = {"enableLibraryDownloads": False, "enableLetsEncryptRoot": True}
        if os.path.exists(cfg):
            try:
                with open(cfg, encoding="utf-8") as f:
                    old = json.load(f)
                old["enableLibraryDownloads"] = False
                data = old
            except (ValueError, OSError):
                pass
        with open(cfg, "w", encoding="utf-8", newline="\n") as f:
            json.dump(data, f, indent=2)
            f.write("\n")

    print(f"消毒 {len(changed)} 个 jar" + (": " + ", ".join(changed) if changed else ""))
    if not args.keep_downloads:
        print("已关闭 FPLib 运行时下载（config/falsepatternlib-early.json）")
    return 0


if __name__ == "__main__":
    raise SystemExit(main())
