package com.hbm.blocks.machine.rbmk;

import com.hbm.tileentity.TileEntityProxyCombo;
import com.hbm.tileentity.machine.rbmk.TileEntityRBMKOutgasser;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.world.World;

public class RBMKOutgasser extends RBMKBase {
   public TileEntity createNewTileEntity(World world, int meta) {
      if (meta >= 10) {
         return new TileEntityRBMKOutgasser();
      } else {
         return this.hasExtra(meta) ? new TileEntityProxyCombo(true, false, true) : null;
      }
   }

   public boolean onBlockActivated(World world, int x, int y, int z, EntityPlayer player, int side, float hitX, float hitY, float hitZ) {
      return this.openInv(world, x, y, z, player);
   }

   @Override
   public int getRenderType() {
      return renderIDPassive;
   }
}
