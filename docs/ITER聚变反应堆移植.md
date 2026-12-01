# 旧版 ITER 聚变反应堆移植（第一阶段：本体 + 多方块）

> 参考：<https://www.mcmod.cn/item/350111.html>　　源码来源：`1.0.27_X5491`（移除前最后一版）
> 评估背景见 `docs/聚变反应堆(ITER)移植评估.md`

## 一、本次交付范围

分阶段交付，当前状态：

| 阶段 | 内容 | 状态 |
| --- | --- | --- |
| S1 | 等离子数据表 + 控制器逻辑（三罐、功率、覆层磨损、增殖、副产物） | ✅ 完成并自检 |
| S2 | 15×15×5 多方块：放置即成型、拆任意一块整体塌、退还控制器 | ✅ 完成并自检 |
| S3 | GUI（三罐 + 覆层/增殖/电池槽 + 磁体开关/进度） | ✅ 完成并自检 |
| S4 | 等离子加热器（350112，两种气体 → 等离子） | ✅ 完成并自检（含界面） |
| S5a | 模型渲染 / 循环音效 / 转子动画 / 包层贴图切换 | ✅ 完成并自检（服务端部分） |
| S5b | ROR / OpenComputers / EnergyControl / NEI 配方页 | ✅ 完成并自检（OC/EC/NEI 需装模组才可见） |

> 控制器右键开界面，开关机在界面左下角的磁体按钮上（和原版一致）。

## 二、结构（手工搭建 → 结构核心自动转换）

**这是 X5491 的原版玩法，不是"一键成型"**：

1. 玩家自己用 **旧聚变导体 / 中心 / 电机 + HBM 强化玻璃**，按 15×15×5 的环形布局把壳体搭出来（368 格）；
2. 在**最底层正中**放一个 **结构核心**（`struct_iter_core`）；
3. 核心每 20 tick 校验一次整圈壳体；通过后把自己替换成 **反应堆本体**（`iter`），
   并把内部空腔清出来；
4. 之后整台机器是一个 `BlockDummyable`：碰撞、管道/电缆连接、渲染、GUI 都是整体；
5. 拆掉本体 → 退还 100 导体 + 100 铸钢板 + 64 中心 + 4 电机 + 8 强化玻璃 + 1 结构核心。

```
坐标约定：本体核心 = (cx, cy, cz)（中心层正中，iy = 2）
  x = cx + ix - 7   (ix: 0..14)
  y = cy + iy - 2   (iy: 0..4)
  z = cz + iz - 7   (iz: 0..14)
```

布局与碰撞掩码都直接抄自 X5491 的 `TileEntityITERStruct.layout / collisionMask`
（3 个不重复层，按 `l = iy > 2 ? 4 - iy : iy` 镜像成 5 层）：

| 掩码值 | 壳体方块 | 外观 |
| --- | --- | --- |
| 1 | `legacy_fusion_conductor` | 导体环 |
| 2 | `legacy_fusion_center` | 磁约束中心 |
| 3 | `legacy_fusion_motor` | 电机 |
| 4 | `ModBlocks.reinforced_glass` | 观察窗 |

转换完成后本体方块全部不可见（`getRenderType() = -1`），整台机器由 `RenderIter` 的模型画出来，
和上游 `BlockDummyable` 的做法一致。

> **与上游的差异**：上游要求导体元数据是 1（"welded" 变体），我们移植的旧聚变导体没有这个变体，
> 校验时只比对方块本身；上游的 `struct_iter_core` 贴图随版本删掉了，这里借 `hbm:struct_icf_core`。

## 三、数值（照页面 + 旧版循环语义）

旧版 tick 里是「20 次循环，每次烧 1 mB 等离子」，所以数据表存的是**每 mB 等离子**的产率，
每 tick 实际产量 ×20：

| 等离子 | 蒸汽（每 mB → 每 tick） | 耗水（每 tick） | 中子通量 | 副产物 | 间隔 |
| --- | --- | --- | --- | --- | --- |
| 氘氚 DT | 30 → 600 mB/t | 6,000 mB/t | 1000 | 电离粒子 | 900t |
| 氢氘 HD | 20 → 400 mB/t | 4,000 mB/t | 1000 | 电离粒子 | 1200t |
| 氢氚 HT | 25 → 500 mB/t | 5,000 mB/t | 1000 | 电离粒子 | 900t |
| 氘氦3 DH3 | 50 → 1000 mB/t | 10,000 mB/t | 2000 | 电离粒子 | 600t |
| 氦氧 XM | 60 → 1200 mB/t | 12,000 mB/t | 3000 | 叶绿粉 | 1200t |
| 野火 BF | 160 → 3200 mB/t | 32,000 mB/t | 4000 | 热核灰烬* | 150t |

\* 「热核灰烬」在 X5863 里已随反应堆删除，暂用 `powder_ash`（灰烬）代替，只需改 `IterPlasmaData` 一行。

其他固定值（照原版）：

| 项目 | 数值 |
| --- | --- |
| 储能 / 待机耗电 | 10,000,000 HE / 100,000 HE/t |
| 水箱 / 蒸汽罐 / 等离子罐 | 1,280,000 / 128,000 / 16,000 mB |
| 等离子消耗 | 20 mB/t |
| 覆层磨损 | 1 点/t，超过 `maxDamage` 强制停机 |
| 增殖 | 100 tick 一轮，需求通量 ≤ 当前等离子通量 |
| 爆炸条件 | 有等离子且（温度 ≥ 覆层耐温，或开机但供电不足） |

