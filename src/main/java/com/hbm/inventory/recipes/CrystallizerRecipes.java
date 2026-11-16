package com.hbm.inventory.recipes;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.stream.JsonWriter;
import com.hbm.blocks.ModBlocks;
import com.hbm.blocks.generic.BlockNTMSand;
import com.hbm.inventory.FluidStack;
import com.hbm.inventory.OreDictManager;
import com.hbm.inventory.RecipesCommon;
import com.hbm.inventory.fluid.FluidType;
import com.hbm.inventory.fluid.Fluids;
import com.hbm.inventory.material.MaterialShapes;
import com.hbm.inventory.material.Mats;
import com.hbm.inventory.recipes.loader.SerializableRecipe;
import com.hbm.items.ItemEnums;
import com.hbm.items.ModItems;
import com.hbm.items.machine.ItemChemicalDye;
import com.hbm.items.machine.ItemFluidIcon;
import com.hbm.items.machine.ItemScraps;
import com.hbm.items.special.ItemBedrockOre;
import com.hbm.items.special.ItemBedrockOreNew;
import com.hbm.items.special.ItemPlasticScrap;
import com.hbm.util.Tuple;
import java.io.IOException;
import java.util.HashMap;
import java.util.List;
import java.util.Map.Entry;
import net.minecraft.block.Block;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraftforge.oredict.OreDictionary;

public class CrystallizerRecipes extends SerializableRecipe {
   private static HashMap<Tuple.Pair<RecipesCommon.AStack, FluidType>, CrystallizerRecipes.CrystallizerRecipe> recipes = new HashMap<>();
   private static HashMap<RecipesCommon.AStack, Integer> amounts = new HashMap<>();

