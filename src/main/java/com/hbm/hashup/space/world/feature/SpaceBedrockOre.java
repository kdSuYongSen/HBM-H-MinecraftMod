// 移植自 HBM: Space 1.0.27_X5645_H261: com/hbm/world/feature/BedrockOre.java（1:1，仅重写包名）
package com.hbm.hashup.space.world.feature;

import com.hbm.blocks.BlockEnums;
import com.hbm.blocks.ModBlocks;
import com.hbm.blocks.generic.BlockBedrockOreTE;
import com.hbm.config.WorldConfig;
import com.hbm.hashup.space.dim.SolarSystem;
import com.hbm.inventory.FluidStack;
import com.hbm.inventory.OreDictManager;
import com.hbm.inventory.fluid.Fluids;
import com.hbm.items.ItemEnums;
import com.hbm.items.ModItems;
import com.hbm.items.special.ItemBedrockOre;
import com.hbm.util.WeightedRandomGeneric;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.block.Block;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.item.ItemStack;
import net.minecraft.world.World;

public class SpaceBedrockOre {
   public static List<WeightedRandomGeneric<SpaceBedrockOre.BedrockOreDefinition>> weightedOres = new ArrayList<>();
   public static List<WeightedRandomGeneric<SpaceBedrockOre.BedrockOreDefinition>> weightedOresNether = new ArrayList<>();
   public static Map<SolarSystem.Body, List<WeightedRandomGeneric<SpaceBedrockOre.BedrockOreDefinition>>> weightedPlanetOres = new HashMap<>();
   public static HashMap<String, SpaceBedrockOre.BedrockOreDefinition> replacements = new HashMap<>();

