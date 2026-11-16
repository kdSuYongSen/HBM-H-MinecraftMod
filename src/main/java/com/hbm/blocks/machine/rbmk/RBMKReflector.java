package com.hbm.blocks.machine.rbmk;

import com.hbm.tileentity.machine.rbmk.TileEntityRBMKReflector;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.world.World;

public class RBMKReflector extends RBMKBase {
   public TileEntity createNewTileEntity(World world, int meta) {
      return meta >= 10 ? new TileEntityRBMKReflector() : null;
   }

   @Override
   public int getRenderType() {
      return renderIDPassive;
   }
}