   @Override
   public void registerDefaults() {
      int baseTime = 600;
      int utilityTime = 100;
      int mixingTime = 20;
      FluidStack sulfur = new FluidStack(Fluids.SULFURIC_ACID, 500);
      registerRecipe(
         new RecipesCommon.OreDictStack(OreDictManager.COAL.ore()), new CrystallizerRecipes.CrystallizerRecipe(ModItems.crystal_coal, 600).prod(0.05F)
      );
      registerRecipe(
         new RecipesCommon.OreDictStack(OreDictManager.IRON.ore()), new CrystallizerRecipes.CrystallizerRecipe(ModItems.crystal_iron, 600).prod(0.05F)
      );
      registerRecipe(
         new RecipesCommon.OreDictStack(OreDictManager.GOLD.ore()), new CrystallizerRecipes.CrystallizerRecipe(ModItems.crystal_gold, 600).prod(0.05F)
      );
      registerRecipe(
         new RecipesCommon.OreDictStack(OreDictManager.REDSTONE.ore()), new CrystallizerRecipes.CrystallizerRecipe(ModItems.crystal_redstone, 600).prod(0.05F)
      );
      registerRecipe(
         new RecipesCommon.OreDictStack(OreDictManager.LAPIS.ore()), new CrystallizerRecipes.CrystallizerRecipe(ModItems.crystal_lapis, 600).prod(0.05F)
      );
      registerRecipe(
         new RecipesCommon.OreDictStack(OreDictManager.DIAMOND.ore()), new CrystallizerRecipes.CrystallizerRecipe(ModItems.crystal_diamond, 600).prod(0.05F)
      );
      registerRecipe(
         new RecipesCommon.OreDictStack(OreDictManager.U.ore()), new CrystallizerRecipes.CrystallizerRecipe(ModItems.crystal_uranium, 600).prod(0.05F), sulfur
      );

      for (String ore : OreDictManager.TH232.all(MaterialShapes.ONLY_ORE)) {
         registerRecipe(new RecipesCommon.OreDictStack(ore), new CrystallizerRecipes.CrystallizerRecipe(ModItems.crystal_thorium, 600).prod(0.05F), sulfur);
      }

      registerRecipe(
         new RecipesCommon.OreDictStack(OreDictManager.PU.ore()),
         new CrystallizerRecipes.CrystallizerRecipe(ModItems.crystal_plutonium, 600).prod(0.05F),
         sulfur
      );
      registerRecipe(
         new RecipesCommon.OreDictStack(OreDictManager.TI.ore()),
         new CrystallizerRecipes.CrystallizerRecipe(ModItems.crystal_titanium, 600).prod(0.05F),
         sulfur
      );
      registerRecipe(
         new RecipesCommon.OreDictStack(OreDictManager.S.ore()), new CrystallizerRecipes.CrystallizerRecipe(ModItems.crystal_sulfur, 600).prod(0.05F)
      );
      registerRecipe(
         new RecipesCommon.OreDictStack(OreDictManager.KNO.ore()), new CrystallizerRecipes.CrystallizerRecipe(ModItems.crystal_niter, 600).prod(0.05F)
      );
      registerRecipe(
         new RecipesCommon.OreDictStack(OreDictManager.CU.ore()), new CrystallizerRecipes.CrystallizerRecipe(ModItems.crystal_copper, 600).prod(0.05F)
      );
      registerRecipe(
         new RecipesCommon.OreDictStack(OreDictManager.W.ore()), new CrystallizerRecipes.CrystallizerRecipe(ModItems.crystal_tungsten, 600).prod(0.05F), sulfur
      );
      registerRecipe(
         new RecipesCommon.OreDictStack(OreDictManager.AL.ore()), new CrystallizerRecipes.CrystallizerRecipe(ModItems.crystal_aluminium, 600).prod(0.05F)
      );
      registerRecipe(
         new RecipesCommon.OreDictStack(OreDictManager.F.ore()), new CrystallizerRecipes.CrystallizerRecipe(ModItems.crystal_fluorite, 600).prod(0.05F)
      );
      registerRecipe(
         new RecipesCommon.OreDictStack(OreDictManager.BE.ore()), new CrystallizerRecipes.CrystallizerRecipe(ModItems.crystal_beryllium, 600).prod(0.05F)
      );
      registerRecipe(
         new RecipesCommon.OreDictStack(OreDictManager.PB.ore()), new CrystallizerRecipes.CrystallizerRecipe(ModItems.crystal_lead, 600).prod(0.05F)
      );
      registerRecipe(
         new RecipesCommon.OreDictStack(OreDictManager.SA326.ore()),
         new CrystallizerRecipes.CrystallizerRecipe(ModItems.crystal_schrabidium, 600).prod(0.05F),
         sulfur
      );
      registerRecipe(
         new RecipesCommon.OreDictStack(OreDictManager.LI.ore()), new CrystallizerRecipes.CrystallizerRecipe(ModItems.crystal_lithium, 600).prod(0.05F), sulfur
      );
      registerRecipe(
         new RecipesCommon.OreDictStack(OreDictManager.CO.ore()), new CrystallizerRecipes.CrystallizerRecipe(ModItems.crystal_cobalt, 600).prod(0.05F), sulfur
      );
      registerRecipe(
         new RecipesCommon.ComparableStack(ModItems.powder_calcium),
         new CrystallizerRecipes.CrystallizerRecipe(new ItemStack(ModItems.powder_cement, 8), 100).prod(0.1F),
         new FluidStack(Fluids.REDMUD, 75)
      );
      registerRecipe(
         new RecipesCommon.OreDictStack(OreDictManager.MALACHITE.ingot()),
         new CrystallizerRecipes.CrystallizerRecipe(ItemScraps.create(new Mats.MaterialStack(Mats.MAT_COPPER, MaterialShapes.INGOT.q(1))), 300).prod(0.1F),
         new FluidStack(Fluids.SULFURIC_ACID, 250)
      );
      registerRecipe(new RecipesCommon.OreDictStack("oreRareEarth"), new CrystallizerRecipes.CrystallizerRecipe(ModItems.crystal_rare, 600).prod(0.05F), sulfur);
      registerRecipe(new RecipesCommon.OreDictStack("oreCinnabar"), new CrystallizerRecipes.CrystallizerRecipe(ModItems.crystal_cinnebar, 600).prod(0.05F));
      registerRecipe(
         new RecipesCommon.ComparableStack(ModBlocks.ore_nether_fire), new CrystallizerRecipes.CrystallizerRecipe(ModItems.crystal_phosphorus, 600).prod(0.05F)
      );
      registerRecipe(
         new RecipesCommon.ComparableStack(ModBlocks.ore_tikite), new CrystallizerRecipes.CrystallizerRecipe(ModItems.crystal_trixite, 600).prod(0.05F), sulfur
      );
      registerRecipe(
         new RecipesCommon.ComparableStack(ModBlocks.gravel_diamond), new CrystallizerRecipes.CrystallizerRecipe(ModItems.crystal_diamond, 600).prod(0.05F)
      );
      registerRecipe(
         new RecipesCommon.OreDictStack(OreDictManager.SRN.ingot()), new CrystallizerRecipes.CrystallizerRecipe(ModItems.crystal_schraranium, 600).prod(0.05F)
      );
      registerRecipe(new RecipesCommon.OreDictStack("sand"), new CrystallizerRecipes.CrystallizerRecipe(ModItems.ingot_fiberglass, 100).prod(0.15F));
      registerRecipe(
         new RecipesCommon.OreDictStack(OreDictManager.SI.ingot()),
         new CrystallizerRecipes.CrystallizerRecipe(new ItemStack(Items.quartz, 2), 100).prod(0.1F),
         new FluidStack(Fluids.OXYGEN, 250)
      );
      registerRecipe(
         new RecipesCommon.OreDictStack(OreDictManager.REDSTONE.block()), new CrystallizerRecipes.CrystallizerRecipe(ModItems.ingot_mercury, 600).prod(0.25F)
      );
      registerRecipe(
         new RecipesCommon.OreDictStack(OreDictManager.CINNABAR.crystal()),
         new CrystallizerRecipes.CrystallizerRecipe(new ItemStack(ModItems.ingot_mercury, 3), 600).prod(0.25F)
      );
      registerRecipe(
         new RecipesCommon.OreDictStack(OreDictManager.BORAX.dust()),
         new CrystallizerRecipes.CrystallizerRecipe(new ItemStack(ModItems.powder_boron_tiny, 3), 600).prod(0.25F),
         sulfur
      );
      registerRecipe(new RecipesCommon.OreDictStack(OreDictManager.COAL.block()), new CrystallizerRecipes.CrystallizerRecipe(ModBlocks.block_graphite, 600));
      registerRecipe(new RecipesCommon.ComparableStack(Blocks.cobblestone), new CrystallizerRecipes.CrystallizerRecipe(ModBlocks.reinforced_stone, 100));
      registerRecipe(new RecipesCommon.ComparableStack(ModBlocks.gravel_obsidian), new CrystallizerRecipes.CrystallizerRecipe(ModBlocks.brick_obsidian, 100));
      registerRecipe(new RecipesCommon.ComparableStack(Items.rotten_flesh), new CrystallizerRecipes.CrystallizerRecipe(Items.leather, 100).prod(0.25F));
      registerRecipe(new RecipesCommon.ComparableStack(ModItems.coal_infernal), new CrystallizerRecipes.CrystallizerRecipe(ModItems.solid_fuel, 100));
      registerRecipe(
         new RecipesCommon.ComparableStack(ModBlocks.stone_gneiss), new CrystallizerRecipes.CrystallizerRecipe(ModItems.powder_lithium, 100).prod(0.25F)
      );
      registerRecipe(
         new RecipesCommon.ComparableStack(Items.dye, 1, 15),
         new CrystallizerRecipes.CrystallizerRecipe(new ItemStack(Items.slime_ball, 4), 20),
         new FluidStack(Fluids.SULFURIC_ACID, 250)
      );
      registerRecipe(
         new RecipesCommon.ComparableStack(Items.bone),
         new CrystallizerRecipes.CrystallizerRecipe(new ItemStack(Items.slime_ball, 16), 20),
         new FluidStack(Fluids.SULFURIC_ACID, 1000)
      );
      registerRecipe(
         new RecipesCommon.ComparableStack(OreDictManager.DictFrame.fromOne(ModItems.plant_item, ItemEnums.EnumPlantType.MUSTARDWILLOW)),
         new CrystallizerRecipes.CrystallizerRecipe(new ItemStack(ModItems.powder_cadmium), 100).setReq(10),
         new FluidStack(Fluids.RADIOSOLVENT, 250)
      );
      registerRecipe(
         new RecipesCommon.ComparableStack(ModItems.scrap_oil),
         new CrystallizerRecipes.CrystallizerRecipe(new ItemStack(ModItems.nugget_arsenic), 100).prod(0.3F).setReq(16),
         new FluidStack(Fluids.RADIOSOLVENT, 100)
      );
      registerRecipe(
         new RecipesCommon.ComparableStack(OreDictManager.DictFrame.fromOne(ModItems.powder_ash, ItemEnums.EnumAshType.FULLERENE)),
         new CrystallizerRecipes.CrystallizerRecipe(new ItemStack(ModItems.ingot_cft), 600).prod(0.1F).setReq(4),
         new FluidStack(Fluids.XYLENE, 1000)
      );
      registerRecipe(new RecipesCommon.OreDictStack(OreDictManager.DIAMOND.dust()), new CrystallizerRecipes.CrystallizerRecipe(Items.diamond, 100));
      registerRecipe(new RecipesCommon.OreDictStack(OreDictManager.EMERALD.dust()), new CrystallizerRecipes.CrystallizerRecipe(Items.emerald, 100));
      registerRecipe(
         new RecipesCommon.OreDictStack(OreDictManager.LAPIS.dust()), new CrystallizerRecipes.CrystallizerRecipe(new ItemStack(Items.dye, 1, 4), 100)
      );
      registerRecipe(new RecipesCommon.ComparableStack(ModItems.powder_semtex_mix), new CrystallizerRecipes.CrystallizerRecipe(ModItems.ingot_semtex, 600));
      registerRecipe(new RecipesCommon.ComparableStack(ModItems.powder_desh_ready), new CrystallizerRecipes.CrystallizerRecipe(ModItems.ingot_desh, 600));
      registerRecipe(new RecipesCommon.ComparableStack(ModItems.powder_meteorite), new CrystallizerRecipes.CrystallizerRecipe(ModItems.fragment_meteorite, 100));
      registerRecipe(
         new RecipesCommon.OreDictStack(OreDictManager.CD.dust()),
         new CrystallizerRecipes.CrystallizerRecipe(new ItemStack(ModItems.ingot_rubber, 16), 100),
         new FluidStack(Fluids.FISHOIL, 4000)
      );
      registerRecipe(
         new RecipesCommon.OreDictStack(OreDictManager.LATEX.ingot()),
         new CrystallizerRecipes.CrystallizerRecipe(ModItems.ingot_rubber, 20).prod(0.15F),
         new FluidStack(Fluids.SOURGAS, 25)
      );
      registerRecipe(
         new RecipesCommon.ComparableStack(ModItems.powder_sawdust),
         new CrystallizerRecipes.CrystallizerRecipe(ModItems.cordite, 20).prod(0.25F),
         new FluidStack(Fluids.NITROGLYCERIN, 250)
      );
      registerRecipe(
         new RecipesCommon.ComparableStack(ModBlocks.rebar),
         new CrystallizerRecipes.CrystallizerRecipe(ModBlocks.concrete_rebar, 1),
         new FluidStack(Fluids.CONCRETE, 1000)
      );
      registerRecipe(
         new RecipesCommon.ComparableStack(ModItems.meteorite_sword_treated), new CrystallizerRecipes.CrystallizerRecipe(ModItems.meteorite_sword_etched, 600)
      );
      registerRecipe(
         new RecipesCommon.ComparableStack(ModItems.powder_impure_osmiridium),
         new CrystallizerRecipes.CrystallizerRecipe(ModItems.crystal_osmiridium, 600),
         new FluidStack(Fluids.SCHRABIDIC, 1000)
      );

      for (int i = 0; i < ItemPlasticScrap.ScrapType.values().length; i++) {
         registerRecipe(
            new RecipesCommon.ComparableStack(ModItems.scrap_plastic, 1, i),
            new CrystallizerRecipes.CrystallizerRecipe(new ItemStack(ModItems.circuit_star_piece, 1, i), 600)
         );
      }

      FluidStack nitric = new FluidStack(Fluids.NITRIC_ACID, 500);
      FluidStack organic = new FluidStack(Fluids.SOLVENT, 500);
      FluidStack hiperf = new FluidStack(Fluids.RADIOSOLVENT, 500);
      int oreTime = 200;

      for (ItemBedrockOre.EnumBedrockOre ore : ItemBedrockOre.EnumBedrockOre.values()) {
         int i = ore.ordinal();
         registerRecipe(
            new RecipesCommon.ComparableStack(ModItems.ore_centrifuged, 1, i),
            new CrystallizerRecipes.CrystallizerRecipe(new ItemStack(ModItems.ore_cleaned, 1, i), oreTime)
         );
         registerRecipe(
            new RecipesCommon.ComparableStack(ModItems.ore_separated, 1, i),
            new CrystallizerRecipes.CrystallizerRecipe(new ItemStack(ModItems.ore_purified, 1, i), oreTime),
            sulfur
         );
         registerRecipe(
            new RecipesCommon.ComparableStack(ModItems.ore_separated, 1, i),
            new CrystallizerRecipes.CrystallizerRecipe(new ItemStack(ModItems.ore_nitrated, 1, i), oreTime),
            nitric
         );
         registerRecipe(
            new RecipesCommon.ComparableStack(ModItems.ore_nitrocrystalline, 1, i),
            new CrystallizerRecipes.CrystallizerRecipe(new ItemStack(ModItems.ore_deepcleaned, 1, i), oreTime),
            organic
         );
         registerRecipe(
            new RecipesCommon.ComparableStack(ModItems.ore_nitrocrystalline, 1, i),
            new CrystallizerRecipes.CrystallizerRecipe(new ItemStack(ModItems.ore_seared, 1, i), oreTime),
            hiperf
         );
      }

      int bedrock = 200;
      int washing = 100;

      for (ItemBedrockOreNew.BedrockOreType type : ItemBedrockOreNew.BedrockOreType.values()) {
         registerRecipe(
            new RecipesCommon.ComparableStack(ItemBedrockOreNew.make(ItemBedrockOreNew.BedrockOreGrade.BASE, type)),
            new CrystallizerRecipes.CrystallizerRecipe(ItemBedrockOreNew.make(ItemBedrockOreNew.BedrockOreGrade.BASE_WASHED, type), washing),
            new FluidStack(Fluids.WATER, 250)
         );
         registerRecipe(
            new RecipesCommon.ComparableStack(ItemBedrockOreNew.make(ItemBedrockOreNew.BedrockOreGrade.BASE_ROASTED, type)),
            new CrystallizerRecipes.CrystallizerRecipe(ItemBedrockOreNew.make(ItemBedrockOreNew.BedrockOreGrade.BASE_WASHED, type), washing),
            new FluidStack(Fluids.WATER, 250)
         );
         registerRecipe(
            new RecipesCommon.ComparableStack(ItemBedrockOreNew.make(ItemBedrockOreNew.BedrockOreGrade.PRIMARY, type)),
            new CrystallizerRecipes.CrystallizerRecipe(ItemBedrockOreNew.make(ItemBedrockOreNew.BedrockOreGrade.PRIMARY_SULFURIC, type), bedrock),
            new FluidStack(Fluids.SULFURIC_ACID, 250)
         );
         registerRecipe(
            new RecipesCommon.ComparableStack(ItemBedrockOreNew.make(ItemBedrockOreNew.BedrockOreGrade.PRIMARY_ROASTED, type)),
            new CrystallizerRecipes.CrystallizerRecipe(ItemBedrockOreNew.make(ItemBedrockOreNew.BedrockOreGrade.PRIMARY_SULFURIC, type), bedrock),
            new FluidStack(Fluids.SULFURIC_ACID, 250)
         );
         registerRecipe(
            new RecipesCommon.ComparableStack(ItemBedrockOreNew.make(ItemBedrockOreNew.BedrockOreGrade.PRIMARY, type)),
            new CrystallizerRecipes.CrystallizerRecipe(ItemBedrockOreNew.make(ItemBedrockOreNew.BedrockOreGrade.PRIMARY_SOLVENT, type), bedrock),
            new FluidStack(Fluids.SOLVENT, 250)
         );
         registerRecipe(
            new RecipesCommon.ComparableStack(ItemBedrockOreNew.make(ItemBedrockOreNew.BedrockOreGrade.PRIMARY_ROASTED, type)),
            new CrystallizerRecipes.CrystallizerRecipe(ItemBedrockOreNew.make(ItemBedrockOreNew.BedrockOreGrade.PRIMARY_SOLVENT, type), bedrock),
            new FluidStack(Fluids.SOLVENT, 250)
         );
         registerRecipe(
            new RecipesCommon.ComparableStack(ItemBedrockOreNew.make(ItemBedrockOreNew.BedrockOreGrade.PRIMARY_NOSULFURIC, type)),
            new CrystallizerRecipes.CrystallizerRecipe(ItemBedrockOreNew.make(ItemBedrockOreNew.BedrockOreGrade.PRIMARY_SOLVENT, type), bedrock),
            new FluidStack(Fluids.SOLVENT, 250)
         );
         registerRecipe(
            new RecipesCommon.ComparableStack(ItemBedrockOreNew.make(ItemBedrockOreNew.BedrockOreGrade.PRIMARY, type)),
            new CrystallizerRecipes.CrystallizerRecipe(ItemBedrockOreNew.make(ItemBedrockOreNew.BedrockOreGrade.PRIMARY_RAD, type), bedrock),
            new FluidStack(Fluids.RADIOSOLVENT, 250)
         );
         registerRecipe(
            new RecipesCommon.ComparableStack(ItemBedrockOreNew.make(ItemBedrockOreNew.BedrockOreGrade.PRIMARY_ROASTED, type)),
            new CrystallizerRecipes.CrystallizerRecipe(ItemBedrockOreNew.make(ItemBedrockOreNew.BedrockOreGrade.PRIMARY_RAD, type), bedrock),
            new FluidStack(Fluids.RADIOSOLVENT, 250)
         );
         registerRecipe(
            new RecipesCommon.ComparableStack(ItemBedrockOreNew.make(ItemBedrockOreNew.BedrockOreGrade.PRIMARY_NOSULFURIC, type)),
            new CrystallizerRecipes.CrystallizerRecipe(ItemBedrockOreNew.make(ItemBedrockOreNew.BedrockOreGrade.PRIMARY_RAD, type), bedrock),
            new FluidStack(Fluids.RADIOSOLVENT, 250)
         );
         registerRecipe(
            new RecipesCommon.ComparableStack(ItemBedrockOreNew.make(ItemBedrockOreNew.BedrockOreGrade.PRIMARY_NOSOLVENT, type)),
            new CrystallizerRecipes.CrystallizerRecipe(ItemBedrockOreNew.make(ItemBedrockOreNew.BedrockOreGrade.PRIMARY_RAD, type), bedrock),
            new FluidStack(Fluids.RADIOSOLVENT, 250)
         );
         int sulf = 4;
         registerRecipe(
            new RecipesCommon.ComparableStack(ItemBedrockOreNew.make(ItemBedrockOreNew.BedrockOreGrade.SULFURIC_BYPRODUCT, type)),
            new CrystallizerRecipes.CrystallizerRecipe(ItemBedrockOreNew.make(ItemBedrockOreNew.BedrockOreGrade.SULFURIC_WASHED, type), washing).setReq(sulf),
            new FluidStack(Fluids.WATER, 250)
         );
         registerRecipe(
            new RecipesCommon.ComparableStack(ItemBedrockOreNew.make(ItemBedrockOreNew.BedrockOreGrade.SULFURIC_ROASTED, type)),
            new CrystallizerRecipes.CrystallizerRecipe(ItemBedrockOreNew.make(ItemBedrockOreNew.BedrockOreGrade.SULFURIC_WASHED, type), washing).setReq(sulf),
            new FluidStack(Fluids.WATER, 250)
         );
         registerRecipe(
            new RecipesCommon.ComparableStack(ItemBedrockOreNew.make(ItemBedrockOreNew.BedrockOreGrade.SULFURIC_ARC, type)),
            new CrystallizerRecipes.CrystallizerRecipe(ItemBedrockOreNew.make(ItemBedrockOreNew.BedrockOreGrade.SULFURIC_WASHED, type), washing).setReq(sulf),
            new FluidStack(Fluids.WATER, 250)
         );
         int solv = 4;
         registerRecipe(
            new RecipesCommon.ComparableStack(ItemBedrockOreNew.make(ItemBedrockOreNew.BedrockOreGrade.SOLVENT_BYPRODUCT, type)),
            new CrystallizerRecipes.CrystallizerRecipe(ItemBedrockOreNew.make(ItemBedrockOreNew.BedrockOreGrade.SOLVENT_WASHED, type), washing).setReq(solv),
            new FluidStack(Fluids.WATER, 250)
         );
         registerRecipe(
            new RecipesCommon.ComparableStack(ItemBedrockOreNew.make(ItemBedrockOreNew.BedrockOreGrade.SOLVENT_ROASTED, type)),
            new CrystallizerRecipes.CrystallizerRecipe(ItemBedrockOreNew.make(ItemBedrockOreNew.BedrockOreGrade.SOLVENT_WASHED, type), washing).setReq(solv),
            new FluidStack(Fluids.WATER, 250)
         );
         registerRecipe(
            new RecipesCommon.ComparableStack(ItemBedrockOreNew.make(ItemBedrockOreNew.BedrockOreGrade.SOLVENT_ARC, type)),
            new CrystallizerRecipes.CrystallizerRecipe(ItemBedrockOreNew.make(ItemBedrockOreNew.BedrockOreGrade.SOLVENT_WASHED, type), washing).setReq(solv),
            new FluidStack(Fluids.WATER, 250)
         );
         int rad = 4;
         registerRecipe(
            new RecipesCommon.ComparableStack(ItemBedrockOreNew.make(ItemBedrockOreNew.BedrockOreGrade.RAD_BYPRODUCT, type)),
            new CrystallizerRecipes.CrystallizerRecipe(ItemBedrockOreNew.make(ItemBedrockOreNew.BedrockOreGrade.RAD_WASHED, type), washing).setReq(rad),
            new FluidStack(Fluids.WATER, 250)
         );
         registerRecipe(
            new RecipesCommon.ComparableStack(ItemBedrockOreNew.make(ItemBedrockOreNew.BedrockOreGrade.RAD_ROASTED, type)),
            new CrystallizerRecipes.CrystallizerRecipe(ItemBedrockOreNew.make(ItemBedrockOreNew.BedrockOreGrade.RAD_WASHED, type), washing).setReq(rad),
            new FluidStack(Fluids.WATER, 250)
         );
         registerRecipe(
            new RecipesCommon.ComparableStack(ItemBedrockOreNew.make(ItemBedrockOreNew.BedrockOreGrade.RAD_ARC, type)),
            new CrystallizerRecipes.CrystallizerRecipe(ItemBedrockOreNew.make(ItemBedrockOreNew.BedrockOreGrade.RAD_WASHED, type), washing).setReq(rad),
            new FluidStack(Fluids.WATER, 250)
         );
         FluidStack primary = new FluidStack(Fluids.HYDROGEN, 250);
         registerRecipe(
            new RecipesCommon.ComparableStack(ItemBedrockOreNew.make(ItemBedrockOreNew.BedrockOreGrade.PRIMARY, type)),
            new CrystallizerRecipes.CrystallizerRecipe(ItemBedrockOreNew.make(ItemBedrockOreNew.BedrockOreGrade.PRIMARY_FIRST, type), bedrock),
            primary
         );
         registerRecipe(
            new RecipesCommon.ComparableStack(ItemBedrockOreNew.make(ItemBedrockOreNew.BedrockOreGrade.PRIMARY_ROASTED, type)),
            new CrystallizerRecipes.CrystallizerRecipe(ItemBedrockOreNew.make(ItemBedrockOreNew.BedrockOreGrade.PRIMARY_FIRST, type), bedrock),
            primary
         );
         registerRecipe(
            new RecipesCommon.ComparableStack(ItemBedrockOreNew.make(ItemBedrockOreNew.BedrockOreGrade.PRIMARY_SULFURIC, type)),
            new CrystallizerRecipes.CrystallizerRecipe(ItemBedrockOreNew.make(ItemBedrockOreNew.BedrockOreGrade.PRIMARY_FIRST, type), bedrock),
            primary
         );
         registerRecipe(
            new RecipesCommon.ComparableStack(ItemBedrockOreNew.make(ItemBedrockOreNew.BedrockOreGrade.PRIMARY_NOSULFURIC, type)),
            new CrystallizerRecipes.CrystallizerRecipe(ItemBedrockOreNew.make(ItemBedrockOreNew.BedrockOreGrade.PRIMARY_FIRST, type), bedrock),
            primary
         );
         registerRecipe(
            new RecipesCommon.ComparableStack(ItemBedrockOreNew.make(ItemBedrockOreNew.BedrockOreGrade.PRIMARY_SOLVENT, type)),
            new CrystallizerRecipes.CrystallizerRecipe(ItemBedrockOreNew.make(ItemBedrockOreNew.BedrockOreGrade.PRIMARY_FIRST, type), bedrock),
            primary
         );
         registerRecipe(
            new RecipesCommon.ComparableStack(ItemBedrockOreNew.make(ItemBedrockOreNew.BedrockOreGrade.PRIMARY_NOSOLVENT, type)),
            new CrystallizerRecipes.CrystallizerRecipe(ItemBedrockOreNew.make(ItemBedrockOreNew.BedrockOreGrade.PRIMARY_FIRST, type), bedrock),
            primary
         );
         registerRecipe(
            new RecipesCommon.ComparableStack(ItemBedrockOreNew.make(ItemBedrockOreNew.BedrockOreGrade.PRIMARY_RAD, type)),
            new CrystallizerRecipes.CrystallizerRecipe(ItemBedrockOreNew.make(ItemBedrockOreNew.BedrockOreGrade.PRIMARY_FIRST, type), bedrock),
            primary
         );
         registerRecipe(
            new RecipesCommon.ComparableStack(ItemBedrockOreNew.make(ItemBedrockOreNew.BedrockOreGrade.PRIMARY_NORAD, type)),
            new CrystallizerRecipes.CrystallizerRecipe(ItemBedrockOreNew.make(ItemBedrockOreNew.BedrockOreGrade.PRIMARY_FIRST, type), bedrock),
            primary
         );
         FluidStack secondary = new FluidStack(Fluids.CHLORINE, 250);
         registerRecipe(
            new RecipesCommon.ComparableStack(ItemBedrockOreNew.make(ItemBedrockOreNew.BedrockOreGrade.PRIMARY, type)),
            new CrystallizerRecipes.CrystallizerRecipe(ItemBedrockOreNew.make(ItemBedrockOreNew.BedrockOreGrade.PRIMARY_SECOND, type), bedrock),
            secondary
         );
         registerRecipe(
            new RecipesCommon.ComparableStack(ItemBedrockOreNew.make(ItemBedrockOreNew.BedrockOreGrade.PRIMARY_ROASTED, type)),
            new CrystallizerRecipes.CrystallizerRecipe(ItemBedrockOreNew.make(ItemBedrockOreNew.BedrockOreGrade.PRIMARY_SECOND, type), bedrock),
            secondary
         );
         registerRecipe(
            new RecipesCommon.ComparableStack(ItemBedrockOreNew.make(ItemBedrockOreNew.BedrockOreGrade.PRIMARY_SULFURIC, type)),
            new CrystallizerRecipes.CrystallizerRecipe(ItemBedrockOreNew.make(ItemBedrockOreNew.BedrockOreGrade.PRIMARY_SECOND, type), bedrock),
            secondary
         );
         registerRecipe(
            new RecipesCommon.ComparableStack(ItemBedrockOreNew.make(ItemBedrockOreNew.BedrockOreGrade.PRIMARY_NOSULFURIC, type)),
            new CrystallizerRecipes.CrystallizerRecipe(ItemBedrockOreNew.make(ItemBedrockOreNew.BedrockOreGrade.PRIMARY_SECOND, type), bedrock),
            secondary
         );
         registerRecipe(
            new RecipesCommon.ComparableStack(ItemBedrockOreNew.make(ItemBedrockOreNew.BedrockOreGrade.PRIMARY_SOLVENT, type)),
            new CrystallizerRecipes.CrystallizerRecipe(ItemBedrockOreNew.make(ItemBedrockOreNew.BedrockOreGrade.PRIMARY_SECOND, type), bedrock),
            secondary
         );
         registerRecipe(
            new RecipesCommon.ComparableStack(ItemBedrockOreNew.make(ItemBedrockOreNew.BedrockOreGrade.PRIMARY_NOSOLVENT, type)),
            new CrystallizerRecipes.CrystallizerRecipe(ItemBedrockOreNew.make(ItemBedrockOreNew.BedrockOreGrade.PRIMARY_SECOND, type), bedrock),
            secondary
         );
         registerRecipe(
            new RecipesCommon.ComparableStack(ItemBedrockOreNew.make(ItemBedrockOreNew.BedrockOreGrade.PRIMARY_RAD, type)),
            new CrystallizerRecipes.CrystallizerRecipe(ItemBedrockOreNew.make(ItemBedrockOreNew.BedrockOreGrade.PRIMARY_SECOND, type), bedrock),
            secondary
         );
         registerRecipe(
            new RecipesCommon.ComparableStack(ItemBedrockOreNew.make(ItemBedrockOreNew.BedrockOreGrade.PRIMARY_NORAD, type)),
            new CrystallizerRecipes.CrystallizerRecipe(ItemBedrockOreNew.make(ItemBedrockOreNew.BedrockOreGrade.PRIMARY_SECOND, type), bedrock),
            secondary
         );
         registerRecipe(
            new RecipesCommon.ComparableStack(ItemBedrockOreNew.make(ItemBedrockOreNew.BedrockOreGrade.CRUMBS, type)),
            new CrystallizerRecipes.CrystallizerRecipe(ItemBedrockOreNew.make(ItemBedrockOreNew.BedrockOreGrade.BASE, type), bedrock).setReq(64),
            new FluidStack(Fluids.SLOP, 1000)
         );
      }

      FluidStack[] dyes = new FluidStack[]{new FluidStack(Fluids.WOODOIL, 100), new FluidStack(Fluids.FISHOIL, 100), new FluidStack(Fluids.LIGHTOIL, 100)};

      for (FluidStack dye : dyes) {
         registerRecipe(
            new RecipesCommon.OreDictStack(OreDictManager.COAL.dust()),
            new CrystallizerRecipes.CrystallizerRecipe(OreDictManager.DictFrame.fromOne(ModItems.chemical_dye, ItemChemicalDye.EnumChemDye.BLACK, 4), 20)
               .prod(0.15F),
            dye
         );
         registerRecipe(
            new RecipesCommon.OreDictStack(OreDictManager.TI.dust()),
            new CrystallizerRecipes.CrystallizerRecipe(OreDictManager.DictFrame.fromOne(ModItems.chemical_dye, ItemChemicalDye.EnumChemDye.WHITE, 4), 20)
               .prod(0.15F),
            dye
         );
         registerRecipe(
            new RecipesCommon.OreDictStack(OreDictManager.IRON.dust()),
            new CrystallizerRecipes.CrystallizerRecipe(OreDictManager.DictFrame.fromOne(ModItems.chemical_dye, ItemChemicalDye.EnumChemDye.RED, 4), 20)
               .prod(0.15F),
            dye
         );
         registerRecipe(
            new RecipesCommon.OreDictStack(OreDictManager.W.dust()),
            new CrystallizerRecipes.CrystallizerRecipe(OreDictManager.DictFrame.fromOne(ModItems.chemical_dye, ItemChemicalDye.EnumChemDye.YELLOW, 4), 20)
               .prod(0.15F),
            dye
         );
         registerRecipe(
            new RecipesCommon.OreDictStack(OreDictManager.CU.dust()),
            new CrystallizerRecipes.CrystallizerRecipe(OreDictManager.DictFrame.fromOne(ModItems.chemical_dye, ItemChemicalDye.EnumChemDye.GREEN, 4), 20)
               .prod(0.15F),
            dye
         );
         registerRecipe(
            new RecipesCommon.OreDictStack(OreDictManager.CO.dust()),
            new CrystallizerRecipes.CrystallizerRecipe(OreDictManager.DictFrame.fromOne(ModItems.chemical_dye, ItemChemicalDye.EnumChemDye.BLUE, 4), 20)
               .prod(0.15F),
            dye
         );
      }

      registerRecipe(
         new RecipesCommon.ComparableStack(OreDictManager.DictFrame.fromOne(ModItems.oil_tar, ItemEnums.EnumTarType.CRUDE)),
         new CrystallizerRecipes.CrystallizerRecipe(OreDictManager.DictFrame.fromOne(ModItems.oil_tar, ItemEnums.EnumTarType.WAX), 20),
         new FluidStack(Fluids.CHLORINE, 250)
      );
      registerRecipe(
         new RecipesCommon.ComparableStack(OreDictManager.DictFrame.fromOne(ModItems.oil_tar, ItemEnums.EnumTarType.CRACK)),
         new CrystallizerRecipes.CrystallizerRecipe(OreDictManager.DictFrame.fromOne(ModItems.oil_tar, ItemEnums.EnumTarType.WAX), 20),
         new FluidStack(Fluids.CHLORINE, 100)
      );
      registerRecipe(
         new RecipesCommon.ComparableStack(OreDictManager.DictFrame.fromOne(ModItems.oil_tar, ItemEnums.EnumTarType.PARAFFIN)),
         new CrystallizerRecipes.CrystallizerRecipe(OreDictManager.DictFrame.fromOne(ModItems.oil_tar, ItemEnums.EnumTarType.WAX), 20),
         new FluidStack(Fluids.CHLORINE, 100)
      );
      registerRecipe(
         new RecipesCommon.ComparableStack(OreDictManager.DictFrame.fromOne(ModItems.oil_tar, ItemEnums.EnumTarType.WAX)),
         new CrystallizerRecipes.CrystallizerRecipe(new ItemStack(ModItems.pellet_charged), 200),
         new FluidStack(Fluids.IONGEL, 500)
      );
      registerRecipe(
         new RecipesCommon.ComparableStack(OreDictManager.DictFrame.fromOne(ModItems.oil_tar, ItemEnums.EnumTarType.PARAFFIN)),
         new CrystallizerRecipes.CrystallizerRecipe(new ItemStack(ModItems.pill_red), 200),
         new FluidStack(Fluids.ESTRADIOL, 250)
      );
      registerRecipe(new RecipesCommon.OreDictStack("sand"), new CrystallizerRecipes.CrystallizerRecipe(Blocks.clay, 20), new FluidStack(Fluids.COLLOID, 1000));
      registerRecipe(
         new RecipesCommon.ComparableStack(ModBlocks.sand_mix, 1, BlockNTMSand.EnumSandType.QUARTZ),
         new CrystallizerRecipes.CrystallizerRecipe(new ItemStack(ModItems.ball_dynamite, 16), 20),
         new FluidStack(Fluids.NITROGLYCERIN, 1000)
      );
      registerRecipe(
         new RecipesCommon.OreDictStack(OreDictManager.NETHERQUARTZ.dust()),
         new CrystallizerRecipes.CrystallizerRecipe(new ItemStack(ModItems.ball_dynamite, 4), 20),
         new FluidStack(Fluids.NITROGLYCERIN, 250)
      );
      List<ItemStack> quartz = OreDictionary.getOres("crystalCertusQuartz");
      if (quartz != null && !quartz.isEmpty()) {
         ItemStack qItem = quartz.get(0).copy();
         qItem.stackSize = 12;
         registerRecipe(new RecipesCommon.OreDictStack("oreCertusQuartz"), new CrystallizerRecipes.CrystallizerRecipe(qItem, 600));
      }

      List<ItemStack> dustWhitePhosphorus = OreDictionary.getOres(OreDictManager.P_WHITE.dust());
      if (dustWhitePhosphorus != null && !dustWhitePhosphorus.isEmpty()) {
         registerRecipe(
            new RecipesCommon.OreDictStack(OreDictManager.P_WHITE.dust()),
            new CrystallizerRecipes.CrystallizerRecipe(new ItemStack(ModItems.ingot_phosphorus), 100),
            new FluidStack(Fluids.AROMATICS, 50)
         );
      }

      List<ItemStack> dustCinnabar = OreDictionary.getOres(OreDictManager.CINNABAR.dust());
      if (dustCinnabar != null && !dustCinnabar.isEmpty()) {
         registerRecipe(
            new RecipesCommon.OreDictStack(OreDictManager.CINNABAR.dust()),
            new CrystallizerRecipes.CrystallizerRecipe(new ItemStack(ModItems.cinnebar), 100),
            new FluidStack(Fluids.PEROXIDE, 50)
         );
      }

      registerRecipe(
         new RecipesCommon.ComparableStack(ModBlocks.moon_turf),
         new CrystallizerRecipes.CrystallizerRecipe(new ItemStack(ModItems.chunk_ore, 1, ItemEnums.EnumChunkType.MOONSTONE.ordinal()), 1200).setReq(16)
      );
   }

