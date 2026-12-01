# HBM: Space（X5645_H261）新增内容清单与移植计划

> 对象：`OriginalMod/Space/HBM-NTM-.1.0.27_X5645_H261.jar`（`mcmod.info` name = **NTM: Space**）
> 对照：本项目当前编译依赖 `OriginalMod/HBM-NTM-.1.0.27_X5863.jar`（下称「主分支」）
> 解包细节见 [`OriginalMod/Space/解包说明.md`](../OriginalMod/Space/解包说明.md)

## 0. 先说结论：这不是「主分支的超集」

| | 主分支 X5863 | Space X5645_H261 |
|---|---|---|
| 顶层 class | 4740 | 5255 |
| 独有顶层 class | **284** | **685** |
| 独有 assets | 约 470 | **1589** |
| 独有语言键 | 318 | **852** |
| 独有源码 | — | **约 6.6 万行 / 572 文件** |

两边都缺对方的东西。Space 分支**没有**主分支的这些系统：

- RBMK 终端与显示件（`RBMKTerminal` / `RBMKGraph` / `RBMKLever` / `RBMKNumitron`）
- 气动存储（`network/pneumatic/PneumoStorage*`）、`FlowControlPump`、`RadioAUTOCAL`
- 高炉 `MachineBlastFurnace`、磨岩机 `MachineRockMill`、超级计算机 `MachineSuperComputer`、磁带机 `MachineTapeDrive`
- 等离子锻炉 `MachineFusionPlasmaForge`、`MachineThresher`、`MachineBigAssTank`、`MachineSatLink`、`BlockVendingMachine`
- 旧榴弹统一类 `EntityGrenadeUniversal`（Space 改回逐类实现）、`EntityRocketBase`、`CommandWikiRender` 等

所以「把 Space 的内容全部搬过来」只能是**增量移植**：主分支已有的东西一律保留，
只把 Space 独有的 685 个顶层类（6.6 万行）+ 1589 个资源 + 852 个语言键搬进来。
照抄整个 jar 会把主分支的功能降级。

## 1. 新增内容分组

### 1.1 天体 / 维度系统（`com/hbm/dim/**`，155 文件 / 16224 行）

| 子包 | 文件 | 行数 | 内容 |
|---|---|---|---|
| `dim/`（核心） | 20 | 4930 | `CelestialBody` / `SolarSystem` / `WorldProviderCelestial` / `SkyProviderCelestial` / `ChunkProviderCelestial` / `WorldChunkManagerCelestial` / `WorldGeneratorCelestial` / `CelestialTeleporter` / 两套 `*WorldSavedData` |
| `dim/trait/` | 12 | 1328 | 天体特性：大气、温度、水、战争、入侵、戴森、陨击、蜜蜂… |
| `dim/mapgen/` | 8 | 945 | 陨石坑、高原、火山、倾斜石柱、实验性洞穴、`MapGenGreg` |
| `dim/noise/` | 7 | 859 | Perlin / Simplex / 八度噪声（1.7.10 没有原版噪声 API，全靠这套） |
| `dim/moon/` | 4 | 284 | 月球 |
| `dim/duna/` | 14 | 1148 | Duna（红色行星，极地/低地/丘陵） |
| `dim/ike/` | 4 | 305 | Ike（Duna 卫星，`dim/Ike` 首字母大写） |
| `dim/dres/` | 10 | 602 | Dres（峡谷/平原） |
| `dim/moho/` | 10 | 622 | Moho（玄武岩/熔岩海/崖） |
| `dim/eve/` | 18 | 1248 | Eve（海洋/山脉/地震平原/电场火山） |
| `dim/laythe/` | 14 | 766 | Laythe（海洋/群岛/极地，含珊瑚海草） |
| `dim/minmus/` | 9 | 465 | Minmus（盆地/丘陵） |
| `dim/tekto/` | 15 | 991 | Tekto（聚氯乙烯平原/卤素丘陵/四氯化碳河） |
| `dim/thatmo/` | 5 | 964 | Thatmo（含独立 SkyProvider） |
| `dim/orbit/` | 5 | 767 | 轨道空间站维度 `OrbitalStation` |
| `dim/Ike`、`dim/moon` 等 | | | 每个星球 = `WorldProvider` + `ChunkProvider` + `WorldGenerator` + biome + genlayer |

### 1.2 机器与设备（`blocks/machine` + `tileentity/machine` + `inventory/{container,gui,recipes}`）

约 **40 类机器**，1.8 万行左右（TE 9862 + GUI/容器/配方 5178 + 方块 4000 中机器部分）。
按系统归类：

- **空间站推进**：`MachineHTR3`（LPW-3N）、`MachineHTRF4`、`MachineHTRFNeo`、`MachineXenonThruster`、`BlockStationPropulsionCreative`、`TileEntityStationPropulsionCreative`
- **戴森球**：`MachineDysonLauncher` / `MachineDysonReceiver` / `MachineDysonConverterHE` / `...TU` / `...Anatmogenesis` + 3 个 TESR + `IDysonConverter`
- **轨道设施**：`BlockOrbitalStation`、`BlockOrbitalStationComputer`、`BlockOrbitalStationLauncher`、`MachineDishControl`（StarDar 遥控台）、`TileEntityTransporterBase/Rocket` + `ItemTransporterLinker`
- **大气工程**：`AtmoTower`（液化塔）、`BlockAtmosphericCompressor`、`MachineAtmosphericEmitter`、`BlockAirPump`、`BlockAirScrubber`、`BlockAtmosphereEditor`、`ItemAtmosphereScanner`
- **聚变/裂变**：`MachineITER`（+ `TileEntityITERStruct`）、`MachineFENSU`、`MachineMiniRTG`、`MachineMagma`
- **工业**：`MachineAlkylation`、`MachineCryoDistill`、`MachineMilkReformer`、`MachineTurbine`、`MachineVacuumCircuit`、`MachineRadiator`、`MachineSolar`、`MachineHydroponic`、`MachineRocketAssembly`、`MachineGasDock`、`BlockFurnaceSpace`、`MachineStardar`
- **载具/物流**：`BlockLaunchPadRocket`、`CombatDropPod`、`BlockTransporterRocket`、`PneumoTube`（Space 自己那套气动管，和主分支的 `pneumatic/*` 不同名）

### 1.3 实体与生物（`com/hbm/entity/**` + `render/entity/**` + `render/model/**`）

- 火箭与载具：`EntityRideableRocket`、`EntitySoyuz`、`EntityMinerRocket`、`EntityCombatDropPod`、`EntityRocket`、`EntityMagnusCartus`
- 深空生物：`EntityDepthSquid`、`EntityFish`、`EntityScrapFish`、`EntityScutterfish`、`EntityScuttlecrab`、`EntitySifterEel`、`EntityMoonCow`、`EntityTankbot`、`EntityWarBehemoth`、`EntityBFAngel`、`EntitySiegeUFO`、`EntityCreeperFlesh`
- 手雷体系：Space 把榴弹拆成 40+ 个独立类（`EntityGrenadeIF*`、`EntityGrenade*`）
- 投射物：`EntityBeamVortex`、`EntityExplosiveBeam`、`EntitySchrab`、`EntityWaterSplash`

### 1.4 世界生成与大气

- `com/hbm/world`：`PlanetGen`、`WorldProviderTom`、`feature/GeyserLarge`（**单文件 7063 行**）、`ModBiomes`
- `com/hbm/handler/atmosphere/**`：6 文件 929 行，按区块的密封/呼吸/大气扩散（`ChunkAtmosphereHandler` 474 行）
- `com/hbm/dim/mapgen/*`、`assets/hbm/structures/**`（munbase / dresbmk / mohobase 共 37 个结构 nbt）

### 1.5 资源与本地化

- 1589 个新资源：贴图 636 物品 / 229 模型 / 219 方块 / 114 GUI / 68 misc / 49 实体 / 14 护甲，
  音效 90+（武器 34、misc 19、实体 12、采矿 11、音乐 9），模型 53（机器 30 + 生物 12 + 火箭部件 11），结构 37
- 852 个新语言键（`tile.*` 161、`item.*` 373、`chem.*` 141、`hbmfluid.*` 68、`hbmmat.*` 18、`station.*` 13、`entity.*` 12、`atmosphere.*` 11、`body.*` 10）

## 2. 移植顺序（依赖驱动）

**实测后的修正**：`CelestialBody` 直接引用 `OrbitalStation`、`ItemVOTVdrive.Target`、`AtmosphereRecipes`，
所以「P0 维度核心」无法独立编译 —— 它必须和 P2 的轨道站/火箭门面类一起进来。
真实的依赖闭包是：

```
数学/噪声/配置（已完成）
   ├─ FT_Gaseous / FT_Rocket
   ├─ CelestialBody ─┬─ OrbitalStation ← BlockOrbitalStation / TileEntityOrbitalStation
   │                 ├─ ItemVOTVdrive  ← EntityRideableRocket
   │                 └─ AtmosphereRecipes
   └─ CBT_* 特性 ← CelestialBody
        ↓
   SolarSystem / 存档 → PlanetGen → 11 个星球
        ↓
   机器 / 大气 / 生物 / 资源
```

原先按「维度 → 星球 → 运载 → 机器」排的顺序，实际操作时会被编译器改写成上面这样：
**先把 CelestialBody 的引用闭包（轨道站 + 火箭 + 配方）搬进来，再回到维度**。


## 3. 「1:1」在本项目里的具体含义

本项目是**扩展式 addon**（`docs/共存方案.md` 方案 A）：包名 `com.hbm.hashup.*`、注册名 `hbmhashup:*`、
资源域 `assets/hbmhashup/`。所以「1:1」指：

1. **行为 1:1**：TE 的 tick 逻辑、GUI 布局、配方、存档键（NBT key）照抄，不做「优化式改写」；
2. **数值 1:1**：耗电、产能、堆叠、概率、温度阈值全部沿用 Space 的值；
3. **结构 1:1**：多方块结构逐格一致（参考 `tools/verify_fusion_structure.py` 的做法，写校验脚本对比）；
4. **不 1:1 的部分**：包名、注册名、资源域、配置项命名（并进本项目的 `Config`/`RIOptions`），
   以及必须改写的 HBM 内部调用（Space 分支的某些 `ModBlocks.xxx` / `MainRegistry.xxx` 在主分支不存在）。