## 四、交互

| 操作 | 效果 |
| --- | --- |
| 搭壳体 + 放结构核心 | 核心每 20 tick 校验一次，通过后自动变成反应堆本体 |
| **投影器右键结构核心** | 开/关 15×15×5 壳体的 3D 全息预览（缺失格闪红） |
| **投影器潜行 + 右键结构核心** | 一键铺壳体：查背包够不够 → 扣除材料 → 逐格放置 |
| 右键本体 | 打开控制器界面 |
| **潜行 + 手持流体识别器右键本体** | 改冷却罐的流体类型（水以外的冷却液也能用） |
| 界面左下角按钮 | 磁体开关（开/关机） |
| 潜行右键 | 不响应 |
| 拆掉本体 | 整座拆除并退还全部壳体材料 + 1 个结构核心 |
| 创造模式直接放本体 | 走快捷路径：检查空间后一次性成型 |

### 4.1 聚变堆全息投影器（复用旧聚变堆那件工具）

`hbmhashup:fusion_projector` 本来就是给旧聚变堆做全息 + 一键建造的，这里直接把目标扩展到 ITER 的结构核心上，
和旧聚变堆**完全同一套操作与提示文案**：

| 项 | 内容 |
| --- | --- |
| 全息 | `RenderIterHologram`（挂在结构核心的 TE 上）：已就位的格子青色呼吸，缺失/摆错/被占用的格子红色闪烁 |
| 一键组装 | `IterBuilder`：368 格，跳过已就位与结构核心自己那格；被其它方块占住的格子算「阻塞」不动 |
| 生存模式 | 按「每种方块差多少个」核对背包，缺就一格都不放，聊天栏列出缺什么、缺多少 |
| 创造模式 | 不查不扣，直接铺 |
| 组完之后 | 结构核心 20 tick 内自己校验 → 变成本体，聊天栏补一句「结构核心会在 1 秒内自动成型」 |

需要的材料（368 格）：导体 292 / 磁约束中心 64 / 电机 4 / 强化玻璃 8。
（掩码里那一格电机正好是结构核心所在的位置，被核心占着，所以是 4 不是 5。）

> 结构核心放下时会给一条玩法提示：要放在 15×15×5 壳体的最底层正中，以及可以用投影器一键组装。
> 这条提示只在客户端显示，服务端不占带宽。

### 4.2 冷却液（水以外的也能用）

ITER 的冷却罐在 X5491 里写死 `Fluids.WATER`，而且原版**没有任何改类型的入口**——
管网订阅用的是 `tanks[0].getTankType()`，类型改不了，等于只有水能灌进去。

这里照 HBM 三个方块的通行做法补了入口：**潜行 + 手持流体识别码块右键本体**，把冷却罐改成识别器上写的流体。

- 换类型时罐里剩的会倒掉，避免两种液体混在一个罐里；
- 改完不用重启，`updateConnections()` 每 20 tick 会用新类型重新订阅，一秒内管道就能接上；
- 消耗逻辑本来就不看类型（`tanks[0].getFill() >= prod * 10` 就扣），所以任何流体都能当冷却液跑；
- 聊天栏会给一句 `[ITER] 冷却液已改为 X`。

> 为什么不放 GUI 槽位：176×222 的原版贴图从 (26,108) 到背包起始 (140) 之间没有画好的槽位，
> 硬塞一个会在界面上开个"没有底纹的洞"。HBM 自己的储罐 / 加注机 / 换热器也都是手持右键这种方式。

## 五、等离子加热器（S4）

旧版 ITER 只有靠它才能拿到等离子，所以这一轮先把它补齐了（`hbmhashup:iter_plasma_heater`）。

### 5.1 结构

沿用上游的 `BlockDummyable` 写法（3 宽 × 4 高，梁身 10 格）：

```
控制器（core）贴在反应堆这一侧，梁身朝反应堆方向伸 10 格
  - 主体  : 3 宽 × 4 高 × 10 长（前 8 + 后 1 + 左右各 1）
  - 塔身  : 控制器处向上 4、向下 3，3 宽 × 8 高 × 4 深
  - 梁头  : 前方 8~10 格处的 1 宽 × 2 高 × 3 长（模型里 Microwave 的头部）
  - 侧面  : 控制器两侧各 3 格是代理方块，管道/电缆接这里
```

**摆放距离**：控制器中心离反应堆中心 **18 格**（壳体半径 7 + 梁 10 + 1 格间隙）。

> 原版写死 11 格，是因为原版反应堆中间有个能让梁穿过去的圆孔；本工程的 15×15×5 壳体是封闭的，
> 梁头必须停在壳体外侧，所以实际距离是 18 格。放太近会直接提示"空间不足"并退回方块。

### 5.2 数值（照 X5491）

| 项目 | 数值 |
| --- | --- |
| 储能 / 待机 | 100,000,000 HE |
| 两个进气罐 | 各 16,000 mB |
| 等离子罐 | 64,000 mB |
| 合成速度 | 每 tick 最多 50 mB（甲乙各 1 mB → 2 mB 等离子） |
| 合成耗电 | 10,000 HE / mB（满速 500,000 HE/t） |
| 送料 | 反应堆开机时 40 mB/t（反应堆自己烧 20 mB/t，净 +20） |

气体组合 → 等离子（顺序照原版）：

