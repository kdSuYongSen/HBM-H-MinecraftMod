package com.hbm.blocks.machine;

import com.hbm.blocks.BlockEnums;
import net.minecraft.block.material.Material;
import net.minecraft.world.IBlockAccess;

public class SpotlightModular extends Spotlight {
   public SpotlightModular(Material mat, int beamLength, BlockEnums.LightType type, boolean isOn) {
      super(mat, beamLength, type, isOn);
   }

   @Override
   public String getPartName(int connectionCount) {
      if (connectionCount == 0) {
         return "FluoroSingle";
      } else {
         return connectionCount == 1 ? "FluoroCap" : "FluoroMid";
      }
   }

   public boolean canConnectTo(IBlockAccess world, int x, int y, int z) {
      return world.getBlock(x, y, z) == this;
   }
}
