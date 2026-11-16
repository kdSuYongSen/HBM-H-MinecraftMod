package com.hbm.inventory.recipes;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.stream.JsonWriter;
import com.hbm.blocks.BlockEnums;
import com.hbm.blocks.ModBlocks;
import com.hbm.blocks.generic.BlockBobble;
import com.hbm.interfaces.Untested;
import com.hbm.inventory.OreDictManager;
import com.hbm.inventory.RecipesCommon;
import com.hbm.inventory.recipes.loader.SerializableRecipe;
import com.hbm.items.ItemEnums;
import com.hbm.items.ModItems;
import com.hbm.items.machine.ItemDrive;
import com.hbm.items.special.ItemBedrockOre;
import com.hbm.main.MainRegistry;
import com.hbm.util.Compat;
import java.io.IOException;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import net.minecraft.block.Block;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraftforge.oredict.OreDictionary;

public class ShredderRecipes extends SerializableRecipe {
   public static HashMap<RecipesCommon.ComparableStack, ItemStack> shredderRecipes = new HashMap<>();
   public static HashMap<Object, Object> neiShredderRecipes;

   @Override
   public void registerPost() {
      String[] names = OreDictionary.getOreNames();

      for (int i = 0; i < names.length; i++) {
         String name = names[i];
         if (name != null && !name.isEmpty() && !name.contains("Any")) {
            List<ItemStack> matches = OreDictionary.getOres(name);
            if (matches != null && !matches.isEmpty()) {
               generateRecipes("ingot", name, matches, 1);
               generateRecipes("plate", name, matches, 1);
               generateRecipes("gem", name, matches, 1);
               generateRecipes("crystal", name, matches, 1);
               generateRecipes("ore", name, matches, 2);
               if (name.length() > 5 && name.substring(0, 5).equals("block")) {
                  ItemStack dust = getDustByName(name.substring(5));
                  if (dust != null && dust.getItem() != ModItems.scrap) {
                     dust.stackSize = 9;
                     if (getIngotOrGemByName(name.substring(5)) == null) {
                        dust.stackSize = 4;
                     }

                     for (ItemStack stack : matches) {
                        putIfValid(stack, dust, name);
                     }
                  }
               }

               if (name.length() > 7 && name.substring(0, 8).equals("dustTiny")) {
                  for (ItemStack stack : matches) {
                     putIfValid(stack, new ItemStack(ModItems.dust_tiny), name);
                  }
               } else if (name.length() > 3 && name.substring(0, 4).equals("dust")) {
                  for (ItemStack stack : matches) {
                     putIfValid(stack, new ItemStack(ModItems.dust), name);
                  }
               }
            }
         }
      }
   }

   @Untested
   private static void generateRecipes(String prefix, String name, List<ItemStack> matches, int outCount) {
      int len = prefix.length();
      if (name.length() > len && name.substring(0, len).equals(prefix)) {
         String matName = name.substring(len);
         ItemStack dust = getDustByName(matName);
         if (dust != null && dust.getItem() != ModItems.scrap) {
            dust.stackSize = outCount;

            for (ItemStack stack : matches) {
               putIfValid(stack, dust, name);
            }
         }
      }
   }

   private static void putIfValid(ItemStack in, ItemStack dust, String name) {
      if (in != null) {
         if (in.getItem() != null) {
            setRecipe(new RecipesCommon.ComparableStack(in), dust);
         } else {
            MainRegistry.logger.error("Ore dict entry '" + name + "' has a null item in its stack! How does that even happen?");
            Thread.currentThread();
            Thread.dumpStack();
         }
      } else {
         MainRegistry.logger.error("Ore dict entry '" + name + "' has a null stack!");
         Thread.currentThread();
         Thread.dumpStack();
      }
   }

