# HBM 语言键补全补丁

HashUP 作为 HBM 的 addon（`required-after:hbm`），HBM 本体由玩家运行时提供。本补丁随 HashUP 一起发布，用于补全 HBM 各语言包相对其英文原文缺失的翻译键。

## 问题

HBM 1.0.27_X5863 的语言文件各语言完整度差异很大：以 en_US 的 6577 个键为基准，`ru_RU` 缺 464、`zh_CN` 缺 46、`de_DE` 缺 1484……其中一批是 HBM 后续版本新增内容（联盟号火箭、卫星/RoR、钍燃料棒、RTTY 卡、炭疽细菌等），旧语言包普遍没跟上，游戏里会显示成英文键名。

## 为什么能安全补全

MC 1.7.10 的 `Locale.loadLocaleDataFiles`（`net/minecraft/client/resources/Locale.java`）会遍历**所有资源域**，把每个域的 `assets/<domain>/lang/<locale>.lang` 依次 `put` 进同一张表，后加载者覆盖先加载者；并且**先加载 en_US**（天然兜底），再加载当前语言。

资源域按 mod 加载顺序存入 `LinkedHashSet`。HashUP 依赖 `required-after:hbm`，因此补丁域 `hbmhashup` 在 `hbm` **之后**加载，同键会覆盖 HBM 自带译文——所以：

> 补丁**只收录 HBM 在该语言中确实没有的键**，绝不重复 HBM 已有的键。

已逐语言校验：补丁键与 HBM 自带键的**交集为 0**。语言文件由资源域自动发现，无需在 mcmod.info 注册。

## 收录内容（只收录真实译文，不造英文占位）

| 语言 | 补丁条目 | 人工译文 | 来源说明 |
|------|---------:|---------:|----------|
| zh_CN | 63 | 63 | 全部人工翻译 |
| de_DE | 47 | 47 | 人工译文（只取该语言确实缺的键） |
| fr_FR | 63 | 63 | 人工译文 |
| it_IT | 63 | 63 | 人工译文 |
| ja_JP | 36 | 36 | 人工译文 |
| pl_PL | 63 | 63 | 人工译文 |
| pt_BR | 63 | 63 | 人工译文 |
| ru_RU | 20 | 20 | 人工译文 |
| uk_UA | 32 | 32 | 人工译文 |
| en_US | 17 | 0 | 上游 master 新增的 17 个键（英文原文） |

合计 **467 条**真实译文。人工译文覆盖各语言普遍缺失的 63 个「新内容」键，保留 `§` 颜色码、`%s` 占位符和 HBM tooltip 换行符 `$`。

其余缺失键（如 fr_FR 相对权威键集还缺 5331 个）在 HBM 上游本身也无译文，MC 会自动回退 en_US 显示英文。这里**刻意不写英文占位**：一旦玩家升级到补齐了这些译文的新版 HBM，英文占位会反过来覆盖 HBM 的正版译文。

## 运行时验证（已实测）

`Config.debugLogging=true` + 客户端语言设为 zh_CN 启动，内置的 `LanguagePatchProbe`（调试探针，100 tick 后一次性输出）日志：

```
[hbmhashup]: [lang-probe] tile.network_separator.name: StatCollector='网络分离器' I18n='网络分离器'
[hbmhashup]: [lang-probe] item.rtty_card.name: StatCollector='RTTY 卡 (2 级)' I18n='RTTY 卡 (2 级)'
[hbmhashup]: [lang-probe] satellite.ready: StatCollector='就绪' I18n='就绪'
[hbmhashup]: [lang-probe] item.pile_rod.thorium_fuel.name: StatCollector='芝加哥堆钍燃料棒' I18n='芝加哥堆钍燃料棒'
```

这 4 个键在原版 HBM zh_CN 中**均缺失**（本来会显示原始键名），现经补丁在两条官方翻译入口下都返回正确中文，证明资源域合并生效。验证后 `debugLogging` 已还原为 false，探针在正常游玩时不输出。

## 文件布局

```
src/main/resources/assets/hbmhashup/lang/
  en_US.lang  de_DE.lang  fr_FR.lang  it_IT.lang  ja_JP.lang
  pl_PL.lang  pt_BR.lang  ru_RU.lang  uk_UA.lang  zh_CN.lang
```

## 再生成

上游语言文件（`.tmp-lang/`，已 gitignore）从官方仓库拉取：

```bash
mkdir -p .tmp-lang
for f in de_DE en_US fr_FR it_IT ja_JP pl_PL pt_BR ru_RU test uk_UA zh_CN; do
  curl -sL "https://raw.githubusercontent.com/HbmMods/Hbm-s-Nuclear-Tech-GIT/master/src/main/resources/assets/hbm/lang/${f}.lang" \
    -o ".tmp-lang/${f}.lang"
done
python3 tools/补全HBM语言键.py
```

- `tools/补全HBM语言键.py`：读取本地参考语言包 + 上游语言包，按「只补缺失键」原则生成补丁。
- `tools/hbm_lang_manual.py`：63 个新内容键 × 9 种语言的人工译文表，带数量一致性断言。
- `tools/hbm_lang_gui.py`：HashUP GUI 的 18 个文案键 × 10 种语言（启动提示与设置界面）。

> **补充（本项目后续功能）：** HBM 自带 zh_CN 中仍有少数键是英文原文（如
> `tile.machine_rtg_purple.name`、`item.memory.name`）。由于这些键 HBM 自身有定义，
> 且 hbm 资源域晚于 hbmhashup 加载，语言补丁域无法覆盖它们。改由
> `com.hbm.hashup.mixin.client.MixinLocaleOverrides` 在 `Locale.loadLocaleDataFiles` 的
> TAIL 注入，用 `com.hbm.hashup.lang.LangOverrides` 做最终覆盖。详见
> `docs/启动优化提示与超视距.md` 第四节。

上游源：<https://github.com/HbmMods/Hbm-s-Nuclear-Tech-GIT>（master，2025-02）。
