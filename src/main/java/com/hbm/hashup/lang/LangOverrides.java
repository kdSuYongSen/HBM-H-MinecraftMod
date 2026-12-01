package com.hbm.hashup.lang;

import java.util.List;
import java.util.Map;

/**
 * 对 HBM 自带但仍是英文原文的少数描述键做运行时覆盖。
 *
 * <p>这些键 HBM 自己的 zh_CN.lang 里存在（值为英文），无法通过资源域补丁覆盖
 * （hbm 域在 hbmhashup 之后加载）。因此由 {@code MixinLocaleOverrides} 在语言加载
 * 完成后调用本类做最终覆盖。只收录确实需要翻译的描述性文本。</p>
 */
public final class LangOverrides {

    private LangOverrides() {}

    /** zh_CN 下要覆盖的键 -> 中文译文。 */
    private static final String[][] ZH_CN = {
        { "tile.machine_rtg_purple.name", "反物质湮灭发电机" },
        { "item.memory.name", "记忆存储卡" },
    };

    /**
     * @param table   Locale 的翻译表（field_135032_a）
     * @param languages MC 传入的语言列表，形如 [en_US, zh_CN]，末尾为目标语言
     */
    public static void applyTo(Map<String, String> table, List<String> languages) {
        if (table == null || languages == null || languages.isEmpty()) {
            return;
        }
        String target = String.valueOf(languages.get(languages.size() - 1));
        if ("zh_CN".equalsIgnoreCase(target) || "zh".equalsIgnoreCase(target)) {
            for (String[] pair : ZH_CN) {
                table.put(pair[0], pair[1]);
            }
        }
    }
}