移植一个类时，把原始反编译文件留在 `OriginalMod/Space/decompiled/` 对照，改写版放到
`src/main/java/com/hbm/hashup/space/**`，并在文档里记「改了哪几行、为什么」。

## 4. 风险与前置检查

| 风险 | 说明 | 对策 |
|---|---|---|
| 注册名冲突 | 主分支已有同名机器（如 `machine_turbine`） | 移植前先跑本项目的注册名扫描，重名的加 `space_` 前缀 |
| 存档兼容 | Space 的 TE NBT key 与主分支同名类不同 | 新 TE 一律带 `space` 前缀 key，读写时兼容旧键 |
| 维度 ID | `DimensionManager` 全局唯一 | 用 `Config` 可配，默认取高位段（如 100+） |
| 客户端渲染 | 112 个 render 类依赖 GL 状态 | 按 `GlStateGuard` 的做法包一层，避免和 OptiFine 冲突 |
| 结构 nbt | 37 个 `.nbt` 里有方块 ID 字符串 | 需要把 `hbm:*` 重映射到本项目的注册名 |
| 语言键 | 852 个新键，11 种语言只有 en_US/zh_CN 全 | 先补 en_US + zh_CN，其余语言回退英文 |

## 5. 移植工具

`tools/space_port.py` + `tools/space_port_index.txt`：

- **按类精确映射**：索引文件是从两个 jar 的 class 条目求差集得到的 869 条新增类，
  只有命中的类才改包名。这样 `FluidTrait`、`ModBlocks` 这些 HBM 本体的同包类不会被误改
  （第一版按包前缀替换，把 `import com.hbm.inventory.fluid.trait.FluidTrait` 也改了，编译立刻炸）。
- **同包引用自动补 import**：原文件在 `com/hbm/...` 里时，包内兄弟类靠同包可见性直接引用；
  搬家后要补 `import`，工具会扫描源目录里「不会跟着搬走」的类并自动添加。
- **签名级适配补丁**：`ADAPT_PATCHES` / `ADAPT_HELPERS`，每处都写明为什么改。
  目前只有一处：主分支 `CommonConfig` 没有带 min/max 的 `createConfigInt` 重载。
- **整类复制**：`BobMathUtil` 主分支少 13 个方法（`floor`/`lfloor`/`lerp3`/`perlinFade`…），
  且 `getShortNumber` 行为不同，整类复制为 `com.hbm.hashup.space.util.SpaceMath`，
  避免移植代码依赖主分支那版的行为差异。

用法：

```bash
python tools/space_port.py tools/space_port_p0.txt        # 按清单批量
python tools/space_port.py --list com/hbm/dim/CelestialBody.java
./gradlew --offline :compileJava                          # 每批都要过
```

## 6. 运载/轨道/天体闭包的实测结果（2026-11-24）

`tools/space_port_p1.txt` 里的 69 个文件（约 8.6k 行）已经完整搬过一遍：包名、import、
同包引用全部处理干净，类图也闭合了。**编译错误不在「改名」，而在主分支和 Space 的子系统实现不同**，
按性质分四类（A 已修完；**注意 javac 默认 -Xmaxerrs 100 会截断统计**，脚本已改 `-Xmaxerrs 1000`）。
**这一簇现在 122 个文件、0 错误，`tools/compile_spaceport.sh` 全绿。**

### A. Space 新增的注册表条目（已完成基础设施）

Space 是整包改的 `Fluids`/`ModItems`/`ModBlocks`，本项目不能改 HBM 本体，所以建了三个自有容器：

| 类 | 内容 | 生成方式 |
|---|---|---|
| `com.hbm.hashup.space.content.SpaceFluids` | Space 新增的 **60 个** `FluidType`，定义逐字一致 | `tools/gen_space_fluids.py` 从上游 `Fluids.java` 抽取 |
| `...content.SpaceItems` | `rocket_custom`、`rp_capsule_20`、`rp_station_core_20`、`rp_pod_20` | 手工，随阶段补 |
| `...content.SpaceBlocks` | `orbital_station` / `_port` / `_launcher` / `_computer` | 手工，随阶段补 |
| `...content.SpaceContent` | 统一入口：流体 → 方块 → 物品 | 手工 |

**成员级映射**：`tools/gen_space_members.py` 比对两个 jar 的 `ModItems`/`ModBlocks`/`Fluids` 字段，
产出 `tools/space_member_index.txt`（519 条）。`tools/space_port.py` 只把**新增**成员改指到
`SpaceItems`/`SpaceBlocks`/`SpaceFluids`，HBM 原有成员保持原样。所以
`Fluids.EVEAIR` 自动变成 `SpaceFluids.EVEAIR`，而 `Fluids.STEAM` 仍然是 HBM 的。

**整类复制**（主分支被 Space 重写、无法共用）：

| 主分支 | 本项目 | 原因 |
|---|---|---|
| `BobMathUtil` | `SpaceMath` | 少 13 个方法、`getShortNumber` 行为不同 |
| `ItemCustomMissilePart` | `SpaceItemCustomMissilePart` | 少 `APOLLO`/`SATELLITE` 弹头类型与枚举文案 |
| `MissilePart` | `SpaceMissilePart` | `part` 字段是 `Item` 而非强类型、没有 `type` |

### A2. 模型/贴图常量（SpaceResources）

`ResourceManager` 同样是 Space 整包改的容器，新增 **171 个**常量（98 贴图 + 73 个 obj 模型）。
`tools/gen_space_resources.py` 抽取这些字段生成 `SpaceResources`，并按「资源是否主分支已有」决定资源域：

- Space 独有资源 → 改成 `new ResourceLocation("hbmhashup", …)`，文件拷到 `src/main/resources/assets/hbmhashup/`
  （本次拷了 **152 个**）；
- 主分支已有（9 个，如 `hbm:block_steel`）→ 保持 `hbm`，不重复打包。

### A3. 火箭部件物品（SpaceMissileParts）

`ModItems` 里 `mp_*` / `rp_*` 共 **79 个** `ItemCustomMissilePart` 条目，主分支完全没有这套体系。
`tools/gen_space_parts.py` 抽取定义生成 `SpaceMissileParts`（含 `GameRegistry.registerItem`），
成员映射把 `ModItems.mp_*` / `ModItems.rp_*` 指到这里，其余物品仍走 `SpaceItems`。

### A4. 流体 API 兼容层（`trySubscribe` / `tryProvide`）

Space 把 `trySubscribe` / `tryProvide` 系列 **default 方法**加在 `api.hbm.fluidmk2` 的 MK2 接口里，
主分支没有（主分支用 `fluidInPorts` / `checkSubscribe` 的另一套机制）。这些是 HBM 本体的接口，改不了。

做法：在我们自己的 `api/hbm/fluid` 三个接口里补上同名 default 方法（方法体逐字复制上游），
再把 `IFluidStandardReceiverMK2` / `IFluidStandardSenderMK2` / `IFluidStandardTransceiverMK2`
的引用（import + implements 简单名）重定向到我们的扩展接口。这样移植过来的机器一行都不用改。

两个细节踩过坑：

- 扩展接口自己 `extends` 的必须还是基础接口，否则自环 —— 工具里用 `SELF_EXTENDS` 单独还原；
- 只改全限定名不够，`implements` 子句用的是简单名，必须同时做类名重命名。

### A5. 发射台方块

`TileEntityLaunchPadRocket` 的 28 个错误全部是 `SpaceBlocks.launch_pad_rocket` 缺失 ——
方块本体 `com.hbm.blocks.bomb.LaunchPadRocket`（135 行）也是 Space 新增的，一并移植后清零。
定义照上游：`Material.iron`、硬度 5、抗爆 10、`missileTab`、贴图 `hbm:launch_pad`。

### A6. 移植工作区（不再污染主构建）

移植中的代码放在 **`src/spacePort/java`**，不参与 `./gradlew build`：

```bash
./gradlew printSpaceClasspath      # 导出主 source set 的类路径（一次性）
./tools/compile_spaceport.sh       # 普通 javac 编译检查，输出 build/spaceport-compile.log
```

这样 `build` 永远绿，同时能持续编译检查这一簇。整个阶段通过、运行验证过之后，
再把 `src/spacePort/java` 整体挪进 `src/main/java`。

> 为什么不直接用 Gradle source set：GTNH 约定插件给所有 `JavaCompile` 注入 Jabel
> （`-Xplugin:Jabel`），新建的 source set 上 javac 会在 `initPlugins` 阶段抛
> `ServiceConfigurationError: JabelCompilerPlugin Unable to get public no-arg constructor`，
> 且该插件 jar 带着 byte-buddy 依赖，离线也补不齐。独立 javac 调用绕开了这一整套。

### B. 被 Space 重写的子系统（结构性，已解决两项）

- **着色器（已解决）**：主分支 `Shader(int shader)` 是固定管线 id，Space 换成 127 行的 GLSL 程序加载器
  （`Shader(ResourceLocation fragment)`）。主分支连 `assets/hbm/shaders` 都没有 —— 整套是 Space 新增的。
  做法：整类复制成 `SpaceShader`（类名重写 + `shaders/default.vert` 的域改成 `hbmhashup`），
  9 个着色器资源（`default.vert`/`swarm.frag`/`blackhole.frag`/`supernovae.frag`/`crescent.frag`/
  `fle.frag`/`blackholed.frag`/`swarm.vert`/`iChannel1.png`）拷到 `assets/hbmhashup/shaders/`。
  `SkyProviderCelestial` 的错误从 29 掉到 7。
- **卫星（已解决）**：主分支是 `SatelliteBase`/`XSatelliteRegistry`，Space 换成
  `Satellite` + 10 个子类 + 自己的 `SatelliteSavedData`（存的是 `Satellite` 而不是 `SatelliteBase`）。
  做法：`SatelliteSavedData` 整类复制成 `SpaceSatelliteSavedData`；10 个与主分支同名的卫星子类
  （`SatelliteMapper`/`Scanner`/`Radar`/`Laser`/`Resonator`/`Relay`/`Miner`/`LunarMiner`/`Horizons`/`Railgun`）
  也整类复制，靠 FILE_MAP 把引用指过来；卫星物品新增 `sat_war`、`sat_dyson_relay`（`ItemSatellite` 也是 Space 新增）。
  这里踩到一个工具 bug：**同包引用自动补 import 时，把「会被整类复制」的兄弟类也补成了 HBM 的包**，
  导致 `Satellite` 注册表里拿到的还是主分支那套类（继承 `SatelliteBase`）—— 修法是 sibling 扫描时跳过 FILE_MAP 里的类。
