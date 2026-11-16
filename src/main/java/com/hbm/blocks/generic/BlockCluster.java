package com.hbm.blocks.generic;

import com.hbm.blocks.ModBlocks;
import com.hbm.items.ModItems;
import java.util.Random;
import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.item.Item;

public class BlockCluster extends Block {
   public BlockCluster(Material mat) {
      super(mat);
   }

   public Item getItemDropped(int i, Random rand, int j) {
      return this.getDrop();
   }

   private Item getDrop() {
      if (this == ModBlocks.cluster_iron) {
         return ModItems.crystal_iron;
      } else if (this == ModBlocks.cluster_titanium) {
         return ModItems.crystal_titanium;
      } else if (this == ModBlocks.cluster_aluminium) {
         return ModItems.crystal_aluminium;
      } else {
         return this == ModBlocks.cluster_copper ? ModItems.crystal_copper : null;
      }
   }
}
