package com.hbm.hashup.legacy.fusion;

import com.hbm.hashup.HashUP;
import com.hbm.hashup.legacy.HashUPGuiHandler;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.client.renderer.texture.IIconRegister;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ChatComponentText;
import net.minecraft.util.IIcon;
import net.minecraft.util.MathHelper;
import net.minecraft.util.StatCollector;
import net.minecraft.world.World;

/**
 * 旧聚变堆的舱门（外壳上 4 个之一）。
 *
 * <p>
 * 照旧版 {@code FusionHatch}：带朝向元数据（2/3/4/5），正面贴 {@code fusion_hatch}、
 * 侧面 {@code fusion_heater_side}、顶底用钨块贴图；右键时沿朝向找 <b>8 格</b>外的控制器，
 * 找到就打开它的界面，找不到就给聊天栏报错（文案沿用旧版，只是做了本地化）。
 * </p>
 */
public class BlockLegacyFusionHatch extends Block {

    @SideOnly(Side.CLIENT)
    private IIcon iconFront;
    @SideOnly(Side.CLIENT)
    private IIcon iconTop;

    public BlockLegacyFusionHatch() {
        super(Material.iron);
        this.setBlockName("hbmhashup.legacy_fusion_hatch");
        this.setBlockTextureName("hbmhashup:fusion_heater_side");
        this.setHardness(5.0F);
        this.setResistance(10.0F);
        this.setStepSound(Block.soundTypeMetal);
        this.setCreativeTab(BlockLegacyFusionPart.tab());
    }

    @SideOnly(Side.CLIENT)
    @Override
    public void registerBlockIcons(IIconRegister register) {
        this.iconFront = register.registerIcon("hbmhashup:fusion_hatch");
        this.iconTop = register.registerIcon("hbm:block_tungsten");
        this.blockIcon = register.registerIcon("hbmhashup:fusion_heater_side");
    }

    @SideOnly(Side.CLIENT)
    @Override
    public IIcon getIcon(int side, int meta) {
        if (side == 0 || side == 1) {
            return this.iconTop;
        }
        if (meta == 0) {
            return side == 3 ? this.iconFront : this.blockIcon;
        }
        return side == meta ? this.iconFront : this.blockIcon;
    }

    @Override
    public void onBlockPlacedBy(World world, int x, int y, int z, EntityLivingBase player, ItemStack stack) {
        int facing = MathHelper.floor_double(player.rotationYaw * 4.0F / 360.0F + 0.5D) & 3;
        int meta = 2;
        if (facing == 1) {
            meta = 5;
        }
        if (facing == 2) {
            meta = 3;
        }
        if (facing == 3) {
            meta = 4;
        }
        world.setBlockMetadataWithNotify(x, y, z, meta, 2);
    }

    /**
     * 上游：右键舱门，沿朝向找 8 格外的控制器。
     *
     * <p>
     * 上游的三种结果，这里原样保留：
     * </p>
     * <ul>
     *   <li>8 格外不是控制器 → 聊天栏报 {@code Reactor Core not found!}；</li>
     *   <li>是控制器但结构不完整 → 报 {@code Reactor Structure not valid!}，<b>不开界面</b>；</li>
     *   <li>结构完整 → 打开控制器界面。</li>
     * </ul>
     *
     * <p>
     * 结构不完整时看不到界面是上游的行为；想看界面可以右键结构中心的控制器
     * （{@link BlockLegacyFusionCore} 额外允许直接右键，这是本 mod 的增补）。
     * </p>
     */
    @Override
    public boolean onBlockActivated(World world, int x, int y, int z, EntityPlayer player, int side, float hitX,
        float hitY, float hitZ) {
        // 舱门同样可以拿投影器操作（开/关全息、潜行一键建造）——先于"潜行不响应"的判断
        ItemStack held = player.getHeldItem();
        if (held != null && held.getItem() instanceof ItemFusionProjector) {
            if (world.isRemote) {
                return true;
            }
            int[] core = hashup$findCore(world, x, y, z);
            if (core == null) {
                hashup$say(player, "hbmhashup.fusion.hatchNoCore", "[Fusion Reactor] Error: Reactor Core not found!");
                return true;
            }
            return ItemFusionProjector.useOnCore(world, core[0], core[1], core[2], player, held);
        }

        if (world.isRemote) {
            return true;
        }
        if (player.isSneaking()) {
            return false;
        }

        int[] core = hashup$findCore(world, x, y, z);
        if (core == null) {
            hashup$say(player, "hbmhashup.fusion.hatchNoCore", "[Fusion Reactor] Error: Reactor Core not found!");
            return true;
        }

        if (!FusionStructure.validate(world, core[0], core[1], core[2])) {
            hashup$say(player, "hbmhashup.fusion.hatchBadStructure", "[Fusion Reactor] Error: Reactor Structure not valid!");
            return true;
        }

        player.openGui(HashUP.instance, HashUPGuiHandler.GUI_LEGACY_FUSION, world, core[0], core[1], core[2]);
        return true;
    }

    /** 按朝向找 8 格外的控制器坐标；找不到返回 {@code null}。 */
    private static int[] hashup$findCore(World world, int x, int y, int z) {
        int meta = world.getBlockMetadata(x, y, z);
        int dx = 0;
        int dz = 0;
        switch (meta) {
            case 2:
                dz = 8;
                break;
            case 3:
                dz = -8;
                break;
            case 4:
                dx = 8;
                break;
            case 5:
                dx = -8;
                break;
            default:
                return null;
        }
        return world.getTileEntity(x + dx, y, z + dz) instanceof TileEntityLegacyFusion
            ? new int[] { x + dx, y, z + dz }
            : null;
    }

    private static void hashup$say(EntityPlayer player, String key, String fallback) {
        String text = StatCollector.translateToLocal(key);
        if (text == null || text.isEmpty() || text.equals(key)) {
            text = fallback;
        }
        try {
            player.addChatMessage(new ChatComponentText(text));
        } catch (Throwable ignored) {
            // 假玩家/没有连接处理器的玩家没有聊天栏，别因为提示而崩掉右键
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
