package com.hbm.blocks.machine.rbmk;

import com.hbm.blocks.ModBlocks;
import com.hbm.tileentity.TileEntityProxyCombo;
import com.hbm.tileentity.machine.rbmk.TileEntityRBMKControlManual;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.client.renderer.texture.IIconRegister;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.IIcon;
import net.minecraft.world.World;

public class RBMKControl extends RBMKPipedBase {
   public boolean moderated = false;
   public IIcon textureBottom;

   public RBMKControl(boolean moderated) {
      this.moderated = moderated;
   }

   @SideOnly(Side.CLIENT)
   @Override
   public void registerBlockIcons(IIconRegister reg) {
      super.registerBlockIcons(reg);
      if (this == ModBlocks.rbmk_control_reasim) {
         this.textureBottom = reg.registerIcon(this.getTextureName() + "_bottom");
      }
   }

   @SideOnly(Side.CLIENT)
   @Override
   public IIcon getIcon(int side, int meta) {
      return renderLid == 0 && this == ModBlocks.rbmk_control_reasim && side == 0 ? this.textureBottom : super.getIcon(side, meta);
   }

   public TileEntity createNewTileEntity(World world, int meta) {
      if (meta >= 10) {
         return new TileEntityRBMKControlManual();
      } else {
         return meta >= 6 ? new TileEntityProxyCombo() : null;
      }
   }

   public boolean onBlockActivated(World world, int x, int y, int z, EntityPlayer player, int side, float hitX, float hitY, float hitZ) {
      return this.openInv(world, x, y, z, player);
   }

   @Override
   public AxisAlignedBB getCollisionBoundingBoxFromPool(World world, int x, int y, int z) {
      return super.getCollisionBoundingBoxFromPool(world, x, y, z);
   }
}
