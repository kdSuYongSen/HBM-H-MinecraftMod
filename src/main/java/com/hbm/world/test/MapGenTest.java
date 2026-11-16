package com.hbm.world.test;

import net.minecraft.world.gen.structure.MapGenStructure;
import net.minecraft.world.gen.structure.StructureStart;

public class MapGenTest extends MapGenStructure {
   public String func_143025_a() {
      return "HFR_TEST";
   }

   protected boolean canSpawnStructureAtCoords(int x, int z) {
      return true;
   }

   protected StructureStart getStructureStart(int x, int z) {
      return new StructureStartTest(this.worldObj, this.rand, x, z);
   }
}