   @Override
   public void registerDefaults() {
      setRecipe(ModItems.scrap, new ItemStack(ModItems.dust));
      setRecipe(ModItems.dust, new ItemStack(ModItems.dust));
      setRecipe(ModItems.dust_tiny, new ItemStack(ModItems.dust_tiny));
      setRecipe(Blocks.glowstone, new ItemStack(Items.glowstone_dust, 4));
      setRecipe(new ItemStack(Blocks.quartz_block, 1, 0), new ItemStack(ModItems.powder_quartz, 4));
      setRecipe(new ItemStack(Blocks.quartz_block, 1, 1), new ItemStack(ModItems.powder_quartz, 4));
      setRecipe(new ItemStack(Blocks.quartz_block, 1, 2), new ItemStack(ModItems.powder_quartz, 4));
      setRecipe(Blocks.quartz_stairs, new ItemStack(ModItems.powder_quartz, 3));
      setRecipe(new ItemStack(Blocks.stone_slab, 1, 7), new ItemStack(ModItems.powder_quartz, 2));
      setRecipe(Items.quartz, new ItemStack(ModItems.powder_quartz));
      setRecipe(Blocks.quartz_ore, new ItemStack(ModItems.powder_quartz, 2));
      setRecipe(ModBlocks.ore_nether_fire, new ItemStack(ModItems.powder_fire, 6));
      setRecipe(Blocks.packed_ice, new ItemStack(ModItems.powder_ice, 1));
      setRecipe(ModBlocks.brick_light, new ItemStack(Items.clay_ball, 4));
      setRecipe(ModBlocks.concrete, new ItemStack(Blocks.gravel, 1));
      setRecipe(ModBlocks.concrete_smooth, new ItemStack(Blocks.gravel, 1));
      setRecipe(ModBlocks.brick_concrete, new ItemStack(Blocks.gravel, 1));
      setRecipe(ModBlocks.brick_concrete_mossy, new ItemStack(Blocks.gravel, 1));
      setRecipe(ModBlocks.brick_concrete_cracked, new ItemStack(Blocks.gravel, 1));
      setRecipe(ModBlocks.brick_concrete_broken, new ItemStack(Blocks.gravel, 1));
      setRecipe(ModBlocks.brick_obsidian, new ItemStack(ModBlocks.gravel_obsidian, 1));
      setRecipe(Blocks.obsidian, new ItemStack(ModBlocks.gravel_obsidian, 1));
      setRecipe(Blocks.stone, new ItemStack(Blocks.gravel, 1));
      setRecipe(ModBlocks.ore_oil_empty, new ItemStack(Blocks.gravel, 1));
      setRecipe(Blocks.cobblestone, new ItemStack(Blocks.gravel, 1));
      setRecipe(Blocks.stonebrick, new ItemStack(Blocks.gravel, 1));
      setRecipe(Blocks.gravel, new ItemStack(Blocks.sand, 1));
      setRecipe(Blocks.brick_block, new ItemStack(Items.clay_ball, 4));
      setRecipe(Blocks.brick_stairs, new ItemStack(Items.clay_ball, 3));
      setRecipe(Items.flower_pot, new ItemStack(Items.clay_ball, 3));
      setRecipe(Items.brick, new ItemStack(Items.clay_ball, 1));
      setRecipe(Blocks.sandstone, new ItemStack(Blocks.sand, 4));
      setRecipe(Blocks.sandstone_stairs, new ItemStack(Blocks.sand, 6));
      setRecipe(Blocks.clay, new ItemStack(Items.clay_ball, 4));
      setRecipe(Blocks.hardened_clay, new ItemStack(Items.clay_ball, 4));
      setRecipe(Blocks.tnt, new ItemStack(Items.gunpowder, Compat.isModLoaded("gregtech") ? 4 : 5));
      setRecipe(OreDictManager.DictFrame.fromOne(ModBlocks.stone_resource, BlockEnums.EnumStoneType.LIMESTONE), new ItemStack(ModItems.powder_limestone, 4));
      setRecipe(ModBlocks.stone_gneiss, new ItemStack(ModItems.powder_lithium_tiny, 1));
      setRecipe(ModItems.fragment_neodymium, new ItemStack(ModItems.powder_neodymium_tiny, 1));
      setRecipe(ModItems.fragment_cobalt, new ItemStack(ModItems.powder_cobalt_tiny, 1));
      setRecipe(ModItems.fragment_niobium, new ItemStack(ModItems.powder_niobium_tiny, 1));
      setRecipe(ModItems.fragment_cerium, new ItemStack(ModItems.powder_cerium_tiny, 1));
      setRecipe(ModItems.fragment_lanthanium, new ItemStack(ModItems.powder_lanthanium_tiny, 1));
      setRecipe(ModItems.fragment_actinium, new ItemStack(ModItems.powder_actinium_tiny, 1));
      setRecipe(ModItems.fragment_boron, new ItemStack(ModItems.powder_boron_tiny, 1));
      setRecipe(ModItems.fragment_meteorite, new ItemStack(ModItems.powder_meteorite_tiny, 1));
      setRecipe(ModBlocks.block_meteor, new ItemStack(ModItems.powder_meteorite, 10));
      setRecipe(Items.enchanted_book, new ItemStack(ModItems.powder_magic, 1));
      setRecipe(ModBlocks.meteor_polished, new ItemStack(ModItems.powder_meteorite, 1));
      setRecipe(ModBlocks.meteor_brick, new ItemStack(ModItems.powder_meteorite, 1));
      setRecipe(ModBlocks.meteor_brick_mossy, new ItemStack(ModItems.powder_meteorite, 1));
      setRecipe(ModBlocks.meteor_brick_cracked, new ItemStack(ModItems.powder_meteorite, 1));
      setRecipe(ModBlocks.meteor_brick_chiseled, new ItemStack(ModItems.powder_meteorite, 1));
      setRecipe(ModBlocks.meteor_pillar, new ItemStack(ModItems.powder_meteorite, 1));
      setRecipe(ModBlocks.ore_rare, new ItemStack(ModItems.powder_desh_mix, 1));
      setRecipe(Blocks.diamond_ore, new ItemStack(ModBlocks.gravel_diamond, 2));
      setRecipe(ModBlocks.ore_sellafield_diamond, new ItemStack(ModBlocks.gravel_diamond, 2));
      setRecipe(ModBlocks.boxcar, new ItemStack(ModItems.powder_steel, 32));
      setRecipe(ModItems.ingot_schrabidate, new ItemStack(ModItems.powder_schrabidate, 1));
      setRecipe(ModBlocks.block_schrabidate, new ItemStack(ModItems.powder_schrabidate, 9));
      setRecipe(ModItems.coal_infernal, new ItemStack(ModItems.powder_coal, 2));
      setRecipe(Items.fermented_spider_eye, new ItemStack(ModItems.powder_poison, 3));
      setRecipe(Items.poisonous_potato, new ItemStack(ModItems.powder_poison, 1));
      setRecipe(ModBlocks.ore_tektite_osmiridium, new ItemStack(ModItems.powder_tektite, 1));
      setRecipe(Blocks.dirt, new ItemStack(ModItems.dust, 1));
      setRecipe(Items.reeds, new ItemStack(Items.sugar, 3));
      setRecipe(Items.apple, new ItemStack(Items.sugar, 1));
      setRecipe(Items.carrot, new ItemStack(Items.sugar, 1));
      setRecipe(ModItems.can_empty, new ItemStack(ModItems.powder_aluminium, 2));
      setRecipe(OreDictManager.DictFrame.fromOne(ModItems.chunk_ore, ItemEnums.EnumChunkType.RARE), new ItemStack(ModItems.powder_desh_mix));
      setRecipe(Blocks.sand, new ItemStack(ModItems.dust, 2));
      setRecipe(ModBlocks.block_slag, new ItemStack(ModItems.powder_cement, 4));
      setRecipe(ModBlocks.ore_aluminium, OreDictManager.DictFrame.fromOne(ModItems.chunk_ore, ItemEnums.EnumChunkType.CRYOLITE, 2));
      setRecipe(new ItemStack(ModItems.drive, 1, ItemDrive.EnumDriveType.FLASH_BROKEN.ordinal()), new ItemStack(ModItems.powder_polymer, 2));
      setRecipe(new ItemStack(ModItems.drive, 1, ItemDrive.EnumDriveType.DISK_BROKEN.ordinal()), new ItemStack(ModItems.powder_polymer, 4));
      List<ItemStack> logs = OreDictionary.getOres("logWood");
      List<ItemStack> planks = OreDictionary.getOres("plankWood");
      List<ItemStack> saplings = OreDictionary.getOres("treeSapling");
      List<ItemStack> lapis = OreDictionary.getOres("dustLapis");

      for (ItemStack log : logs) {
         setRecipe(log, new ItemStack(ModItems.powder_sawdust, 4));
      }

      for (ItemStack plank : planks) {
         setRecipe(plank, new ItemStack(ModItems.powder_sawdust, 1));
      }

      for (ItemStack sapling : saplings) {
         setRecipe(sapling, new ItemStack(Items.stick, 1));
      }

      for (ItemStack dust : lapis) {
         setRecipe(dust, new ItemStack(ModItems.powder_cobalt_tiny, 1));
      }

      for (ItemBedrockOre.EnumBedrockOre ore : ItemBedrockOre.EnumBedrockOre.values()) {
         int i = ore.ordinal();
         setRecipe(new ItemStack(ModItems.ore_bedrock, 1, i), new ItemStack(ModItems.ore_enriched, 1, i));
         setRecipe(new ItemStack(ModItems.ore_centrifuged, 1, i), new ItemStack(ModItems.ore_enriched, 1, i));
         setRecipe(new ItemStack(ModItems.ore_cleaned, 1, i), new ItemStack(ModItems.ore_enriched, 1, i));
         setRecipe(new ItemStack(ModItems.ore_separated, 1, i), new ItemStack(ModItems.ore_enriched, 1, i));
         setRecipe(new ItemStack(ModItems.ore_purified, 1, i), new ItemStack(ModItems.ore_enriched, 1, i));
         setRecipe(new ItemStack(ModItems.ore_nitrated, 1, i), new ItemStack(ModItems.ore_enriched, 1, i));
         setRecipe(new ItemStack(ModItems.ore_nitrocrystalline, 1, i), new ItemStack(ModItems.ore_enriched, 1, i));
         setRecipe(new ItemStack(ModItems.ore_deepcleaned, 1, i), new ItemStack(ModItems.ore_enriched, 1, i));
         setRecipe(new ItemStack(ModItems.ore_seared, 1, i), new ItemStack(ModItems.ore_enriched, 1, i));
      }

      for (int i = 0; i < 5; i++) {
         setRecipe(new ItemStack(Items.skull, 1, i), new ItemStack(ModItems.biomass, 4));
      }

      setRecipe(ModItems.ingot_schraranium, new ItemStack(ModItems.nugget_schrabidium, 2));
      setRecipe(ModItems.crystal_coal, new ItemStack(ModItems.powder_coal, 3));
      setRecipe(ModItems.crystal_iron, new ItemStack(ModItems.powder_iron, 3));
      setRecipe(ModItems.crystal_gold, new ItemStack(ModItems.powder_gold, 3));
      setRecipe(ModItems.crystal_redstone, new ItemStack(Items.redstone, 8));
      setRecipe(ModItems.crystal_lapis, new ItemStack(ModItems.powder_lapis, 8));
      setRecipe(ModItems.crystal_diamond, new ItemStack(ModItems.powder_diamond, 3));
      setRecipe(ModItems.crystal_uranium, new ItemStack(ModItems.powder_uranium, 3));
      setRecipe(ModItems.crystal_plutonium, new ItemStack(ModItems.powder_plutonium, 3));
      setRecipe(ModItems.crystal_thorium, new ItemStack(ModItems.powder_thorium, 3));
      setRecipe(ModItems.crystal_titanium, new ItemStack(ModItems.powder_titanium, 3));
      setRecipe(ModItems.crystal_sulfur, new ItemStack(ModItems.sulfur, 8));
      setRecipe(ModItems.crystal_niter, new ItemStack(ModItems.niter, 8));
      setRecipe(ModItems.crystal_copper, new ItemStack(ModItems.powder_copper, 3));
      setRecipe(ModItems.crystal_tungsten, new ItemStack(ModItems.powder_tungsten, 3));
      setRecipe(ModItems.crystal_aluminium, new ItemStack(ModItems.powder_aluminium, 3));
      setRecipe(ModItems.crystal_fluorite, new ItemStack(ModItems.fluorite, 8));
      setRecipe(ModItems.crystal_beryllium, new ItemStack(ModItems.powder_beryllium, 3));
      setRecipe(ModItems.crystal_lead, new ItemStack(ModItems.powder_lead, 3));
      setRecipe(ModItems.crystal_schraranium, new ItemStack(ModItems.nugget_schrabidium, 3));
      setRecipe(ModItems.crystal_schrabidium, new ItemStack(ModItems.powder_schrabidium, 3));
      setRecipe(ModItems.crystal_rare, new ItemStack(ModItems.powder_desh_mix, 2));
      setRecipe(ModItems.crystal_phosphorus, new ItemStack(ModItems.powder_fire, 8));
      setRecipe(ModItems.crystal_trixite, new ItemStack(ModItems.powder_plutonium, 6));
      setRecipe(ModItems.crystal_lithium, new ItemStack(ModItems.powder_lithium, 3));
      setRecipe(ModItems.crystal_starmetal, new ItemStack(ModItems.powder_dura_steel, 6));
      setRecipe(ModItems.crystal_cobalt, new ItemStack(ModItems.powder_cobalt, 3));
      setRecipe(ModBlocks.steel_poles, new ItemStack(ModItems.powder_steel_tiny, 2));
      setRecipe(ModBlocks.steel_roof, new ItemStack(ModItems.powder_steel_tiny, 9));
      setRecipe(ModBlocks.steel_wall, new ItemStack(ModItems.powder_steel_tiny, 9));
      setRecipe(ModBlocks.steel_corner, new ItemStack(ModItems.powder_steel_tiny, 18));
      setRecipe(ModBlocks.steel_beam, new ItemStack(ModItems.powder_steel_tiny, 3));
      setRecipe(new ItemStack(ModBlocks.steel_scaffold, 1, 32767), new ItemStack(ModItems.powder_steel_tiny, 4));
      setRecipe(ModItems.coil_copper, new ItemStack(ModItems.powder_red_copper, 1));
      setRecipe(ModItems.coil_copper_torus, new ItemStack(ModItems.powder_red_copper, 2));
      setRecipe(ModItems.coil_gold, new ItemStack(ModItems.powder_gold, 1));
      setRecipe(ModItems.coil_gold_torus, new ItemStack(ModItems.powder_gold, 2));
      setRecipe(ModItems.coil_tungsten, new ItemStack(ModItems.powder_tungsten, 1));
      setRecipe(ModItems.coil_magnetized_tungsten, new ItemStack(ModItems.powder_magnetized_tungsten, 1));
      setRecipe(ModBlocks.crate_iron, new ItemStack(ModItems.powder_iron, 8));
      setRecipe(ModBlocks.crate_steel, new ItemStack(ModItems.powder_steel, 8));
      setRecipe(ModBlocks.crate_tungsten, new ItemStack(ModItems.powder_tungsten, 36));
      setRecipe(Blocks.anvil, new ItemStack(ModItems.powder_iron, 31));
      setRecipe(ModBlocks.chain, new ItemStack(ModItems.powder_steel_tiny, 1));
      setRecipe(ModBlocks.steel_grate, new ItemStack(ModItems.powder_steel_tiny, 3));
      setRecipe(ModItems.pipes_steel, new ItemStack(ModItems.powder_steel, 27));
      setRecipe(new ItemStack(ModItems.bedrock_ore, 1, 32767), new ItemStack(Blocks.gravel));
      setRecipe(ModBlocks.sellafield_slaked, new ItemStack(Blocks.gravel));
      setRecipe(new ItemStack(ModBlocks.sellafield, 1, 0), new ItemStack(ModItems.scrap_nuclear, 1));
      setRecipe(new ItemStack(ModBlocks.sellafield, 1, 1), new ItemStack(ModItems.scrap_nuclear, 2));
      setRecipe(new ItemStack(ModBlocks.sellafield, 1, 2), new ItemStack(ModItems.scrap_nuclear, 3));
      setRecipe(new ItemStack(ModBlocks.sellafield, 1, 3), new ItemStack(ModItems.scrap_nuclear, 5));
      setRecipe(new ItemStack(ModBlocks.sellafield, 1, 4), new ItemStack(ModItems.scrap_nuclear, 7));
      setRecipe(new ItemStack(ModBlocks.sellafield, 1, 5), new ItemStack(ModItems.scrap_nuclear, 15));
      setRecipe(ModBlocks.dirt_dead, new ItemStack(ModItems.scrap_oil, 1));
      setRecipe(ModBlocks.dirt_oily, new ItemStack(ModItems.scrap_oil, 1));
      setRecipe(ModBlocks.sand_dirty, new ItemStack(ModItems.scrap_oil, 1));
      setRecipe(ModBlocks.sand_dirty_red, new ItemStack(ModItems.scrap_oil, 1));
      setRecipe(ModBlocks.stone_cracked, new ItemStack(ModItems.scrap_oil, 1));
      setRecipe(ModBlocks.stone_porous, new ItemStack(ModItems.scrap_oil, 1));
      setRecipe(ModBlocks.deco_pipe, new ItemStack(ModItems.powder_steel, 1));
      setRecipe(ModBlocks.deco_pipe_rusted, new ItemStack(ModItems.powder_steel, 1));
      setRecipe(ModBlocks.deco_pipe_green, new ItemStack(ModItems.powder_steel, 1));
      setRecipe(ModBlocks.deco_pipe_green_rusted, new ItemStack(ModItems.powder_steel, 1));
      setRecipe(ModBlocks.deco_pipe_red, new ItemStack(ModItems.powder_steel, 1));
      setRecipe(ModBlocks.deco_pipe_marked, new ItemStack(ModItems.powder_steel, 1));
      setRecipe(ModBlocks.deco_pipe_rim, new ItemStack(ModItems.powder_steel, 1));
      setRecipe(ModBlocks.deco_pipe_rim_rusted, new ItemStack(ModItems.powder_steel, 1));
      setRecipe(ModBlocks.deco_pipe_rim_green, new ItemStack(ModItems.powder_steel, 1));
      setRecipe(ModBlocks.deco_pipe_rim_green_rusted, new ItemStack(ModItems.powder_steel, 1));
      setRecipe(ModBlocks.deco_pipe_rim_red, new ItemStack(ModItems.powder_steel, 1));
      setRecipe(ModBlocks.deco_pipe_rim_marked, new ItemStack(ModItems.powder_steel, 1));
      setRecipe(ModBlocks.deco_pipe_quad, new ItemStack(ModItems.powder_steel, 1));
      setRecipe(ModBlocks.deco_pipe_quad_rusted, new ItemStack(ModItems.powder_steel, 1));
      setRecipe(ModBlocks.deco_pipe_quad_green, new ItemStack(ModItems.powder_steel, 1));
      setRecipe(ModBlocks.deco_pipe_quad_green_rusted, new ItemStack(ModItems.powder_steel, 1));
      setRecipe(ModBlocks.deco_pipe_quad_red, new ItemStack(ModItems.powder_steel, 1));
      setRecipe(ModBlocks.deco_pipe_quad_marked, new ItemStack(ModItems.powder_steel, 1));
      setRecipe(ModBlocks.deco_pipe_framed, new ItemStack(ModItems.powder_steel, 1));
      setRecipe(ModBlocks.deco_pipe_framed_rusted, new ItemStack(ModItems.powder_steel, 1));
      setRecipe(ModBlocks.deco_pipe_framed_green, new ItemStack(ModItems.powder_steel, 1));
      setRecipe(ModBlocks.deco_pipe_framed_green_rusted, new ItemStack(ModItems.powder_steel, 1));
      setRecipe(ModBlocks.deco_pipe_framed_red, new ItemStack(ModItems.powder_steel, 1));
      setRecipe(ModBlocks.deco_pipe_framed_marked, new ItemStack(ModItems.powder_steel, 1));

      for (int i = 0; i < 16; i++) {
         setRecipe(new ItemStack(Blocks.stained_hardened_clay, 1, i), new ItemStack(Items.clay_ball, 4));
         setRecipe(new ItemStack(Blocks.wool, 1, i), new ItemStack(Items.string, 4));
      }

      for (int i = 0; i < BlockBobble.BobbleType.values().length; i++) {
         BlockBobble.BobbleType type = BlockBobble.BobbleType.values()[i];
         setRecipe(new ItemStack(ModBlocks.bobblehead, 1, i), new ItemStack(ModItems.scrap_plastic, 1, type.scrap.ordinal()));
      }

      setRecipe(ModItems.debris_concrete, new ItemStack(ModItems.scrap_nuclear, 2));
      setRecipe(ModItems.debris_shrapnel, new ItemStack(ModItems.powder_steel_tiny, 5));
      setRecipe(ModItems.debris_exchanger, new ItemStack(ModItems.powder_steel, 3));
      setRecipe(ModItems.debris_element, new ItemStack(ModItems.scrap_nuclear, 4));
      setRecipe(ModItems.debris_metal, new ItemStack(ModItems.powder_steel_tiny, 3));
      setRecipe(ModItems.debris_graphite, new ItemStack(ModItems.powder_coal, 1));
      Block gcMoonBlock = Compat.tryLoadBlock("GalacticraftCore", "moonBlock");
      if (gcMoonBlock != null && gcMoonBlock != Blocks.air) {
         setRecipe(new ItemStack(gcMoonBlock, 1, 3), new ItemStack(ModBlocks.moon_turf));
         setRecipe(new ItemStack(gcMoonBlock, 1, 5), new ItemStack(ModBlocks.moon_turf));
      }

      Block arMoonTurf = Compat.tryLoadBlock("advancedrocketry", "turf");
      if (arMoonTurf != null && arMoonTurf != Blocks.air) {
         setRecipe(arMoonTurf, new ItemStack(ModBlocks.moon_turf));
      }

      Block arMoonTurfDark = Compat.tryLoadBlock("advancedrocketry", "turfDark");
      if (arMoonTurfDark != null && arMoonTurfDark != Blocks.air) {
         setRecipe(arMoonTurfDark, new ItemStack(ModBlocks.moon_turf));
      }
   }