- **流体 API 签名（已解决）**：见 §6.A4。

### B2. 逐条清掉的 D 类差异（本轮）

清 57 → 0 的过程中，除了 A/B 两项，还处理了这些单点差异：

| 差异 | 处理 |
|---|---|
| `ThreeInts.getPositionAtOffset` / `getDistanceSquared`（16 处） | 整类复制成 `SpaceThreeInts` |
| `EntityRenderer.lightmapColors/lightmapTexture` 私有（6 处） | `SpaceRenderAccess` 反射（候选名同时给 MCP 与 SRG） |
| `GuiInfoContainer.pushScissor/popScissor`（4 处） | 加到 `GuiInfoContainerLayered` / `GUILaunchPadRocket`（`tools/snippets/gui_scissor.txt`） |
| `MissilePronter.prontRocket` / `BeamPronter.prontBeam` 重载（7 处） | 整类复制成 `SpaceMissilePronter` / `SpaceBeamPronter` |
| `IEnergyReceiverMK2.trySubscribe`（能量，2 处） | `SpaceEnergyCompat` 静态工具 |
| `IControlReceiver.receiveControl` 签名不同（4 处） | 去掉 `@Override` 保留原方法 + 桥接重载 |
| `GeneralConfig.enableHardcoreDarkness` 等 6 个开关 | `SpaceGeneralOptions` + 成员映射 |
| `MainRegistry.achDriveFail/achFOEQ/rotConsum` | `SpaceAchievements`（独立注册，不挂 HBM 成就页） |
| `ParticleUtil.spawnFlare`、`HbmLivingProps.hasGravity`、`isJumping`（protected） | `SpaceParticleUtil` / `SpaceLivingProps` / `SpaceEntityAccess`（反射） |
| `spawnContraolWithOffset` | 上游拼写错误，映射回主分支正确拼写 `spawnContrailWithOffset` |
| `ModBlocks.combat_drop` | 补进 `SpaceBlocks`（`CombatDropPod` 方块） |
| `ItemLootCrate.list10/15/listMisc` | 上游把部件塞进战利品箱；主分支的 list 类型不兼容，**这三行不生效**（已记录） |

### C. 编译期 API 缺失（已完成）

- **OpenComputers**：`li.cil.oc.api.network.SimpleComponent`、`machine.{Arguments,Callback,Context}` 等
  → `libs/stubs/opencomputers-stub.jar`（compileOnly，不进产物）。
- **NEI**：HBM 本体的 `GuiInfoContainer` 实现了 `codechicken.nei.api.INEIGuiHandler`，
  继承它的 GUI 在编译期必须能解析该接口 → `libs/stubs/nei-stub.jar`（`INEIGuiHandler` 5 个方法
  按 NEI 1.7.10 原签名、`VisiblityData`、`TaggedInventoryArea`）。
- 两个桩都用 `javac --release 8` 生成，源码在 `.tmp-stubs/{oc,nei}/`（不入库）。
  重建脚本 `tools/build_stubs.sh`（NEI 桩编译需要 `build/rfg/recompiled_minecraft-1.7.10.jar` 作 classpath，
  先跑一次 `./gradlew :compileJava` 就会生成）。
- 验证结果：NEI 相关错误全部消失，剩余错误 101 → 100。
- 待补：NEI 配方处理器（`TemplateRecipeHandler`/`PositionedStack`/`NEIServerUtils`）等 P6 才用到，
  届时再扩桩。

### D. 成员级差异（逐条改，约 20 处）

`HbmLivingProps.hasGravity`、`ParticleUtil.spawnContraolWithOffset`（主分支拼写/签名不同）、
`ItemCustomMissilePart.getFuel/getOxidizer/getThrust/getISP`、`EntityLivingBase.isJumping` 可见性、
`ItemStack → Item` 不兼容 4 处、`attributes`/`bottom`/`mass` 字段等。

### 结论与下一步

1. ~~**C**（NEI 桩）~~、~~**A**（SpaceFluids/SpaceItems/SpaceBlocks + 成员映射）~~ 已完成：
2. 再做 **D**，逐条查主分支对应实现，能用等价的就等价替换，不能等价的记进文档；
3. **B 单独评估**：着色器和卫星系统是真正的「1:1」难点 —— 要么把 Space 的
   `Shader`/`Satellite` 整套复制成 `SpaceShader`/`SpaceSatellite` 并改调用点，
   要么先做功能降级（关闭天体着色、卫星系统先不接）并在文档里明确标注。
4. 这四步做完后，`python tools/space_port.py tools/space_port_p1.txt` 一条命令即可回到这 68 个文件，
   再继续 P0 剩余（`PlanetGen` + 11 个星球）。

> 当前源码树里只保留 P0-a 的 11 个文件（`compileJava` 通过）。P1 的 68 个文件随时可用清单重建。

## 6.5 已合并进主源码树（2026-11-24）

第一阶段闭包（运载 / 轨道 / 天体，**121 个文件**）已从暂存区合并进 `src/main/java/com/hbm/hashup/space/`，
`./gradlew build` 通过，产物里含 278 个 Space 资源文件。注册链路：

| 环节 | 位置 |
|---|---|
| 配置读取（维度/群系 ID、天体开关） | `CommonProxy.preInit` → `loadSpaceConfig()`，独立文件 `config/hbmhashup-space.cfg` |
| 内容注册（流体 60 → 方块 → 物品 → 火箭部件 79） | `CommonProxy.preInit` → `SpaceContent.register()` |
| TileEntity 注册 | `SpaceBlocks.registerTileEntities()`，ID 加 `hbmhashup.` 前缀避免撞车 |

**尚未接通**：

- **维度注册**：`PlanetGen.init()`（`DimensionManager.registerProviderType`）还没移植 —— 它需要
  `WorldProviderMoon/Duna/...` 这 11 个星球 provider，属于 P1；所以现在进游戏只有方块/物品/流体，
  没有可去的星球维度。
- **大气系统**：`SpaceLivingProps` 仍是默认 false 的侧表，等 P4 把 `EntityEffectHandler.setAtmosphere` 接上。
- **渲染**：`SpaceRenderAccess.lastFogDensity` 恒为 0（`ModEventHandlerRenderer` 未移植）。

所以「进游戏验证」这一步，能验证的是：能否正常启动、流体/方块/物品是否注册成功、
发射台与轨道站方块能否放置且不崩。完整链路（造火箭 → 发射 → 到轨道站）要等 P1 星球维度。

## 6.6 P1 第一批：月球维度（2026-11-24）

月球这条链打通了，`build` 通过，主源码树里 space 代码 **146 个文件**。

| 环节 | 内容 |
|---|---|
| 地形生成 | `MapGenCrater` / `MapGenGreg` / `MapgenRavineButBased` / `MapGenPlateau` / `MapGenTiltedSpires` / `MapGenVanillaCaves` / `MapGenVolcano` / `ExperimentalCaveGenerator` / `NoiseCaveGenerator` / `MapGenVNoise` |
| 世界生成 | `ChunkProviderCelestial`、`WorldChunkManagerCelestial`、`GenLayerDiversify` + 月球四件套（Provider/ChunkProvider/WorldGenerator/Biome） |
| 方块 | `SpacePlanetBlocks`（12 个，`tools/gen_space_blocks.py` 生成），主分支没有的贴图拷到 `assets/hbmhashup` |
| 结构 | `SpaceStructures`（51 个 NBT 结构 + 51 个 nbt 文件，`tools/gen_space_structures.py`） |
| 配置 | `SpaceWorldOptions`（`WorldConfig`/`MobConfig` 的 50 个新字段） |
| 维度注册 | **`SpaceDimensions`（手写）** 先只注册月球；`PlanetGen` 需要 11 个星球才能编译，等齐了再换回 |

### 过程中新增的「整类复制」（主分支被 Space 改过）

`MapGenBubble` → `SpaceMapGenBubble`（多了 meta/replace）、
`BlockOre` → `SpaceBlockOre`（多了 vanillaBlock 构造与 addAllBodies/addValidBody）。

### 生成器新增能力

`tools/gen_space_blocks.py`：从 ModBlocks 抽语句生成方块类，并自动
①补 import（含类改名后的名字）、②把主分支没有的方块贴图拷进 `assets/hbmhashup`。

### 已知未完成

- **月球牛**（`EntityMoonCow`）推迟到 P5：它依赖 `EntityMoveHelper` 的私有字段，
  上游靠访问转换器，本项目要整套反射改造。
- **其余 10 个星球**（Duna/Ike/Dres/Moho/Eve/Laythe/Minmus/Tekto/Thatmo/轨道站）
  连同 `WorldGeneratorCelestial`、`BiomeDecoratorCelestial`、`WorldGen*` 一起等
  170 个星球方块批量生成。
- **结构 NBT 里的方块名**仍是上游 `hbm:xxx`，而我们的行星方块注册名不带前缀但域名是
  `hbmhashup` —— 结构落地时可能出现空块，需要在搭结构时逐块核对。

## 6.7 P1 完成：11 个星球维度（2026-11-24/25）

10 个剩余星球全部编译通过并合并，`build` 通过，主源码树 space 代码 **273 个文件**，jar 里 524 个 space 条目。

| 内容 | 数量 |
|---|---|
| 星球维度 | 月球 + Duna / Ike / Dres / Moho / Eve / Laythe / Minmus / Tekto / Thatmo / 轨道站 = **11 套** |
| 地形层 | 各星球 `genlayer` 包（Biomes/Oceans/Islands/Polar/RiverMix/PlateauExtend…）共 20+ 类 |
| 星球方块 | `SpacePlanetBlocks` **71 个**（岩石/矿/珊瑚/橡胶/作物/流体块），贴图 58 张 |
| 零散物品 | `SpaceMiscItems` **10 个**（叶片、种子、神圣碎片等） |
| 维度注册 | 换成上游的 **`PlanetGen.init()`**（11 个 provider + 9 个 WorldGenerator） |

### 这一轮新增的整类复制

`MapGenBedrockOil` → `SpaceMapGenBedrockOil`（同样多了 `meta`）。

### 三处「上游改了 HBM 本体枚举 / 内部类」的降级处理

