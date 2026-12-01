# OptiFine 下的方块/机器渲染异常修复

现象：安装 OptiFine 后，部分 HBM 机器与方块出现**半透明、缺面/消失、贴图错乱、闪烁**。

## 一、根因

有两层原因，第一层是上一版「OptiFine 性能配置」自己造成的：

### 1. Fast Render 与 VBO 会替换方块渲染路径

上一版检测到 OptiFine 时会自动写入：

```
ofFastRender:true
ofUseVbo:true
```

这两项在 1.7.10 上会绕过原版的部分渲染流程：

- **Fast Render** 使用 OptiFine 自己的快速方块渲染路径，模组通过 `ISimpleBlockRenderingHandler`
  注册的自定义渲染器经常被跳过或状态不完整 → 方块缺面、整块消失；
- **VBO** 把顶点数据放进 OptiFine 自己的 VBO，但 HBM 的机器/TESR 也直接操作
  `GL_ARRAY_BUFFER`（`HFRWavefrontObjectVBO`），两边的绑定与顶点指针互相干扰 →
  贴图坐标错位、纹理错乱。

HBM 的机器、聚变环、多结构方块几乎全是自定义 ISBRH + TESR，对这两项特别敏感。

### 2. HBM 的 TESR 不保存 GL 状态

HBM 的渲染器只做 `glPushMatrix/glPopMatrix`，不恢复 GL 状态，例如：

- `RenderFusionTorus` 里 `glShadeModel(GL_SMOOTH)`、`glEnable(GL_LIGHTING)` 用完不还原；
- `HFRWavefrontObjectVBO.renderVBO()` 绑定 VBO 后解绑到 0，但顶点指针仍指向 buffer 偏移；
- 部分多结构方块渲染会 `glDepthMask(false)`，异常路径下不会恢复。

原版对这些泄漏比较宽容；OptiFine 会缓存/复用渲染状态，泄漏就会变成可见的错误：
**混合没关 → 半透明；深度写入没恢复 → 后面的方块被裁掉；VBO/指针错位 → 贴图错乱。**

## 二、修复内容

### 1. OptiFine 兼容模式（默认开启）

设置页新增 **OptiFine 兼容模式** 开关（`optifineCompatMode=true`）。兼容模式下写入的是：

| 选项 | 兼容模式 | 纯性能模式（关闭兼容） |
| --- | --- | --- |
| Fast Render | **OFF** | ON |
| VBOs | **OFF** | ON |
| Fast Math | ON | ON |
| Render Regions | ON | ON |
| Smooth World | ON | ON |
| Smooth FPS | OFF | OFF |
| 图形 / AO / 粒子 / 云 | 快速 / 关 / 最少 / 关 | 同左 |
| 渲染距离 | 6–10（配置 64 格时 4） | 同左 |
| 抗锯齿 / 各向异性 | 关 | 关 |

同时会把 `optionsof.txt` 里的 `ofFastRender` / `ofUseVbo` 一并写成 `false`，
保证下次启动 OptiFine 也不会自己再打开。

> `Fast Render` / `VBO` 是启动期开关，**改完必须重启游戏**；其余项即时生效。
> 因此更新后的第一次启动只是把 `optionsof.txt` 改对，**第二次启动**才会真正以兼容配置运行。
> 想省一次重启，可以自己进「视频设置」把 Fast Render 与 VBOs 手动关掉。

### 2. Neodymium 自动停用

Neodymium 和 OptiFine 都要接管区块渲染。虽然 Neodymium 自带 `MixinRenderGlobal_OptiFine`
兼容层，但两者叠加时仍是最不稳的组合。兼容模式检测到
`enableNeodymium=true` + OptiFine 时会自动把它改回 `false`，并在日志里提示重启。

### 3. 每个 TESR 结束时恢复 GL 状态

新增 `MixinTesrStateGuard`（`TileEntityRendererDispatcher.renderTileEntityAt` 的 `RETURN`）+
`GlStateGuard.restoreAfterTesr()`，在**检测到 OptiFine 时**把状态恢复成原版期望值：

```
glColor4f(1,1,1,1)
glDisable(GL_BLEND)              // 半透明
glEnable(GL_ALPHA_TEST); glAlphaFunc(GREATER, 0.1)
glDepthMask(true)                // 缺面/被裁掉
glEnable(GL_CULL_FACE)
glDisable(GL_LIGHTING)
glShadeModel(GL_SMOOTH)
glBindBuffer(GL_ARRAY_BUFFER, 0) // 贴图错乱
关闭 VERTEX/TEXCOORD/NORMAL/COLOR 客户端数组
setActiveTexture(defaultTexUnit)
```

只恢复「默认值」，不改 HBM 渲染期间自己设置的状态；未安装 OptiFine 时该 Mixin 直接跳过。

### 4. 配置版本升级

`optifineProfileVersion` 提到 **2**：已装过旧版的玩家下次启动会自动重新套用一次兼容配置，
不需要手动点按钮，也不会再被旧的 `ofFastRender:true` 拖住。

## 三、验证方式

启动日志应出现（装了 OptiFine 时）：

```
[optifine] detected optifine.Config (version ...)
[optifine] performance profile applied: graphics=fast, ao=off, ..., fastRender=off(compat), ..., vbo=off(compat)
```

并且 `optionsof.txt` 里：

```
ofFastRender:false
ofUseVbo:false
```

游戏内检查：机器的正面/侧面贴图完整、无半透明；聚变环、多结构方块无缺块；
快速移动视角时方块不闪烁。

## 四、如果仍有异常

按顺序排查：

1. **关掉光影**（Shaders）。光影会重写整个渲染管线，HBM 的自定义渲染器基本无法兼容。
2. 设置页确认 **OptiFine 兼容模式 = 开启**，然后点一次「应用 OptiFine 性能配置」。
3. 退出游戏，删除 `optionsof.txt`（OptiFine 会重建默认值），再启动一次。
4. 确认 **Neodymium = 关闭**、**CoreTweaks = 关闭**（两者都默认关闭，且与 OptiFine 有重叠）。
5. 若大范围缺块（尤其是多方块结构只显示一部分），把 OptiFine 的 **渲染区域（Render Regions）** 也关掉再试。
6. 若只有个别方块异常，记录方块名 + 截图，我再针对那个渲染器加状态保护。

## 五、取舍说明

兼容模式会损失一部分 OptiFine 的性能收益（Fast Render / VBO）。这是必要的：
在 1.7.10 上「装了大量自定义渲染模组 + Fast Render/VBO」本身就是已知的高冲突组合。
如果你只玩原版内容、不装 HBM，可以关掉兼容模式换取帧数；装了 HBM 建议保持开启。
