package com.hbm.hashup.legacy.fusion;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import net.minecraft.block.Block;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.world.World;

/**
 * 按模板把整座聚变堆「打印」出来：先查材料，再扣物品，最后放方块。
 *
 * <p>
 * 规则：</p>
 * <ul>
 *   <li>已经是正确方块的格子跳过（也不扣材料）；</li>
 *   <li>空位 / 可替换方块（草、雪层之类）才放；被别的方块占住的格子算「阻塞」，不动它，
 *       只统计数量给玩家提示——避免把玩家的箱子、线缆直接覆盖掉；</li>
 *   <li>创造模式不检查也不扣材料；生存模式按「每种方块差多少个」逐项核对背包；</li>
 *   <li>舱门按位置算出朝向元数据（2/3/4/5），和手工摆放一致。</li>
 * </ul>
 */
public final class FusionBuilder {

    private FusionBuilder() {}

    /** 建造结果，交给调用方组织聊天提示。 */
    public static final class Result {

        /** 实际放置的方块数。 */
        public int placed;
        /** 被其它方块占住、没能放置的格子数。 */
        public int blocked;
        /** 本来就正确的格子数。 */
        public int already;
        /** 创造模式（没扣材料）。 */
        public boolean creative;
        /** 结构已完整，什么都没做。 */
        public boolean nothingToDo;
        /** 缺少的材料：方块 -> 还差多少个（只有生存模式会填）。 */
        public final Map<Block, Integer> missing = new LinkedHashMap<Block, Integer>();

        public boolean success() {
            return this.missing.isEmpty() && !this.nothingToDo;
        }
    }

    public static Result build(World world, int coreX, int coreY, int coreZ, EntityPlayer player) {
        Result result = new Result();
        result.creative = player.capabilities.isCreativeMode;

        List<int[]> pending = new ArrayList<int[]>();
        Map<Block, Integer> need = new LinkedHashMap<Block, Integer>();

        for (int layer = 0; layer < 5; layer++) {
            for (int dx = 0; dx < 17; dx++) {
                for (int dz = 0; dz < 17; dz++) {
                    char c = FusionStructure.characterAt(layer, dx, dz);
                    if (c == ' ') {
                        continue;
                    }
                    Block expected = FusionStructure.blockFor(c);
                    if (expected == null) {
                        continue;
                    }
                    int wx = coreX + dx - FusionStructure.CORE_X;
                    int wy = coreY + layer - FusionStructure.CORE_LAYER;
                    int wz = coreZ + dz - FusionStructure.CORE_Z;

                    if (world.getBlock(wx, wy, wz) == expected) {
                        result.already++;
                        continue;
                    }
                    Block current = world.getBlock(wx, wy, wz);
                    if (!current.isAir(world, wx, wy, wz) && !current.isReplaceable(world, wx, wy, wz)) {
                        result.blocked++;
                        continue;
                    }
                    pending.add(new int[] { wx, wy, wz, layer, dx, dz });
                    Integer have = need.get(expected);
                    need.put(expected, have == null ? 1 : have + 1);
                }
            }
        }

        if (pending.isEmpty()) {
            result.nothingToDo = true;
            return result;
        }

        if (!result.creative) {
            for (Map.Entry<Block, Integer> entry : need.entrySet()) {
                int have = countInInventory(player, entry.getKey());
                if (have < entry.getValue()) {
                    result.missing.put(entry.getKey(), entry.getValue() - have);
                }
            }
            if (!result.missing.isEmpty()) {
                return result;
            }
        }

        for (int[] cell : pending) {
            char c = FusionStructure.characterAt(cell[3], cell[4], cell[5]);
            Block expected = FusionStructure.blockFor(c);
            int meta = c == 'A' ? hatchMeta(cell[4], cell[5]) : 0;
            // flag 2 = 变更发给客户端，但不触发邻居更新（避免 685 次连锁更新）
            world.setBlock(cell[0], cell[1], cell[2], expected, meta, 2);
            result.placed++;
            if (!result.creative) {
                consume(player, expected, 1);
            }
        }
        return result;
    }

    /**
     * 舱门朝向：正面朝外，和 {@link BlockLegacyFusionHatch} 的 2/3/4/5 对应。
     *
     * <p>
     * 注意入参是<b>模板索引</b>（0..16，核心在 8），不是以核心为原点的偏移量；
     * 之前按"dx==0"判方向，等于永远匹配不到，结果所有舱门都拿到 meta 0（朝北的默认面）。
     * </p>
     */
    public static int hatchMeta(int dx, int dz) {
        if (dx == FusionStructure.CORE_X && dz < FusionStructure.CORE_Z) {
            return 2;
        }
        if (dx == FusionStructure.CORE_X && dz > FusionStructure.CORE_Z) {
            return 3;
        }
        if (dz == FusionStructure.CORE_Z && dx < FusionStructure.CORE_X) {
            return 4;
        }
        if (dz == FusionStructure.CORE_Z && dx > FusionStructure.CORE_X) {
            return 5;
        }
        return 0;
    }

    // ------------------------------------------------------------------ 背包

    private static int countInInventory(EntityPlayer player, Block block) {
        Item item = Item.getItemFromBlock(block);
        if (item == null) {
            return 0;
        }
        int count = 0;
        for (ItemStack stack : player.inventory.mainInventory) {
            if (stack != null && stack.getItem() == item && stack.getItemDamage() == 0) {
                count += stack.stackSize;
            }
        }
        return count;
    }

    private static void consume(EntityPlayer player, Block block, int amount) {
        Item item = Item.getItemFromBlock(block);
        if (item == null) {
            return;
        }
        int left = amount;
        for (int i = 0; i < player.inventory.mainInventory.length && left > 0; i++) {
            ItemStack stack = player.inventory.mainInventory[i];
            if (stack == null || stack.getItem() != item || stack.getItemDamage() != 0) {
                continue;
            }
            int take = Math.min(left, stack.stackSize);
            player.inventory.decrStackSize(i, take);
            left -= take;
        }
        player.inventory.markDirty();
    }
}
