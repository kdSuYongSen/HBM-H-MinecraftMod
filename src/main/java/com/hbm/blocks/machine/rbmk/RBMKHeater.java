package com.hbm.blocks.machine.rbmk;

import com.hbm.tileentity.TileEntityProxyCombo;
import com.hbm.tileentity.machine.rbmk.TileEntityRBMKHeater;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.world.World;

public class RBMKHeater extends RBMKPipedBase {
   public TileEntity createNewTileEntity(World world, int meta) {
      if (meta >= 10) {
         return new TileEntityRBMKHeater();
      } else {
         return this.hasExtra(meta) ? new TileEntityProxyCombo(false, false, true) : null;
      }
   }

   public boolean onBlockActivated(World world, int x, int y, int z, EntityPlayer player, int side, float hitX, float hitY, float hitZ) {
      return this.openInv(world, x, y, z, player);
   }
}
