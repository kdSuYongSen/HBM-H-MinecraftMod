package com.hbm.hashup;

import com.hbm.hashup.manual.CjkWrapper;
import com.hbm.hashup.manual.ManualZhTable;
import com.hbm.qmaw.QMAWLoader;
import com.hbm.qmaw.QuickManualAndWiki;

import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import cpw.mods.fml.common.gameevent.TickEvent;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.client.resources.I18n;
import net.minecraft.util.StatCollector;

/**
 * 调试用语言补丁探针：仅在 Config.debugLogging 开启时工作。
 *
 * 客户端启动约 100 tick 后，对若干「补丁键」调用原版翻译接口并打印结果。
 * 若补丁生效，日志应显示中文译文而非原始键名，用于确认
 * assets/hbmhashup/lang/ 被 MC 1.7.10 的资源域加载器正确合并。
 *
 * 不打补丁时这些键在原版 HBM 中缺失，StatCollector 会原样返回键名。
 */
@SideOnly(Side.CLIENT)
public final class LanguagePatchProbe {

    // 补丁中的代表性键（zh_CN 人工译文），覆盖不同类别
    private static final String[] SAMPLE_KEYS = {
        "tile.network_separator.name",       // 网络分离器
        "item.rtty_card.name",               // RTTY 卡 (2 级)
        "satellite.ready",                   // 就绪
        "item.pile_rod.thorium_fuel.name",   // 芝加哥堆钍燃料棒
        // 本次新增：GUI 文案键 + HBM 残留未译修正键
        "hbmhashup.notice.title",            // HBM-HashUP
        "hbmhashup.settings.viewDistance",   // 实体渲染距离
        "hbmhashup.notice.dontShowAgain",    // 不再提示
        "tile.machine_rtg_purple.name",      // 反物质湮灭发电机
        "item.memory.name",                  // 记忆存储卡
        // F1 介绍界面（guide book）代表性键，用于确认仍是英文时定位缺失项
        "book.starter.cover",
        "book.starter.title1",
        "book.starter.page1",
        "book.error.title1",
        "book.error.page1",
        "book.rbmk.title1",
        "book.rbmk.page1",
        "upgrade.gui.title"
    };

    private int ticks;
    private boolean done;

    @SubscribeEvent
    public void onClientTick(TickEvent.ClientTickEvent event) {
        if (done || event.phase != TickEvent.Phase.END) return;
        if (!Config.debugLogging) { done = true; return; }
        if (++ticks < 100) return;

        done = true;
        HashUP.LOG.info("[lang-probe] active language reports these patched keys:");
        for (String key : SAMPLE_KEYS) {
            // 1.7.10 两条翻译入口都试，确认与资源域合并一致
            String viaStat = StatCollector.translateToLocal(key);
            String viaI18n = I18n.format(key);
            HashUP.LOG.info("[lang-probe] {}: StatCollector='{}' I18n='{}'", key, viaStat, viaI18n);
        }

        // F1 手册正文注入校验：确认已翻译条目的 zh_CN content 已进入 QMAW 条目
        String[] manualNames = {
            "Spy Satellite", "Satellite", "Chicago Pile", "Chicago Pile Operation", "Large Coil",
            // 本次新增：覆盖各类别，确认批量注入生效
            "Fuels", "Steam", "Redstone-over-Radio Terminal",
            "Automatic Thresher", "Fluid Identification", "Template:Oil"
        };
        for (String name : manualNames) {
            QuickManualAndWiki page = QMAWLoader.qmaw.get(name);
            String zh = page == null ? null : page.contents.get("zh_CN");
            boolean ok = zh != null && ManualZhTable.content(name) != null && zh.equals(ManualZhTable.content(name));
            HashUP.LOG.info("[manual-probe] {} -> zh_CN injected={}, len={}", name, ok, zh == null ? 0 : zh.length());
        }

        // 多语言注入校验：10 个语言代码下该条目 content 的长度（null 表示无该语言）
        String[] langs = {
            "en_US", "ru_RU", "zh_CN", "de_DE", "fr_FR", "it_IT", "ja_JP", "pl_PL", "pt_BR", "uk_UA"
        };
        for (String name : new String[] { "Fuels", "Satellite", "Chicago Pile", "Template:Oil" }) {
            QuickManualAndWiki page = QMAWLoader.qmaw.get(name);
            if (page == null) continue;
            StringBuilder sb = new StringBuilder();
            for (String lang : langs) {
                String c = page.contents.get(lang);
                sb.append(lang).append('=').append(c == null ? "null" : String.valueOf(c.length())).append(' ');
            }
            HashUP.LOG.info("[manual-lang] {} -> {}", name, sb.toString().trim());
        }

        // CJK 换行验证：对中文正文按 311px 断行，确认插入了 <br>
        QuickManualAndWiki wrapPage = QMAWLoader.qmaw.get("Orbital Precision Laser");
        String wrapText = wrapPage == null ? null : wrapPage.contents.get("zh_CN");
        if (wrapText != null) {
            String wrapped = CjkWrapper.wrap(wrapText, 311);
            HashUP.LOG.info("[wrap-probe] <br> {} -> {}, len {} -> {}",
                count(wrapText, "<br>"), count(wrapped, "<br>"), wrapText.length(), wrapped.length());
        }

        dumpHiddenContent();
    }

    /** 枚举 HBM 下「不属于任何创造标签」的方块与物品，输出清单供筛选。 */
    @SuppressWarnings("unchecked")
    private static void dumpHiddenContent() {
        int hiddenBlocks = 0;
        int hiddenItems = 0;
        try {
            for (Object key : net.minecraft.block.Block.blockRegistry.getKeys()) {
                net.minecraft.block.Block block = (net.minecraft.block.Block) net.minecraft.block.Block.blockRegistry
                    .getObject(key);
                if (block == null) continue;
                String name = net.minecraft.block.Block.blockRegistry.getNameForObject(block);
                if (name == null || !name.startsWith("hbm:")) continue;
                net.minecraft.item.ItemStack stack = new net.minecraft.item.ItemStack(block);
                net.minecraft.item.Item item = stack.getItem();
                if (item != null && item.getCreativeTab() == null) {
                    hiddenBlocks++;
                    HashUP.LOG.info("[hidden-probe] BLOCK {} | {}", name, stack.getDisplayName());
                }
            }
            for (Object key : net.minecraft.item.Item.itemRegistry.getKeys()) {
                net.minecraft.item.Item item = (net.minecraft.item.Item) net.minecraft.item.Item.itemRegistry
                    .getObject(key);
                if (item == null) continue;
                String name = net.minecraft.item.Item.itemRegistry.getNameForObject(item);
                if (name == null || !name.startsWith("hbm:")) continue;
                if (item.getCreativeTab() == null) {
                    hiddenItems++;
                    HashUP.LOG.info("[hidden-probe] ITEM {} | {}",
                        name, item.getItemStackDisplayName(new net.minecraft.item.ItemStack(item)));
                }
            }
        } catch (Throwable t) {
            HashUP.LOG.warn("[hidden-probe] dump failed", t);
        }
        HashUP.LOG.info("[hidden-probe] totals: blocks={}, items={}", hiddenBlocks, hiddenItems);
    }

    private static int count(String s, String sub) {
        int c = 0, i = 0;
        while ((i = s.indexOf(sub, i)) != -1) {
            c++;
            i += sub.length();
        }
        return c;
    }
}