   public static CrystallizerRecipes.CrystallizerRecipe getOutput(ItemStack stack, FluidType type) {
      if (stack != null && stack.getItem() != null) {
         RecipesCommon.ComparableStack comp = new RecipesCommon.ComparableStack(stack.getItem(), 1, stack.getItemDamage());
         Tuple.Pair compKey = new Tuple.Pair<>(comp, type);
         if (recipes.containsKey(compKey)) {
            return recipes.get(compKey);
         } else {
            String[] dictKeys = comp.getDictKeys();

            for (String key : dictKeys) {
               Tuple.Pair dictKey = new Tuple.Pair<>(new RecipesCommon.OreDictStack(key), type);
               if (recipes.containsKey(dictKey)) {
                  return recipes.get(dictKey);
               }
            }

            comp.meta = 32767;
            return recipes.containsKey(compKey) ? recipes.get(compKey) : null;
         }
      } else {
         return null;
      }
   }

   public static int getAmount(ItemStack stack) {
      if (stack != null && stack.getItem() != null) {
         RecipesCommon.ComparableStack comp = new RecipesCommon.ComparableStack(stack.getItem(), 1, stack.getItemDamage());
         if (amounts.containsKey(comp)) {
            return amounts.get(comp);
         } else {
            String[] dictKeys = comp.getDictKeys();

            for (String key : dictKeys) {
               RecipesCommon.OreDictStack od = new RecipesCommon.OreDictStack(key);
               if (amounts.containsKey(od)) {
                  return amounts.get(od);
               }
            }

            comp.meta = 32767;
            return amounts.containsKey(comp) ? amounts.get(comp) : 0;
         }
      } else {
         return 0;
      }
   }