| 位置 | 上游用法 | 处理 |
|---|---|---|
| `BlockEnums.EnumStoneType` | 新增 `CALCIUM` / `CONGLOMERATE` | 改用 `LIMESTONE` / `BAUXITE`（注释说明） |
| `ItemBedrockOre.EnumBedrockOre` | 新增 `NICKEL` / `CAD` / `ZINC` | 改用 `NIOBIUM` / `GOLD` / `COPPER` |
| `Component.ConcreteBricks` / `LabTiles` | 上游是 public 嵌套类，主分支是包内可见 | 复刻成 `SpaceBlockSelectors`（选块比例与上游一致） |

### 仍在 P5 之后的遗留

- **生物**：`EntityMoonCow`、`EntityCreeperFlesh`、`EntityScrapFish` 等 9 个，以及 `EntityBomber.statFacCarpetJet`
  （Thatmo 轰炸事件）—— 各 biome 的 spawn 项已用正则统一注释掉，恢复时一并处理。
- **通用流体块**：`bromine_fluid`/`ccl_fluid`/`mercury_fluid` 是 `GenericFluid`（Fluid 不是 Block），
  生成类里声明为 `Fluid` 且不注册方块；配套的 `*_block`（GenericFluidBlock）正常注册。

## 6.8 P3 第一批：大气工程机器（2026-11-25）

第一批机器打通并合并，`build` 通过，主源码树 space 代码 **291 个文件**。

| 机器 | 方块 / 物品 | TE | 渲染 |
|---|---|---|---|
| 空气泵 | `air_scrubber` | `TileEntityAirPump` | — |
| 空气净化器 | `machine_atmo_vent` | `TileEntityAirScrubber` | `RenderAirScrubber` |
| 大气压缩机 | `machine_atmo_vent` | `TileEntityAtmosphericCompressor` | `RenderAtmosphericCompressor` |
| 大气发射器 | `machine_atmo_emitter` | `TileEntityAtmosphericEmitter` | `RenderAtmosphericEmitter` |
| 大气塔 | `machine_atmo_tower` | `TileEntityAtmoTower` | `RenderAtmoTower` |
| 大气扫描仪 | `atmosphere_scanner`（物品） | — | — |

注册：`SpaceBlocks.registerTileEntities()` 统一注册 10 个 TE（ID 带 `hbmhashup.` 前缀）；
客户端渲染集中在 `SpaceClientContent.register()`，由 `ClientProxy.preInit` 调用。

### 这一批的处理

- `FT_Polluting` → `SpaceF_Polluting`（Space 加了静态 `pollute(...)`）
- 能量订阅 `trySubscribe(...)` 走 `SpaceEnergyCompat`（主分支 MK2 接口没有这些 default 方法）
- NEI 处理器（`AtmosphereRecipeHandler` / `AtmosphericCompressorHandler`）推迟到 P6

### 一个工具层面的改进

之前「把生物 import 删掉」是静态规则，会误删**已经移植**的生物（如 `EntitySiegeUFO`），
表现为「找不到符号」但根因在别的文件上。现在改成**动态判断**：
只有「在新增类索引里、但还没出现在我们的源码树」的 import 才删（`drop_unported_imports`）。

代价是这个规则**依赖移植顺序**：清暂存区前必须先合并，否则已移植的类会被误判成「未移植」。

## 6.9 P3 第二批：空间站推进器 + 戴森球（2026-11-25）

`build` 通过，主源码树 space 代码 **321 个文件**，jar 里 587 个 space 条目。火箭 / 空间站这条线补完。

| 系统 | 方块 | TE | 渲染 |
|---|---|---|---|
| 推进器 | `machine_htr3` / `machine_htrf4` / `machine_htrf4neo` / `machine_xenon_thruster` | 对应四个 TE | `RenderHTR3` / `RenderHTRF4` / `RenderHTRNeo` / `RenderXenonThruster` |
| 创造推进 | `propulsion_creative` | `TileEntityStationPropulsionCreative` | — |
| 戴森球 | `dyson_launcher` / `dyson_receiver` / `dyson_converter_he` / `_tu` / `_anatmogenesis` | 对应五个 TE | 五个 Render |

方块由 `tools/gen_space_blocks.py` 生成到 **`SpaceMachineBlocks`**（生成器现在支持多个输出类，
按清单文件名决定类名），`SpaceContent` 统一注册；TE 仍集中在 `SpaceBlocks.registerTileEntities()`（现 20 个）；
渲染仍集中在 `SpaceClientContent.register()`。

### 这一批的 API 适配

| 差异 | 处理 |
|---|---|
| `trySubscribe(World,…)` 能量版 | `SpaceEnergyCompat`（改为接受 `TileEntity`，内部 `instanceof` 判断） |
| `tryProvide(World,int,int,int,dir)` / `tryProvide(FluidTank,World,DirPos)` | 新写 `SpaceFluidCompat`（`provideAll` / `provideTank` / `subscribe`），方法体照抄上游 default |
| `IFusionPowerReceiver.receiveFusionPower` | 主分支 5 参、Space 2 参 → 改成 5 参并忽略多余参数 |
| `getConPos()` 的 `@Override` | 主分支基类没有该方法 → 去掉注解 |

### 工具改进：两遍移植

`drop_unported_imports` 依赖「目标类是否已在源码树」，而批量移植时**同批次后面的类还没写盘**，
会被误判成未移植而删掉 import。现在 `space_port.py` 对每批做**两遍**：第一遍只写文件，
第二遍才剪 import —— 这样同批次的互相引用不会误删。

## 6.10 P3 第三批：工业批（15 台机器，2026-11-25）

`build` 通过，主源码树 space 代码 **388 个文件**，jar 里 667 个 space 条目。

| 机器 | 方块 | TE | TESR |
|---|---|---|---|
| 烷基化 | `machine_alkylation` | `TileEntityMachineAlkylation` | `RenderAlkylation` |
| 低温蒸馏 | `machine_cryo_distill` | `TileEntityMachineCryoDistill` | `RenderCryoDistill` |
| 奶 reformer | `machine_milk_reformer` | `TileEntityMachineMilkReformer` | `RenderMilkReformer` |
| 涡轮 | `machine_turbine` | `TileEntityMachineTurbine` | —（上游无 TESR） |
| 真空回路 | `machine_vacuum_circuit` | `TileEntityMachineVacuumCircuit` | `RenderVacuumCircuit` |
| 辐射器 | `machine_radiator` | `TileEntityRadiator` | `RenderRadiator` |
| 水培 | `hydrobay` | `TileEntityHydroponic` | `RenderHydroponic` |
| 藻膜 | `algae_film` | `TileEntityAlgaeFilm` | — |
| 火箭装配 | `machine_rocket_assembly` | `TileEntityMachineRocketAssembly` | `RenderRocketAssembly` |
| 气体坞 | `machine_gas_dock` | `TileEntityMachineGasDock` | — |
| 岩浆机 | `machine_magma` | `TileEntityMachineMagma` | `RenderMagma` |
| 迷你 RTG | `machine_powerrtg` | `TileEntityMachineMiniRTG` | —（复用主分支 `RenderRTG`，当前未绑） |
| 驱动器处理 | `machine_drive_processor` | `TileEntityMachineDriveProcessor` | — |
| 等离子加热器 | `machine_plasma_heater` | `TileEntityMachinePlasmaHeater` | `RenderPlasmaHeater` |
| 太阳能 | `machine_solar` | `TileEntityMachineSolarPanel` | `RenderSolarPanel` |
| （ITER） | `iter` | `TileEntityITER` | `RenderITER` |

附带：`dummy_beam`（`BlockDummyableBeam`）、`machine_solar`、11 个 TESR、`VacuumCircuitRecipes` / `CryoRecipes` / `AlkylationRecipes`。

### 新增两个工具

- **`tools/collect_machine_files.py`**：给机器名（snake_case）自动收集方块 / TE / 容器 / GUI / 配方，
  只输出尚未移植的文件，直接生成清单。命名不规则（`MiniRTG`、`SolarPanel`、`CryoRecipes`）的仍需手工补。
- **`tools/net_rewrite.py`**：把 `this.trySubscribe/tryProvide/sendFluid/sendFluidToAll` 统一改写到兼容层，
  **按第一个实参判断能量还是流体**（`this.worldObj` 开头 = 能量）。用括号配对解析实参，能处理跨行调用。
  这一轮有 30+ 处调用，靠它一次全改，不用逐个写补丁。

### 这一批的降级处理

| 位置 | 上游用法 | 处理 |
|---|---|---|
| `ItemCircuit.EnumCircuitType` | 新增 `PROCESST1/2/3`、`GASCHIP`、`HFCHIP`、`CAPACITOR_LANTHANIUM` | 映射到 `BASIC`/`ADVANCED`/`QUANTUM`/`CHIP`/`CHIP_BISMOID`/`CAPACITOR_TANTALIUM` |
| `Mats.MAT_RICH_MAGMA` | Space 新增材料 | 岩浆机默认产出只留熔渣 |
| `TileEntityCondenser.vacuumOptimised` | Space 加的字段 | 辐射器按「未优化」处理（始终显示真空警告） |
| `IEnergyReceiverMK2.allowDirectProvision()` | Space 新增 | 兼容层里去掉该判断（按允许直连） |
| `TileEntityMachineTurbine` 的 TESR | 上游无对应渲染类 | 不绑定，方块走普通模型 |

### 需要留意

机器方块大多继承 HBM 现成基类（`TileEntityMachineBase` / `TileEntityCondenser`），
流体网络靠基类的 **端口（ports）** 机制工作，而不是 Space 那套 `subscribeToAllAround`。
所以 `TileEntityRadiator` 里重写的 `subscribeToAllAround` / `sendFluidToAll` 在本项目里是**死代码**
（已去掉 `@Override` 保证编译），实际流体收发由 `getPorts()` 决定 —— 这点必须进游戏验证。

## 6.11 P3 收官：轨道设施 / 战争控制台 / FENSU（2026-11-25）

`build` 通过，主源码树 space 代码 **421 个文件**，jar 里 713 个 space 条目。

