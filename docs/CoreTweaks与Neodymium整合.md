# CoreTweaks / Neodymium 整合说明

把 `OriginalSrc/src` 中的 **CoreTweaks** 与 **Neodymium** 两个组件整合进 HBM-HashUP，
**不含** ReactionIndustry 主 mod（方块、物品、渲染器、GUI 均未引入）。

> 注：`OriginalSrc/` 原始参考目录已在项目清理中移除；整合后的源码现位于
> `src/main/java/makamys/` 与 `src/main/java/com/kdsys/`，上游来源见
> [`THIRD-PARTY-NOTICES.md`](../THIRD-PARTY-NOTICES.md)。

## 决策（按用户选择）

| 项目 | 选择 |
|---|---|
| 引导方式 | 完整 coremod（FMLCorePlugin），保留全部早期 ASM 优化 |
| 默认状态 | 默认关闭，可在配置文件开启 |
| Mod 身份 | 并入 HashUP，不新增 mod 条目（模组列表仍只有 `hbmhashup`） |

## 整合后的运行方式

- 两者被改造成 ReactionIndustry 的内部部件（无独立 `@Mod`，生命周期由主类转发）。
  整合后由 `com.hbm.hashup.integrations.IntegratedTweaks` 承担同样的转发职责，
  HashUP 主类在各 FML 阶段调用它。
- 开关文件：`config/hbmhashup-integrations.properties`
  - `enableCoreTweaks=false`（默认）
  - `enableNeodymium=false`（默认）
  - 改动后需重启生效（因为 coremod / mixin 阶段读取）。
- Neodymium 是纯客户端组件，通过反射创建（`NeodymiumBootstrap`），专用服务器不会加载其客户端类。
- CoreTweaks 的 coremod 入口是 `com.hbm.hashup.asm.HashUPCorePlugin`（薄包装，委托原 `CoreTweaksPlugin`），
  关闭时不注册任何 ASM transformer。

## 源码与资源改动

源码（保留原包名）：
- `src/main/java/makamys/coretweaks/**`（104 个类）
- `src/main/java/makamys/neodymium/**`（48 个类）
- `src/main/java/com/kdsys/reactionindustry/config/RIOptions.java`（配置文件名改为 `hbmhashup-integrations.properties`）
- `src/main/java/com/hbm/hashup/integrations/{IntegratedTweaks,NeodymiumBootstrap}.java`（新增桥接）
- `src/main/java/com/hbm/hashup/asm/HashUPCorePlugin.java`（新增 coremod 入口）

编译期兼容 stub（不进入最终 jar 或仅提供可选 API 占位）：
- `src/main/java/makamys/mclib/core/{MCLib,MCLibModules}.java` — MCLib 只用到 `init()`，空实现
- `src/main/java/com/falsepattern/**` — Triangulator/FalseTweaks/RPLE 的可选 API，运行时由 `Loader.isModLoaded` 检测，未安装时不会调用
- `libs/stubs/fastcraft-stub.jar`（由 `.tmp-stubs/` 生成，`compileOnly`）— 让 Mixin 注解处理器解析 fastcraft 的 `@Redirect` 目标，不打进 jar，避免与真实 FastCraft 冲突
- 源码中 kryo 的 import 从 shadow 后的 `com.esotericsoftware.kryo.kryo5.*` 改回原始 `com.esotericsoftware.kryo.*`（对应 Maven `kryo:5.6.0`）

资源：
- `assets/coretweaks/lang/*.lang`、`shaders/chunk.{frag,vert}`
- `META-INF/{coretweaks,neodymium}_at.cfg`（AT）
- 5 个第三方 mixin JSON（`coretweaks*.mixin.json`、`neodymium*.mixin.json`），refmap 统一为 `mixins.hbmhashup.refmap.json`
- `LICENSE`、`THIRD-PARTY-NOTICES.txt`（保留原作者许可）

构建配置：
- `gradle.properties`：`coreModClass=asm.HashUPCorePlugin`、`accessTransformersFile=coretweaks_at.cfg neodymium_at.cfg`
- `dependencies.gradle`：新增 lombok（compileOnly+annotationProcessor）、kryo 5.6.0（shadow）、fastcraft stub（compileOnly）
- `build.gradle.kts`：`jar` 与 `shadowJar` 两个任务的 MANIFEST `MixinConfigs` 追加 5 个第三方配置（逗号分隔）
- `.gitignore`：忽略 `.tmp-stubs/`

## 验证结果

编译与打包：
- `./gradlew build -x spotlessCheck` 成功（仅 6 个无害警告：fastcraft/LWJGL/OptiFine 可选注入点）
- 最终 jar 的 MANIFEST 正确包含：
  - `FMLCorePlugin: com.hbm.hashup.asm.HashUPCorePlugin`
  - `FMLAT: coretweaks_at.cfg neodymium_at.cfg`
  - `MixinConfigs: mixins.hbmhashup.json,coretweaks.mixin.json,coretweaks-init.mixin.json,coretweaks-preinit.mixin.json,neodymium.mixin.json,neodymium-init.mixin.json`
- refmap 包含所有第三方 mixin 的映射
- `fastcraft/ab.class` 未进入最终 jar（确认 compileOnly）

运行时（客户端实测，两种开关状态）：
- 默认关闭：coremod 被识别并注入 location；两个 MixinConfigPlugin 报告 disabled 并跳过所有 mixin；
  `LoadedMods` 仅 `[... hbmhashup, hbm ...]`（无新增条目）；声音引擎正常启动，无致命异常。
- 开启后：`Instantiating CoreTweaksPlugin`、`Adding transformer exclusions`（coremod 早期 init 生效）；
  `IntegratedTweaks` 报告两者 enabled；日志确认 `coretweaks.mixin.json:tweak.crashhandler.MixinMinecraft from mod hbmhashup`
  成功注入；声音引擎正常启动，无致命异常。
- 音频热插拔、语言补丁等 HashUP 原有功能无回归。

## 已知限制

- fastcraft 优化 mixin 依赖 stub 提供编译期目标；若真装 FastCraft 1.23/1.25，运行时由真实类提供，stub 不打包，无冲突。
- 未安装 Triangulator/FalseTweaks/RPLE 时，Neodymium 的对应兼容代码不会执行（stub 只是编译占位）。
- 第三方组件的完整功能（如 Neodymium 的光影/VBO 渲染）未在带 OptiFine 的环境下实测，仅验证了加载与注入链路。
