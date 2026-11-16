package com.hbm.blocks.generic;

import com.hbm.blocks.ModBlocks;
import com.hbm.items.ModItems;
import java.util.Random;
import net.minecraft.item.Item;

public class BlockDepthOre extends BlockDepth {
   public Item getItemDropped(int metadata, Random rand, int fortune) {
      if (this == ModBlocks.cluster_depth_iron) {
         return ModItems.crystal_iron;
      } else if (this == ModBlocks.cluster_depth_titanium) {
         return ModItems.crystal_titanium;
      } else if (this == ModBlocks.cluster_depth_tungsten) {
         return ModItems.crystal_tungsten;
      } else if (this == ModBlocks.ore_depth_cinnebar) {
         return ModItems.cinnebar;
      } else if (this == ModBlocks.ore_depth_zirconium) {
         return ModItems.nugget_zirconium;
      } else if (this == ModBlocks.ore_depth_nether_neodymium) {
         return ModItems.fragment_neodymium;
      } else if (this == ModBlocks.ore_depth_borax) {
         return ModItems.powder_borax;
      } else {
         return this == ModBlocks.ore_alexandrite ? ModItems.gem_alexandrite : super.getItemDropped(metadata, rand, fortune);
      }
   }

   public int quantityDropped(Random rand) {
      if (this == ModBlocks.ore_depth_cinnebar) {
         return 2 + rand.nextInt(3);
      } else if (this == ModBlocks.ore_depth_zirconium) {
         return 2 + rand.nextInt(2);
      } else {
         return this == ModBlocks.ore_depth_nether_neodymium ? 2 + rand.nextInt(2) : super.quantityDropped(rand);
      }
   }

   public int quantityDroppedWithBonus(int fortune, Random rand) {
      int quantity = this.quantityDropped(rand) * (Math.max(rand.nextInt(fortune + 2) - 1, 0) + 1);
      if (this == ModBlocks.ore_alexandrite && quantity > 2) {
         quantity = 2;
      }

      return quantity;
   }
}