| 机器 | 方块 | TE | TESR |
|---|---|---|---|
| 碟形天线控制 | `machine_dish_controller` | `TileEntityDishControl` | — |
| StarDar 遥控 | `machine_stardar` | `TileEntityMachineStardar` | — |
| 战争控制台 | `war_controller` | `TileEntityMachineWarController` | — |
| 传送器 | `transporter_rocket` | `TileEntityTransporterRocket` | `RenderTransporterRocket` |
| 模板箱 | `crate_template` | `TileEntityCrateTemplate` | — |
| FENSU（超大储电） | `machine_fensu` | `TileEntityMachineFENSU` | `RenderFENSU` |
| 巨魔干扰器 | `troll_disturber` | — | — |

配套：`ItemTransporterLinker` + `TransporterLinkerPacket` + `ChunkLoaderManager`、
`ContainerStardar`/`GUIMachineStardar`、`GUIWarController`、`GUITransporterRocket`/`Linker`。

### 这一批的四个结构性问题

**1. 电池基类被 Space 重写。** 主分支 `TileEntityMachineBattery` 用端口（`TilePort`）收发能量，
Space 改成 `Nodespace.PowerNode` 且在字段上暴露 `node`，FENSU 直接访问它。做法是整类复制成
`SpaceTileEntityMachineBattery`，连带 `ContainerMachineBattery`/`GUIMachineBattery` 一起复制
（否则构造器参数类型对不上）。

**2. 区块票据归属。** `ChunkLoaderManager` 原本 `requestTicket(MainRegistry.instance, ...)`，
但 HBM 的 `LoadingCallback` 只处理实体型票据（`IChunkLoader`），NORMAL 票据会被静默忽略。
改成挂到 `HashUP.instance`，并在 `CommonProxy.preInit` 注册自己的回调恢复票据。

**3. 网络包 discriminator 冲突。** 上游用 `PacketDispatcher.wrapper`（HBM 的通道），
但那个通道的 id 已被 HBM 用满。按项目已有的 `SatNetwork` 做法新开
`SpaceNetwork`（通道名 `hbmhashupspace`，id 0），`ItemTransporterLinker` 改走它。

**4. 模板箱的 TE 分支。** 上游把 `crate_template` 也做成 `BlockStorageCrate`，靠
`this == ModBlocks.crate_template` 决定返回哪个 TE —— 这个判断在 HBM 本体里，改不了。
新增手写类 `SpaceCrateTemplate extends BlockStorageCrate`，只覆写 `createNewTileEntity`。

### 新增编译桩

`libs/stubs/invtweaks-stub.jar` —— `invtweaks.api.container.ChestContainer` 注解
（`ContainerCrateTemplate` 用了它）。`tools/build_stubs.sh` 已扩成三步。

### P3 剩余

只剩**界面类**，都不带方块：`GUICalculator`、`GuiScreenRadioTelex`、`GUIScreenTemplateFolder`、
`GUIScreenSatInterface`、`GUINukeAntimatter` + `ContainerNukeAntimatter`，
以及太空熔炉（`BlockFurnaceSpace` + `TileEntityFurnaceSpace`）与 `BlockGenericPWR`。
它们依赖的物品/屏幕基类还没移植，留到 P6（界面与配方）一起做更省事。

## 6.12 首次进游戏：4 个运行时崩溃与修复（2026-11-25）

`runServer` 冒烟测试现在能跑到 `Done (2.228s)!`，11 个维度全部注册。修掉的 4 个崩溃：

| # | 阶段 | 现象 | 根因 | 修法 |
|---|---|---|---|---|
| 1 | PreInit | `IllegalArgumentException: Cannot create a fluidstack from an unregistered fluid`（bromine_fluid） | 生成器只抽 `name = ...` 语句，漏掉了上游紧跟的 `FluidRegistry.registerFluid(...)` | `gen_space_blocks.py` 对 `GenericFluid` 自动补注册 |
| 2 | Init | `IllegalStateException: A jigsaw piece has been registered with the same name as another: meteor_core` | `WorldGeneratorCelestial` 复用 HBM 主世界那套陨石结构，38 个 `JigsawPiece` + 1 个 `SpawnCondition` 名字与 `NTMWorldGenerator` 完全重合，而这两个注册表都是全局的 | 移植时统一加 `space_` 前缀（`ADAPT_REGEX`） |
| 3 | PostInit | `NullPointerException: name == null` @ `Fluids.writeDefaultTraits` | `FT_Rocket` 是 Space 新增 trait 类，不在 HBM 的 `FluidTrait.traitNameMap` 里，`inverse().get()` 返回 null | 生成器在 `SpaceFluids` 里把它塞进 `traitNameMap` + `traitList` |
| 4 | PostInit | `IndexOutOfBoundsException: Index: 158, Size: 158` @ `Fluids.getInOrder` | `FluidType` 构造器只往 `idMapping`/`registerOrder` 注册，**不进 `metaOrder`**；`getInNiceOrder()` 按 id 数量遍历 metaOrder 就越界 | 生成器对每个流体补 `Fluids.metaOrder.add(...)` |

> 教训：`Fluids` / `FluidTrait` / `NBTStructure` 都是**带全局注册表的容器**，HBM 本体按「全部条目都在自己手里」做假设。
> 往这些容器里增量加内容时，凡是「本体用另一行代码补登记」的地方（registerFluid / metaOrder.add / traitNameMap.put），
> 按语句抽取的生成器都会漏，必须逐个显式补。

## 6.13 客户端首次启动：2 个崩溃 + 1 类资源缺失（2026-11-25）

服务器侧已通过，客户端 preInit 又暴露 3 个问题（前 2 个致命，第 3 个是贴图缺失）：

| # | 现象 | 根因 | 修法 |
|---|---|---|---|
| 1 | `RuntimeException: 绑定渲染器失败: TileEntityMachineAlkylation` ← `ClassNotFoundException` | 反射绑定写死了 `tileentity.machine.` 前缀，但上游把烷基化放在 `.oil`、FENSU 放在 `.storage` | `SpaceClientContent` 改为在 `machine` / `machine.oil` / `machine.storage` 三个包里依次查找 |
| 2 | `FileNotFoundException: hbm:shaders/blackhole.frag`（被捕获，回退到默认管线） | 着色器资源拷到了 `assets/hbmhashup/shaders/`，但代码里仍写 `hbm:` 域 | `tools/space_assets.py` 统一改域（见下） |
| 3 | 19 个贴图引用 `hbm:` 域（会变成缺失贴图） | 同上：`SkyProviderCelestial`/`SolarSystem`/`Satellite` 里内联的资源路径 | 同上 |

### 新增工具 `tools/space_assets.py`

判定规则：**资源在 Space 解包里存在、但主分支解包里没有 → Space 独有 → 必须自带**。
满足条件的 `new ResourceLocation("hbm", "X")` 自动改写为 `hbmhashup` 并拷贝文件到
`src/main/resources/assets/hbmhashup/X`；主分支已有的（如 `hbm:block_steel`）保持不动。

已接进 `space_port.py`（移植时自动执行），本次一次性补齐 **19 个**资源（`textures/misc/space/*` 14 张、
`textures/particle/cens.png` 等）。

### 顺带清理的工具债

- 早期手写的 11 条 `this.trySubscribe/tryProvide/sendFluid` 补丁已被 `net_rewrite` 完全覆盖，
  且会与新规则冲突（补丁「未命中」直接抛错）→ 全部删除；
- `apply_adaptations` 改为：补丁原文找不到但替换文已存在时视为「已生效」跳过，不再报错；
- `net_rewrite` 排除 `api/` 目录 —— 那里是兼容层接口自己的 default 方法体，改写会让 `this` 变成非法实参。

### 校验结果

- 资源审计：`hbm:` 域引用 40 处、`SpaceResources` 常量 168 处，**缺失 0**；
- 渲染绑定：13 个 `bind(...)` 目标全部能在上述三个包里找到；
- `runServer` 仍为 `Done (1.993s)!`，`./gradlew build` 通过。

## 6.14 本地化补齐（名称显示为原始键的问题，2026-11-25）

现象：NEI / 物品栏里大量内容显示成 `tile.machine_radiator.name` 这样的原始键。

### 根因有两层

1. **键由 unlocalizedName 决定**，不是注册名。而我们的方块是脚本生成的，注册名取的是
   `ModBlocks` 的**字段名**，上游并不总是等于 `setBlockName` —— 有 8 处不一致：

   | 字段名 | 上游 setBlockName |
   |---|---|
   | `spike_cacti` | `rubber_tall` |
   | `laythe_glow` | `laythe_glowgrass` |
   | `laythe_short` | `laythe_seagrass` |
   | `vinyl_vines` | `vinyl_vine` |
   | `sapling_pvc` | `sapling` |
   | `leaf_rubber` / `leaf_pet` | `rubber_leaves` / `pet_leaves` |
   | `full_drive` | `hard_drive_full` |
   | `machine_dish_controller` | `dish_control` |

   按字段名生成键 → 对不上上游语言文件 → 只能显示原始键。

2. **`assets/hbmhashup/lang/` 里原本一条 Space 条目都没有**（只有本项目的 legacy 内容）。

### 新工具 `tools/gen_space_lang.py`

| 环节 | 做法 |
|---|---|
| 收集范围 | `tile.<setBlockName>.name`、`item.<setUnlocalizedName>.name`、`container.*`（GUI 标题）、`hbmfluid.<流体名小写>` |
| 过滤 | HBM 本体 **en_US** 已有的键全部跳过（项目既有约定：不覆盖本体翻译） |
| 取值 | 上游同语言 → 上游 en_US → 人工兜底表（仅 8 条上游确实没有的） |
| 输出 | 追加到 11 个语言文件（含 `desc` 描述），幂等，可重复执行 |
| 校验 | `--check` 只报告覆盖率，不写文件 |

人工兜底 8 条：战斗空投舱、Laythe 高草、聚合物树苗、巨魔干扰器、战争控制台、
神圣碎片、20 型尾翼、军用卫星。

### 结果

每个语言新增 **227 条**，11 个语言共 2497 条；`--check` 最终为「需补 0」：

| 类别 | 条数 | 键格式 | 来源 |
|---|---|---|---|
| 方块名 | 151 | `tile.<setBlockName>.name` | 上游 lang |
| 物品名 | 42 | `item.<setUnlocalizedName>.name` | 上游 lang |
| 描述 | 18 | `tile/item.<name>.desc` | 上游 lang |
| GUI 标题 | 3 | `container.*` | 上游 lang |
| 流体（FluidType） | 60 | `hbmfluid.<名字小写>` | 上游 lang |
| 流体（Forge GenericFluid） | 3 | `fluid.<name>` | 人工命名 |