   public static ItemStack getDustByName(String name) {
      List<ItemStack> matches = OreDictionary.getOres("dust" + name);
      return matches != null && !matches.isEmpty() ? Compat.getPreferredOreOutput(matches) : new ItemStack(ModItems.scrap);
   }

   public static ItemStack getIngotOrGemByName(String name) {
      List<ItemStack> matches = OreDictionary.getOres("ingot" + name);
      if (matches != null && !matches.isEmpty()) {
         return matches.get(0).copy();
      } else {
         matches = OreDictionary.getOres("gem" + name);
         return matches != null && !matches.isEmpty() ? matches.get(0).copy() : null;
      }
   }

   public static void setRecipe(Item in, ItemStack out) {
      setRecipe(new RecipesCommon.ComparableStack(in), out);
   }

   public static void setRecipe(Block in, ItemStack out) {
      setRecipe(new RecipesCommon.ComparableStack(in), out);
   }

   public static void setRecipe(ItemStack in, ItemStack out) {
      setRecipe(new RecipesCommon.ComparableStack(in), out);
   }

   public static void setRecipe(RecipesCommon.ComparableStack in, ItemStack out) {
      if (!shredderRecipes.containsKey(in)) {
         shredderRecipes.put(in, out);
      }
   }

   public static Map<Object, Object> getShredderRecipes() {
      if (neiShredderRecipes == null) {
         neiShredderRecipes = new HashMap<>(shredderRecipes);
      }

      return neiShredderRecipes;
   }

