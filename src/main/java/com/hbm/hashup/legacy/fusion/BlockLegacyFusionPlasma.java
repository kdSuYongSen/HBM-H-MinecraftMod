package com.hbm.hashup.legacy.fusion;

import java.util.Random;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.entity.Entity;
import net.minecraft.init.Blocks;
import net.minecraft.item.Item;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;

/**
 * 旧版的等离子方块（{@code BlockPlasma}）：
 * 无碰撞、半透明、发光，踩进去会着火并被推一下；区块 tick 到且开了火焰蔓延就自己消失。
 *
 * <p>
 * 它只由聚变控制器在点火 / 运行时填进环里，停堆时控制器会自己清掉。
 * 外观走自定义渲染器 {@code RenderLegacyFusionPlasma}（双层发光 + 脉动），
 * 这里只负责告诉游戏渲染类型，并在客户端撒一点粒子。
 * </p>
 */
public class BlockLegacyFusionPlasma extends Block {

    public BlockLegacyFusionPlasma() {
        super(Material.fire);
        this.setBlockName("hbmhashup.legacy_fusion_plasma");
        this.setBlockTextureName("hbmhashup:plasma");
        this.setLightLevel(1.0F);
        this.setHardness(-1.0F);
        this.setResistance(6000000.0F);
        this.setTickRandomly(true);
    }

    /** 客户端渲染器的 ID（{@code FusionRenderIds.plasma} 在服务端恒为 -1，回落到原版渲染）。 */
    @Override
    public int getRenderType() {
        return FusionRenderIds.plasma >= 0 ? FusionRenderIds.plasma : 0;
    }

    @Override
    public boolean canRenderInPass(int pass) {
        return pass == 1;
    }

    @Override
    public void updateTick(World world, int x, int y, int z, Random rand) {
        if (world.getGameRules()
            .getGameRuleBooleanValue("doFireTick")) {
            world.setBlock(x, y, z, Blocks.air);
        }
    }

    @Override
    public AxisAlignedBB getCollisionBoundingBoxFromPool(World world, int x, int y, int z) {
        return null;
    }

    @Override
    public void onEntityCollidedWithBlock(World world, int x, int y, int z, Entity entity) {
        entity.setFire(10);
        entity.motionY += 0.05D;
    }

    @Override
    public boolean isOpaqueCube() {
        return false;
    }

    @Override
    public boolean renderAsNormalBlock() {
        return false;
    }

    @Override
    public int getRenderBlockPass() {
        return 1;
    }

    @Override
    public Item getItemDropped(int meta, Random rand, int fortune) {
        return null;
    }

    @Override
    public int getLightValue(IBlockAccess world, int x, int y, int z) {
        return 15;
    }

    /**
     * 客户端粒子：偶尔飘出一点紫色"传送门"粒子，配合自定义渲染让环看起来在"燃烧"。
     *
     * <p>概率压得很低（1/6），32 格环平均每 tick 五六个粒子，不会卡也不会糊屏。</p>
     */
    @Override
    @SideOnly(Side.CLIENT)
    public void randomDisplayTick(World world, int x, int y, int z, Random rand) {
        if (rand.nextInt(6) != 0) {
            return;
        }
        double px = x + 0.5D + (rand.nextDouble() - 0.5D) * 0.85D;
        double py = y + 0.5D + (rand.nextDouble() - 0.5D) * 0.85D;
        double pz = z + 0.5D + (rand.nextDouble() - 0.5D) * 0.85D;
        world.spawnParticle("portal", px, py, pz, 0.0D, 0.012D, 0.0D);

        if (rand.nextInt(4) == 0) {
            world.spawnParticle(
                "flame",
                x + rand.nextDouble(),
                y + rand.nextDouble(),
                z + rand.nextDouble(),
                0.0D,
                0.01D,
                0.0D);
        }
    }
}
