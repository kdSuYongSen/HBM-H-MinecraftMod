package com.hbm.blocks.machine.rbmk;

import com.hbm.tileentity.machine.rbmk.TileEntityRBMKBlank;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.world.World;

public class RBMKBlank extends RBMKBase {
   public TileEntity createNewTileEntity(World world, int meta) {
      return meta >= 10 ? new TileEntityRBMKBlank() : null;
   }

   @Override
   public int getRenderType() {
      return renderIDPassive;
   }
}