   public static ItemStack getShredderResult(ItemStack stack) {
      if (stack != null && stack.getItem() != null) {
         RecipesCommon.ComparableStack comp = new RecipesCommon.ComparableStack(stack).makeSingular();
         ItemStack sta = shredderRecipes.get(comp);
         if (sta == null) {
            comp.meta = 32767;
            sta = shredderRecipes.get(comp);
         }

         return sta == null ? new ItemStack(ModItems.scrap) : sta;
      } else {
         return new ItemStack(ModItems.scrap);
      }
   }

   @Override
   public String getFileName() {
      return "hbmShredder.json";
   }

   @Override
   public Object getRecipeObject() {
      return shredderRecipes;
   }

   @Override
   public void readRecipe(JsonElement recipe) {
      JsonObject obj = (JsonObject)recipe;
      ItemStack stack = readItemStack(obj.get("input").getAsJsonArray());
      RecipesCommon.ComparableStack comp = new RecipesCommon.ComparableStack(stack).makeSingular();
      ItemStack out = readItemStack(obj.get("output").getAsJsonArray());
      shredderRecipes.put(comp, out);
   }

   @Override
   public void writeRecipe(Object recipe, JsonWriter writer) throws IOException {
      Entry<RecipesCommon.ComparableStack, ItemStack> entry = (Entry<RecipesCommon.ComparableStack, ItemStack>)recipe;
      writer.name("input");
      writeItemStack(entry.getKey().toStack(), writer);
      writer.name("output");
      writeItemStack(entry.getValue(), writer);
   }

   @Override
   public void deleteRecipes() {
      shredderRecipes.clear();
      neiShredderRecipes = null;
   }

   @Override
   public String getComment() {
      return "Ingot/block/ore -> dust recipes are generated in post and can therefore not be changed with the config. Non-auto recipes do not use ore dict.";
   }
}