> `FluidType` 与 Forge `GenericFluid` 是**两套不同的本地化**：前者 `hbmfluid.<小写>`，
> 后者 `fluid.<原名>`（后者上游也没提供，三条按方块名对齐命名）。
> 产物 jar 内 `assets/hbmhashup/lang/zh_CN.lang` 含 476 条界面/物品/流体键。

> 注意：语言文件是客户端资源，改完需重启客户端（或 F3+T 重载资源包）才生效。

## 6.15 客户端资源二次普查（2026-11-25）

上一轮（§6.13）只按 `new ResourceLocation("hbm", ...)` 一种写法比对，
本轮把「客户端资源」按引用方式拆开重新扫了一遍，又查出 8 类漏项。

### 工具

| 工具 | 作用 |
|---|---|
| `tools/scan_client_assets.py` | 只读扫描。桶：① Space 独有须自带 ② 域用错 ③ 上游也没有；另加 ④ 文件健康（大小写/PNG 头/OBJ 顶点）⑤ 字面量兜底（构造参数里的贴图名） |
| `tools/space_assets.py`（扩展） | 从 1 种写法扩到 4 种：`new RL("hbm","x")`、`new RL("hbm:x")`、`setTextureName/setBlockTextureName/registerIcon("hbm:x")`、动态前缀；拷贝时自动带 `.mcmeta`；新增「已声明 hbmhashup 但文件没拷」的回补 |
| `tools/gen_space_sounds.py` | 新增。音效键 → ogg + `assets/hbmhashup/sounds.json` + 调用点改域 |

### 查出的漏项与修法

| # | 漏项 | 数量 | 根因 | 修法 |
|---|---|---|---|---|
| 1 | 图标式引用仍是 `hbm:` | 17 处 | 旧工具只认 `ResourceLocation`，不认 `setTextureName/setBlockTextureName/registerIcon` | 扩正则，按方法名分目录（方块→blocks、物品→items）判定归属 |
| 2 | 单参 `new RL("hbm:textures/gui/...")` | 15 处 | 同上，单参形式没覆盖 | 加 `new RL("hbm:路径")` 分支 |
| 3 | 多图标变体漏拷 | 27 张 | `setBlockTextureName("hbm:tea")` 的实际文件是 `tea_1..5.png`；`laythe_coral.brain.png` 这类点变体同理 | 变体规则：只认 `name_数字` / `name.枚举名`（不认 `steel_beam` 这种别名词） |
| 4 | 动画贴图没带 `.mcmeta` | 5 张 | 只拷了 png，`laythe_kelp`/`glowgrass`/`seagrass`/`vine_phosphor_*` 会只显示第一帧 | 拷 png 时连带 mcmeta，并回头补齐历史遗漏 |
| 5 | 动态拼接前缀没改域 | 5 个类 | `"hbm:" + 变量` 无法按字面量替换 | `DYNAMIC_PATCHES` 表 + `DYNAMIC_ASSETS` glob 显式声明 |
| 6 | 构造参数里的贴图名 | 6 张 | `new BlockLogNT("hbm:pvc_log_side", ...)` 不是 icon 注册，静态规则抓不到 | ⑤ 字面量兜底桶 |
| 7 | **音效一条都没有** | 21 键 / 22 ogg | Space 比本分支多 75 条音效键，代码播放的 21 条全部静音 | 建 `assets/hbmhashup/sounds.json` + 拷 ogg + 调用点改成 `hbmhashup:` |
| 8 | `chungus_destroyed` 潜在崩溃 | 1 | `HFRWavefrontObject(String)` 内部硬写 `new ResourceLocation("hbm", name)`，该类**静态初始化**即抛 `ModelFormatException` → `SpaceResources` 整个类初始化失败 | 改成显式 `ResourceLocation("hbmhashup", ...)` + 拷 obj |
| 9 | `hbm:steel` 不存在 | 2 处 | 上游笔误（本体只有 `block_steel`） | 改为 `hbm:block_steel` |

动态前缀的 5 处（都改了域 + 补文件）：

| 类 | 拼法 | 实际文件 |
|---|---|---|
| `CelestialBody` | `textures/misc/space/<天体名>.png` | 20 张星图（gilly/hale/kerbol/nissee 上游也没有） |
| `ItemVOTVdrive` | `votv.<天体名>` | 12 张 |
| `BlockNTSapling` | `sapling_<枚举名>` | 2 张 |
| `BlockTint` / `BlockFallingTint` | `"hbm:" + textureNames[i]` | ike_regolith2..5、tumor_base2/3、fleshv2 |
| `BlockCrop`（无需改） | `getTextureName() + "_1.._5"` | tea/mint/paraffin/strawberry/coffee 各 5 阶段 |

### 结果

- 扫描：450 处引用 / 去重 385 条 → ① 0、② 0、④ 0、⑤ 0，仅剩 ③ 7 条。
- 资源规模：png 250 → **371**（+121），obj 69 → **70**（+1），ogg 0 → **22**，mcmeta 1 → **8**（+7），`sounds.json` 21 条。
- `./gradlew build` 通过，产物 jar 11.5 MB（音效 +2.16 MB）。

### 遗留 7 条（`SpaceResources` 死常量）

`assembler_{base,cog,slider,arm}_new`、`chemplant_{base,spinner,piston}_new` 七个
`ResourceLocation` 常量，指向 HBM **更新版**的组装机/化工厂贴图，本分支和 Space 包里都没有。
代码里无人引用（对应渲染器未移植，属 P6）。留在原处不影响运行——`ResourceLocation`
构造不读文件，只有真去 `bindTexture` 时才会显示紫黑格。

## 6.16 P7：§7 收尾 —— 界面屏幕类（2026-11-26）

§7 里挂着的「5 个界面屏幕类 + 太空熔炉 + BlockGenericPWR」，逐个核完：
**只有反物质核弹那一套是真的缺、且能干净移植**，其余都有明确的不移植理由。

### 全量差距（先量一遍再动手）

拿 `space_port_index.txt`（572 个 Space 新增类，不含内部类）按 `map_class` 逐个比对
`src/main/java` 是否已有同名类：

| 状态 | 数量 |
|---|---|
| 已移植 | 381 |
| 未移植 | **191** |

未移植的分布（前 10）：

| 包 | 数量 | 主要内容 |
|---|---|---|
| `entity.grenade` | 43 | 各类手雷/炸药（Space 新增武器线） |
| `entity.mob` | 12 | 9 种生物 + BFA 天使 + 战兽 |
| `handler.nei` | 11 | NEI 配方处理器 |
| `particle` | 10 | 火箭尾焰/尘埃粒子 |
| `render.tileentity` | 10 | 轨道设施/发射台等 TESR |
| `render.entity.mob` / `render.model` | 8 + 8 | 生物模型与渲染 |
| `blocks.generic` | 6 | 栅栏门、耐辐射块、褐桶等 |
| `entity.mob.ai` | 6 | 生物 AI |
| `entity.projectile` | 5 | 火箭/光束弹 |
| `inventory.gui` | 4 | 见下表 |

### 5 个屏幕类：1 移植 / 2 冗余 / 1 撞车 / 1 阻塞

| 类 | 结论 | 依据 |
|---|---|---|
| `GUINukeAntimatter` | ✅ **已移植** | 见下节 |
| `GUICalculator` | ❌ 冗余 | 本体已有 `GUIScreenCalculator`（381 行，还带 QMAW 手册检索），`HbmKeybinds` 已把它接到按键；Space 版是自带历史栈的精简版，再注册一个只会有两个计算器 |
| `GuiScreenRadioTelex` | ❌ 完全重复 | 与本体 `GUIScreenRadioTelex` **归一化类名后 diff = 0 行** |
| `GUIScreenSatInterface` | ❌ 本项目已有 | `X5768` 删掉旧卫星系统后，本项目自建了 `com.hbm.hashup.satellite.*` + `GuiSatInterface`（同一套面板）。试着注册 Space 版时直接崩：`hbmhashup:sat_interface has been registered twice` |
| `GUIScreenTemplateFolder` | ⛔ 阻塞 | 依赖 Space 版 `CrucibleRecipes`（新增 `recipes` / `indexMapping`），而那个类又依赖本分支没有的 `Mats.MAT_ALLOY/MAT_STAINLESS/MAT_GAAS` 与 `ingot_advanced_alloy` —— 等于要把 HBM 材料系统一起搬 |

> `GUIScreenSatInterface` 这条值得单说：**“Space 有、我们没移植” ≠ “我们没有”**。
> 本项目自己的卫星面板在 `com/hbm/hashup/satellite/`，`GuiSatInterface` 也在
> `com/hbm/hashup/client/`。这次差点做出第二套。

### 反物质核弹

| 文件 | 作用 |
|---|---|
| `blocks/bomb/NukeAntimatter` | 方块（`BlockMachineBase` + `IBomb`，红石引爆） |
| `tileentity/bomb/TileEntityAntimatter` | 18000 tick 倒计时、4 个组件槽、GUI 提供者 |
| `inventory/container/ContainerNukeAntimatter` | 容器 |
| `inventory/gui/GUINukeAntimatter` | 界面（`gui/weapon/BlombSchematic.png`） |
| `render/tileentity/RenderAntimatter` | 模型 `models/bombs/blomb.obj` + `blomb_tex.png` |
| `entity/logic/SpaceEntityBalefire` | **整类复制**（Space 加了 `antimatter` 分支） |
| `explosion/SpaceExplosionBalefire` | **整类复制**（6 参构造 + 反物质对冰/雪的额外处理） |
| `blocks/generic/BlockPlasma` | 本体已移除的 `@Deprecated` 方块，爆炸逻辑要拿它做比较 |

注册：`SpaceBlocks.nuke_antimatter` + TE（`hbmhashup.tileentity_nuke_antimatter`）+
`SpaceBlocks.plasma` + `SpaceClientContent` 绑 TESR + `SpaceItems.ingot_hafnium`（装配件）。

三处适配（都写进代码注释）：

1. `EntityNukeTorex.startFacAnti(...)` 是 Space 版核爆云的静态工厂，本分支只有实例方法
   （`setScale`/`setType` 都有）→ 就地展开 5 行。
