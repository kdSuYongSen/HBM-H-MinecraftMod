package com.hbm.hashup.legacy.iter;

import java.util.Random;

import com.hbm.blocks.BlockDummyable;
import com.hbm.blocks.ModBlocks;
import com.hbm.hashup.HashUP;
import com.hbm.hashup.legacy.HashUPGuiHandler;
import com.hbm.hashup.legacy.fusion.FusionContent;
import com.hbm.inventory.fluid.FluidType;
import com.hbm.inventory.material.Mats;
import com.hbm.items.ModItems;
import com.hbm.items.machine.IItemFluidIdentifier;
import com.hbm.tileentity.TileEntityProxyCombo;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.item.EntityItem;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.ChatComponentText;
import net.minecraft.util.MathHelper;
import net.minecraft.util.StatCollector;
import net.minecraft.util.Vec3;
import net.minecraft.world.World;
import net.minecraftforge.common.util.ForgeDirection;

/**
 * 反应堆本体（{@code iter}）：X5491 的 {@code MachineITER}，1:1。
 *
 * <p>
 * 它不是一个"放下去就长出来"的机器：玩家先用导体 / 中心 / 电机 / 强化玻璃把 15×15×5 的壳体
 * 手工搭好、最底层正中放 {@link BlockIterStructCore}，由结构核心校验通过后自动换成这个方块。
 * 也可以在创造模式直接放本体（走 {@link #onBlockPlacedBy} 的快捷路径）。
 * </p>
 *
 * <p>
 * 之所以这么绕，是因为上游就是一套 {@code BlockDummyable}：本体占满整个 15×15×5 的碰撞体积
 * （{@code getDimensions()} 返回全 0，实际形状由 {@link TileEntityIterStruct#collisionMask} 决定），
 * 拆掉时再把壳体的材料退回去。这样管道、电缆、玩家碰撞、渲染都是一个整体。
 * </p>
 */
public class BlockIterMachine extends BlockDummyable {

    /** 控制器相对放置点抬高 2 格（上游同款）。 */
    public static final int height = 2;

    /** 拆解时是否掉落材料；{@link TileEntityIterStruct#disassemble} 期间关掉，避免刷物品。 */
    public static boolean drop = true;

    public BlockIterMachine() {
        super(Material.iron);
        this.setBlockName("hbmhashup.iter");
        this.setBlockTextureName("hbm:iter");
        this.setHardness(5.0F);
        this.setResistance(60.0F);
        this.setCreativeTab(com.hbm.hashup.legacy.fusion.BlockLegacyFusionPart.tab());
    }

    @Override
    public TileEntity createNewTileEntity(World world, int meta) {
        if (meta >= 12) {
            return new TileEntityIter();
        }
        if (meta >= 6) {
            return new TileEntityProxyCombo().inventory().power().fluid();
        }
        return null;
    }

    @Override
    public Item getItemDropped(int meta, Random rand, int fortune) {
        return null;
    }

    @Override
    public int[] getDimensions() {
        // 形状完全由 TileEntityIterStruct.collisionMask 决定，这里不参与计算
        return new int[] { 0, 0, 0, 0, 0, 0 };
    }

    @Override
    public int getOffset() {
        return 7;
    }