| 甲 | 乙 | 产物 |
| --- | --- | --- |
| 氘 | 氚 | PLASMA_DT |
| 氘 | 氦-3 | PLASMA_DH3 |
| 氘 | 氢 | PLASMA_HD |
| 氢 | 氚 | PLASMA_HT |
| 氦-4 | 氧 | PLASMA_XM |
| 贝利火 | 反物质 | PLASMA_BF |

### 5.3 界面

176×168，贴图 `hbmhashup:textures/gui/reactors/gui_fusion_heater.png`（旧版原件）：

```
[电池槽]  [甲进气] ↓      [等离子罐]      ↓ [乙进气]
[能量条]  [空罐回收]      ← 三种竖罐 →    [空罐回收]
```

- 三个罐都能悬停看容量/种类；
- 电池槽吃 `IBatteryItem`，也接受电缆供电（代理方块转发）；
- 进气槽放气体罐（氘/氚/氦-3/氢/氦-4/氧/贝利火/反物质），空罐自动回收到下方槽。

### 5.4 气体从哪儿进来

**管道**：控制器两侧各 3 格、`y+1..y+3` 共 9 个位置（照原版 `updateConnections`），
每 20 tick 重新订阅一次。订阅走 `SpaceFluidCompat.subscribe`，而它第一句就是
`receiver instanceof IFluidReceiverMK2` —— **TE 必须实现这个接口，否则订阅被静默跳过**，
管子接得再对罐子也永远是空的。

这一版之前 `TileEntityPlasmaHeater` 只实现了 `IEnergyReceiverMK2`，所以"加热器不加热"的根因就在这里。
现在补成 `implements IEnergyReceiverMK2, IFluidStandardReceiverMK2`，并实现：

| 方法 | 返回 |
| --- | --- |
| `getReceivingTanks()` | `{ 甲罐, 乙罐 }` |
| `getAllTanks()` | `{ 甲罐, 乙罐, 等离子罐 }` |

`getDemand` / `transferFluid` / `getReceiverSpeed` 都用接口的 default 实现（按罐类型和压力匹配）。

**槽位**：把装好的气体罐放进进气槽（或把流体识别码块放进进气槽改罐类型），
`FluidTank.setType(slotIn, slotOut, slots)` 负责抽取/指定。

### 5.5 与原版的差异

| 差异 | 原因 |
| --- | --- |
| 不再对接空间包的 `HTRF4` | 那台是 Space 模块的机器，本包只服务旧版 ITER |
| 对接距离 11 → 18 格，且改成 6~28 格扫描 | 封闭壳体放不下 11 格的梁，扫描放宽后偏一两格也能用 |
| 找不到反应堆时照常合成 | 等离子存在自己罐里，接管道也能抽走，方便调试 |
| 未移植 `RenderPlasmaHeater` 的转子/音效 | 与 S5 一起做 |


## 六、控制器界面（S3，1:1）

X5491 的 `GUIITER` + `ContainerITER` 原样搬过来，贴图就是它引用的
`reactors/gui_fusion_multiblock.png`（176×222，和旧聚变堆共用一张，精灵区也已核对）：

```
┌──────────────────────────────┐
│            ITER 标题          │  [覆层警示图标 97,17]
│  [增殖进] [产物] [覆层] [副产物] │  ← 顶部一排，y=18
│                              │
│ 水罐     等离子(34×34)   蒸汽罐 │  ← y=54..106
│ (26)       (71..105)     (134) │
│                              │
│      [能量条 71,108][电池]     │  ← 能量条 34×16
│  [磁体按钮 52,107]  [磁体状态条]│
│        玩家背包 (y=140)        │
│        快捷栏 (y=198)          │
└──────────────────────────────┘
```

- **槽位**（照 `ContainerITER`）：电池 (107,108)、增殖进料 (26,18)、增殖产物 (62,18, 只能取)、
  等离子覆层 (98,18)、副产物 (134,18, 只能取)；容器共 41 格（5 + 36）。
- **磁体按钮**：点一下发 `AuxButtonPacket(x,y,z,0,0)`，服务端 `handleButtonPacket(0,0)` 翻转
  `isOn` 后立刻同步；按钮按下态用精灵 `(176,0,18,18)`，通电时状态条 `(194,0,24,12)` 亮起。
- **悬停信息**：能量条显示 HE、三个罐显示流体与容量、状态条显示 "Magnets are ON/OFF"。
- **覆层警示**：`getShieldTemp() < 等离子温度` 时在 (97,17) 画 `(218,0,18,18)` 图标——
  和原版一样，没插覆层时因为耐温 0 不会画（0 ≥ 0 的边界行为也保留了）。
- **进度条** (44,22,17×7) 是增殖进度：0→100 tick 对应 0→17 px。

> 与原版的唯一差别：那句 "Magnets are ON/OFF" 原来是硬编码英文，这里改成了语言键
> （`hbmhashup.iter.magnets.on/off`），英文文案不变；容器标题也从上游的 `container.machineITER`
> 取，已补进三种语言。

## 七、外观与声音（S5a）

### 7.1 模型渲染

`client/RenderIter` 是 X5491 `RenderITER` 的 1:1 搬运，模型仍是 `models/reactors/iter.obj`：

