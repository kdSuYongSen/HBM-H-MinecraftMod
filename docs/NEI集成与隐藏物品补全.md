# NEI 集成与隐藏物品补全

这次做了两件事：给测试环境装上 NEI，并把「显示隐藏内容」开启后仍看不到的少数条目补齐。

## 一、测试环境安装 NEI

`run/client/mods/` 里放了三个 jar：

| 文件 | 来源 | 说明 |
| --- | --- | --- |
| `NotEnoughItems-2.9.10-GTNH-dev.jar` | GTNH Nexus | NEI 本体 |
| `CodeChickenCore-1.4.22-dev.jar` | GTNH Nexus | NEI 前置（自带 codechicken.lib 子集） |
| `GTNHLib-0.11.48-dev.jar` | GTNH Nexus | GTNH 版 NEI 的前置 |

下载地址形如：

```
https://nexus.gtnewhorizons.com/repository/releases/com/github/GTNewHorizons/NotEnoughItems/2.9.10-GTNH/NotEnoughItems-2.9.10-GTNH-dev.jar
```

**为什么必须用 `-dev` 分类**：开发环境是 deobf（MCP 名），而 release 版 jar 是 srg 混淆名。
直接放 release 版会在启动时报：

```
NoSuchMethodError: net.minecraft.client.Minecraft.func_71410_x()
    at com.gtnewhorizon.gtnhlib.ClientProxy.<clinit>
```

**正式游戏环境请用不带 `-dev` 的 release 版**（同一路径去掉 `-dev`），dev 版只适合开发工作区。

## 二、NEI 插件兼容（关键）

HBM 1.0.27 的 `com.hbm.main.NEIConfig` 是针对老版 NEI 编译的，只实现了：

```java
public void loadConfig() { ... }
```

但 NEI 2.6+ 的 `IConfigureNEI` 接口多了 `getName()` / `getVersion()`。结果：

- 类加载没问题，但 NEI 调用这两个方法时抛 `AbstractMethodError`；
- 这个插件被静默跳过 → **HBM 的配方分类、隐藏规则全部不生效**。

`MixinNEIConfig` 里补了两个方法（Mixin 会把非注入方法合并进目标类）：

```java
public String getName()    { return "Hbm's Nuclear Tech (HBM-HashUP compat)"; }
public String getVersion() { return "1.0"; }
```

同时保留原有的 `@Redirect`：`showHiddenContent=true` 时跳过 `API.hideItem(...)`，
让 HBM 原本从 NEI 面板移除的条目重新可见。

**验证**（自动进世界后）：

```
[nei] suppressed 74 hideItem calls (showHiddenContent=true)
```

说明 HBM 的 74 条 NEI 隐藏规则被成功跳过，没有 `AbstractMethodError`。

## 三、隐藏物品补全

### 诊断方法

在 `HiddenContentRestorer` 里加了 debug 探针（`debugLogging=true` 时输出）：
对每个「已归入标签页」的条目调用一次 `getSubItems`，检查

1. 是否产出至少一个 `ItemStack`（产出为空 = 创造栏里根本不会出现）；
2. `getIconFromDamage(0)` 是否为 `null`（无图标 = 显示成空白格）。

### 诊断结果（首次）

```
[hidden] restored 126 hidden blocks + 162 hidden items
[hidden-probe] EMPTY   hbm:item.kit_custom (ItemKitCustom)
[hidden-probe] NO_ICON hbm:tile.floodlight_beam dmg=0
[hidden-probe] NO_ICON hbm:tile.spotlight_beam  dmg=0
[hidden-probe] checked=288 empty=1 noIcon=2
```

也就是说 288 条里只有 3 条有问题，其余全部正常产出物品。

### 修复

| 条目 | 原因 | 处理 |
| --- | --- | --- |
| `hbm:item.kit_custom` | `ItemKitCustom.getSubItems` 是**空实现**（必须靠 NBT 指定颜色与内容） | 新增 `MixinItemKitCustom`：开关开启时补一个默认（空）工具包 stack |
| `hbm:tile.floodlight_beam` / `spotlight_beam` | 纯渲染辅助方块，没有图标 | 还原时跳过，避免在创造栏里留下两个空白格 |

### 修复后

```
[hidden] restored 124 hidden blocks + 162 hidden items into creative tabs (2 invisible skipped)
[hidden-probe] checked=286 empty=0 noIcon=0
```

286 条全部「有 stack、有图标」。剩余的 2 条光束方块是**故意**不还原的（无图标、无实际用途）。

## 四、验证记录

- NEI 三个 jar 正常加载，客户端进入主菜单无异常；
- 进入世界后 HBM 的 NEI 配置成功注册（`suppressed 74 hideItem calls`）；
- 创造标签页：124 块 + 162 物品全部可显示；
- 无 `MixinApplyError` / `AbstractMethodError` / `NoSuchMethodError`。

## 五、注意

- `showHiddenContent=true` 时，NEI 里 HBM 的秘密枪械、`ingot_metal`、`dummy_*` 等也会显示，
  这是预期行为（对应「显示隐藏内容」的语义）；
- 如果只想在创造栏显示、但 NEI 保持隐藏，可以把 `MixinNEIConfig` 的 `@Redirect` 去掉，
  两个开关目前是绑定的；
- 技术方块（`dummy_*`、光束、`logic_block_invis`）放置后可能没有碰撞或渲染，仅建议用来查看。
