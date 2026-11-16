package com.hbm.blocks.machine.rbmk;

import com.hbm.tileentity.TileEntityProxyCombo;
import com.hbm.tileentity.machine.rbmk.TileEntityRBMKCooler;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.world.World;

public class RBMKCooler extends RBMKBase {
   public TileEntity createNewTileEntity(World world, int meta) {
      if (meta >= 10) {
         return new TileEntityRBMKCooler();
      } else {
         return this.hasExtra(meta) ? new TileEntityProxyCombo().fluid() : null;
      }
   }

   @Override
   public int getRenderType() {
      return renderIDPassive;
   }
}
