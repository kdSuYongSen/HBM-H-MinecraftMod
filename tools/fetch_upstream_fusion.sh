#!/usr/bin/env bash
#
# 抓取上游「大型聚变反应堆」源码，作为本 mod 移植的基准。
#
# 上游仓库：https://github.com/HbmMods/Hbm-s-Nuclear-Tech-GIT
# 最后一个还带着这套机器的提交：7c75ae997a0cb8a7806cb8e402884aa016c897b5
# 最后一个还带着这套机器的发布标签：1.0.27X4214
#
# 抓下来的文件放在 reference/hbm-fusion-src/（该目录不进版本库），
# 之后就能跑 tools/verify_fusion_structure.py 逐格比对结构坐标。
#
# 用法：
#   bash tools/fetch_upstream_fusion.sh
#
set -euo pipefail

PROJECT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")/.." && pwd)"
REPO="HbmMods/Hbm-s-Nuclear-Tech-GIT"
COMMIT="7c75ae997a0cb8a7806cb8e402884aa016c897b5"
TAG="1.0.27X4214"
OUT="${PROJECT_DIR}/reference/hbm-fusion-src"

FILES=(
    "blocks/machine/FusionCore.java"
    "blocks/machine/FusionHatch.java"
    "inventory/container/ContainerFusionMultiblock.java"
    "inventory/gui/GUIFusionMultiblock.java"
    "tileentity/machine/TileEntityFusionMultiblock.java"
    "world/machine/FusionReactor.java"
)

mkdir -p "${OUT}/_commit" "${OUT}/${TAG}"

for f in "${FILES[@]}"; do
    name="$(basename "$f")"
    curl -fsSL --max-time 120 \
        -o "${OUT}/_commit/${name}" \
        "https://raw.githubusercontent.com/${REPO}/${COMMIT}/src/main/java/com/hbm/$f"
    echo "==> _commit/${name}"
    sleep 1
    curl -fsSL --max-time 120 \
        -o "${OUT}/${TAG}/${name}" \
        "https://raw.githubusercontent.com/${REPO}/${TAG}/src/main/java/com/hbm/$f"
    echo "==> ${TAG}/${name}"
    sleep 1
done

echo
echo "抓取完成：${OUT}"
echo "提示：_commit/ 是删除前最后一次提交，${TAG}/ 是同期的发布标签，两者几乎一致。"