   public static void init() {
      SpaceBedrockOre.BedrockOreDefinition iron = new SpaceBedrockOre.BedrockOreDefinition(ItemBedrockOre.EnumBedrockOre.IRON, 1);
      SpaceBedrockOre.BedrockOreDefinition copper = new SpaceBedrockOre.BedrockOreDefinition(ItemBedrockOre.EnumBedrockOre.COPPER, 1);
      SpaceBedrockOre.BedrockOreDefinition borax = new SpaceBedrockOre.BedrockOreDefinition(
         ItemBedrockOre.EnumBedrockOre.BORAX, 3, new FluidStack(Fluids.SULFURIC_ACID, 500)
      );
      SpaceBedrockOre.BedrockOreDefinition chlorocalcite = new SpaceBedrockOre.BedrockOreDefinition(
         ItemBedrockOre.EnumBedrockOre.CHLOROCALCITE, 3, new FluidStack(Fluids.SULFURIC_ACID, 500)
      );
      SpaceBedrockOre.BedrockOreDefinition asbestos = new SpaceBedrockOre.BedrockOreDefinition(ItemBedrockOre.EnumBedrockOre.ASBESTOS, 2);
      SpaceBedrockOre.BedrockOreDefinition niobium = new SpaceBedrockOre.BedrockOreDefinition(
         ItemBedrockOre.EnumBedrockOre.NIOBIUM, 2, new FluidStack(Fluids.PEROXIDE, 500)
      );
      SpaceBedrockOre.BedrockOreDefinition neodymium = new SpaceBedrockOre.BedrockOreDefinition(
         ItemBedrockOre.EnumBedrockOre.NEODYMIUM, 3, new FluidStack(Fluids.PEROXIDE, 500)
      );
      SpaceBedrockOre.BedrockOreDefinition titanium = new SpaceBedrockOre.BedrockOreDefinition(
         ItemBedrockOre.EnumBedrockOre.TITANIUM, 2, new FluidStack(Fluids.SULFURIC_ACID, 500)
      );
      SpaceBedrockOre.BedrockOreDefinition tungsten = new SpaceBedrockOre.BedrockOreDefinition(
         ItemBedrockOre.EnumBedrockOre.TUNGSTEN, 2, new FluidStack(Fluids.PEROXIDE, 500)
      );
      SpaceBedrockOre.BedrockOreDefinition gold = new SpaceBedrockOre.BedrockOreDefinition(ItemBedrockOre.EnumBedrockOre.GOLD, 1);
      SpaceBedrockOre.BedrockOreDefinition uranium = new SpaceBedrockOre.BedrockOreDefinition(
         ItemBedrockOre.EnumBedrockOre.URANIUM, 4, new FluidStack(Fluids.SULFURIC_ACID, 500)
      );
      SpaceBedrockOre.BedrockOreDefinition thorium = new SpaceBedrockOre.BedrockOreDefinition(
         ItemBedrockOre.EnumBedrockOre.THORIUM, 4, new FluidStack(Fluids.SULFURIC_ACID, 500)
      );
      SpaceBedrockOre.BedrockOreDefinition fluorite = new SpaceBedrockOre.BedrockOreDefinition(ItemBedrockOre.EnumBedrockOre.FLUORITE, 1);
      SpaceBedrockOre.BedrockOreDefinition coal = new SpaceBedrockOre.BedrockOreDefinition(new ItemStack(Items.coal, 8), 1, 2105376);
      SpaceBedrockOre.BedrockOreDefinition niter = new SpaceBedrockOre.BedrockOreDefinition(
         new ItemStack(ModItems.niter, 4), 2, 8421504, new FluidStack(Fluids.PEROXIDE, 500)
      );
      SpaceBedrockOre.BedrockOreDefinition redstone = new SpaceBedrockOre.BedrockOreDefinition(new ItemStack(Items.redstone, 4), 1, 13635600);
      SpaceBedrockOre.BedrockOreDefinition emerald = new SpaceBedrockOre.BedrockOreDefinition(new ItemStack(Items.emerald, 4), 1, 4185477);
      SpaceBedrockOre.BedrockOreDefinition rare = new SpaceBedrockOre.BedrockOreDefinition(
         OreDictManager.DictFrame.fromOne(ModItems.chunk_ore, ItemEnums.EnumChunkType.RARE), 2, 9410969, new FluidStack(Fluids.PEROXIDE, 500)
      );
      SpaceBedrockOre.BedrockOreDefinition bauxite = new SpaceBedrockOre.BedrockOreDefinition(
         OreDictManager.DictFrame.fromOne(ModBlocks.stone_resource, BlockEnums.EnumStoneType.BAUXITE, 2), 1, 15692307
      );
      SpaceBedrockOre.BedrockOreDefinition glowstone = new SpaceBedrockOre.BedrockOreDefinition(new ItemStack(Items.glowstone_dust, 4), 1, 16383821);
      SpaceBedrockOre.BedrockOreDefinition phosporous = new SpaceBedrockOre.BedrockOreDefinition(new ItemStack(ModItems.powder_fire, 4), 1, 14103583);
      SpaceBedrockOre.BedrockOreDefinition quartz = new SpaceBedrockOre.BedrockOreDefinition(new ItemStack(Items.quartz, 4), 1, 15790045);
      SpaceBedrockOre.BedrockOreDefinition nickel = new SpaceBedrockOre.BedrockOreDefinition(ItemBedrockOre.EnumBedrockOre.NIOBIUM, 2);
      SpaceBedrockOre.BedrockOreDefinition cadmium = new SpaceBedrockOre.BedrockOreDefinition(
         ItemBedrockOre.EnumBedrockOre.GOLD, 3, new FluidStack(Fluids.SULFURIC_ACID, 500)
      );
      SpaceBedrockOre.BedrockOreDefinition zinc = new SpaceBedrockOre.BedrockOreDefinition(ItemBedrockOre.EnumBedrockOre.COPPER, 2);
      SpaceBedrockOre.BedrockOreDefinition lithium = new SpaceBedrockOre.BedrockOreDefinition(new ItemStack(ModItems.powder_lithium, 4), 1, 16777215);
      SpaceBedrockOre.BedrockOreDefinition ice = new SpaceBedrockOre.BedrockOreDefinition(new ItemStack(Blocks.packed_ice, 8), 1, 11206655);
      SpaceBedrockOre.BedrockOreDefinition coltan = new SpaceBedrockOre.BedrockOreDefinition(new ItemStack(ModItems.fragment_coltan), 1, 10980730);
      SpaceBedrockOre.BedrockOreDefinition lanthanium = new SpaceBedrockOre.BedrockOreDefinition(new ItemStack(ModItems.powder_lanthanium), 2, 10598841);
      SpaceBedrockOre.BedrockOreDefinition schrabidium = new SpaceBedrockOre.BedrockOreDefinition(
         new ItemStack(ModItems.powder_schrabidium, 1), 4, 65535, new FluidStack(Fluids.NITRIC_ACID, 500)
      );
      SpaceBedrockOre.BedrockOreDefinition cinnabar = new SpaceBedrockOre.BedrockOreDefinition(new ItemStack(ModItems.cinnebar, 4), 1, 16711680);
      SpaceBedrockOre.BedrockOreDefinition hematite = new SpaceBedrockOre.BedrockOreDefinition(
         OreDictManager.DictFrame.fromOne(ModBlocks.stone_resource, BlockEnums.EnumStoneType.HEMATITE, 2), 1, 15692307
      );
      registerBedrockOre(weightedOres, iron, WorldConfig.bedrockIronSpawn);
      registerBedrockOre(weightedOres, copper, WorldConfig.bedrockCopperSpawn);
      registerBedrockOre(weightedOres, coal, WorldConfig.bedrockCoalSpawn);
      registerBedrockOre(weightedOres, bauxite, WorldConfig.bedrockBauxiteSpawn);
      registerBedrockOre(weightedOresNether, glowstone, WorldConfig.bedrockGlowstoneSpawn);
      registerBedrockOre(weightedOresNether, phosporous, WorldConfig.bedrockPhosphorusSpawn);
      registerBedrockOre(weightedOresNether, quartz, WorldConfig.bedrockQuartzSpawn);
      registerBedrockOre(SolarSystem.Body.MUN, lithium, 100);
      registerBedrockOre(SolarSystem.Body.MUN, niter, WorldConfig.bedrockNiterSpawn);
      registerBedrockOre(SolarSystem.Body.MUN, zinc, 100);
      registerBedrockOre(SolarSystem.Body.MUN, ice, 100);
      registerBedrockOre(SolarSystem.Body.MUN, iron, WorldConfig.bedrockIronSpawn);
      registerBedrockOre(SolarSystem.Body.MUN, copper, WorldConfig.bedrockCopperSpawn);
      registerBedrockOre(SolarSystem.Body.MUN, quartz, WorldConfig.bedrockQuartzSpawn);
      registerBedrockOre(SolarSystem.Body.MUN, titanium, WorldConfig.bedrockTitaniumSpawn);
      registerBedrockOre(SolarSystem.Body.MINMUS, ice, 100);
      registerBedrockOre(SolarSystem.Body.MINMUS, iron, WorldConfig.bedrockIronSpawn);
      registerBedrockOre(SolarSystem.Body.MINMUS, copper, WorldConfig.bedrockCopperSpawn);
      registerBedrockOre(SolarSystem.Body.MINMUS, neodymium, WorldConfig.bedrockNeodymiumSpawn);
      registerBedrockOre(SolarSystem.Body.MINMUS, borax, WorldConfig.bedrockBoraxSpawn);
      registerBedrockOre(SolarSystem.Body.MINMUS, tungsten, WorldConfig.bedrockTungstenSpawn);
      registerBedrockOre(SolarSystem.Body.DUNA, ice, 100);
      registerBedrockOre(SolarSystem.Body.DUNA, iron, WorldConfig.bedrockIronSpawn);
      registerBedrockOre(SolarSystem.Body.DUNA, copper, WorldConfig.bedrockCopperSpawn);
      registerBedrockOre(SolarSystem.Body.DUNA, neodymium, WorldConfig.bedrockNeodymiumSpawn);
      registerBedrockOre(SolarSystem.Body.DUNA, thorium, WorldConfig.bedrockThoriumSpawn);
      registerBedrockOre(SolarSystem.Body.DUNA, fluorite, WorldConfig.bedrockFluoriteSpawn);
      registerBedrockOre(SolarSystem.Body.DUNA, niter, WorldConfig.bedrockNiterSpawn);
      registerBedrockOre(SolarSystem.Body.DUNA, hematite, 100);
      registerBedrockOre(SolarSystem.Body.IKE, iron, WorldConfig.bedrockIronSpawn);
      registerBedrockOre(SolarSystem.Body.IKE, copper, WorldConfig.bedrockCopperSpawn);
      registerBedrockOre(SolarSystem.Body.IKE, nickel, 100);
      registerBedrockOre(SolarSystem.Body.IKE, zinc, 100);
      registerBedrockOre(SolarSystem.Body.IKE, quartz, WorldConfig.bedrockQuartzSpawn);
      registerBedrockOre(SolarSystem.Body.IKE, titanium, WorldConfig.bedrockTitaniumSpawn);
      registerBedrockOre(SolarSystem.Body.IKE, redstone, WorldConfig.bedrockRedstoneSpawn);
      registerBedrockOre(SolarSystem.Body.DRES, iron, WorldConfig.bedrockIronSpawn);
      registerBedrockOre(SolarSystem.Body.DRES, copper, WorldConfig.bedrockCopperSpawn);
      registerBedrockOre(SolarSystem.Body.DRES, cadmium, 100);
      registerBedrockOre(SolarSystem.Body.DRES, coltan, 100);
      registerBedrockOre(SolarSystem.Body.DRES, lanthanium, 50);
      registerBedrockOre(SolarSystem.Body.DRES, gold, WorldConfig.bedrockGoldSpawn);
      registerBedrockOre(SolarSystem.Body.DRES, redstone, WorldConfig.bedrockRedstoneSpawn);
      registerBedrockOre(SolarSystem.Body.LAYTHE, iron, WorldConfig.bedrockIronSpawn);
      registerBedrockOre(SolarSystem.Body.LAYTHE, copper, WorldConfig.bedrockCopperSpawn);
      registerBedrockOre(SolarSystem.Body.LAYTHE, rare, WorldConfig.bedrockRareEarthSpawn);
      registerBedrockOre(SolarSystem.Body.LAYTHE, asbestos, WorldConfig.bedrockAsbestosSpawn);
      registerBedrockOre(SolarSystem.Body.LAYTHE, emerald, WorldConfig.bedrockEmeraldSpawn);
      registerBedrockOre(SolarSystem.Body.LAYTHE, uranium, WorldConfig.bedrockUraniumSpawn);
      registerBedrockOre(SolarSystem.Body.MOHO, iron, WorldConfig.bedrockIronSpawn);
      registerBedrockOre(SolarSystem.Body.MOHO, copper, WorldConfig.bedrockCopperSpawn);
      registerBedrockOre(SolarSystem.Body.MOHO, glowstone, WorldConfig.bedrockGlowstoneSpawn);
      registerBedrockOre(SolarSystem.Body.MOHO, phosporous, WorldConfig.bedrockPhosphorusSpawn);
      registerBedrockOre(SolarSystem.Body.MOHO, chlorocalcite, WorldConfig.bedrockChlorocalciteSpawn);
      registerBedrockOre(SolarSystem.Body.MOHO, cinnabar, 100);
      registerBedrockOre(SolarSystem.Body.EVE, uranium, WorldConfig.bedrockUraniumSpawn);
      registerBedrockOre(SolarSystem.Body.EVE, thorium, WorldConfig.bedrockThoriumSpawn);
      registerBedrockOre(SolarSystem.Body.EVE, niobium, WorldConfig.bedrockNiobiumSpawn);
      registerBedrockOre(SolarSystem.Body.EVE, rare, WorldConfig.bedrockRareEarthSpawn);
      registerBedrockOre(SolarSystem.Body.EVE, schrabidium, 100);
      registerBedrockOre(SolarSystem.Body.EVE, cinnabar, 100);
   }

