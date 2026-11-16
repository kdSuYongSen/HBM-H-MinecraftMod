package com.hbm.world.gen.nbt.selector;

import java.util.Random;

public class BiomeFillerSelector extends BiomeBlockSelector {
   public void selectBlocks(Random rand, int x, int y, int z, boolean notInterior) {
      this.field_151562_a = this.nextBiome.fillerBlock;
   }
}
