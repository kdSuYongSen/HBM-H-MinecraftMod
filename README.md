# HBM-HashUP

HBM-HashUP 是 [Hbm's Nuclear Tech](https://github.com/HbmMods/Hbm-s-Nuclear-Tech-GIT)（下称 HBM）的
**附属模组（addon）**，不是 HBM 的替代品，也不包含 HBM 的任何代码或资源。它通过硬依赖
`hbm` + Mixin 注入的方式，在不修改 HBM 本体的前提下补充性能优化、稳定性修复与本地化。

- Minecraft 1.7.10 / Forge 10.13.4.1614
- 运行期必需：**HBM's Nuclear Tech**（`hbm`）、**UniMixins**
- 许可：**GPL-3.0**（见 [`LICENSE`](LICENSE)）

## 功能

| 模块 | 说明 |
| --- | --- |
| 音频热插拔修复 | 运行中重新插入音频设备后重建 OpenAL 设备；`ALC_SOFT_reopen_device` 可用时无缝重开，不可用时降级重载；后台线程加载、自动重载、声音设置页手动按钮 |
| 超视距 | 实体渲染距离 64–256 可调；同步区块视距与渲染网格，避免「预加载了但看不到」 |
| 区块预加载 | 服务端按刻分帧加载玩家周围区块，降低远距离卡顿 |
| 门机关修复 | 修复 `TileEntityDoorGeneric` 的 NBT `long/int` 类型不匹配导致的动画回弹，以及区块重载后循环音效缺失导致的声画不同步 |
| 物品无限堆叠 | 堆叠上限可配置（默认 512）；同时扩展了存档 NBT 与物品同步的大数量编码，超过 127 的堆叠不会被截断 |
| 移动光源 | 新增「移动光源」物品，拿在手里照亮周围（纯客户端视觉效果，不改服务端光照数据） |
| 背包整理 | 1:1 移植 Inventory Tweaks 1.59（MIT）：`R` 键 / 中键 / GUI 按钮整理，分类树排序、规则集、自动补货、快捷移动、设置界面。**中键复制优先**：创造模式物品栏与创造模式指向物品时让位给原版复制；装了独立版 Inventory Tweaks 时整体让位 |
| 大型聚变反应堆 | 1:1 移植上游 GitHub 里最后还带着这套机器的版本（`1.0.27X4214` / 提交 `7c75ae997a`）：结构 569 格 + 涂层 116 格 + 等离子环 32 格逐格一致，发电、点火、涂层翻倍、存档键全部按上游 |
| 启动提示与设置 | 主菜单提示页 + 设置界面（实体渲染距离、预加载半径、CoreTweaks/Neodymium 开关） |
| 本地化补全 | HBM 缺失的界面文案（10 种语言）、F1 手册正文（`zh_CN` 113 条 + 7 种语言各 264 条）、硬编码 tooltip 与 GUI 标题 |
| 可选整合 | 内嵌 CoreTweaks（MIT）与 Neodymium（LGPL-3.0），默认关闭，可在设置中启用 |
| 性能优化 | 移植 BetterFPS 的 7 种三角运算算法（LGPL-2.1，可测速选优）、可关材质动画、检测 OptiFine 并自动套用性能向设置 |

## 安装

1. 安装 Minecraft 1.7.10 + Forge 10.13.4.1614。
2. 安装 [UniMixins](https://github.com/LegacyModdingMC/UniMixins)。
3. 安装 HBM's Nuclear Tech（`hbm`）。
4. 把 `hbmhashup-<version>.jar` 放入 `mods/`。

## 构建

```bash
./gradlew build --no-daemon
```

> **前置**：仓库不包含 HBM 本体的 jar（体积大、版权归上游）。编译前请自备与
> `gradle.properties` 中版本号一致的 `HBM-NTM-<版本>.jar` 放到 `OriginalMod/`，
> 文件名见 `dependencies.gradle` 里的 `devOnlyNonPublishable(...)`。
>
> 产物在 `build/libs/`。项目内嵌了 HBM 反编译源码、CoreTweaks、Neodymium 等多来源第三方代码，
> 不符合 GTNH 的 Spotless 规则，故 `gradle.properties` 已启用 `disableSpotless = true`，
> `./gradlew build` 可直接成功，无需再加 `-x spotlessCheck`。
> `compileJava` 单独运行不启用 Lombok，Neodymium 的 `val` 会报错，请用 `build`。

### 产物命名

`gradle.properties` 里的 `artifactFileName` 决定产物文件名（可随时改）：

```properties
artifactFileName = HBM-H_Forge_1.0.0_MCNX
```

`./gradlew build` 之后 `build/libs/` 里是：

| 文件 | 说明 |
| --- | --- |
| `HBM-H_Forge_1.0.0_MCNX.jar` | **最终产物**（已重混淆，直接丢进 `mods/` 用的就是这个） |
| `HBM-H_Forge_1.0.0_MCNX-dev.jar` | shadow 中间产物 |
| `HBM-H_Forge_1.0.0_MCNX-dev-preshadow.jar` | 未混淆的中间产物 |
| `HBM-H_Forge_1.0.0_MCNX-sources.jar` | 源码包 |

写成 `xxx` 或 `xxx.jar` 都行（结尾的 `.jar` 会被去掉，不会出现双后缀）；
留空则回退到插件默认的 `<modId>-<版本号>.jar`。
也可以在命令行临时覆盖：`./gradlew build -PartifactFileName=别的名字`。

构建脚手架来自 [GTNewHorizons/ExampleMod1.7.10](https://github.com/GTNewHorizons/ExampleMod1.7.10)
（LGPL-3.0），其通用说明保留在 [`docs/`](docs)（`FAQ.md`、`migration.md`、`porting.md`）。

### 测试环境

客户端的 mods 目录是 `run/client/mods/`，里面除了几个开发用依赖外还放了一份
**OptiFine 1.7.10 HD_U_E7**（官网公开的 1.7.10 最后一个版本），用来验证本 mod 的
OptiFine 兼容路径（自动套用性能配置、兼容模式下关掉 Fast Render / VBO）。

OptiFine 是闭源模组，它的类是针对混淆版 Minecraft 编译的，而开发环境跑的是反混淆的
`patchedMc`，直接放官网那份 jar 会让 FML 在启动阶段抛 `NoClassDefFoundError`。
所以用 `tools/setup_optifine_devclient.sh` 生成一份重映射过的
`OptiFine_1.7.10_HD_U_E7-mcp.jar` 放进开发环境（`run/` 在 `.gitignore` 里，
仓库不会包含 OptiFine 的任何字节）。注意 OptiFine 对 Minecraft 的字节码补丁在
开发环境依然打不上，所以这里只能验证集成逻辑，验证不了它的渲染效果。

同时 Neodymium 要保持关闭（`enableNeodymium=false`）：它内嵌的 OptiFine 专用 Mixin
依赖 OptiFine 才会加上的字段，开发环境里那个字段不存在，会导致客户端起不来。

OptiFine 不随本 mod 发布，也不进 `dependencies.gradle` 的发布依赖。

新增功能的实现细节见 [`docs/无限堆叠与移动光源.md`](docs/无限堆叠与移动光源.md)；
背包整理的移植说明与测试证据见 [`docs/背包整理移植.md`](docs/背包整理移植.md)，
本次改动的变更说明见 [`docs/变更说明-背包整理.md`](docs/变更说明-背包整理.md)。

主菜单的启动提示页现在是**可滚动的更新说明**：内容来自
`assets/hbmhashup/changelog/<语言>.txt`（缺语言时回退 `en_US`），
改文本不用动代码；`RIOptions.NOTICE_VERSION` 加一即会让老玩家再看一次。

## 许可证与第三方声明

本项目以 **GNU General Public License v3.0** 发布，完整文本见 [`LICENSE`](LICENSE)。

由于本项目内嵌了采用 **LGPL-3.0** 的 Neodymium 源码，依据 copyleft 要求，**本项目整体必须保持
GPL-3.0（或兼容的 copyleft）许可**，不能改为纯 MIT/BSD 等宽松许可。发行二进制时随包提供完整源码，
你可以用修改后的 Neodymium 重新构建本项目。

所有内嵌与运行期依赖的版权归属、许可证及修改说明见
[`THIRD-PARTY-NOTICES.md`](THIRD-PARTY-NOTICES.md)（同一文件也会打进 jar 的
`META-INF/THIRD-PARTY-NOTICES.txt`）。

## 致谢

- **HbMinecraft 及 HBM 全体贡献者** — 上游模组 Hbm's Nuclear Tech（GPL-3.0）
- **makamys** — CoreTweaks（MIT）、Neodymium（LGPL-3.0）、MCLib（Unlicense）
- **Guilherme Chaguri（Guichaguri）** — BetterFPS（LGPL-2.1），三角运算算法来源
- **GTNewHorizons** — ExampleMod 1.7.10 构建脚手架与 GTNHGradle
- **Esoteric Software** — Kryo 5（BSD-3-Clause）
- 以及所有为 HBM 提供本地化的社区成员

本项目与上述作者无隶属关系；相关名称与商标归各自所有者。