    /** 本体不画：整台机器由 {@code RenderIter} 的模型呈现（和上游的 BlockDummyable 一致）。 */
    @Override
    public int getRenderType() {
        return -1;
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
    public boolean onBlockActivated(World world, int x, int y, int z, EntityPlayer player, int side, float hitX,
        float hitY, float hitZ) {
        // 潜行 + 手持流体识别器 = 改冷却液类型（和 HBM 的储罐/加注机一个用法）
        if (player.isSneaking()) {
            return this.tryChangeCoolant(world, x, y, z, player);
        }
        if (world.isRemote) {
            return true;
        }
        int[] core = this.findCore(world, x, y, z);
        if (core == null) {
            // 环形结构里"沿着元数据往反方向走"不一定能走到核心，兜底在 15×5×15 的盒子里找一遍
            core = this.findCoreInBox(world, x, y, z);
        }
        if (core == null) {
            return false;
        }
        player.openGui(HashUP.instance, HashUPGuiHandler.GUI_ITER, world, core[0], core[1], core[2]);
        return true;
    }

    /**
     * 手持流体识别码块潜行右键：把冷却罐改成识别器上写的流体。
     *
     * <p>
     * ITER 的冷却液本来是写死的水，原版也没留识别器槽；但管网订阅用的是
     * {@code tanks[0].getTankType()}，类型改不了就等于"只有水能进去"。
     * 这里借 HBM 三个方块（储罐 / 加注机 / 换热器）通行的做法补上入口，
     * 不额外占 GUI 槽位，也不改原版界面。
     * </p>
     *
     * @return 是否由这个方法处理了这次右键（手持的不是识别器就返回 {@code false}，让原逻辑继续）
     */
    private boolean tryChangeCoolant(World world, int x, int y, int z, EntityPlayer player) {
        ItemStack held = player.getHeldItem();
        if (held == null || !(held.getItem() instanceof IItemFluidIdentifier)) {
            return false;
        }
        if (world.isRemote) {
            return true;
        }

        int[] core = this.findCore(world, x, y, z);
        if (core == null) {
            core = this.findCoreInBox(world, x, y, z);
        }
        if (core == null) {
            return false;
        }
        TileEntity te = world.getTileEntity(core[0], core[1], core[2]);
        if (!(te instanceof TileEntityIter)) {
            return false;
        }

        FluidType type = ((IItemFluidIdentifier) held.getItem()).getType(world, x, y, z, held);
        if (type == null) {
            return false;
        }

        ((TileEntityIter) te).setCoolantType(type);
        try {
            player.addChatMessage(
                new ChatComponentText(
                    StatCollector.translateToLocalFormatted(
                        "hbmhashup.iter.coolantChanged",
                        StatCollector.translateToLocal(type.getConditionalName()))));
        } catch (Throwable ignored) {
            // 假玩家没有聊天栏
        }
        return true;
    }

    /** 在 15×5×15 的盒子里找带 TE 的核心（环形结构的兜底查找）。 */
    public int[] findCoreInBox(World world, int x, int y, int z) {
        for (int dy = -2; dy <= 2; dy++) {
            for (int dx = -7; dx <= 7; dx++) {
                for (int dz = -7; dz <= 7; dz++) {
                    int bx = x + dx;
                    int by = y + dy;
                    int bz = z + dz;
                    if (world.getBlock(bx, by, bz) == this
                        && world.getBlockMetadata(bx, by, bz) >= 12
                        && world.getTileEntity(bx, by, bz) instanceof TileEntityIter) {
                        return new int[] { bx, by, bz };
                    }
                }
            }
        }
        return null;
    }

    /** 创造模式直接放本体时的快捷路径（上游同款）。 */
    @Override
    public void onBlockPlacedBy(World world, int x, int y, int z, EntityLivingBase placer, ItemStack stack) {
        if (world.isRemote || !(placer instanceof EntityPlayer)) {
            return;
        }
        EntityPlayer player = (EntityPlayer) placer;

        int i = MathHelper.floor_double(player.rotationYaw * 4.0F / 360.0F + 0.5D) & 3;
        int o = this.getOffset();

        ForgeDirection dir = ForgeDirection.NORTH;
        if (i == 0) {
            dir = ForgeDirection.getOrientation(2);
        } else if (i == 1) {
            dir = ForgeDirection.getOrientation(5);
        } else if (i == 2) {
            dir = ForgeDirection.getOrientation(3);
        } else if (i == 3) {
            dir = ForgeDirection.getOrientation(4);
        }
        dir = dir.getOpposite();

        world.setBlockToAir(x, y, z);

        if (!this.checkRequirement(world, x, y, z, dir, o)) {
            if (!player.capabilities.isCreativeMode) {
                ItemStack held = player.inventory.mainInventory[player.inventory.currentItem];
                Item item = Item.getItemFromBlock(this);
                if (held == null) {
                    player.inventory.mainInventory[player.inventory.currentItem] = new ItemStack(this);
                } else if (held.getItem() != item || held.stackSize == held.getMaxStackSize()) {
                    player.inventory.addItemStackToInventory(new ItemStack(this));
                } else {
                    player.getHeldItem().stackSize++;
                }
            }
            return;
        }

        if (!player.capabilities.isCreativeMode) {
            player.getHeldItem().stackSize--;
        }

        world.setBlock(
            x + dir.offsetX * o,
            y + height,
            z + dir.offsetZ * o,
            this,
            dir.ordinal() + offset,
            3);
        safeRem = true;
        this.fillSpace(world, x, y, z, dir, o);
        safeRem = false;
        world.scheduleBlockUpdate(x, y, z, this, 1);
        world.scheduleBlockUpdate(x, y, z, this, 2);

        super.onBlockPlacedBy(world, x, y, z, player, stack);
    }

    /** 放置前的空间检查：整块碰撞掩码范围内都必须是"能放方块"的位置。 */
    @Override
    protected boolean checkRequirement(World world, int x, int y, int z, ForgeDirection dir, int o) {
        x += dir.offsetX * o;
        z += dir.offsetZ * o;

        int[][][] layout = TileEntityIterStruct.collisionMask;

        for (int iy = 0; iy < 5; iy++) {
            int l = iy > 2 ? 4 - iy : iy;
            int[][] layer = layout[l];

            for (int ix = 0; ix < layer.length; ix++) {
                for (int iz = 0; iz < layer.length; iz++) {
                    int ex = ix - layer.length / 2;
                    int ez = iz - layer.length / 2;

                    if (ex == 0 && iy == 2 && ez == 0) {
                        continue;
                    }

                    if (!world.getBlock(x + ex, y + iy, z + ez).canPlaceBlockAt(world, x + ex, y + iy, z + ez)) {
                        return false;
                    }
                }
            }
        }

        return true;
    }

    /** 把碰撞掩码范围内全部铺成本体（不同朝向给不同元数据），再补上两侧的连接点。 */
    @Override
    public void fillSpace(World world, int x, int y, int z, ForgeDirection dir, int o) {
        x += dir.offsetX * o;
        z += dir.offsetZ * o;

        int[][][] layout = TileEntityIterStruct.collisionMask;

        for (int iy = 0; iy < 5; iy++) {
            int l = iy > 2 ? 4 - iy : iy;
            int[][] layer = layout[l];

            for (int ix = 0; ix < layer.length; ix++) {
                for (int iz = 0; iz < layer[0].length; iz++) {
                    int ex = ix - layer.length / 2;
                    int ez = iz - layer.length / 2;

                    int meta;
                    if (iy < 2) {
                        meta = ForgeDirection.DOWN.ordinal();
                    } else if (iy > 2) {
                        meta = ForgeDirection.UP.ordinal();
                    } else if (ex < 0) {
                        meta = ForgeDirection.WEST.ordinal();
                    } else if (ex > 0) {
                        meta = ForgeDirection.EAST.ordinal();
                    } else if (ez < 0) {
                        meta = ForgeDirection.NORTH.ordinal();
                    } else if (ez > 0) {
                        meta = ForgeDirection.SOUTH.ordinal();
                    } else {
                        continue;
                    }

                    if (layout[l][ix][iz] > 0) {
                        world.setBlock(x + ex, y + iy, z + ez, this, meta, 3);
                    }
                }
            }
        }

        this.makeExtra(world, x, y, z);
        this.makeExtra(world, x, y + 4, z);

        Vec3 vec = Vec3.createVectorHelper(5.75D, 0.0D, 0.0D);
        for (int i = 0; i < 16; i++) {
            vec.rotateAroundY((float) (Math.PI / 8));
            this.makeExtra(world, x + (int) vec.xCoord, y, z + (int) vec.zCoord);
            this.makeExtra(world, x + (int) vec.xCoord, y + 4, z + (int) vec.zCoord);
        }
    }

    /** 拆掉整台机器时把壳体材料退回去（上游同款：100 导体 + 100 铸钢板 + 64 中心 + 4 电机 + 8 玻璃 + 1 核心）。 */
    @Override
    public void breakBlock(World world, int x, int y, int z, Block block, int meta) {
        if (meta >= 12 && drop) {
            // 100 导体 = 64 + 36，和文档/注释口径一致（原来写成 l < 4，会掉 292 个，
            // 等于每拆一台白送 192 导体 + 192 铸钢板）
            for (int l = 0; l < 1; l++) {
                world.spawnEntityInWorld(
                    new EntityItem(world, x + 0.5D, y + 0.5D, z + 0.5D,
                        new ItemStack(FusionContent.conductor, 64)));
                world.spawnEntityInWorld(
                    new EntityItem(world, x + 0.5D, y + 0.5D, z + 0.5D,
                        new ItemStack(ModItems.plate_cast, 64, Mats.MAT_STEEL.id)));
            }

            world.spawnEntityInWorld(
                new EntityItem(world, x + 0.5D, y + 0.5D, z + 0.5D, new ItemStack(FusionContent.conductor, 36)));
            world.spawnEntityInWorld(
                new EntityItem(world, x + 0.5D, y + 0.5D, z + 0.5D,
                    new ItemStack(ModItems.plate_cast, 36, Mats.MAT_STEEL.id)));
            world.spawnEntityInWorld(
                new EntityItem(world, x + 0.5D, y + 0.5D, z + 0.5D, new ItemStack(FusionContent.center, 64)));
            world.spawnEntityInWorld(
                new EntityItem(world, x + 0.5D, y + 0.5D, z + 0.5D, new ItemStack(FusionContent.motor, 4)));
            world.spawnEntityInWorld(
                new EntityItem(world, x + 0.5D, y + 0.5D, z + 0.5D, new ItemStack(ModBlocks.reinforced_glass, 8)));
            world.spawnEntityInWorld(
                new EntityItem(world, x + 0.5D, y + 0.5D, z + 0.5D, new ItemStack(IterContent.core, 1)));
        }

        super.breakBlock(world, x, y, z, block, meta);
    }

    // ---- 中键拾取/掉落统一成 0 号变体（元数据只表示朝向，不该把物品拆成几堆）

    @Override
    public int getDamageValue(World world, int x, int y, int z) {
        return 0;
    }

    @Override
    public ItemStack getPickBlock(net.minecraft.util.MovingObjectPosition target, World world, int x, int y, int z,
        EntityPlayer player) {
        Item item = Item.getItemFromBlock(this);
        return item == null ? null : new ItemStack(item, item.getItemStackLimit(), 0);
    }

    @SideOnly(Side.CLIENT)
    @Override
    public int getRenderBlockPass() {
        return 0;
    }
}
