package com.hbm.world.feature;

import com.hbm.blocks.ModBlocks;
import com.hbm.blocks.generic.BlockBedrockOreTE;
import com.hbm.config.WorldConfig;
import com.hbm.inventory.FluidStack;
import com.hbm.inventory.OreDictManager;
import com.hbm.inventory.fluid.Fluids;
import com.hbm.items.ModItems;
import com.hbm.items.special.ItemBedrockOre;
import com.hbm.items.special.ItemBedrockOreBase;
import com.hbm.items.special.ItemBedrockOreNew;
import com.hbm.util.WeightedRandomGeneric;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.block.Block;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.item.ItemStack;
import net.minecraft.world.World;

public class BedrockOre {
   public static List<WeightedRandomGeneric<BedrockOre.BedrockOreDefinition>> weightedOresNether = new ArrayList<>();
   public static final FluidStack BORE_TIER_1 = null;
   public static final FluidStack BORE_TIER_2 = new FluidStack(Fluids.WATER, 1000);
   public static final FluidStack BORE_TIER_3 = new FluidStack(Fluids.SULFURIC_ACID, 1000);
   public static final FluidStack BORE_TIER_4 = new FluidStack(Fluids.SOLVENT, 2000);

   public static void init() {
      registerBedrockOre(
         weightedOresNether, new BedrockOre.BedrockOreDefinition(new ItemStack(Items.glowstone_dust, 4), 1, 16383821), WorldConfig.bedrockGlowstoneSpawn
      );
      registerBedrockOre(
         weightedOresNether, new BedrockOre.BedrockOreDefinition(new ItemStack(ModItems.powder_fire, 4), 1, 14103583), WorldConfig.bedrockPhosphorusSpawn
      );
      registerBedrockOre(weightedOresNether, new BedrockOre.BedrockOreDefinition(new ItemStack(Items.quartz, 4), 1, 15790045), WorldConfig.bedrockQuartzSpawn);
   }

   public static void registerBedrockOre(List list, BedrockOre.BedrockOreDefinition def, int weight) {
      WeightedRandomGeneric<BedrockOre.BedrockOreDefinition> weighted = new WeightedRandomGeneric<>(def, weight);
      list.add(weighted);
   }

   public static void generate(World world, int x, int z, ItemStack stack, FluidStack acid, int color, int tier) {
      generate(world, x, z, stack, acid, color, tier, ModBlocks.stone_depth);
   }

   public static void generateAuto(World world, int x, int z) {
      double totalLevel = 0.0;

      for (ItemBedrockOreNew.BedrockOreType type : ItemBedrockOreNew.BedrockOreType.values()) {
         totalLevel += ItemBedrockOreBase.getOreLevel(x, z, type);
      }

      totalLevel /= ItemBedrockOreNew.BedrockOreType.values().length;
      FluidStack acid = getBoreFluid(totalLevel);
      int tier = getTier(totalLevel);
      generate(world, x, z, new ItemStack(ModItems.bedrock_ore_base), acid, 14125590, tier, ModBlocks.stone_depth);
   }

   public static FluidStack getBoreFluid(double density) {
      if (density > 1.5) {
         return BORE_TIER_4;
      } else if (density > 1.0) {
         return BORE_TIER_3;
      } else {
         return density > 0.75 ? BORE_TIER_2 : BORE_TIER_1;
      }
   }

   public static int getTier(double density) {
      if (density > 1.5) {
         return 4;
      } else if (density > 1.0) {
         return 3;
      } else {
         return density > 0.75 ? 2 : 1;
      }
   }

   public static void generate(World world, int x, int z, ItemStack stack, FluidStack acid, int color, int tier, Block depthRock) {
      for (int ix = x - 1; ix <= x + 1; ix++) {
         for (int iz = z - 1; iz <= z + 1; iz++) {
            Block b = world.getBlock(ix, 0, iz);
            if (b.isReplaceableOreGen(world, ix, 0, iz, Blocks.bedrock) && (ix == x && iz == z || world.rand.nextBoolean())) {
               world.setBlock(ix, 0, iz, ModBlocks.ore_bedrock);
               BlockBedrockOreTE.TileEntityBedrockOre ore = (BlockBedrockOreTE.TileEntityBedrockOre)world.getTileEntity(ix, 0, iz);
               ore.resource = stack;
               ore.color = color;
               ore.shape = world.rand.nextInt(10);
               ore.acidRequirement = acid;
               ore.tier = tier;
               world.markBlockForUpdate(ix, 0, iz);
               world.markTileEntityChunkModified(ix, 0, iz, ore);
            }
         }
      }

      for (int ix = x - 3; ix <= x + 3; ix++) {
         for (int izx = z - 3; izx <= z + 3; izx++) {
            for (int iy = 1; iy < 7; iy++) {
               if (iy < 3 || world.getBlock(ix, iy, izx) == Blocks.bedrock) {
                  Block b = world.getBlock(ix, iy, izx);
                  if (b.isReplaceableOreGen(world, ix, iy, izx, Blocks.stone) || b.isReplaceableOreGen(world, ix, iy, izx, Blocks.bedrock)) {
                     world.setBlock(ix, iy, izx, depthRock);
                  }
               }
            }
         }
      }
   }

   public static class BedrockOreDefinition {
      public ItemStack stack;
      public FluidStack acid;
      public String id;
      public int tier;
      public int color;

      public BedrockOreDefinition(ItemStack stack, int tier, int color) {
         this(stack, tier, color, null);
      }

      public BedrockOreDefinition(ItemStack stack, int tier, int color, FluidStack acid) {
         this.stack = stack;
         this.id = stack.toString();
         this.tier = tier;
         this.color = color;
         this.acid = acid;
      }

      public BedrockOreDefinition(ItemBedrockOre.EnumBedrockOre type, int tier) {
         this(type, tier, null);
      }

      public BedrockOreDefinition(ItemBedrockOre.EnumBedrockOre type, int tier, FluidStack acid) {
         this.stack = OreDictManager.DictFrame.fromOne(ModItems.ore_bedrock, type);
         this.id = "ore" + type.oreName;
         this.color = type.color;
         this.tier = tier;
         this.acid = acid;
      }
   }
}