   public static HashMap getRecipes() {
      HashMap<Object, Object> recipes = new HashMap<>();

      for (Entry<Tuple.Pair<RecipesCommon.AStack, FluidType>, CrystallizerRecipes.CrystallizerRecipe> entry : CrystallizerRecipes.recipes.entrySet()) {
         CrystallizerRecipes.CrystallizerRecipe recipe = entry.getValue();
         Tuple.Pair<RecipesCommon.AStack, FluidType> key = entry.getKey();
         Object input = key.getKey();
         FluidType acid = key.getValue();
         if (input instanceof RecipesCommon.OreDictStack) {
            RecipesCommon.OreDictStack stack = ((RecipesCommon.OreDictStack)input).copy(recipe.itemAmount);
            recipes.put(new Object[]{ItemFluidIcon.make(acid, recipe.acidAmount), stack}, recipe.output);
         } else {
            RecipesCommon.ComparableStack stack = (RecipesCommon.ComparableStack)input;
            stack = stack.copy(recipe.itemAmount);
            if (stack.item != ModItems.scrap_plastic) {
               recipes.put(new Object[]{ItemFluidIcon.make(acid, recipe.acidAmount), stack}, recipe.output);
            }
         }
      }

      return recipes;
   }

   public static void registerRecipe(RecipesCommon.AStack input, CrystallizerRecipes.CrystallizerRecipe recipe) {
      registerRecipe(input, recipe, new FluidStack(Fluids.PEROXIDE, 500));
   }