   public static void registerBedrockOre(List<WeightedRandomGeneric<SpaceBedrockOre.BedrockOreDefinition>> list, SpaceBedrockOre.BedrockOreDefinition def, int weight) {
      WeightedRandomGeneric<SpaceBedrockOre.BedrockOreDefinition> weighted = new WeightedRandomGeneric<>(def, weight);
      list.add(weighted);
   }

   public static void registerBedrockOre(SolarSystem.Body body, SpaceBedrockOre.BedrockOreDefinition def, int weight) {
      WeightedRandomGeneric<SpaceBedrockOre.BedrockOreDefinition> weighted = new WeightedRandomGeneric<>(def, weight);
      if (!weightedPlanetOres.containsKey(body)) {
         weightedPlanetOres.put(body, new ArrayList<>());
      }

      List<WeightedRandomGeneric<SpaceBedrockOre.BedrockOreDefinition>> list = weightedPlanetOres.get(body);
      list.add(weighted);
   }

   public static void generate(World world, int x, int z, ItemStack stack, FluidStack acid, int color, int tier) {
      generate(world, x, z, stack, acid, color, tier, ModBlocks.stone_depth, Blocks.stone);
   }

   public static void generate(World world, int x, int z, ItemStack stack, FluidStack acid, int color, int tier, Block depthRock, Block targetBlock) {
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
                  if (b.isReplaceableOreGen(world, ix, iy, izx, targetBlock) || b.isReplaceableOreGen(world, ix, iy, izx, Blocks.bedrock)) {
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
