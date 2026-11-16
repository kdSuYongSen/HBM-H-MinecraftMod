package com.hbm.world.gen.nbt.selector;

import java.util.Random;
import net.minecraft.init.Blocks;
import net.minecraft.world.gen.structure.StructureComponent.BlockSelector;

public class BrickSelector extends BlockSelector {
   public void selectBlocks(Random rand, int x, int y, int z, boolean notInterior) {
      this.field_151562_a = Blocks.brick_block;
   }
}