| 部件 | 贴图 | 说明 |
| --- | --- | --- |
| `Windows` | `glass.png` | 观察窗 |
| `Motors` | `motor.png` | 电机 |
| `Rails` | `rails.png` | 导轨 |
| `Toroidal` | `toroidal.png` | 环向场线圈 |
| `Torus` | `torus*.png` | 包层，按 3 号槽的覆层切 5 种贴图 |
| `Solenoid` | `solenoid.png` | 螺线管，**随转子转** |
| `Plasma` | `plasma.png` | 有等离子时叠加，整圈自转 + 按液位压扁 |

- 模型原点在结构底面中心，所以渲染前 `y - 2`（控制器在 `iy = 2`）。
- 控制器 TE 的 `getRenderBoundingBox()` 扩到 15×5×15、渲染距离 65536，否则控制器一出视锥整台机器就消失。
- 贴图都在 `assets/hbmhashup/textures/models/iter/`（X5863 的 `ResourceManager` 已随 ITER 删掉这批常量）。

### 7.2 转子 + 循环音效

数值照 X5491（全部在客户端 tick 里）：

| 项目 | 值 |
| --- | --- |
| 转子加速 | +0.05 °/tick，上限 15 |
| 转子减速 | −0.1 °/tick，到 0 停 |
| 音效 | `hbm:block.fusionReactorRunning`，30 格衰减，循环 |
| 音量 | `getVolume(0.5 × 转速比)` |
| 音高 | `0.25 + 0.75 × 转速比` |

开机且供电 ≥ 100,000 HE/t 时起转并起音；关机后转子惯性停下，转速归零时 `stopSound()`。
`onChunkUnload()` / `invalidate()` 都会兜底停音，避免区块卸载后声音卡住。

渲染时用 `lastRotor + (rotor - lastRotor) × partialTicks` 插值，所以低帧率下转子也是顺的。

### 7.3 物品形态（3D 图标）

控制器和等离子加热器在方块状态下都是「不可见方块 + TESR 模型」，物品栏里原本只会显示一张方块贴图。
现在按 HBM 门类的做法给它们各注册了一个 `ItemRenderBase`：

| 物品 | 渲染内容 | 物品栏缩放 | 手持缩放 |
| --- | --- | --- | --- |
| `iter_reactor` | 整机模型（窗/电机/导轨/环向场/包层/螺线管） | 1.15 | 0.35 |
| `iter_plasma_heater` | 只画 `Microwave` 段（平移回原点后居中） | 1.25 | 0.3 |

`ItemRenderBase` 已经处理好物品栏那套「平移 (8,10) + 俯仰 -30° + 偏转 45° + 三轴镜像」的变换，
我们只需要 `renderInventory()` / `renderNonInv()` 里做缩放居中、`renderCommon()` 里画模型。

摆位的两条经验（都是实测截图调出来的）：

1. **先平移再缩放**：`glTranslated` 写在 `glScaled` 前面，平移量才是模型坐标里的真实半高
   （反过来的话会被缩放系数乘一遍，0.95 倍时偏 0.25 像素、1.25 倍时偏 0.6 像素）；
2. **缩放要够大**：模型宽 14.14，0.9 倍只有 12.7 像素，夹在一堆贴满格子的方块中间显得又小又"浮"。
   控制器的环放大到 1.15（约 16 像素）才和邻居一个量级；加热器那截本身只有 4.5 宽，
   要 1.25 倍才不显得像"悬着的一小条"。

> 最初的版本还在物品栏里多加了一次 `glRotated(90, 0, 1, 0)`，把模型转歪了；
> 门类和太阳能锅炉都不转，这里也去掉了。

### 7.4 包层贴图同步

`blanket` 字段是 `@SideOnly(CLIENT)`，服务端不能直接读，所以同步包里**末尾追加一个 int**，
由服务端按 3 号槽的覆层算出来（0 默认 / 1 钨 / 2 DESH / 3 叶绿 / 4 蒸气波）。
这也顺带把原版"插什么覆层就换什么包层外观"的行为补回来了。

## 八、集成（S5b）

### 8.1 ROR（Redstone-over-Radio）

照 X5491 实现 `IRORValueProvider` / `IRORInteractive`：

| 类型 | 名称 | 说明 |
| --- | --- | --- |
| 值 | `VAL:durability` | 覆层剩余耐久（没插覆层返回 `0`） |
| 值 | `VAL:durabilitypercent` | 覆层剩余百分比 |
| 功能 | `FUN:toggle` | 开/关机取反 |
| 功能 | `FUN:switch!on` / `FUN:switch!off` | 直接开或关 |

可以用 RTTY 卡 / 控制台（本模组自己那套）读写，也可以被原版 `RTTYSystem` 扫到。

### 8.2 OpenComputers

组件名 `ntm_fusion`，7 个回调（全是 `direct`，`setActive` 限流 4）：

| 回调 | 返回 |
| --- | --- |
| `getEnergyInfo()` | `{当前 HE, 最大 HE}` |
| `isActive()` | `{是否开机}` |
| `setActive(bool)` | 直接开关机 |
| `getFluid()` | `{水, 水上限, 蒸汽, 蒸汽上限, 等离子, 等离子上限, 等离子类型}` |
| `getPlasmaTemp()` | 等离子温度 |
| `getMaxTemp()` | 覆层耐温（没插覆层返回 `"N/A"`） |
| `getBlanketDamage()` | `{磨损, 上限}`（没插覆层返回 `"N/A"`） |

