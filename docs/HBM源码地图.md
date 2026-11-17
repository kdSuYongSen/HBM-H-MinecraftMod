# HBM-HashUP 源码地图

> 2026-11-17 更新：本工程已改为**扩展式（方案 A）**，HBM 源码不再参与编译，
> 已移到 `reference/hbm-src/`（资源在 `reference/hbm-assets/`），仅作写 Mixin 时的对照。
> 本文件仍然有效，作为阅读 HBM 代码的导航图，只是文中 `src/main/java/...` 的路径请替换为 `reference/hbm-src/...`。

上游：Hbm's Nuclear Tech 1.0.27_X5863（MC 1.7.10 / Forge 10.13.4.1614）
本工程：GTNH ExampleMod 1.7.10 骨架 + 上游源码整体搬入，包名保持 `com.hbm` 不变。

## 1. 规模

| 项 | 数量 |
|---|---|
| Java 文件 | 3476 |
| 源码行数 | 约 58 万 |
| 资源文件（`assets/hbm`） | 7653（6009 png / 523 ogg / 519 obj / 271 json / 83 nbt / 11 lang） |

## 2. 入口与启动流程

唯一 `@Mod` 类：`com.hbm.main.MainRegistry`

```java
@Mod(modid = RefStrings.MODID, name = RefStrings.NAME, version = RefStrings.VERSION)
@Instance(RefStrings.MODID)
```

身份常量集中在 `com.hbm.lib.RefStrings`，版本号取自构建期生成的 `com.hbm.lib.Tags.VERSION`（gradle tag 决定）。

`MainRegistry.preInit` 的注册顺序（新内容要挂进这条链）：

```
Identity.init → loadConfig → HbmPotion.init → Mats.customMatsInit → Fluids.init
→ MaterialShapes.customShapesInit → proxy.registerPreRenderInfo
→ ModBlocks.mainRegistry → ModItems.mainRegistry → proxy.registerRenderInfo
→ HbmWorld.mainRegistry → FuelHandler → BulletConfigSyncingUtil.loadConfigsForSync
→ CellularDungeonFactory.init → XSatelliteRegistry.register → HTTPHandler.loadStats
→ CraftingManager.mainRegistry
```

客户端/服务端代理：`com.hbm.main.ClientProxy` / `com.hbm.main.ServerProxy`（`ServerProxy` 为公共基类）。

## 3. 包结构地图

| 包 | 文件数 | 职责 | 先看这几个类 |
|---|---|---|---|
| `blocks` | 628 | 方块 | `BlockBase`、`BlockDummyable`（多方块）、`BlockContainerBase`、`ModBlocks` |
| `render` | 600 | 渲染、OBJ 模型、HUD | `render/util/*Pronter`、`render/tileentity/Render*` |
| `inventory` | 505 | GUI、容器、配方数据 | `inventory/gui/GuiInfoContainer`、`inventory/container/ContainerNT` |
| `items` | 451 | 物品与武器（`weapon/sedna` 为枪械系统） | `ModItems`、`items/weapon/sedna/factory/GunFactory` |
| `tileentity` | 398 | 机器逻辑 | `TileEntityMachineBase`、`TileEntityLoadedBase`、`TileMappings` |
| `entity` | 185 | 实体、投射物、怪物 AI | `entity/logic/*`、`entity/mob/*` |
| `handler` | 135 | 事件、配方处理、NEI 集成（`handler/nei`） | `ModEventHandler`、`handler/nei/*` |
| `world` | 86 | 世界生成、地牢、生物群系 | `NTMWorldGenerator`、`world/dungeon/*` |
| `particle` | 55 | 粒子系统 | `ParticleMuke*`、`helper/ExplosionCreator` |
| `util` | 55 | 工具类 | `ContaminationUtil`（辐射）、`InventoryUtil` |
| `explosion` | 47 | 核爆算法 | `ExplosionNuke*`、`vanillant/*` |
| `wiaj` | 33 | World-In-A-Jar 演示场景（手册动画） | `WorldInAJar`、`cannery/*` |
| `packet` | 29 | 网络包 | `packet/toclient|toserver/*` |
| `hazard` | 22 | 危险/辐射方块 | — |
| `config` | 19 | 配置（含 JSON 驱动的机器配置） | `MachineConfig`、`MachineDynConfig`、`CustomMachineConfigJSON` |
| `module` | 17 | 模块化系统（`.hbm` 蓝图） | `module/machine/ModuleMachineBase` |
| `uninos` | 16 | 内部操作系统/网络 | — |
| `api`（根包 `api.hbm`） | 59 | 对外 API | `api/hbm/energymk2`、`api/hbm/fluidmk2` |

`cofh/api`（12 个文件）是内联的 CoFH 能量 API；`invtweaks/api` 只内联了一个注解。

## 4. 加内容时改哪里

| 要做的事 | 动这些地方 |
|---|---|
| 新方块 | `ModBlocks.mainRegistry()` 注册 + `assets/hbm/textures/blocks/` + `lang/en_US.lang` |
| 新物品 | `ModItems.mainRegistry()` + `assets/hbm/textures/items/` + lang |
| 新机器 | `blocks/machine/BlockXxx` + `tileentity/machine/TileEntityXxx` + 在 `TileMappings.put()` 注册 TE + GUI/Container + `config/MachineConfig` |
| 新配方 | `crafting/*Recipes`（工作台/熔炉）或 `inventory/recipes/*`（机器） |
| 新多方块 | 继承 `BlockDummyable`，核心 TE 继承 `TileEntityMachineBase` |
| 新语言 | `assets/hbm/lang/<locale>.lang` |

## 5. 依赖与特殊配置

| 项 | 说明 |
|---|---|
| Access Transformer | `src/main/resources/META-INF/hbm_at.cfg`（59 行），`gradle.properties` 中 `accessTransformersFile = hbm_at.cfg` |
| OpenComputers | `compileOnly`，73 个文件引用 `li.cil.oc`，运行时通过 `Loader.isModLoaded("OpenComputers")` 判断 |
| Applied Energistics 2 | `compileOnly`，6 个文件引用 `appeng` |
| CoFH API | 已内联在源码 `cofh/api` |
| Inventory Tweaks | 已内联注解 `invtweaks/api/container/ChestContainer` |

## 6. 移植期间做过的改动

1. `RefStrings` / `MainRegistry` 的 modid、名字、版本改接 GTNH 的 `Tags`。
2. 反编译残留修复：NEI 子类 `super(X.this)` → `super()`（19 处，内部类隐式外部实例）；类型擦除补强转（34 处）。
3. 7 个类在批量反编译时被降级成字节码注释，已单独重新反编译：`CraftingManager`、`DesertAtom001/003`、`Ruin002`、`LibraryDungeon`、`AncientTomb`、`SiloComponent`。
4. `dependencies.gradle` 排除 `GTNHExtLib`（GTNH 构建脚本自动注入，本机 Windows Defender 误报拦截，源码未引用）。
5. 匿名类引用循环变量处改用 `final int step = i`（`wiaj/cannery/*`）。