   public static void registerRecipe(RecipesCommon.AStack input, CrystallizerRecipes.CrystallizerRecipe recipe, FluidStack stack) {
      recipe.acidAmount = stack.fill;
      recipes.put(new Tuple.Pair<>(input, stack.type), recipe);
      amounts.put(input, recipe.itemAmount);
   }

   @Override
   public String getFileName() {
      return "hbmCrystallizer.json";
   }

   @Override
   public Object getRecipeObject() {
      return recipes;
   }

   @Override
   public void readRecipe(JsonElement recipe) {
      JsonObject obj = (JsonObject)recipe;
      ItemStack output = readItemStack(obj.get("output").getAsJsonArray());
      RecipesCommon.AStack input = readAStack(obj.get("input").getAsJsonArray());
      FluidStack fluid = readFluidStack(obj.get("fluid").getAsJsonArray());
      int duration = obj.get("duration").getAsInt();
      CrystallizerRecipes.CrystallizerRecipe cRecipe = new CrystallizerRecipes.CrystallizerRecipe(output, duration).setReq(input.stacksize);
      input.stacksize = 1;
      cRecipe.acidAmount = fluid.fill;
      registerRecipe(input, cRecipe, fluid);
      if (obj.has("productivity")) {
         cRecipe.prod(obj.get("productivity").getAsFloat());
      }
   }