2. `ModBlocks.plasma` 本分支没有 → 移植 `BlockPlasma` 并注册成 `hbmhashup:plasma`。
3. 上游配方挂在 `AssemblyMachineRecipes`（本体的装配机），本项目加不进去 →
   **反物质弹暂时只能创造模式获取**，和 `sat_war` 一样。

### 结果

- 主源码树 space 代码 **421 → 429 个文件**，jar 里 **722 个 space 条目**。
- `./gradlew build` 通过；`runServer` → `Done (2.544s)!`（无重复注册、无 TE 缺失）。
- 语言新增 3 条：`tile.nuke_antimatter.name`、`container.nukeAntimatter`、`item.ingot_hafnium.name`
  （`tile.plasma.name` / `item.sat_interface.name` 本体 lang 已有，按约定不覆盖）。
- 客户端资源扫描 ① ② ④ ⑤ 仍全 0。

## 6.17 P5 第一批：生物（2026-11-26）

`entity.mob` 那一批一次清完：**35 个文件**（12 生物 + 6 AI + 8 模型 + 8 渲染 + 1 工具类）。

### 清单

| 类别 | 内容 |
|---|---|
| 生物 11 | `EntityMoonCow`、`EntityScutterfish`、`EntityScrapFish`、`EntitySifterEel`、`EntityDepthSquid`、`EntityScuttlecrab`、`EntityCreeperFlesh`、`EntityTankbot`、`EntityWarBehemoth`、`EntityBFAngel`、`EntitySiegeUFO`（之前已移、这次才注册） |
| 接口 | `IEntityEnumMulti`（多形态生物的枚举接口） |
| AI 6 | `EntityAIBehemothGun`、`EntityAITankshell`、`EntityAIStepTowardsTarget`、`EntityAISwimAway`、`EntityAISwimmingVTwo`、`EntityMoonWalkHelper` |
| 模型 8 | `ModelMoonCow`、`ModelScutter`、`ModelScuttlecrab`、`ModelScrapFish`、`ModelSifterEel`、`ModelDepthSquid`、`ModelEel`、`ModelPylon` |
| 渲染 8 | `RenderMoonCow`、`RenderScutter`、`RenderTankbot`、`RenderBehemoth`、`RenderBFA`、`RenderSiegeUFO`、`RenderEntityMulti`、`RenderSifterEel` |

### 三个必须解决的结构问题

**1. 实体注册没有地方可加。**
上游把所有实体塞进 `EntityMappings` → `ModEntityList.registerEntity(id++)` 一张自增表，
而本体的 `ModEntityList` 是本体类，改不了。新增手写 `SpaceEntities`：

- id 从 **700** 起（本体是 0 起的连续表，700 之外不会撞）；
- 注册名沿用上游（`entity_moon_cow` / `entity_tankbot` / `entity_ntm_bfa` …）；
- 没有刷怪蛋 —— 1.7.10 的蛋色表在 `ModEntityList` 里，不对外开放，只能用 `/summon`。

**2. MC 私有字段访问（新增 AccessTransformer）。**
`EntityMoonWalkHelper` 要读 `EntityMoveHelper` 的 `entity/posX/posY/posZ/speed/update`
并调 `limitAngle`，`RenderBehemoth` 要读写 `EntityLivingBase.newRotationYaw` —— 这些在
本分支都是 **private/protected**。上游 HBM 自己带 `META-INF/HBM_at.cfg` 打开它们
（`public net.minecraft.entity.ai.EntityMoveHelper *` 等），本项目照做：

- 新增 `src/main/resources/META-INF/hbmhashup_at.cfg`；
- `gradle.properties` 的 `accessTransformersFile` 追加该文件；
- `build.gradle.kts` 两个 jar 任务的清单里写 `FMLAT = hbmhashup_at.cfg`
  （**运行期也需要**，否则直接 `IllegalAccessError`，不只是编译期的事）。

> 代价：AT 变更会触发 MC 重新 patch，第一次全量约 6 分钟。

**3. 刷怪项此前只是占位注释。**
P1 移植群系时，生物类还没搬，`creatures.add(...)` 被换成了 `// 生物生成项随 P5 移植`。
这次按上游逐条还原（含 `MobConfig.enableMunCows` 开关，映射到 `SpaceWorldOptions`）：

| 位置 | 刷怪项 |
|---|---|
| `BiomeGenMoon` | 月球牛 10 / 4-4（受 `enableMunCows` 控制） |
| `BiomeGenBaseLaythe` | 甲壳鱼 10 / 4-4、滤食鳗 10 / 1-3 |
| `BiomeGenLaytheCoast` | 甲壳蟹 4 / 1-3 |
| `BiomeGenLaytheOcean` | 废铁鱼 2 / 1-4、滤食鳗 1 / 1-4、深海鱿鱼 1 / 1-4 |
| `ChunkProviderLaythe` | 血肉苦力怕 10 / 4-4（只刷在 `tumor` 方块上） |
| `BiomeGenThatmo` | 坦克机器人 6 / 1-1、战争巨兽 2 / 1-1、月球牛 10 / 1-1 |

### 资源与本地化

- **贴图 35 张**：多形态生物由 `RenderEntityMulti` 按「枚举类名小写_枚举值小写」拼路径
  （`depthsquid_aqua.png`、`scrapfish_horror.png`…），静态扫描抓不到，写进
  `space_assets.DYNAMIC_ASSETS` 的 glob 表。
- **音效 3 条**：`entity.beep`、`entity.bfashoot`、`entity.bfatalk`（Space 独有，本体没有）→ 走
  `gen_space_sounds.py`，`sounds.json` 21 → 23 条。
- **物品 2 个**：`core_angel`（BFA 掉落，16M RF 的 `ItemBattery`）、`scuttertail`（甲壳鱼尾）。
  ⚠️ `core_angel.png` 上游就没有，掉落时会显示紫黑格（与上游一致）。
- **语言 11 条**：键是 `entity.hbmhashup.<注册名>.name`（FML 会给模组实体加 `<modid>.` 前缀，
  所以上游的 `entity.hbm.*` 不能直接用）。`gen_space_lang.py` 新增 `MOB_KEYS` 表处理。

### 一个值得记的编译陷阱

把 `com.hbm.util.RenderUtil` 加进 `FILE_MAP` 时只改了全限定名、漏了 `CLASS_RENAMES` 的简单名，
于是文件叫 `SpaceRenderUtil.java`、类还叫 `RenderUtil` → javac 报「公共类应在同名文件」。
看似只错一个类，实际把 **lombok 的注解处理整轮关掉**，于是 vendored 的 `makamys.neodymium`
里几十处 `val stride = ...` 全报「int 无法转换为 val」—— 看上去像构建系统坏了。
教训：**首错之后的大面积诡异报错，先修第一个**。

### 结果

- 主源码树 space 代码 **429 → 465 个文件**；`./gradlew build` 通过。
- `runServer` → `Done (2.459s)!`（11 个实体 + TE 全部注册成功，无 id 冲突）。
- `runClient` **本次未能验证**，卡在一个与本次改动无关的老问题：
  FPLib 往 `run/client/falsepattern/` 塞的 `org.joml-joml-1.10.8.jar` 里有
  `module-info.class`，FML 1.7.10 扫 jar 时会抛
  `LoaderException: Failed to read module-info.class`。该 jar 是 FPLib 每次启动重新投放的
  （删掉也会回来），与本批次代码无关。绕法两种：把它从 dev 运行时依赖里排除，
  或换成不含 module-info 的 joml 1.10.5。

## 6.18 P3 渲染补全：TESR 10 + 方块渲染 3（2026-11-26）

§7 里挂着的「render.tileentity 10 个」，搬完之后发现**渲染器不是最缺的**——
真正让机器看不见的是它们对应的**方块根本没注册**。

### 搬了 18 个类

| 类别 | 内容 |
|---|---|
| TESR 10 | `RenderCombatPod`、`RenderDishControl`、`RenderDriveProcessor`、`RenderLaunchPadRocket`、`RenderOrbitalComputer`、`RenderOrbitalStation`、`RenderStardar`、`RenderVol2`、`RenderTurretBrandon`、`RenderOrrery` |
| 方块渲染 3 | `RenderAlgaeFilm`、`RenderCoral`、`RenderRubberCactus`（`ISimpleBlockRenderingHandler`） |
| 支撑类 5 | `TileEntityTurretBrandon`、`TurretBrandon`（方块）、`BlockOrrery`（含内嵌 TE）、`OrreryPronter` |

### 发现的真问题：7 个机器只有 TE，没有方块

`SpaceMachineBlocks` 里这些机器的 `registerTileEntity` 都在，但**方块实例从未创建**，
所以机器在游戏里根本刷不出来，渲染器再全也没用：

| 方块 | 上游名 | 备注 |
|---|---|---|
| `BlockAirPump` | `air_vent` | 类名和注册名不一致，容易漏 |
| `MachineTurbine` | `machine_turbine` | |
| `MachineGasDock` | `gas_dock` | |
| `MachinePlasmaHeater` | `plasma_heater` | |
| `BlockAlgaeFilm` | `algae_film` | 还顺带缺 handler |
| `BlockAtmosphereEditor` | `atmosphere_editor` | |
| `MachineDriveProcessor` | `machine_drive_processor` | 连 GUI/容器都早就移好了 |

按上游参数逐条补齐（硬度/抗性/创造标签/贴图）。审计脚本：对 `space/blocks/**` 里每个类
检查 `content/*.java` 里有没有 `new <类>(`，能一次性揪出这类漏网。

### 三处适配

1. **`RenderVol2`** 绑的不是独立 TE，而是 `BlockVolcanoV2` 的**内部类**
   `BlockVolcanoV2.TileEntityLightningVolcano`（火山闪电特效），直接按内部类绑定。
2. **`TileEntityTurretBrandon`** 少实现 `getBaseDamage()`：本分支的 `TileEntityTurretBaseNT`
   把它声明成抽象方法，Space 版没有。Brandon 是纯展示炮塔（不开火、`getAmmoList()` 返回 null），
   返回 `0.0F` 并注明原因。
3. **`RenderOrrery`** 引用 `ModBlocks.orrery` —— 该方块之前也没注册，一并补到 `SpaceBlocks`
   （`BlockOrrery` 自带内嵌 `TileEntityOrrery`）。

### 3 个方块渲染

