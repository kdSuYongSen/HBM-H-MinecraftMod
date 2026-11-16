package com.hbm.blocks.network.pneumatic;

import com.hbm.main.MainRegistry;
import com.hbm.tileentity.network.pneumatic.TileEntityPneumoStorageAccess;
import cpw.mods.fml.common.network.internal.FMLNetworkHandler;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.block.BlockContainer;
import net.minecraft.block.BlockPistonBase;
import net.minecraft.block.material.Material;
import net.minecraft.client.renderer.texture.IIconRegister;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.IIcon;
import net.minecraft.world.World;

public class PneumoStorageAccess extends BlockContainer {
   @SideOnly(Side.CLIENT)
   private IIcon iconFront;

   public PneumoStorageAccess() {
      super(Material.iron);
   }

   public TileEntity createNewTileEntity(World world, int meta) {
      return new TileEntityPneumoStorageAccess();
   }

   @SideOnly(Side.CLIENT)
   public void registerBlockIcons(IIconRegister reg) {
      super.registerBlockIcons(reg);
      this.iconFront = reg.registerIcon("hbm:pneumatic_storage_access_front");
   }

   @SideOnly(Side.CLIENT)
   public IIcon getIcon(int side, int meta) {
      return meta == side ? this.iconFront : this.blockIcon;
   }

   public void onBlockPlacedBy(World world, int x, int y, int z, EntityLivingBase player, ItemStack stack) {
      int l = BlockPistonBase.determineOrientation(world, x, y, z, player);
      world.setBlockMetadataWithNotify(x, y, z, l, 2);
   }

   public boolean onBlockActivated(World world, int x, int y, int z, EntityPlayer player, int side, float hitX, float hitY, float hitZ) {
      if (world.isRemote) {
         return true;
      } else if (player.isSneaking()) {
         return false;
      } else {
         FMLNetworkHandler.openGui(player, MainRegistry.instance, 0, world, x, y, z);
         return true;
      }
   }
}
