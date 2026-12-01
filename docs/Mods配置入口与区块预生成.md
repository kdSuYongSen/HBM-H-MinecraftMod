# Mods 配置入口与区块预生成

本次加了两件事：

1. 原版主菜单 **Mods → 选中 HBM-HashUP → Config** 能直接打开本模组的设置界面；
2. 设置里新增 **预生成区块** 开关 + **预生成半径** 滑块，用于强制 / 提前生成区块。

## 一、Mods 列表的 Config 按钮

### 原理

Forge 1.7.10 的接线方式：

```
@Mod(guiFactory = "com.hbm.hashup.gui.HashUPGuiFactory")
        ↓
FMLClientHandler.beginMinecraftLoading()
    → 读取 ModContainer.getGuiClassName()
    → 反射实例化 HashUPGuiFactory，存入 guiFactories
        ↓
GuiModList 里选中模组时：
    configModButton.enabled = (guiFactory != null && guiFactory.mainConfigGuiClass() != null)
        ↓
点击 Config：
    guiFactory.mainConfigGuiClass().getConstructor(GuiScreen.class).newInstance(guiModList)
```

对应实现：

| 文件 | 作用 |
| --- | --- |
| `HashUP.java` | `@Mod(..., guiFactory = "com.hbm.hashup.gui.HashUPGuiFactory")` |
| `gui/HashUPGuiFactory.java` | 实现 `IModGuiFactory`，`mainConfigGuiClass()` 返回 `GuiHashUPSettings.class` |
| `gui/GuiHashUPSettings.java` | 已有 `public GuiHashUPSettings(GuiScreen parent)`，符合 FML 的反射构造要求 |

`runtimeGuiCategories()` 返回空集合（不是 `null`），避免别处遍历时空指针。

> 启动日志里会有一行 `[gui] HashUP config factory registered (Mods -> Config)`，
> 说明 FML 已经成功实例化了工厂；如果看不到这行，说明注解或类名写错了。

### 使用

主菜单 → **Mods** → 左侧选中 **HBM-HashUP** → 点底部 **Config** → 打开设置界面。
设置界面里按 Esc 或 Done 会回到 Mods 列表（父界面是 Mods 列表，不是主菜单）。

## 二、预生成区块

### 与「区块预加载」的区别

| | 区块预加载（原有） | 预生成区块（新增） |
| --- | --- | --- |
| 触发 | 常驻，玩家走到哪加载到哪 | 一次性任务，开关控制 |
| 中心 | 玩家当前位置 | **世界出生点** |
| 半径 | `chunkPreloadRadius`（0–32） | `pregenRadius`（4–64） |
| 行为 | 只把附近区块载入内存（必要时生成） | 由内向外**生成并写入存档**，生成完停止 |
| 适用 | 日常游玩减少卡顿 | 开新图后提前把地形跑出来，避免边跑边生成卡顿 |

### 实现

`com.hbm.hashup.world.ChunkPreGenerator`：

- 注册：`WorldEvent.Load` 在 Forge 总线，`TickEvent.WorldTickEvent` 在 FML 总线（1.7.10 两条总线是分开的，同一实例各注册一次）；
- 只在**主世界**（dimension 0）执行，避免下界/末地体积翻倍；
- 队列按**环**由内向外排列（先近后远），总数为 `(2r+1)²`；
- 每 tick 只生成 **1 个**区块：`world.getChunkFromChunkCoords(x, z)`，随后 `chunk.setChunkModified()` 保证卸载时写入存档；
- 已存在的区块直接跳过，所以中途关闭、改半径、重启后继续都不会重复干活；
- 进度：每 512 个区块在聊天栏播报一次；完成时播报「新生成 N 个区块」；
- 服务端每 tick 的 `unloadQueuedChunks()` 会自动把生成完的区块卸载并保存，内存不会持续膨胀。

### 使用

设置界面：

- **预生成区块: 开启 (ON)** —— 进入世界后自动开始（主菜单里打开也可以，进世界才生效）；
- **预生成半径** —— 4–64 区块，默认 16（约 1089 个区块）；
- 设置页底部会显示 `预生成进度: 512/1089`；
- 关闭开关立即停止，已生成的区块保留。

耗时参考（机械硬盘 / 集显机器差异较大）：半径 16 约 1000 个区块，每 tick 1 个，
**约 1 分钟**；半径 32 约 4200 个，约 4 分钟；半径 64 约 16600 个，约 15 分钟。
期间服务端会持续有负载，建议开新图后挂机跑，不要同时跑机器。

### 配置项

```properties
preGenerateChunks=false    # 预生成区块开关
pregenRadius=16            # 预生成半径（区块）
```

专用服务器没有 GUI，直接改 `config/hbmhashup-integrations.properties` 即可；
进入世界后同样会自动开始。

## 三、验证记录

```
[gui] HashUP config factory registered (Mods -> Config)
[pregen] start: center=(14, 15), radius=16 chunks, total~1089
[pregen] progress 512/1089
[pregen] progress 1024/1089
[pregen] finished: generated=464, total=1089, radius=16
```

- 实测（专用服务器，半径 16）：共 1089 个区块，其中 464 个是新生成的（其余是出生点附近已有的），
  耗时约 **54 秒**，平均 1 个/刻，与设计一致；
- 只打印一次 `start` / `finished`：完成后任务保留在内存里，不会每 tick 重复执行；
- 启动无 `MixinApplyError` / `NoClassDefFoundError`；
- 设置界面自适应布局：逻辑高度 ≥400 时单列 14 行；**矮窗口（如 2x 缩放下的 427×240）自动切成两列各 7 行**，
  标题、全部按钮与底部 Done / 版权行都在屏幕内（已用 856×482 窗口截图实测）；
- 实测布局（856×482 窗口，逻辑 427×241）：左列 3 个滑块 + 4 个开关，右列 3 个开关 + 4 个按钮，
  列宽 `min(230, (宽-20)/2)`，此尺寸下约 203px，两列间隔 8px；

## 四、已知边界

- 预生成半径 64 会生成 16641 个区块，存档体积增加明显（约数百 MB，取决于地形），请按需选择；
- 只生成主世界；需要下界/末地时告诉我，可以加维度选择；
- 生成期间不要同时开光影/大量机器，服务端 tick 会被拉长；
- 若服务器有 `view-distance` 限制，预生成仍会完整执行（它直接调 chunk provider，不依赖玩家视距）。
