package com.hbm.blocks.machine.rbmk;

import com.hbm.tileentity.machine.rbmk.TileEntityRBMKModerator;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.world.World;

public class RBMKModerator extends RBMKBase {
   public TileEntity createNewTileEntity(World world, int meta) {
      return meta >= 10 ? new TileEntityRBMKModerator() : null;
   }

   @Override
   public int getRenderType() {
      return renderIDPassive;
   }
}
