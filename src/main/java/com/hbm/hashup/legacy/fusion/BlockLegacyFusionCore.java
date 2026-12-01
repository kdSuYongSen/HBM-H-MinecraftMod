package com.hbm.hashup.legacy.fusion;

import com.hbm.hashup.HashUP;
import com.hbm.hashup.legacy.HashUPGuiHandler;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.block.Block;
import net.minecraft.block.ITileEntityProvider;
import net.minecraft.block.material.Material;
import net.minecraft.client.renderer.texture.IIconRegister;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.IIcon;
import net.minecraft.world.World;

/**
 * 旧聚变堆的控制器（结构中心那一格）。
 *
 * <p>
 * 贴图照旧版 {@code FusionCore}：侧面 {@code fusion_core_side_alt}、顶/底 {@code fusion_center_top_alt}。
 * 旧版这个方块本身<b>没有</b>右键交互（只能从舱门开界面），这里额外允许直接右键，方便单机测试；
 * 舱门那条原版路径仍然有效。
 * </p>
 */
public class BlockLegacyFusionCore extends Block implements ITileEntityProvider {

    @SideOnly(Side.CLIENT)
    private IIcon iconTop;

    public BlockLegacyFusionCore() {
        super(Material.iron);
        this.setBlockName("hbmhashup.legacy_fusion_core");
        this.setBlockTextureName("hbmhashup:fusion_core_side_alt");
        this.setHardness(5.0F);
        this.setResistance(10.0F);
        this.setStepSound(Block.soundTypeMetal);
        this.setCreativeTab(BlockLegacyFusionPart.tab());
    }

    @SideOnly(Side.CLIENT)
    @Override
    public void registerBlockIcons(IIconRegister register) {
        this.iconTop = register.registerIcon("hbmhashup:fusion_center_top_alt");
        this.blockIcon = register.registerIcon("hbmhashup:fusion_core_side_alt");
    }

    @SideOnly(Side.CLIENT)
    @Override
    public IIcon getIcon(int side, int meta) {
        return side == 0 || side == 1 ? this.iconTop : this.blockIcon;
    }

    @Override
    public TileEntity createNewTileEntity(World world, int meta) {
        return new TileEntityLegacyFusion();
    }

    @Override
    public boolean onBlockActivated(World world, int x, int y, int z, EntityPlayer player, int side, float hitX,
        float hitY, float hitZ) {
        // 1.7.10 的右键是"先问方块、再问物品"：拿着投影器时必须在这里把逻辑接过去，
        // 否则 onItemUse 永远等不到调用，表现出来就是"点了没反应，只开了界面"。
        ItemStack held = player.getHeldItem();
        if (held != null && held.getItem() instanceof ItemFusionProjector) {
            return ItemFusionProjector.useOnCore(world, x, y, z, player, held);
        }

        if (world.isRemote) {
            return true;
        }
        TileEntity te = world.getTileEntity(x, y, z);
        if (te instanceof TileEntityLegacyFusion) {
            player.openGui(HashUP.instance, HashUPGuiHandler.GUI_LEGACY_FUSION, world, x, y, z);
            return true;
        }
        return false;
    }

    @Override
    public boolean isOpaqueCube() {
        return true;
    }
}
