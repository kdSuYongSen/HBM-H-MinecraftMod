# src/spacePort —— HBM: Space 移植**暂存区**

这里放「还没编译通过」的移植代码，**不参与 `./gradlew build`**。
编译检查用 `./tools/compile_spaceport.sh`（普通 javac + 主 source set 类路径）。

## 当前状态

第一阶段（运载 / 轨道 / 天体闭包）已经**全部编译通过并合并进 `src/main/java`**，
所以这个目录目前是空的，只留这份说明给后续阶段用。

## 三类文件，改动方式不同

| 类型 | 产物 | 怎么改 |
|---|---|---|
| **自动生成（反编译）** | 由 `tools/space_port.py` 按 `tools/space_port_p0.txt` / `p1.txt` 产出 | 改工具（`ADAPT_PATCHES` / `ADAPT_HELPERS` / `FILE_MAP`），再重新生成，**不要手改** |
| **自动生成（脚本）** | `SpaceFluids`、`SpaceResources`、`SpaceMissileParts` | 改对应 `tools/gen_space_*.py` 再跑 |
| **手写** | `SpaceContent`、`SpaceItems`、`SpaceBlocks`、`SpaceGeneralOptions`、`SpaceAchievements`、`SpaceRenderAccess`、`SpaceLivingProps`、`SpaceEntityAccess`、`SpaceParticleUtil`、`SpaceEnergyCompat` | 直接改 |

## 重要

1. **不要整目录删除**重建。重新生成只需重跑两个生成器命令，工具只覆盖清单里的文件
   （整目录删会把「手写」的类一起清掉，已经踩过一次）。
2. 兼容层 Java 片段放在 `tools/snippets/*.txt`，工具通过 `snippet()` 读取 —— 不要往
   `space_port.py` 里塞多行 Java 字符串，转义会出事（也踩过）。
3. 一个阶段编译全绿后，用 `cp -r src/spacePort/java/com src/main/java/` 合并，再清空 `src/spacePort/java`。
