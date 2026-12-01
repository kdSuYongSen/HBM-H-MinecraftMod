#!/usr/bin/env bash
# 编译检查「移植中的 HBM: Space 代码」（src/spacePort/java）。
#
# 这批代码要整体编译通过才有意义，所以不放进 src/main/java、不参与 ./gradlew build。
# 类路径来自 ./gradlew printSpaceClasspath（主 source set 的 compileClasspath）。
#
# 用法：
#   ./tools/compile_spaceport.sh            # 只报错误数
#   ./tools/compile_spaceport.sh --summary  # 顺带按文件统计错误数
set -uo pipefail

ROOT="$(cd "$(dirname "$0")/.." && pwd)"
CP_FILE="$ROOT/build/spaceport-classpath.txt"
SRC="$ROOT/src/spacePort/java"
OUT="$ROOT/build/spaceport-classes"
LOG="$ROOT/build/spaceport-compile.log"
ARG_FILE="$ROOT/build/spaceport-sources.txt"
CP_FILTERED="$ROOT/build/spaceport-classpath.filtered.txt"

if [ ! -f "$CP_FILE" ]; then
  echo "缺少 $CP_FILE，先跑：./gradlew printSpaceClasspath" >&2
  exit 1
fi
if [ ! -d "$SRC" ]; then
  echo "没有 $SRC" >&2
  exit 1
fi

# 路径转换与类路径过滤一次做完：
#   * javac 是 Windows 程序，@文件 里必须是 Windows 路径；
#   * 类路径里混进了 jabel / byte-buddy 等工具 jar，javac 加载插件时会崩，先剔掉。
python - "$CP_FILE" "$SRC" "$ARG_FILE" "$CP_FILTERED" <<'PY'
import os, sys
cp_file, src, arg_file, out_cp = sys.argv[1:5]

jars = [j for j in open(cp_file, encoding="utf-8").read().split(os.pathsep) if j]
bad = ("jabel", "byte-buddy", "bytebuddy", "mockito", "junit", "objenesis", "hamcrest")
jars = [j for j in jars if not any(b in os.path.basename(j).lower() for b in bad)]
open(out_cp, "w", encoding="utf-8").write(os.pathsep.join(jars))

sources = []
for root, _, files in os.walk(src):
    for f in files:
        if f.endswith(".java"):
            sources.append(os.path.join(root, f))
open(arg_file, "w", encoding="utf-8").write("\n".join(sources))
print(f"编译 {len(sources)} 个文件…")
PY

CP="$(cat "$CP_FILTERED")"
rm -rf "$OUT" && mkdir -p "$OUT"

javac -proc:none -nowarn -Xmaxerrs 1000 -encoding UTF-8 -J-Duser.language=en -d "$OUT" -cp "$CP" "@$ARG_FILE" > "$LOG" 2>&1
RC=$?

COUNT=$(grep -cE "(error|错误):" "$LOG")
echo "错误数：$COUNT（日志：build/spaceport-compile.log）"

if [ "${1:-}" = "--summary" ] && [ "$COUNT" -gt 0 ]; then
  grep -E "^.*java:[0-9]+: (error|错误)" "$LOG" | sed 's/:[0-9]*:.*//' | sed 's/.*[\\/]//' | sort | uniq -c | sort -rn | head -20
fi

if [ "$RC" -eq 0 ]; then
  echo "✅ 编译通过"
else
  echo "❌ 编译失败，前 15 行："
  head -15 "$LOG"
fi
exit "$RC"