类上标了 `@Optional.InterfaceList`，方法上标了 `@Optional.Method`：**没装 OC 时 FML 会把这些回调整个剥掉**，
自检里验证过 `getComponentName` 在纯服务器上直接 `NoSuchMethodException`，不会因为缺 OC 而崩。

### 8.3 EnergyControl

实现 `api.hbm.tile.IInfoProviderEC`，照 X5491 的 `provideExtraInfo`：

| 键 | 内容 |
| --- | --- |
| `active` | 开机 **且** 罐里有等离子（不是单看开关） |
| `consumption` | 每 mB 等离子耗水，= 产汽 × 10 |
| `outputmb` | 每 mB 等离子产汽（DT 30 / HD 20 / HT 25 / DH3 50 / XM 60 / BF 160） |

口径和原版 `FusionRecipes.getSteamProduction` 一致——都是**每 mB**，每 tick 实际值还要 ×20，
所以信息屏上的数字和机器每 tick 的实际产出差 20 倍是正常的（原版就这样）。

这个接口在 HBM 自己的 `api.hbm.tile` 里，不需要额外编译依赖；没装 EnergyControl 时没人调它，
纯粹是个空实现，零副作用。

### 8.4 NEI 配方页

两页，数据都来自同一张 `IterPlasmaData` 表：

| 页面 | 催化剂 | 内容 |
| --- | --- | --- |
| 等离子加热器 | `iter_plasma_heater` | 1000 mB 气体 A + 1000 mB 气体 B → 2000 mB 对应等离子（6 条） |
| ITER 反应堆 | `iter_core` | 1000 mB 等离子 → `steamPerTick × 1000` mB 超浓密蒸汽 + 副产物（6 条） |

- 继承 HBM 自己的 `NEIUniversalHandler`，槽位排版、流体图标、`R`/`U` 查询都直接复用；
- `IterNeiIntegration` 这个类**直接引用 NEI 类型**，所以调用点写成
  `if (Loader.isModLoaded("NotEnoughItems") && 客户端)`，没装 NEI 时类根本不会被加载；
- 注册包了 try/catch：页面构造失败只记 warn，不会把客户端拖崩；
- 编译期依赖用的是 `run/client/mods` 里那对 NEI / CodeChickenCore jar（复制到 `libs/compileonly/`），
  只参与编译、不进 jar。

## 九、关键适配说明

1. **数据表要重建**：X5863 的 `FusionRecipes` 已改成 JSON 驱动的等离子锻造配方，
   `getSteamProduction / getBreedingLevel / getByproduct / getByproductDelay` 全部没了。
   新建 `IterPlasmaData`（静态表），不碰基础模组的配方体系。
2. **单位陷阱**：原版 `getSteamProduction` 返回的是**每 mB 等离子**的量（循环 20 次），
   不是每 tick。第一版按"每 tick 600"填，实测每 tick 出了 12,000 mB 蒸汽——已按 ÷20 修正。
3. **流体管网 API 换代**：`api.hbm.fluid.IFluidStandardTransceiver` → `api.hbm.fluidmk2.IFluidStandardTransceiverMK2`，
   实现 `getReceivingTanks()`（水 + 等离子）/`getSendingTanks()`（蒸汽）/`getAllTanks()`；
   能量用 `IEnergyReceiverMK2`（`getPower/setPower/getMaxPower`），电缆自动拉取。
4. **不继承 `BlockDummyable`**：X5491 的 `MachineITER` 依赖 `getOffset()/fillSpace()/makeExtra()/safeRem`，
   两版签名有差异；这版用普通 `Block` + 自己的 `IterStructure`（铺/拆/校验），行为等价、风险低。
5. **`Block.isReplaceable` 的坑**：1.7.10 里它对石头也可能返回 `true`，导致"有阻挡也能放"。
   改成 `!block.isAir(...) && block.getMaterial().isSolid()`。
6. **覆层数值类型**：`ItemFusionShield.maxDamage` 是 `long`，比较时别落回 `int`。
7. **爆炸简化**：原版野火等离子会走 `ExplosionNT` 贝利火分支 + 核爆粒子；这里统一用
   `world.newExplosion`（非野火时 `isFlaming=false`），结构先拆再炸。

## 十、与原版的差异（有意为之）

| 差异 | 原因 |
| --- | --- |
| 不做朝向偏移（原版按玩家朝向把中心推 7 格） | 简化放置逻辑；以放置点为中心向上长更直观 |
| 拆解只掉 1 个控制器（原版撒 4 组导体+铸钢板） | 避免刷材料；要还原可以照 `breakBlock` 补 |
| 爆炸统一成普通爆炸、未移植 `ExplosionNT` 的贝利火分支 | 见上文「爆炸简化」 |
| 野火爆炸统一成普通爆炸 | 减少对区块的破坏，且 `ExplosionNT` 的贝利火在 1.0.27 语义要再核对 |
| 控制器还没有 GUI，右键=开关 | S3 才做界面（加热器的界面已经做好） |

## 十一、基本验证（专用服务器自检）

自检类 `IterSelftest`（`FMLServerStartedEvent`，用完即删）在 `run/server` 的新存档里搭一台真反应堆：

