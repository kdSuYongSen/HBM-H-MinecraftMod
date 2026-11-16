package com.hbm.blocks.machine;

import net.minecraft.block.BlockRailBase;
import net.minecraft.entity.item.EntityMinecart;
import net.minecraft.world.World;

public class RailHighspeed extends BlockRailBase {
   public RailHighspeed(String tool, Integer harvestLevel) {
      super(true);
      this.setHarvestLevel(tool, harvestLevel);
   }

   public float getRailMaxSpeed(World world, EntityMinecart cart, int y, int x, int z) {
      return 1.0F;
   }
}