   @Override
   public void writeRecipe(Object recipe, JsonWriter writer) throws IOException {
      Entry<Tuple.Pair, CrystallizerRecipes.CrystallizerRecipe> rec = (Entry<Tuple.Pair, CrystallizerRecipes.CrystallizerRecipe>)recipe;
      CrystallizerRecipes.CrystallizerRecipe cRecipe = rec.getValue();
      Tuple.Pair<RecipesCommon.AStack, FluidType> pair = rec.getKey();
      RecipesCommon.AStack input = pair.getKey().copy();
      input.stacksize = cRecipe.itemAmount;
      FluidStack fluid = new FluidStack(pair.value, cRecipe.acidAmount);
      writer.name("duration").value(cRecipe.duration);
      writer.name("fluid");
      writeFluidStack(fluid, writer);
      writer.name("input");
      writeAStack(input, writer);
      writer.name("output");
      writeItemStack(cRecipe.output, writer);
      writer.name("productivity").value(cRecipe.productivity);
   }

   @Override
   public void deleteRecipes() {
      recipes.clear();
      amounts.clear();
   }

   @Override
   public String getComment() {
      return "The acidizer also supports stack size requirements for input items, eg. the cadmium recipe requires 10 willow leaves.";
   }

   public static class CrystallizerRecipe {
      public int acidAmount;
      public int itemAmount = 1;
      public int duration;
      public float productivity = 0.0F;
      public ItemStack output;

      public CrystallizerRecipe(Block output, int duration) {
         this(new ItemStack(output), duration);
      }

      public CrystallizerRecipe(Item output, int duration) {
         this(new ItemStack(output), duration);
      }

      public CrystallizerRecipes.CrystallizerRecipe setReq(int amount) {
         this.itemAmount = amount;
         return this;
      }

      public CrystallizerRecipe(ItemStack output, int duration) {
         this.output = output;
         this.duration = duration;
         this.acidAmount = 500;
      }

      public CrystallizerRecipes.CrystallizerRecipe prod(float productivity) {
         this.productivity = productivity;
         return this;
      }
   }
}
