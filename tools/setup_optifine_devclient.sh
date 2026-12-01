#!/usr/bin/env bash
#
# 给开发环境（run/client）准备一份可加载的 OptiFine 1.7.10。
#
# 为什么需要这一步？
# ----------------
# OptiFine 1.7.10 是闭源模组，它自己的类是针对【混淆版】Minecraft 编译的：
# Config 里直接引用 bbj（GameSettings）、bao（Minecraft）、bqp（DefaultResourcePack）
# 这类混淆类名。而 RFG 的开发环境跑的是【反混淆】的 patchedMc（net.minecraft.*），
# 于是：
#
#   * 把原始 jar 丢进 run/client/mods/ 的话，FML 启动时检测 OptiFine
#     （FMLClientHandler#detectOptifine → Config.getField("VERSION")）会在解析字段
#     类型时抛 NoClassDefFoundError，而 FML 那里 catch 的是 Exception 不是 Error，
#     于是直接崩在启动阶段，客户端根本进不去；
#   * OptiFine 对 Minecraft 的字节码补丁（patch/*.xdelta）同样针对混淆类，
#     在开发环境里一个都打不上 —— 这是环境本身的限制，重映射解决不了。
#
# 所以这里的做法是：把 OptiFine 的类用 notch→MCP 映射重映射一遍，
# 让它的类引用指向开发环境里真实存在的类。Forge 会把默认包映射到
# net.minecraft.src，所以重映射后 Config 变成 net.minecraft.src.Config，
# 本 mod 的 OptiFineIntegration 也认这个类名。
#
# 用法：
#   bash tools/setup_optifine_devclient.sh
#
set -euo pipefail

PROJECT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")/.." && pwd)"
OF_VERSION="1.7.10_HD_U_E7"
OF_JAR="OptiFine_${OF_VERSION}.jar"
OF_URL="https://optifine.net/download?filename=${OF_JAR}&f=${OF_JAR}&l=1"
MODS_DIR="${PROJECT_DIR}/run/client/mods"
WORK_DIR="${PROJECT_DIR}/.tmp-optifine"

echo "==> 查找 SpecialSource（RetroFuturaGradle 内置）"
RFG_JAR="$(find "${HOME}/.gradle/caches/modules-2" -ipath '*retrofuturagradle*' -name '*.jar' 2>/dev/null | head -1)"
if [ -z "${RFG_JAR}" ]; then
    echo "!! 找不到 RFG jar，请先跑一次 ./gradlew build 让依赖就位" >&2
    exit 1
fi
SS_MAIN="com.gtnewhorizons.retrofuturagradle.fg12shadow.net.md_5.specialsource.SpecialSource"

echo "==> 查找 notch→MCP 映射"
SRG="$(find "${HOME}/.gradle/caches/minecraft" -name 'notch-mcp.srg' 2>/dev/null | head -1)"
if [ -z "${SRG}" ]; then
    echo "!! 找不到 notch-mcp.srg，请先跑一次 ./gradlew build" >&2
    exit 1
fi

mkdir -p "${WORK_DIR}" "${MODS_DIR}"

if [ ! -f "${WORK_DIR}/${OF_JAR}" ]; then
    echo "==> 下载 ${OF_JAR}"
    curl -fsSL --max-time 300 -o "${WORK_DIR}/${OF_JAR}" "${OF_URL}"
fi

echo "==> 重映射到 MCP 名"
java -cp "${RFG_JAR}" "${SS_MAIN}" \
    -i "${WORK_DIR}/${OF_JAR}" \
    -o "${WORK_DIR}/${OF_JAR%.jar}-mcp.jar" \
    -m "${SRG}" --kill-lvt

cp "${WORK_DIR}/${OF_JAR%.jar}-mcp.jar" "${MODS_DIR}/${OF_JAR%.jar}-mcp.jar"
echo "==> 已安装到 ${MODS_DIR}/${OF_JAR%.jar}-mcp.jar"
echo
echo "提示：Neodymium 与 OptiFine 冲突（项目默认就是关的），"
echo "      保持 run/client/config/hbmhashup-integrations.properties 里 enableNeodymium=false。"