```
[iter-test] PASS : 空地 canBuild
[iter-test] PASS : 结构校验通过
[iter-test] PASS : 控制器 TE 就位
[iter-test] PASS : 有阻挡 canBuild=false
[iter-test] PASS : DT 耗电 100,000
[iter-test] PASS : DT 水 -6000
[iter-test] PASS : DT 蒸汽 +600
[iter-test] PASS : DT 等离子 -20
[iter-test] PASS : 覆层磨损 +1
[iter-test] PASS : HD 水 -4000
[iter-test] PASS : HD 蒸汽 +400
[iter-test] PASS : DT 900 tick 出电离粒子
[iter-test] PASS : 覆层耗尽→停机 / 槽位清空
[iter-test] PASS : 增殖产出氚棒 / 消耗锂棒
[iter-test] PASS : 无覆层→爆炸拆结构 / 壳体也没了
[iter-test] 全部检查完成
```

自检过程中踩到的两个坑（已修正）：

1. **产率单位**：最初按"每 tick 600"填表，实测每 tick 出了 12,000 mB 蒸汽 —— 原版是 20 次循环，
   表里应存"每 mB"（30）。诊断日志 `水 1000000->994000 蒸汽 0->600` 才是对的。
2. **`isReplaceable` 判定**：石头也会被判成可替换，导致"有阻挡也放得下"；改用
   `getMaterial().isSolid()` 后 `掩码=1` 的阻挡格能正确拦下。

### 11.1 搭建 → 转换自检

```
[asm-test] PASS : 壳体铺了 368 格（应 368）
[asm-test] PASS : 结构核心 TE 就位
[asm-test] PASS : 转换前不是本体
[asm-test] PASS : 本体已就位（中心层）
[asm-test] PASS : 本体元数据 >= 12
[asm-test] PASS : 本体挂了 TE
[asm-test] PASS : 掩码为 0 的中心格仍是空气
[asm-test] PASS : 碰撞体积填满本体方块
[asm-test] PASS : 结构核心已被替换
[asm-test] PASS : 结构校验通过
```

按 `layout` 手工铺 368 格壳体 → 放结构核心 → 跑 21 tick → 核心转换成 `iter` 本体、TE 就位、
碰撞体积填满、`structureValid()` 通过。

### 11.2 开机运行自检

```
[tick-test] PASS : 本体 TE 就位
[tick-test] PASS : 跑 60 tick 不炸
[tick-test] PASS : 等离子被消耗（剩 14800）        ← 20 mB/t
[tick-test] PASS : 产出蒸汽（36000 mB）            ← 600 mB/t
[tick-test] PASS : 连接点 34 个                    ← 上/下各 17 个
```

同时覆盖了这轮补上的 1:1 细节：每 20 tick 重新订阅电力/进水网络、每 tick 主动推送超浓密蒸汽。

### 11.2.1 投影器一键组装自检

自检类 `IterToolSelftest`（跑完即删）用 `FakePlayer` 走完整的投影器流程：

```
[tool-test] PASS : 创造模式铺 368 格（实测 368）
[tool-test] PASS : 没有被阻塞的格子（实测 0）
[tool-test] PASS : 结果是创造模式
[tool-test] PASS : 再点一次无事可做
[tool-test] PASS : 结构核心 TE 就位
[tool-test] PASS : 全息默认关闭
[tool-test] PASS : 投影器右键后全息打开
[tool-test] PASS : 描述包不为 null
[tool-test] PASS : 再点一次全息关闭
[tool-test] PASS : 核心已转换成本体
[tool-test] PASS : 本体挂着 TE
[tool-test] PASS : 碰撞体积填满本体方块
[tool-test] PASS : 空背包时不放置（实测 0）
[tool-test] PASS : 空背包时报缺料（4 种）
[tool-test] PASS : 缺料清单含导体
[tool-test] PASS : 只给 64 导体时仍然一格不放
[tool-test] PASS : 缺料正好差 228 导体
-> PASS=17 FAIL=0
```

两条关键断言：

1. **生存模式是「全有或全无」**：只给 64 导体时一格都不放，缺料清单里导体正好差 292 − 64 = 228；
2. **一键铺完不用再操作**：铺完连跑 21 tick，核心自己变成本体、`structureValid()` 通过。

### 11.3 等离子加热器自检

第二个自检类 `IterHeaterSelftest`（`ServerTickEvent` 首 tick 触发，用完即删）在同一存档里
搭一台反应堆 + 一台加热器，结论：

```
[heater-test] PASS : 空地 canBuild
[heater-test] PASS : 反应堆控制器 TE 就位
[heater-test] PASS : 加热器空间检查
[heater-test] PASS : 梁头铺到反应堆前（-9 格）
[heater-test] PASS : 梁身铺到 -4 格
[heater-test] PASS : 加热器 TE 就位
[heater-test] PASS : 等离子种类 = PLASMA_DT
[heater-test] PASS : 单 tick 产 100 mB（实测 100）
[heater-test] PASS : 耗电 500,000（实测 500000）
[heater-test] PASS : 两 tick 产 200 mB（实测 200）
[heater-test] PASS : 反应堆收到等离子（200 mB）
[heater-test] PASS : 反应堆等离子种类同步
[heater-test] PASS : 反应堆产蒸汽（6000 mB）
[heater-test] 完成：PASS=13 FAIL=0
```

自检里踩到的坑：

1. **摆放距离**：一开始按原版 11 格放，`checkRequirement` 直接 false —— 梁身是朝反应堆方向铺的
   （`MultiblockHandlerXR.rotate` 里 EAST 的"forward"落在 -x），11 格时梁会插进 15×15×5 壳体。
   改成 18 格后空间检查通过，梁头正好停在壳体外 1 格。