藻膜 / 珊瑚 / 橡胶仙人掌这三个方块本来就写着
`public static int renderID = RenderingRegistry.getNextAvailableRenderId()`，
但**没有注册 handler** —— 也就是说它们一直处于"没有模型"的状态。这次把三个
`ISimpleBlockRenderingHandler` 注册上（`RenderingRegistry.registerBlockHandler(renderID, handler)`）。

### 资源

- 补拷 2 张方块贴图：`algae_film.png`、`atmosphere_editor.png`（Space 独有）。
- 其余模型/贴图早就在 `SpaceResources` 里，资源扫描 ① ② ⑤ 全 0。
- 遗留 1 条 + 7 条死常量：`machine_turbine` 贴图**上游也没有**（本体只有 `_base`/`_top`），
  保留上游写法，实际显示紫黑格；`assembler_*_new` / `chemplant_*_new` 7 个仍是无人引用的死常量。

### 结果

- space 代码 **465 → 482 个文件**；`./gradlew build` 通过；资源扫描 ①②⑤ 为 0。
- `runClient` 仍被 §6.17 记录的 joml/FPLib 问题挡住，**渲染未做客户端实机验证**。

## 6.19 解锁客户端验证：joml 死结 + 28 张缺失贴图（2026-11-26）

### 先把客户端跑起来

`runClient` 之前一直卡在：

```
LoaderException: There was a problem reading the entry module-info.class
in the jar .../falsepattern/org.joml-joml-1.10.8.jar
```

追到根：**GTNHLib 0.11.48** 的 `META-INF/gtnhlib_deps.json` 要求 `org.joml:joml:1.10.8`，
而 1.10.8 的 jar 根目录带 `module-info.class`（Java 9+ 模块描述符），FML 1.7.10 扫 jar 时会去读它。

单纯删 `module-info.class` 没用 —— FPLib 的 DepLoader 每次启动按 **sha512** 校验，
不一致就从网上下回原版（实测：删掉 30 秒后文件恢复原大小）。

解法（新工具 `tools/sanitize_fplib_libs.py` + `build.gradle.kts` 里的
`sanitizeFplibLibs` 任务，挂钩在 `runClient` 之前）：

1. 对 `run/client/falsepattern/*.jar` 去掉根目录 `module-info.class`；
2. 按**剥离后**的内容重写 `.sha512`（DepLoader 只比对本地文件与校验文件）；
3. 关闭 FPLib 运行时下载（`config/falsepatternlib-early.json`），否则它会尝试重下；
4. jar 缺失时从 Gradle 缓存补一份，`run/` 被清掉也能自愈。

> 关掉下载的代价：以后 FPLib 要拉新依赖时会报"not present on disk"，需要临时把
> `enableLibraryDownloads` 打开跑一次，或者升级 GTNHLib。

### 新增的验证手段：FML 的 TEXTURE ERRORS

客户端一进去，FML 会把**运行时真实缺失**的贴图按域列出来 —— 这比静态扫描权威得多：

```
[TEXTURE ERRORS] domain hbm is missing 28 textures
  textures/blocks/moon_rock.png ...
  textures/items/core_angel.png
```

（注意：只统计 `registerIcon` / atlas 里的贴图，模型绑定的 `bindTexture` 不在此列。）

### 28 张：四类根因 + 修法

| 类别 | 张数 | 根因 | 修法 |
|---|---|---|---|
| 星球石料 | 7 | `"hbm:textures/blocks/xxx.png"` 是**字符串**形式传给 `CelestialBody`，没有经过 `new ResourceLocation`，而扫描器只认后者 | `space_assets.py` 新增 `RE_STR_PATH` 规则：字符串路径同样按"Space 独有则改域并拷贝"处理，一次改完 20+ 处 |
| 木头 | 6 | 贴图早就拷到 hbmhashup 了，但 `BlockLogNT("hbm:pvc_log_side", ...)` 的域没改 | 三处改成 `hbmhashup:` |
| 植物变体 | 8 | `rubber_tall.cact` 这些由 `BlockEnumMulti.getTextureMultiName()` = `getTextureName() + "." + 枚举名` 拼出来；方块没显式设贴图名 → 落到默认的 `hbm:` 域 | 三个方块补 `setBlockTextureName("hbmhashup:...")`，贴图按 `name.枚举名.png` glob 拷 |
| 流体 | 6 | 本体 `GenericFluidBlock` 把图标名**硬编码**成 `"hbm:" + stillName`，而且 icon 是 **static** 字段（多实例互相覆盖） | 新增 `SpaceGenericFluidBlock`（实例字段 + hbmhashup 域），三处流体块改用它 |

剩 1 张 `textures/items/core_angel.png`：**上游也没有**这张图（BFA 掉落物），
与上游一致保留紫黑格。

### 结果

- `runClient` 首次完整启动：`Forge Mod Loader has successfully loaded 17 mods`，
  OpenAL 初始化、贴图集 1024×1024 生成，**无 `com.hbm.hashup` 栈帧、无崩溃**。
- 缺失贴图 **28 → 1**（且那 1 张上游同样没有）。
- 本次没能验证的部分：进世界后的方块/机器实际渲染（需要人工开新世界跑到月球），
  但所有 TESR / 实体渲染器 / 方块 handler 都在客户端初始化阶段注册成功（注册出错会直接崩）。

## 7. 当前状态

- [x] 解包 + 反混淆 + 反编译完成（`OriginalMod/Space/{extracted,decompiled}`）
- [x] 与主分支的双向差异清单（本文档 §0）
- [x] 移植工具（精确类映射 + 自动 import + 适配补丁）
- [x] P0-a 数学/噪声/配置：11 个文件，`compileJava` 通过
      （`SpaceMath`、`Complex`、`AstronomyUtil`、5 个噪声采样器、`SpaceConfig`、`BiomeCollisionException`、`FT_Rocket`）
- [x] 运载/轨道/天体闭包 68 个文件已搬通（`tools/space_port_p1.txt`），卡在 §6 的 API 差异
- [x] 编译期桩：OC + NEI（`libs/stubs/*.jar`，compileOnly）
- [x] 兼容层：`SpaceFluids`（60 个流体）/`SpaceItems`/`SpaceBlocks` + 成员级映射（519 条）
- [x] 移植工作区 `src/spacePort` + `tools/compile_spaceport.sh`（不参与 build）
- [x] 火箭渲染类（`RenderRocketCustom`/`RenderCombatDropPod`/`part/*`，4 个新类）
- [x] `SpaceResources`（171 常量 + 152 个资源文件）、`SpaceMissileParts`（79 个部件）
- [x] 流体 API 兼容层（`trySubscribe`/`tryProvide` default 方法）+ 发射台方块
- [x] 着色器子系统（`SpaceShader` + 9 个资源）、卫星系统（`SpaceSatelliteSavedData` + 10 个子类 + 2 个物品）
- [x] 运载/轨道/天体闭包 **122 文件 / 0 错误**（`./tools/compile_spaceport.sh` 全绿）
- [x] 合并进 `src/main/java` + 接上配置与内容注册（`build` 通过，产物含 278 个资源）
- [x] **月球维度**（地形/世界生成/方块/结构/维度注册，146 文件，`build` 通过）
- [x] **11 个星球维度全部完成**（273 文件，`PlanetGen` 注册，`build` 通过）
- [x] **P3 第一批：大气工程机器**（6 台机器 + 扫描仪，TE/渲染注册，291 文件）
- [x] **P3 第二批：推进器 5 台 + 戴森球 5 台**（方块/TE/渲染/TE 注册，321 文件）
- [x] **P3 第三批：工业批 15 台 + ITER**（方块/TE/TESR/配方，388 文件）
- [x] **P3 收官：轨道设施 / 传送器 / 战争控制台 / FENSU / 模板箱（421 文件）**
- [x] **P3 尾巴收口**：5 个屏幕类全部有结论 —— 反物质核弹四件套已移植；
      计算器/电传与本体重合；卫星面板本项目已有；模板夹被材料系统阻塞（§6.16）
- [ ] 反物质弹的装配配方（上游挂在本体装配机里，本项目无法追加；目前只能创造模式获取）
- [x] **首次进游戏验证**：`runServer` 通过（`Done (2.228s)`，崩溃 4 处已修）
- [x] 客户端 preInit 通过（渲染绑定 + 着色器 + 资源域修正）
- [x] 本地化：11 个语言文件补齐 227 条/语言（方块/物品/GUI 标题/流体）
- [x] **客户端资源二次普查**：4 类引用写法 + 动态前缀 + 音效 + 文件健康，
      补 121 张贴图 / 22 个 ogg / 7 个 mcmeta / 21 条音效键；扫描 ① ② ④ ⑤ 全 0（§6.15）
- [x] **客户端启动验证**（2026-11-26）：解决 joml/module-info 死结后，`runClient` 完整启动，
      17 个模组加载完成，FML 缺失贴图 28 → 1（§6.19）
- [ ] 客户端实机验证（开新世界 → 前往月球、放置机器、结构落地、GUI 打开、生物渲染）
- [ ] 太空熔炉（`BlockFurnaceSpace`）与 `BlockGenericPWR`：**不移植** ——
      前者上游没配方/没创造标签（只在本体的方块放置事件里出现），后者只给 PWR 加 tooltip 而本体 PWR 已可用
- [x] 星球世界生成（`WorldGeneratorCelestial` / `ChunkProviderCelestial` / `BiomeDecoratorCelestial` / `PlanetGen`，§6.6/6.7）
- [x] 机器 / 大气 / 维度 / 结构：P3 全批完成（§6.8–6.11）
- [x] **P5 生物（第一批）**：11 种生物 + `IEntityEnumMulti` + 6 个 AI + 8 模型 + 8 渲染，
      新增 `SpaceEntities` 注册表与 `hbmhashup_at.cfg`(AT)，6 处群系刷怪项还原（§6.17）
- [ ] **P5 武器线**：`entity.grenade` 43 个手雷、`entity.projectile` 5 个、`render.entity.projectile` 2 个
- [ ] **P6 配方界面**：`handler.nei` 11 个处理器、`inventory.gui` 剩余 3 个（结论见 §6.16）
- [x] **P3 渲染补全**：TESR 10 + 方块渲染 3 + 支撑类 5，顺带补齐 7 个「只有 TE 没有方块」的机器（§6.18）
- [ ] 其余零散：`api.ntl` 存储组件 4、`blocks.generic` 5、粒子 10、`items.armor` 4 等
      （合计 **139 个类未移植**，2026-11-26 重算）

