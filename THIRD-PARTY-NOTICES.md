# 第三方组件声明 / Third-Party Notices

HBM-HashUP 以 **GNU General Public License v3.0** 发布（见 [`LICENSE`](LICENSE)）。
本文件列出随发行包分发或运行期依赖的第三方组件，版权归各原作者所有，按各自许可证使用。

> 发行二进制（jar）内附本文件的纯文本版：`META-INF/THIRD-PARTY-NOTICES.txt`。

---

## 一、内嵌进 jar 的组件（bundled）

| 组件 | 版权 | 许可证 | 本项目中的位置 |
| --- | --- | --- | --- |
| CoreTweaks | Copyright (c) 2021 makamys（GTNewHorizons fork） | MIT | `makamys/coretweaks/**` |
| Neodymium | Copyright (C) 2022 makamys | LGPL-3.0（仅第 3 版） | `makamys/neodymium/**` |
| MCLib | Copyright (c) makamys | The Unlicense | `makamys/mclib/core/**`（仅 `init()`） |
| ReactionIndustry 配置/预加载组件 | Copyright (c) 2026 kdSYS | MIT | `com/kdsys/reactionindustry/**` |
| Kryo 5 | Copyright (c) 2014-2023, Esoteric Software LLC | BSD 3-Clause | `com/esotericsoftware/kryo/**` |
| ASM（Kryo 附带） | Copyright (c) 2000-2011 INRIA, France Telecom | BSD 3-Clause | `com/esotericsoftware/asm/**` |
| ReflectASM | Copyright (c) 2008, Nathan Sweet | BSD 3-Clause | `com/esotericsoftware/reflectasm/**` |
| MinLog | Copyright (c) 2008, Nathan Sweet | BSD 3-Clause | `com/esotericsoftware/minlog/**` |
| JNA | Copyright (c) Native Access project | LGPL-2.1 或 Apache-2.0（双许可） | `com/sun/jna/**` |
| Objenesis | Copyright 2006-2022 Joe Walnes, Henri Tremblay, Leonardo Mesquita | Apache-2.0 | `org/objenesis/**` |
| BetterFPS（三角运算算法） | Copyright (c) 2015 Guilherme Chaguri | LGPL-2.1 | `com/hbm/hashup/perf/MathAlgorithm.java`（算法移植，非整包内嵌） |
| Inventory Tweaks 1.59 | Copyright (c) 2011-2013 Marwane Kalam-Alami（Jimeo Wan）、Kobata 及贡献者 | MIT | `com/hbm/hashup/invtweaks/**`（1:1 移植，见下方修改说明） |

### 修改说明

- **CoreTweaks**：移除独立的 `@Mod` 容器，改由 HBM-HashUP 的统一容器驱动；coremod 入口包装为
  `asm.HashUPCorePlugin`；Mixin 配置合并进 MANIFEST 的 `MixinConfigs`。
- **Neodymium**：同样移除独立 `@Mod` 容器；增加渲染距离开关与相关 Mixin；配置改由
  `com.kdsys.reactionindustry.config.RIOptions` 驱动。依据 LGPL-3.0 第 4 条，本项目完整源码随发行提供
  （项目仓库或 `-sources.jar`），你可用修改后的 Neodymium 重新构建。
- **BetterFPS**：仅移植 `me.guichaguri.betterfps.math` 下的 7 种三角算法（Java/Riven/Riven's Half/
  Riven's Full/LibGDX/Taylor/Random），改写为枚举并接入 Mixin，便于运行期切换。
  与原版的差异：① Taylor 算法补了 `[-π, π]` 范围归约（原版角度稍大即发散，不能用于游戏内累加角度）；
  ② 用 `@Overwrite` 替代原版的 ASM 类转换器；③ 去掉了原版的“安装器”与 GUI。
  依据 LGPL-2.1 第 6 条，本项目完整源码随发行提供，算法部分同样可按 LGPL-2.1 单独取用。