2. **梁头高度**：`{0,1,10,-8,0,0}` 不是"再伸 10 格的走廊"，而是 8~10 格处、往下一格的两层梁头
   （`y+1..y+2`）。断言按 `y` 写会误判。
3. **自检触发**：`FMLServerStartedEvent` 不是事件总线上的 Event，不能用 `@SubscribeEvent`；
   改成 `TickEvent.ServerTickEvent` 首 tick 跑一次。

### 11.4 控制器界面自检

第三个自检类 `IterGuiSelftest` 验证容器与磁体按钮：

```
[gui-test] PASS : 控制器 TE 就位
[gui-test] PASS : 槽位总数 41（5 + 36）：41
[gui-test] PASS : 槽 0 位置 (107,108)
[gui-test] PASS : 槽 1 位置 (26,18)
[gui-test] PASS : 槽 2 位置 (62,18)
[gui-test] PASS : 槽 3 位置 (98,18)
[gui-test] PASS : 槽 4 位置 (134,18)
[gui-test] PASS : 槽 5 位置 (8,140)
[gui-test] PASS : 快捷栏首格 (8,198)
[gui-test] PASS : 快捷栏末格 (152,198)
[gui-test] PASS : 磁体按钮翻转 isOn
[gui-test] PASS : 再按一次回到原状态
[gui-test] PASS : 其他 id 不影响 isOn
[gui-test] PASS : 无覆层耐温 = 0
```

> 界面本身是客户端绘制，专用服务器只能验证容器坐标与按钮链路；
> 视觉部分（贴图对齐/精灵）已按 X5491 坐标逐项核对过。

### 11.5 外观/同步自检

第四个自检类 `IterRenderSelftest` 验证包层编号与渲染盒：

```
[render-test] PASS : 无覆层 → 0
[render-test] PASS : 钨覆层 → 1
[render-test] PASS : DESH 覆层 → 2
[render-test] PASS : 叶绿覆层 → 3
[render-test] PASS : 蒸气波覆层 → 4
[render-test] PASS : 其他物品 → 0
[render-test] PASS : serialize 有输出
[render-test] PASS : 包尾 = 包层编号（1）
[render-test] PASS : 渲染盒覆盖 15×5×15
```

> 转子角度与音效是纯客户端逻辑（`updateEntity` 的 `isRemote` 分支），专用服务器跑不到；
> 模型分组（Windows/Motors/Rails/Toroidal/Torus/Solenoid/Plasma）与 12 张贴图都已逐个核对存在。

### 11.6 集成自检（ROR / OC 剥离 / 配对表）

第五个自检类 `IterIntegrationSelftest`：

```
[integ-test] PASS : ROR 功能表 4 条 / toggle 已暴露 / switch 已暴露
[integ-test] PASS : 无覆层耐久 = 0 / 覆层耐久读数 / 覆层百分比读数 / 未知键返回 null
[integ-test] PASS : toggle 开机 / switch!off 关机 / switch!on 开机 / 非法参数不改状态
[integ-test] PASS : 无 OC 时组件回调已被剥离
[integ-test] SKIP : OpenComputers 未安装，回调内容不测
[integ-test] PASS : 6 组气体配对可正反查（6）
[integ-test] PASS : DT 配对 = 氘+氚 / 不存在的组合返回 null
```

> 专用服务器没装 OC，`@Optional.Method` 会把回调整个剥掉（自检里 `getComponentName` 直接
> `NoSuchMethodException`），所以 OC 回调的**内容**没在服务器上跑；接线正确性靠编译期注解 + 该剥离行为保证。
> NEI 两页同理由客户端才能看到。

### 11.7 EnergyControl 自检

第六个自检类 `IterEcSelftest`：

```
[ec-test] PASS : 关机时不标记 active
[ec-test] PASS : 默认 DT 每 mB 产汽 30（实测 30.0）
[ec-test] PASS : 默认 DT 每 mB 耗水 300（实测 300.0）
[ec-test] PASS : 开机 + 有货 → active
[ec-test] PASS : 野火 每 mB 产汽 160 / 耗水 1600
[ec-test] PASS : 无等离子类型 → 0
```

### 11.8 流体链路自检

第七个自检类 `IterFluidSelftest`，专治"管子接上了但罐子永远是空的"：

```
[fluid-test] PASS : 加热器实现了 IFluidReceiverMK2（订阅的前提）
[fluid-test] PASS : 加热器接收罐 = 2
[fluid-test] PASS : 氘真的能进罐（余量 0，罐内 4000）
[fluid-test] PASS : 不匹配的流体原样退回（1000）
[fluid-test] PASS : 反应堆本体就位
[fluid-test] PASS : 反应堆接收罐只有冷却罐
[fluid-test] PASS : 水能进冷却罐（余量 0，罐内 10000）
[fluid-test] PASS : 冷却液类型已改为 COOLANT
[fluid-test] PASS : 换类型时罐已清空
[fluid-test] PASS : 冷却液真能进罐（余量 0，罐内 8000）
[fluid-test] PASS : 改类型后水不再收（余量 1000）
-> PASS=11 FAIL=0
```

`transferFluid` 用的就是接口的 default 实现（遍历 `getReceivingTanks()` 按类型/压力匹配），
所以"能进罐"这条等于直接证明了 `getReceivingTanks()` 接线正确 —— 之前加热器没实现接口时，
同一句会原样退回 4000。

