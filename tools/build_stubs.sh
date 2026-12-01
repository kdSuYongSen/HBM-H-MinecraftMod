#!/usr/bin/env bash
# 重新生成编译期桩 jar（libs/stubs/*.jar）。
# 桩源码放在 .tmp-stubs/（不入库），产物入库 —— 构建需要它。
set -euo pipefail

ROOT="$(cd "$(dirname "$0")/.." && pwd)"
STUBS="$ROOT/.tmp-stubs"
OUT="$ROOT/libs/stubs"
MC_JAR="$ROOT/build/rfg/recompiled_minecraft-1.7.10.jar"

pack() {  # pack <源目录> <jar 路径>
  python - "$1" "$2" <<'PY'
import os, sys, zipfile
src, dst = sys.argv[1], sys.argv[2]
with zipfile.ZipFile(dst, "w", zipfile.ZIP_DEFLATED) as z:
    for root, _, files in os.walk(src):
        for f in files:
            if not f.endswith(".class"):
                continue
            p = os.path.join(root, f)
            z.write(p, os.path.relpath(p, src).replace("\\", "/"))
PY
  echo "  → $2"
}

echo "[1/3] OpenComputers 编译桩"
rm -rf "$STUBS/oc/out" && mkdir -p "$STUBS/oc/out"
javac --release 8 -nowarn -d "$STUBS/oc/out" $(find "$STUBS/oc" -name "*.java")
pack "$STUBS/oc/out" "$OUT/opencomputers-stub.jar"

echo "[2/3] NEI 编译桩（需要 recompiled_minecraft jar 作 classpath）"
if [ ! -f "$MC_JAR" ]; then
  echo "!! 缺少 $MC_JAR，先跑一次 ./gradlew :compileJava 生成" >&2
  exit 1
fi
rm -rf "$STUBS/nei/out" && mkdir -p "$STUBS/nei/out"
javac --release 8 -nowarn -cp "$MC_JAR" -d "$STUBS/nei/out" $(find "$STUBS/nei" -name "*.java")
pack "$STUBS/nei/out" "$OUT/nei-stub.jar"

echo "[3/3] Inventory Tweaks 编译桩（只有注解）"
rm -rf "$STUBS/invtweaks/out" && mkdir -p "$STUBS/invtweaks/out"
javac --release 8 -nowarn -d "$STUBS/invtweaks/out" $(find "$STUBS/invtweaks" -name "*.java")
pack "$STUBS/invtweaks/out" "$OUT/invtweaks-stub.jar"

echo "完成。用法：dependencies.gradle 里 compileOnly(files(\"libs/stubs/xxx.jar\"))"