- **Inventory Tweaks**：按 1.59-dev-152（modid `inventorytweaks`）的字节码反编译源码逐类移植到
  `com.hbm.hashup.invtweaks`，保留类名与算法（排序规则引擎、物品分类树、自动补货、快捷移动、
  设置界面）。为适配本项目的架构，改动了以下几处：
  ① 去掉上游的 coremod（`ContainerTransformer` / `FMLPlugin` / 访问转换器 `invtweaks_at.cfg`），
  容器识别改为运行期反射（`containers/ContainerSupport`），GUI 受保护字段改用两个 Mixin 访问器；
  ② 去掉上游自建的 `InventoryTweaks` 网络频道与「服务器协作」整理通道，排序一律走原版
  `windowClick`（等价于上游在服务端无支持时的默认路径）；
  ③ 去掉上游自己的 `@Mod` 容器、ModList GUI 工厂与独立的按键注册，改由本模组的生命周期驱动；
  ④ 配置与分类树落在 `config/hbmhashup/invtweaks/`，资源域改为 `hbmhashup`；
  ⑤ 新增中键「复制优先」策略（创造模式物品栏/创造模式指向物品时让位给原版复制）与
  「检测到独立版 Inventory Tweaks 时让位」逻辑。
  上游未提供的修改（排序算法本身）保持原样。

### 非第三方代码

`com/falsepattern/falsetweaks`、`com/falsepattern/rple`、`com/falsepattern/triangulator` 下的
4 个类是**本项目编写的空 API 占位符**（对应可选 mod 的编译期接口），不含第三方实现代码；
运行时由已安装的对应 mod 提供真实类。

---

## 二、运行期依赖（不随 jar 分发）

| 组件 | 版权 | 许可证 | 说明 |
| --- | --- | --- | --- |
| Hbm's Nuclear Tech（`hbm`） | HbMinecraft 及贡献者 | **GPL-3.0** | 本项目是它的 addon，硬依赖；不打包其代码或资源 |
| UniMixins | LegacyModdingMC | The Unlicense（`module-spongemixins`/`module-gtnhmixins` 为 LGPL-3.0，`module-mixinbooterlegacy` 为 LGPL-2.1） | 提供 `org.spongepowered.asm` 运行时，必须安装 |

---

## 三、构建脚手架（不随 jar 分发）

| 组件 | 许可证 | 说明 |
| --- | --- | --- |
| GTNewHorizons ExampleMod 1.7.10 | LGPL-3.0 | Gradle 构建脚本与项目结构 |
| GTNHGradle（`com.gtnewhorizons.gtnhconvention`） | LGPL-3.0 | 构建插件 |

---

## 四、许可证全文

### MIT License（CoreTweaks、ReactionIndustry 组件、Inventory Tweaks 移植）

```
MIT License

Copyright (c) 2021 makamys (CoreTweaks)
Copyright (c) 2026 kdSYS (ReactionIndustry components)
Copyright (c) 2011-2013 Marwane Kalam-Alami (Inventory Tweaks, ported into com/hbm/hashup/invtweaks)

Permission is hereby granted, free of charge, to any person obtaining a copy
of this software and associated documentation files (the "Software"), to deal
in the Software without restriction, including without limitation the rights
to use, copy, modify, merge, publish, distribute, sublicense, and/or sell
copies of the Software, and to permit persons to whom the Software is
furnished to do so, subject to the following conditions:

The above copyright notice and this permission notice shall be included in all
copies or substantial portions of the Software.

THE SOFTWARE IS PROVIDED "AS IS", WITHOUT WARRANTY OF ANY KIND, EXPRESS OR
IMPLIED, INCLUDING BUT NOT LIMITED TO THE WARRANTIES OF MERCHANTABILITY,
FITNESS FOR A PARTICULAR PURPOSE AND NONINFRINGEMENT. IN NO EVENT SHALL THE
AUTHORS OR COPYRIGHT HOLDERS BE LIABLE FOR ANY CLAIM, DAMAGES OR OTHER
LIABILITY, WHETHER IN AN ACTION OF CONTRACT, TORT OR OTHERWISE, ARISING FROM,
OUT OF OR IN CONNECTION WITH THE SOFTWARE OR THE USE OR OTHER DEALINGS IN THE
SOFTWARE.
```

