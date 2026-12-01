package com.hbm.hashup.content;

import com.hbm.hashup.HashUP;
import com.hbm.main.MainRegistry;
import com.kdsys.reactionindustry.config.RIOptions;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.block.Block;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.item.Item;
import net.minecraft.item.ItemBlock;
import net.minecraft.item.ItemStack;

/**
 * 按配置把 HBM 中被隐藏的方块 / 物品重新加入创造模式标签页。
 *
 * <p>HBM 的「隐藏」本质是这些注册项的 {@code CreativeTabs} 为 {@code null}
 * （{@code setCreativeTab(null)} 或从未设置），创造模式遍历 registry 时会被跳过。
 * 运行时枚举 {@code Block/Item} registry，把 {@code hbm:} 命名空间下仍为 {@code null}
 * 的项按启发式归入 HBM 自己的标签页即可恢复显示。</p>
 *
 * <p>{@link ItemBlock} 的 {@code getCreativeTab()} 会动态返回所在方块的 tab，
 * 所以只需设置方块，对应的 ItemBlock 会自动跟随，不必重复处理。</p>
 *
 * <p>该动作发生在 {@code postInit}，创造标签页在每次打开时动态构建，因此立即生效；
 * 但配置项本身在启动时读取，切换开关后需要重启游戏。</p>
 */
@SideOnly(Side.CLIENT)
public final class HiddenContentRestorer {

    /** 记录被修改前的创造标签，支持运行时开关来回切换。 */
    private static final Map<Block, CreativeTabs> ORIGINAL_BLOCKS = new HashMap<>();
    private static final Map<Item, CreativeTabs> ORIGINAL_ITEMS = new HashMap<>();

    private HiddenContentRestorer() {}

    @SuppressWarnings("unchecked")
    public static void applyIfEnabled() {
        if (!RIOptions.showHiddenContent()) {
            restore();
            HashUP.LOG.info("[hidden] showHiddenContent=false, HBM hidden content stays hidden");
            return;
        }

        int restoredBlocks = 0;
        int restoredItems = 0;
        int skippedInvisible = 0;
        List<Object[]> restored = new ArrayList<Object[]>();

        try {
            for (Object key : Block.blockRegistry.getKeys()) {
                Block block = (Block) Block.blockRegistry.getObject(key);
                if (block == null) {
                    continue;
                }
                String name = String.valueOf(Block.blockRegistry.getNameForObject(block));
                if (!name.startsWith("hbm:")) {
                    continue;
                }
                // 只处理当前确实隐藏的（对应 ItemBlock 的 tab 为 null）
                Item item = Item.getItemFromBlock(block);
                if (item == null || item.getCreativeTab() != null) {
                    continue;
                }
                // 光束类方块没有图标（纯渲染辅助），放回创造栏只会显示成空白格，直接跳过
                if (name.endsWith("_beam")) {
                    skippedInvisible++;
                    continue;
                }
                if (!ORIGINAL_BLOCKS.containsKey(block)) {
                    ORIGINAL_BLOCKS.put(block, block.getCreativeTabToDisplayOn());
                }
                block.setCreativeTab(classifyBlock(name));
                restoredBlocks++;
                restored.add(new Object[] { name, item, block.getCreativeTabToDisplayOn() });
            }

            for (Object key : Item.itemRegistry.getKeys()) {
                Item item = (Item) Item.itemRegistry.getObject(key);
                if (item == null || item instanceof ItemBlock) {
                    continue;
                }
                String name = String.valueOf(Item.itemRegistry.getNameForObject(item));
                if (!name.startsWith("hbm:")) {
                    continue;
                }
                if (item.getCreativeTab() != null) {
                    continue;
                }
                if (!ORIGINAL_ITEMS.containsKey(item)) {
                    ORIGINAL_ITEMS.put(item, item.getCreativeTab());
                }
                item.setCreativeTab(classifyItem(name));
                restoredItems++;
                restored.add(new Object[] { name, item, item.getCreativeTab() });
            }
        } catch (Throwable t) {
            HashUP.LOG.warn("[hidden] failed while restoring hidden content", t);
        }

        HashUP.LOG.info("[hidden] restored {} hidden blocks + {} hidden items into creative tabs ({} invisible skipped)",
            restoredBlocks, restoredItems, skippedInvisible);

        if (com.hbm.hashup.Config.debugLogging) {
            probeRestored(restored);
        }
    }

