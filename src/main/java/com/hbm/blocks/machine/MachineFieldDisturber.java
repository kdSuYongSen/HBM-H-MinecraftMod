package com.hbm.blocks.machine;

import com.hbm.entity.logic.EntityNukeExplosionMK3;
import java.util.Random;
import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.world.World;

public class MachineFieldDisturber extends Block {
   public MachineFieldDisturber() {
      super(Material.iron);
   }

   public int tickRate(World world) {
      return 10;
   }

   public void onBlockAdded(World world, int x, int y, int z) {
      if (!world.isRemote) {
         world.scheduleBlockUpdate(x, y, z, this, this.tickRate(world));
      }
   }

   public void updateTick(World world, int x, int y, int z, Random rand) {
      if (!world.isRemote) {
         world.scheduleBlockUpdate(x, y, z, this, this.tickRate(world));
         EntityNukeExplosionMK3.at.put(new EntityNukeExplosionMK3.ATEntry(world.provider.dimensionId, x, y, z), world.getTotalWorldTime() + 100L);
      }
   }
}
