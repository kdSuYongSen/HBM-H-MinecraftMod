package com.hbm.hashup.legacy.iter;

import net.minecraft.block.Block;
import net.minecraft.block.ITileEntityProvider;
import net.minecraft.block.material.Material;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.world.World;

/**
 * 结构核心（{@code struct_iter_core}）：X5491 的 {@code BlockITERStruct}，1:1。
 *
 * <p>
 * 玩家搭壳体时把它放在**最底层正中**。它自己会每隔 20 tick 校验整圈壳体，
 * 通过后就把自己替换成反应堆本体 {@link BlockIterMachine}，并清空内部空腔。
 * 校验没通过时它就静静待着，什么也不做。
 * </p>
 *
 * <p>
 * 上游贴图 {@code hbm:struct_iter_core} 在 1.0.27 后期随 ITER 一起删了，
 * 这里借用还在的 {@code hbm:struct_icf_core}（同为"结构核心"方块，观感一致）。
 * </p>
 */
public class BlockIterStructCore extends Block implements ITileEntityProvider {

    public BlockIterStructCore() {
        super(Material.iron);
        this.setBlockName("hbmhashup.struct_iter_core");
        this.setBlockTextureName("hbm:struct_icf_core");
        this.setLightLevel(1.0F);
        this.setHardness(5.0F);
        this.setResistance(10.0F);
        this.setStepSound(Block.soundTypeMetal);
        this.setCreativeTab(com.hbm.hashup.legacy.fusion.BlockLegacyFusionPart.tab());
    }

    @Override
    public TileEntity createNewTileEntity(World world, int meta) {
        return new TileEntityIterStruct();
    }

    /**
     * 拿着聚变投影器右键：开/关壳体全息，潜行时一键铺。
     *
     * <p>
     * 1.7.10 的右键是「先问方块、再问物品」，所以必须在这里把逻辑接过去，
     * 光靠投影器的 {@code onItemUse} 永远等不到调用（旧聚变控制器踩过同一个坑）。
     * </p>
     */
    @Override
    public boolean onBlockActivated(World world, int x, int y, int z, EntityPlayer player, int side, float hitX,
        float hitY, float hitZ) {
        net.minecraft.item.ItemStack held = player.getHeldItem();
        if (held != null
            && held.getItem() instanceof com.hbm.hashup.legacy.fusion.ItemFusionProjector) {
            return com.hbm.hashup.legacy.fusion.ItemFusionProjector.useOnCore(world, x, y, z, player, held);
        }
        return false;
    }

    @Override
    public boolean isOpaqueCube() {
        return true;
    }

    /**
     * 放下时给一句玩法提示：这个方块要玩家自己搭壳体，不然非常容易一头雾水。
     *
     * <p>
     * 提示里带上"最底层正中"和"投影器可一键组装"两条——前者是结构能成立的硬条件，
     * 后者是玩家最容易忽略的省事办法。
     * </p>
     */
    @Override
    public void onBlockPlacedBy(World world, int x, int y, int z, net.minecraft.entity.EntityLivingBase placer,
        net.minecraft.item.ItemStack stack) {
        super.onBlockPlacedBy(world, x, y, z, placer, stack);
        if (world.isRemote || !(placer instanceof EntityPlayer)) {
            return;
        }
        try {
            ((EntityPlayer) placer).addChatMessage(
                new net.minecraft.util.ChatComponentText(
                    net.minecraft.util.StatCollector.translateToLocal("hbmhashup.iter.corePlaced")));
        } catch (Throwable ignored) {
            // 假玩家没有聊天栏，静默跳过
        }
    }
}