## 十二、变更文件清单

新增（`src/main/java/com/hbm/hashup/legacy/iter/`）：

| 文件 | 作用 |
| --- | --- |
| `IterPlasmaData.java` | 等离子数据表（蒸汽/通量/副产物/延迟） |
| `TileEntityIterStruct.java` | 结构核心 TE：布局/碰撞掩码校验 + 转换成机器 + `disassemble()` |
| `BlockIterStructCore.java` | 结构核心方块 `struct_iter_core`（玩家搭建时放的那颗） |
| `BlockIterMachine.java` | 反应堆本体 `iter`（`BlockDummyable`，1:1 搬运 `MachineITER`） |
| `TileEntityIter.java` | 控制器逻辑（功率/蒸汽/覆层/增殖/副产物/爆炸/存档同步） |
| `IterContent.java` | 注册（三方块 + 2 个 TE）与配方 |
| `ContainerIter.java` | 控制器界面容器（5 槽 + 36 格背包，坐标照原版） |
| `GuiIter.java` | 176×222 控制器界面（三罐 + 能量条 + 磁体开关/状态 + 覆层警示） |
| `client/RenderIter.java` | 本体模型渲染（包层/Rotor/等离子叠加） |
| `BlockPlasmaHeater.java` | 等离子加热器多方块（`BlockDummyable`，3×4×10 梁） |
| `TileEntityPlasmaHeater.java` | 加热器逻辑（双进气、合成、向反应堆送 40 mB/t） |
| `ContainerPlasmaHeater.java` | 界面容器（电池槽 + 两组进气/回收槽） |
| `GuiPlasmaHeater.java` | 176×168 界面（三罐 + 能量条） |
| `client/RenderPlasmaHeater.java` | 渲染 ITER 模型的 `Microwave` 段 |
| `client/IterRenderResources.java` | 单独加载 `iter.obj` 与 12 张 `models/iter/*.png` |
| `IterBuilder.java` | 一键铺 368 格壳体（查材料 → 扣物品 → 放置，规则同旧聚变堆的 `FusionBuilder`） |
| `client/RenderIterHologram.java` | 结构核心上的 3D 全息预览（`SmallBlockPronter`） |
| `nei/IterPlasmaNeiHandler.java` | 加热器 NEI 页（气体 + 气体 → 等离子） |
| `nei/IterReactorNeiHandler.java` | 反应堆 NEI 页（等离子 → 蒸汽 + 副产物） |
| `nei/IterNeiIntegration.java` | NEI 页注册（只在装了 NEI 的客户端加载） |

修改：

| 文件 | 改动 |
| --- | --- |
| `CommonProxy.java` | preInit 注册 `IterContent.register()`；postInit 注册配方 |
| `HashUPGuiHandler.java` | 新增 `GUI_ITER = 2`、`GUI_ITER_PLASMA = 3` 的分发 |
| `ClientProxy.java` | 绑定 `RenderIter`、`RenderPlasmaHeater` 与 `RenderIterHologram` |
| `legacy/fusion/ItemFusionProjector.java` | 全息/一键建造的目标扩展到 ITER 结构核心；工具说明加一行 |
| `BlockIterStructCore.java` | 加 `onBlockActivated`（接投影器）与放下时的玩法提示 |
| `IterContent.java` | 增加 `iter_plasma_heater` 方块 / TE / 配方 |
| `IterPlasmaData.java` | 条目补 `gasA/gasB`、`plasmaFor()`、`all()`（NEI 页与加热器共用） |
| `TileEntityIter.java` | 补 `IInfoProviderEC`（`active`/`consumption`/`outputmb`）；`getReceivingTanks()` 只返回冷却罐；新增 `setCoolantType()` |
| `TileEntityPlasmaHeater.java` | 实现 `IFluidStandardReceiverMK2`（`getReceivingTanks` / `getAllTanks`）—— 缺了它管道订阅会被静默跳过 |
| `BlockIterMachine.java` | 潜行 + 手持流体识别器右键 → 改冷却液类型 |
| `client/ItemRenderIter.java`、`client/ItemRenderPlasmaHeater.java` | 物品栏摆位改成「先平移再缩放」，放大到 1.15 / 1.25，去掉多余的 90° 旋转 |
| `dependencies.gradle` | 增加 NEI / CodeChickenCore 的 `compileOnly` |
| `lang/en_US.lang`、`zh_CN.lang`、`zh_TW.lang` | 方块名、界面名与聊天提示（含投影器的组装/成型提示） |
| `assets/hbmhashup/textures/blocks/plasma_heater.png` | 方块贴图（从上游资源复制） |
| `docs/聚变反应堆(ITER)移植评估.md` | 新增（上一轮的分析） |

未改动：基础模组、现有 `legacy/fusion` 旧聚变堆、卫星/控制台等既有功能。

## 十三、下一步

1. **客户端目视确认**：模型对位、转子转速观感、音效音量、界面贴图、NEI 两页的排版
   （专用服务器只验逻辑/结构/容器坐标，OC/EC/NEI 这几块还得进装有对应模组的客户端看）。

> 贴图说明：X5491 的 `GUIITER` 引用的是 `textures/gui/reactors/gui_fusion_multiblock.png`
> （和旧聚变堆共用），不是什么 `gui_iter.png`；精灵区 `(176,0)/(194,0)/(218,0)/(176,18)/(176,25)`
> 都已在本工程这张图上核对过。
