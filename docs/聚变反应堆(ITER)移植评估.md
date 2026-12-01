# 聚变反应堆（ITER 型）移植评估

> 参考页面：<https://www.mcmod.cn/item/350111.html>
> 评估时间：2026-11-26　　基线：`BUILD SUCCESSFUL`（hbmhashup @ HBM-NTM 1.0.27_X5863）

## 一、结论先说

**这个页面对应的不是我们之前移植的那台机器。**

| | 页面 350111 | 我们已移植的 | 当前依赖里存在的 |
| --- | --- | --- | --- |
| 版本区间 | X3633 ~ **X5523（已移除）** | pre-X3633（更早，页面里叫"旧聚变反应堆"） | X5523 之后的新版 |
| 形态 | 单体多方块 `MachineITER` + 等离子加热器 | 17×5×17 单体多方块 | 模块化：torus / klystron / boiler / breeder / collector / MHDT / coupler |
| 现状 | 代码与资源都已从基础模组删除 | 已移植（`legacy/fusion`，2295 行） | 基础模组自带，正常可用 |

所以"完整移植 350111"= **把一台已被上游删掉的机器重新实现一遍**，而不是补完现有的东西。

## 二、当前项目结构（与本任务相关的部分）

```
build.gradle.kts        GTNH 约定插件 + RFG 2.0.5；Mixin 配置在配置阶段声明式追加
gradle.properties       modId=hbmhashup, modGroup=com.hbm.hashup, 产物名可配
src/main/java/com/hbm/hashup/
├─ legacy/fusion/       ← 我们移植的旧聚变堆（15 个类，2295 行）
│   ├─ FusionStructure / FusionBuilder / FusionContent
│   ├─ BlockLegacyFusion{Core,Part,Hatch,Plasma}
│   ├─ TileEntityLegacyFusion / Container / Gui
│   ├─ ItemFusionProjector / ItemLegacyEnergyCore / FusionRenderIds
│   └─ client/RenderLegacyFusion{Plasma,Hologram}
├─ legacy/              历史机器注册表（66 台）
├─ mixin/               注入（fusion / reactor / ror / client）
├─ satellite/ ror/ ...  其它已移植内容
src/main/resources/assets/hbmhashup/{lang(11),textures,models}
docs/                   各功能的实现与实测记录
```

依赖侧（`OriginalMod/decompiled` = 基础模组 1.0.27_X5863 反编译源码）：

- 仍有：`ItemFusionShield`（4 种覆层，含 maxTemp/maxDamage）、`BreederRecipes`、`ExplosionNT/ExplosionLarge`、`AuxParticlePacketNT`、`AudioWrapper`、`Fluids.PLASMA_{DT,HD,HT,DH3,XM,BF}`、`FluidTank`、`IEnergyReceiverMK2`、`IFluidStandard{Receiver,Sender}MK2`；
- **已删除**：`TileEntityITER` / `MachineITER` / `TileEntityITERStruct` / `BlockITERStruct` / `GUIITER` / `ContainerITER` / `MachinePlasmaHeater` 全套，以及 **`FusionRecipes` 里的旧数据表**（`getSteamProduction` / `getBreedingLevel` / `getByproduct` / `getByproductDelay`）。现在的 `FusionRecipes`(210 行) 是 JSON 驱动的等离子锻造配方，与 ITER 无关。

## 三、页面机制 ↔ 现有实现的落点

| 页面机制 | X5863 里还有吗 | 说明 |
| --- | --- | --- |
| 等离子（DT/HD/HT/DH3/XM/BF）作为流体 | ✅ `Fluids.PLASMA_*` | 流体与温度字段都在 |
| 等离子 → 超浓密蒸汽（速率随等离子种类） | ⚠️ 数据没了 | `TileEntityFusionBoiler` 实现了"等离子→超浓密蒸汽"，但用的是能源网络而不是固定速率表 |
| 水 → 蒸汽的倍率（600/400/500/1000/1200/3200 mB/t） | ❌ | 旧表随 `FusionRecipes` 一起删除，需按页面重建 |
| 4 种覆层 + 温度上限 + 超温爆炸 | ⚠️ 物品在，判定不在 | `fusion_shield_*` 物品仍在，`maxTemp/maxDamage` 字段也在；消耗/爆炸逻辑要重写 |
| 增殖槽 + 中子通量（1000/2000/3000/4000） | ⚠️ 配方在，等级表没了 | `BreederRecipes` 在，`getBreedingLevel(plasma)` 没了 |
| 副产物（电离粒子/叶绿粉/热核灰烬）+ 延迟 | ⚠️ 物品在，映射没了 | 三种物品都在；等离子→副产物→延迟需要重建 |
| 等离子加热器（350112） | ❌ | 整套需要移植 |
| 多方块 15×15×5 壳体自动生成 | ❌ | `TileEntityITERStruct.layout`（3 层掩码，镜像成 5 层）需一起搬 |
| GUI（水/等离子/超浓密蒸汽三罐 + 覆层/增殖/电池槽 + 开关） | ❌ | 需移植 `GUIITER` + `ContainerITER` + 贴图 |

## 四、移植清单（按 X5491 源码清点）

从 GitHub 取到 X5491（移除前的最后一版）源码，实际规模：

