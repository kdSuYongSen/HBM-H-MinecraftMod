package com.hbm.blocks.machine.rbmk;

import com.hbm.tileentity.TileEntityProxyCombo;
import com.hbm.tileentity.machine.rbmk.TileEntityRBMKRodReaSim;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.world.World;

public class RBMKRodReaSim extends RBMKRod {
   public RBMKRodReaSim(boolean moderated) {
      super(moderated);
   }

   @Override
   public TileEntity createNewTileEntity(World world, int meta) {
      if (meta >= 10) {
         return new TileEntityRBMKRodReaSim();
      } else {
         return this.hasExtra(meta) ? new TileEntityProxyCombo().inventory() : null;
      }
   }
}
