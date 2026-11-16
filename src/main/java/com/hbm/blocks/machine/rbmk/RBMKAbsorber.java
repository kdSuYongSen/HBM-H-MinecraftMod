package com.hbm.blocks.machine.rbmk;

import com.hbm.tileentity.machine.rbmk.TileEntityRBMKAbsorber;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.world.World;

public class RBMKAbsorber extends RBMKBase {
   public TileEntity createNewTileEntity(World world, int meta) {
      return meta >= 10 ? new TileEntityRBMKAbsorber() : null;
   }

   @Override
   public int getRenderType() {
      return renderIDPassive;
   }
}