| 文件 | 行数 | 备注 |
| --- | --- | --- |
| `TileEntityITER` | 705 | 核心逻辑：功率、等离子→蒸汽、覆层磨损、爆炸、增殖、副产物、ROR/OC/EC |
| `MachineITER` | 265 | 多方块方块：放置时校验空间、自动铺壳体、拆解掉落 |
| `TileEntityITERStruct` | 187 | 15×15×5 结构掩码 + 朝向处理 |
| `BlockITERStruct` | 25 | 壳体方块 |
| `GUIITER` / `ContainerITER` | ~250 | 三罐界面 + 5 槽位 |
| `MachinePlasmaHeater` | 151 | 等离子加热器方块 |
| `TileEntityMachinePlasmaHeater` | 267 | 两种输入流体 → 等离子，耗电 |
| `BlockPlasmaStruct` / `TileEntityPlasmaStruct` | 145 | 加热器壳体 |
| `GUIPlasmaHeater` / `ContainerPlasmaHeater` | ~230 | 加热器界面 |
| 数据表（蒸汽/通量/副产物/延迟/等离子配方） | ~120 | **需按页面重建** |
| 注册/配方/语言/贴图 | ~200 | 4 张方块贴图 + 2 张 GUI + 11 语言 |

合计 **约 2300 行 Java + 资源**，其中约 1200 行可以按原样搬运（改包名/注册名/流体 API），其余需要对 X5863 适配或重建。

## 五、关键适配点（真正会卡住的地方）

1. **流体管网 API 换代**：旧代码用 `api.hbm.fluid.IFluidStandardTransceiver` + `trySubscribe(tank, world, x,y,z,dir)`；X5863 只剩 `api.hbm.fluidmk2.*`（`IFluidStandardTransceiverMK2` + `getReceivingTanks/getSendingTanks/getAllTanks`）。我们移植旧聚变堆时已经踩过一遍（改用 MK2），这次同样处理。
2. **`FusionRecipes` 数据表要重建**：蒸汽速率、增殖等级、副产物与延迟都没有了。页面给了完整数值，可以按页面写一张静态表（我倾向单独放 `IterPlasmaData`，不碰基础模组的 `FusionRecipes`）。
3. **`BlockDummyable` 两版差异**：X5491 的 `MachineITER` 依赖 `getOffset()`、`safeRem`、`fillSpace`、`makeExtra`、`findCore`。X5863 的 `BlockDummyable` 仍在被新聚变机器使用，但字段/签名有变动，直接继承需要逐个核对；风险最低的做法是**不继承**，用普通 `Block` + 自己的壳体铺设与拆解逻辑（我们给旧聚变堆写的 `FusionBuilder` 已有类似能力）。
4. **多方块体量**：15×15×5 的壳体约 700 格，放置时一次性 `setBlock`，需要限流或分批，否则会有一次明显卡顿。
5. **覆层消耗语义**：旧版每 tick 对覆层加 1 点磨损、超过 `maxDamage` 就强制停机；`maxDamage` 在 X5863 是 `long`，注意别写成 `int` 比较。
6. **爆炸**：超温或通电但供电不足会炸，野火等离子还会触发 `ExAttrib.BALEFIRE` 的小型核爆。`ExplosionNT/ExplosionLarge` 仍在，可直接用，但要确认不要误伤区块加载。

## 六、建议的分阶段计划

| 阶段 | 内容 | 验收 |
| --- | --- | --- |
| S1 | `IterPlasmaData` 数据表 + `TileEntityITER` 核心逻辑（三罐、功率、覆层磨损、增殖、副产物）+ 单元自检 | 专用服务器自检：各等离子速率/通量/副产物延迟与页面一致 |
| S2 | 多方块方块（15×15×5 自动铺壳/拆解）+ 结构校验 | 放置即成、拆任一壳体整体掉落 |
| S3 | GUI + 容器 + 开关/进度 | 能插覆层/增殖物、开关机、看三罐 |
| S4 | 等离子加热器全套（350112）+ 配方 | 两种气体灌入 → 对应等离子，可驱动 S1 |
| S5 | 贴图/语言/配方/文档 | 11 语言、可合成、无溢出 |

S1 完成即可验证数值正确性；**S4 之前，ITER 只能靠管道灌等离子**（基础模组里等离子来自另一套新聚变链路），所以"能玩"至少要 S1+S2+S3+S4。

## 七、基本验证结果（本次评估）

- 当前仓库基线：`./gradlew build --offline` → **BUILD SUCCESSFUL**（19s，全部 up-to-date，未改动任何代码）。
- 依赖可用性核查：`ItemFusionShield`、`BreederRecipes`、`ExplosionNT`、`Fluids.PLASMA_*`、`particle_digamma`、`powder_chlorophyte` 均存在（见第二节）。
- 缺口核查：`FusionRecipes`(X5863) 中 grep `steam|byproduct|breeding` 结果为空 → 确认旧数据表已删除。
- 源码可得性：X5491 的 8 个关键类均可从 GitHub 取到，行数见第四节，移植不存在"无源码"风险。

## 八、需要你确认的一件事

这台机器和现有的两套聚变实现是**并列关系**（第三套），而且它在上游是被有意替换掉的。所以开工前想确认目标，避免白做：

1. **要的就是这台 ITER**（页面 350111）——按上面 S1→S5 做，我建议 S1+S2 一轮、S3+S4 一轮；
2. 只想要"能玩的聚变堆"，不在乎是哪一代——直接用基础模组现有的模块化新聚变（torus+boiler+breeder），我补一份中文接线/配方指南即可，零移植风险；
3. 想在**我们已经移植的旧聚变堆**上继续加东西（比如把 ITER 的覆层/增殖/副产物机制搬过去）。

你选哪个，我就按哪个动手。
