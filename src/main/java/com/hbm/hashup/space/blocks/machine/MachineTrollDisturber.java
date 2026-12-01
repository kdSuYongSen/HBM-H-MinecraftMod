// 移植自 HBM: Space 1.0.27_X5645_H261: com/hbm/blocks/machine/MachineTrollDisturber.java（1:1，仅重写包名）
package com.hbm.hashup.space.blocks.machine;

import com.hbm.entity.logic.EntityNukeExplosionMK3;
import com.hbm.handler.radiation.ChunkRadiationManager;
import java.util.Random;
import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.world.World;

public class MachineTrollDisturber extends Block {
   float absorb = 0.0F;

   public MachineTrollDisturber(float ab) {
      super(Material.iron);
      this.setTickRandomly(true);
      this.absorb = ab;
   }

   public int tickRate(World world) {
      return 10;
   }

   public void onBlockAdded(World world, int x, int y, int z) {
      if (!world.isRemote) {
         world.scheduleBlockUpdate(x, y, z, this, this.tickRate(world));
      }

      ChunkRadiationManager.proxy.decrementRad(world, x, y, z, this.absorb);
   }

   public void updateTick(World world, int x, int y, int z, Random rand) {
      super.onBlockAdded(world, x, y, z);
      if (!world.isRemote) {
         world.scheduleBlockUpdate(x, y, z, this, this.tickRate(world));
         EntityNukeExplosionMK3.at.put(new EntityNukeExplosionMK3.ATEntry(world.provider.dimensionId, x, y, z), world.getTotalWorldTime() + 100L);
      }
   }
}