    /**
     * 调试用：检查「已经归入标签页」的条目是不是真的能产出物品堆。
     * 有些条目虽然 tab 不为 null，但 getSubItems 产出为空（没有任何可显示的 stack），
     * 表现就是玩家看到「隐藏物品没显示」。
     */
    private static void probeRestored(List<Object[]> restored) {
        int empty = 0;
        int noIcon = 0;
        int checked = 0;
        for (Object[] row : restored) {
            String name = (String) row[0];
            Item item = (Item) row[1];
            CreativeTabs tab = (CreativeTabs) row[2];
            if (item == null) {
                HashUP.LOG.info("[hidden-probe] NO_ITEM {}", name);
                continue;
            }
            List<ItemStack> stacks = new ArrayList<ItemStack>();
            try {
                item.getSubItems(item, tab, stacks);
            } catch (Throwable t) {
                HashUP.LOG.warn("[hidden-probe] getSubItems failed for {}", name, t);
                continue;
            }
            checked++;
            if (stacks.isEmpty()) {
                empty++;
                HashUP.LOG.info("[hidden-probe] EMPTY {} ({})", name, item.getClass().getSimpleName());
                continue;
            }
            try {
                if (item.getIconFromDamage(stacks.get(0).getItemDamage()) == null) {
                    noIcon++;
                    HashUP.LOG.info("[hidden-probe] NO_ICON {} dmg={}", name, stacks.get(0).getItemDamage());
                }
            } catch (Throwable ignored) {
                // 取图标失败不影响结论
            }
        }
        HashUP.LOG.info("[hidden-probe] checked={} empty={} noIcon={}", checked, empty, noIcon);
    }

    /** 关闭开关时恢复原始（隐藏）状态。 */
    private static void restore() {
        if (ORIGINAL_BLOCKS.isEmpty() && ORIGINAL_ITEMS.isEmpty()) {
            return;
        }
        for (Map.Entry<Block, CreativeTabs> entry : ORIGINAL_BLOCKS.entrySet()) {
            entry.getKey().setCreativeTab(entry.getValue());
        }
        for (Map.Entry<Item, CreativeTabs> entry : ORIGINAL_ITEMS.entrySet()) {
            entry.getKey().setCreativeTab(entry.getValue());
        }
        HashUP.LOG.info("[hidden] reverted creative tabs for {} blocks + {} items",
            ORIGINAL_BLOCKS.size(), ORIGINAL_ITEMS.size());
        ORIGINAL_BLOCKS.clear();
        ORIGINAL_ITEMS.clear();
    }

    /** 按名称归入 HBM 的标签页：机器/核弹/导弹单独分出，其余方块归 BlockTab。 */
    private static CreativeTabs classifyBlock(String name) {
        String n = name.toLowerCase();
        if (n.contains("missile") || n.contains("launch_table") || n.contains("launchpad")) {
            return MainRegistry.missileTab;
        }
        if (n.contains("nuke") || n.contains("bomb")) {
            return MainRegistry.nukeTab;
        }
        if (n.contains("machine")
            || n.contains("fusion")
            || n.contains("pwr")
            || n.contains("icf")
            || n.contains("pile")
            || n.contains("conveyor")
            || n.contains("piston")
            || n.contains("fluid_pump")
            || n.contains("cable")
            || n.contains("pedestal")
            || n.contains("seal_hatch")
            || n.contains("crate")
            || n.contains("barricade")
            || n.contains("controller")
            || n.contains("disturber")
            || n.contains("zirnox")
            || n.contains("oil_pipe")) {
            return MainRegistry.machineTab;
        }
        return MainRegistry.blockTab;
    }

    /** 武器/弹药 → WeaponTab，导弹部件 → MissileTab，食物/药品 → ConsumableTab，其余 → PartsTab。 */
    private static CreativeTabs classifyItem(String name) {
        String n = name.toLowerCase();
        if (n.contains("gun_") || n.contains("ammo_") || n.contains("weapon_mod")) {
            return MainRegistry.weaponTab;
        }
        if (n.contains("missile") || n.contains("mp_fuselage")) {
            return MainRegistry.missileTab;
        }
        if (n.contains("apple") || n.contains("syringe") || n.contains("bottle")) {
            return MainRegistry.consumableTab;
        }
        return MainRegistry.partsTab;
    }
}