### BSD 3-Clause License（Kryo、ASM、ReflectASM、MinLog）

```
Redistribution and use in source and binary forms, with or without
modification, are permitted provided that the following conditions are met:

1. Redistributions of source code must retain the above copyright notice, this
   list of conditions and the following disclaimer.
2. Redistributions in binary form must reproduce the above copyright notice,
   this list of conditions and the following disclaimer in the documentation
   and/or other materials provided with the distribution.
3. Neither the name of the copyright holder nor the names of its contributors
   may be used to endorse or promote products derived from this software
   without specific prior written permission.

THIS SOFTWARE IS PROVIDED BY THE COPYRIGHT HOLDERS AND CONTRIBUTORS "AS IS"
AND ANY EXPRESS OR IMPLIED WARRANTIES, INCLUDING, BUT NOT LIMITED TO, THE
IMPLIED WARRANTIES OF MERCHANTABILITY AND FITNESS FOR A PARTICULAR PURPOSE ARE
DISCLAIMED. IN NO EVENT SHALL THE COPYRIGHT HOLDER OR CONTRIBUTORS BE LIABLE
FOR ANY DIRECT, INDIRECT, INCIDENTAL, SPECIAL, EXEMPLARY, OR CONSEQUENTIAL
DAMAGES (INCLUDING, BUT NOT LIMITED TO, PROCUREMENT OF SUBSTITUTE GOODS OR
SERVICES; LOSS OF USE, DATA, OR PROFITS; OR BUSINESS INTERRUPTION) HOWEVER
CAUSED AND ON ANY THEORY OF LIABILITY, WHETHER IN CONTRACT, STRICT LIABILITY,
OR TORT (INCLUDING NEGLIGENCE OR OTHERWISE) ARISING IN ANY WAY OUT OF THE USE
OF THIS SOFTWARE, EVEN IF ADVISED OF THE POSSIBILITY OF SUCH DAMAGE.
```

### Apache License 2.0（Objenesis）

完整文本见 jar 内 `META-INF/AL2.0`，或 <https://www.apache.org/licenses/LICENSE-2.0>。

### GNU LGPL v3（Neodymium）

```
Neodymium
Copyright (C) 2022 makamys

This program is free software: you can redistribute it and/or modify it under
the terms of the GNU Lesser General Public License as published by the Free
Software Foundation, only version 3 of the License.

This program is distributed in the hope that it will be useful, but WITHOUT
ANY WARRANTY; without even the implied warranty of MERCHANTABILITY or FITNESS
FOR A PARTICULAR PURPOSE. See the GNU General Public License for more details.
```

LGPL-3.0 完整条款：<https://www.gnu.org/licenses/lgpl-3.0.txt>；
其引用的 GPL-3.0 全文见本项目根目录 [`LICENSE`](LICENSE)。

### BetterFPS（LGPL-2.1）

```
BetterFPS
Copyright (c) 2015 Guilherme Chaguri
https://github.com/Guichaguri/BetterFps

This library is free software; you can redistribute it and/or
modify it under the terms of the GNU Lesser General Public
License as published by the Free Software Foundation; either
version 2.1 of the License, or (at your option) any later version.

This library is distributed in the hope that it will be useful,
but WITHOUT ANY WARRANTY; without even the implied warranty of
MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the GNU
Lesser General Public License for more details.
```

LGPL-2.1 完整条款见 jar 内 `META-INF/licenses/LGPL-2.1.txt`，
或 <https://www.gnu.org/licenses/old-licenses/lgpl-2.1.html>。

### JNA（LGPL-2.1 或 Apache-2.0）

本项目按 **LGPL-2.1** 使用 JNA。完整文本见 jar 内 `META-INF/LGPL2.1`，
或 <https://www.gnu.org/licenses/old-licenses/lgpl-2.1.html>。

---

## 五、免责

本声明按「尽力准确」原则编写；如与上游许可证原文有出入，以上游原文为准。
若你是上述组件的权利人并认为本项目的使用不当，请通过项目仓库 Issue 联系，我们会及时处理。
