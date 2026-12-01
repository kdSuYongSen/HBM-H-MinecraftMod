package com.hbm.hashup.legacy.iter;

import com.hbm.blocks.BlockDummyable;
import com.hbm.handler.MultiblockHandlerXR;
import com.hbm.hashup.HashUP;
import com.hbm.hashup.legacy.HashUPGuiHandler;
import com.hbm.tileentity.TileEntityProxyCombo;

import net.minecraft.block.material.Material;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;
import net.minecraftforge.common.util.ForgeDirection;

/**
 * 等离子加热器（X5491 的 {@code MachinePlasmaHeater}，mcmod 350112）。
 *
 * <p>
 * 结构是一根 3 宽 × 4 高 × 10 长的梁（控制器那一端还竖起来一段 3×8×4 的塔身）：
 * 梁头正对 ITER 的注入面，每 tick 把两种气体（氘/氚、氘/氦-3、氢/氘、氢/氚、氦-4/氧、贝利火/反物质）
 * 在 10000 HE 的代价下合成 2 mB 等离子，再以 40 mB/t 打进反应堆。
 * </p>
 *
 * <p>
 * 这里沿用上游的 {@link BlockDummyable} 写法（空间包里的同名机器也是这么做的），
 * 因为加热器的供电/供气口在梁的**侧面**，必须靠 {@link TileEntityProxyCombo} 代理转发；
 * 自己铺方块的话管道接不上。
 * </p>
 */
public class BlockPlasmaHeater extends BlockDummyable {

    /** 控制器元数据（10 + 朝向）之后再偏移的量，和 BlockDummyable 的约定一致。 */
    public static final int META_CORE = 12;

    public BlockPlasmaHeater() {
        super(Material.iron);
        this.setBlockName("hbmhashup.iter_plasma_heater");
        this.setBlockTextureName("hbmhashup:plasma_heater");
        this.setHardness(5.0F);
        this.setResistance(60.0F);
        this.setStepSound(net.minecraft.block.Block.soundTypeMetal);
        this.setCreativeTab(com.hbm.hashup.legacy.fusion.BlockLegacyFusionPart.tab());
    }

    @Override
    public TileEntity createNewTileEntity(World world, int meta) {
        if (meta >= META_CORE) {
            return new TileEntityPlasmaHeater();
        }
        // 梁身与进气口：转发流体 + 物品，供电走控制器本体
        return meta >= 6 ? new TileEntityProxyCombo().inventory().fluid().power() : null;
    }

    @Override
    public boolean onBlockActivated(World world, int x, int y, int z, EntityPlayer player, int side, float hitX,
        float hitY, float hitZ) {
        if (world.isRemote) {
            return true;
        }
        if (player.isSneaking()) {
            return false;
        }
        int[] pos = this.findCore(world, x, y, z);
        if (pos == null) {
            return false;
        }
        player.openGui(HashUP.instance, HashUPGuiHandler.GUI_ITER_PLASMA, world, pos[0], pos[1], pos[2]);
        return true;
    }

    @Override
    protected void fillSpace(World world, int x, int y, int z, ForgeDirection dir, int o) {
        super.fillSpace(world, x, y, z, dir, o);

        int coreX = x + dir.offsetX * o;
        int coreZ = z + dir.offsetZ * o;

        // 控制器周围竖起来的一段：上 4 下 3、前后 2/1、左右各 1（3×8×4）
        MultiblockHandlerXR.fillSpace(world, coreX, y + dir.offsetY * o, coreZ, new int[] { 4, -3, 2, 1, 1, 1 }, this,
            dir);
        // 梁头：控制器前方 8~10 格、往下 1 格的两层（就是模型里 Microwave 的头部）
        MultiblockHandlerXR.fillSpace(world, coreX, y + 2, coreZ, new int[] { 0, 1, 10, -8, 0, 0 }, this, dir);

        // 梁侧面的三个进气/供电口
        ForgeDirection side = dir.getRotation(ForgeDirection.UP);
        for (int i = 1; i < 4; i++) {
            for (int j = -1; j < 2; j++) {
                this.makeExtra(world, x + side.offsetX * j, y + i, z + side.offsetZ * j);
            }
        }
    }

    @Override
    protected boolean checkRequirement(World world, int x, int y, int z, ForgeDirection dir, int o) {
        if (!MultiblockHandlerXR.checkSpace(world, x + dir.offsetX * o, y + dir.offsetY * o, z + dir.offsetZ * o,
            this.getDimensions(), x, y, z, dir)) {
            return false;
        }
        if (!MultiblockHandlerXR.checkSpace(world, x + dir.offsetX * o, y + dir.offsetY * o, z + dir.offsetZ * o,
            new int[] { 4, -3, 1, 1, 1, 1 }, x, y, z, dir)) {
            return false;
        }
        return MultiblockHandlerXR.checkSpace(world, x + dir.offsetX * o, y + 2, z + dir.offsetZ * o,
            new int[] { 0, 1, 10, -8, 0, 0 }, x, y, z, dir);
    }

    @Override
    public int[] getDimensions() {
        return new int[] { 3, 0, 8, 1, 1, 1 };
    }

    @Override
    public int getOffset() {
        return 1;
    }

    @Override
    public AxisAlignedBB getCollisionBoundingBoxFromPool(World world, int x, int y, int z) {
        float f = 0.0625F;
        if (world.getBlockMetadata(x, y, z) == ForgeDirection.UP.ordinal() && world.getBlock(x, y + 1, z) != this) {
            return AxisAlignedBB.getBoundingBox(x, y, z, x + 1, y + f * 8.0F, z + 1);
        }
        if (world.getBlockMetadata(x, y, z) == ForgeDirection.DOWN.ordinal() && world.getBlock(x, y - 1, z) != this) {
            return AxisAlignedBB.getBoundingBox(x, y + f * 8.0F, z, x + 1, y + 1, z + 1);
        }
        return AxisAlignedBB.getBoundingBox(x, y, z, x + 1, y + 1, z + 1);
    }

    @Override
    public void setBlockBoundsBasedOnState(IBlockAccess world, int x, int y, int z) {
        float f = 0.0625F;
        if (world.getBlockMetadata(x, y, z) == ForgeDirection.UP.ordinal() && world.getBlock(x, y + 1, z) != this) {
            this.setBlockBounds(0.0F, 0.0F, 0.0F, 1.0F, f * 8.0F, 1.0F);
        } else if (world.getBlockMetadata(x, y, z) == ForgeDirection.DOWN.ordinal()
            && world.getBlock(x, y - 1, z) != this) {
                this.setBlockBounds(0.0F, f * 8.0F, 0.0F, 1.0F, 1.0F, 1.0F);
            } else {
                this.setBlockBounds(0.0F, 0.0F, 0.0F, 1.0F, 1.0F, 1.0F);
            }
    }

    /**
     * 中键拾取与掉落统一成 0 号变体：这类方块把朝向/状态写在元数据里，
     * 按元数据掉落会让同一个方块变成互不相堆的几堆（中键也只会拿到 1 个）。
     */
    @Override
    public int getDamageValue(net.minecraft.world.World world, int x, int y, int z) {
        return 0;
    }

    @Override
    public net.minecraft.item.ItemStack getPickBlock(net.minecraft.util.MovingObjectPosition target,
        net.minecraft.world.World world, int x, int y, int z, net.minecraft.entity.player.EntityPlayer player) {
        net.minecraft.item.Item item = net.minecraft.item.Item.getItemFromBlock(this);
        return item == null ? null : new net.minecraft.item.ItemStack(item, item.getItemStackLimit(), 0);
    }
}
