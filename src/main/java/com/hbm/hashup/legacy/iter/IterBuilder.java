package com.hbm.hashup.legacy.iter;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import com.hbm.blocks.ModBlocks;
import com.hbm.hashup.legacy.fusion.FusionContent;

import net.minecraft.block.Block;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.world.World;

/**
 * 按 {@link TileEntityIterStruct#layout} 把整座 ITER 壳体「打印」出来。
 *
 * <p>
 * 和旧聚变堆的 {@code FusionBuilder} 是同一套规则（那边是 685 格，这里是 368 格）：
 * </p>
 * <ul>
 *   <li>已经是正确方块的格子跳过，也不扣材料；</li>
 *   <li>空位 / 可替换方块（草、雪层）才放；被别的方块占住的格子算「阻塞」，不动它，
 *       只统计数量给玩家提示——避免覆盖玩家的箱子、线缆；</li>
 *   <li>创造模式不查也不扣材料；生存模式按「每种方块差多少个」逐项核对背包；</li>
 *   <li>结构核心自己所在的那一格不动（它本来就在那儿，而且转换时会被本替换掉）。</li>
 * </ul>
 *
 * <p>
 * 铺完之后不用额外做什么：结构核心每 20 tick 自己校验一次，全部就位就会变成本体。
 * </p>
 */
public final class IterBuilder {

    /** 核心在模板里的 x/z 索引（{@code layout[ly][7][*]}）。 */
    public static final int WIDTH = 7;
    /** 核心所在层的 y 索引（底层）。 */
    public static final int CORE_Y = 0;

    private IterBuilder() {}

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

    /** 掩码 → 壳体方块；0 或未知返回 {@code null}。 */
    public static Block blockFor(int mask) {
        switch (mask) {
            case 1:
                return FusionContent.conductor;
            case 2:
                return FusionContent.center;
            case 3:
                return FusionContent.motor;
            case 4:
                return ModBlocks.reinforced_glass;
            default:
                return null;
        }
    }

    /** 某一层在 layout 里的索引（3 层镜像成 5 层）。 */
    public static int layerIndex(int y) {
        return y > 2 ? 4 - y : y;
    }

    public static Result build(World world, int coreX, int coreY, int coreZ, EntityPlayer player) {
        Result result = new Result();
        result.creative = player.capabilities.isCreativeMode;

        List<int[]> pending = new ArrayList<int[]>();
        Map<Block, Integer> need = new LinkedHashMap<Block, Integer>();

        for (int y = 0; y < 5; y++) {
            int ly = layerIndex(y);
            for (int x = 0; x < 15; x++) {
                for (int z = 0; z < 15; z++) {
                    // 结构核心自己的格子不动
                    if (x == WIDTH && y == CORE_Y && z == WIDTH) {
                        continue;
                    }
                    Block expected = blockFor(TileEntityIterStruct.layout[ly][x][z]);
                    if (expected == null) {
                        continue;
                    }
                    int wx = coreX + x - WIDTH;
                    int wy = coreY + y;
                    int wz = coreZ + z - WIDTH;

                    if (world.getBlock(wx, wy, wz) == expected) {
                        result.already++;
                        continue;
                    }
                    Block current = world.getBlock(wx, wy, wz);
                    if (!current.isAir(world, wx, wy, wz) && !current.isReplaceable(world, wx, wy, wz)) {
                        result.blocked++;
                        continue;
                    }
                    pending.add(new int[] { wx, wy, wz, TileEntityIterStruct.layout[ly][x][z] });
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
            Block expected = blockFor(cell[3]);
            if (expected == null) {
                continue;
            }
            // flag 2 = 变更发给客户端，但不触发邻居更新（避免 368 次连锁更新）
            world.setBlock(cell[0], cell[1], cell[2], expected, 0, 2);
            result.placed++;
            if (!result.creative) {
                consume(player, expected, 1);
            }
        }
        return result;
    }

    /** 世界坐标 → 该位置应该放什么方块（不在结构里返回 {@code null}）。 */
    public static Block expectedBlockAt(int coreX, int coreY, int coreZ, int wx, int wy, int wz) {
        int x = wx - coreX + WIDTH;
        int y = wy - coreY;
        int z = wz - coreZ + WIDTH;
        if (x < 0 || x > 14 || y < 0 || y > 4 || z < 0 || z > 14) {
            return null;
        }
        return blockFor(TileEntityIterStruct.layout[layerIndex(y)][x][z]);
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
