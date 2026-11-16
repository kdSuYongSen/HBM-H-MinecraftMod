package com.hbm.crafting;

import com.hbm.config.GeneralConfig;
import com.hbm.inventory.OreDictManager;
import com.hbm.inventory.fluid.Fluids;
import com.hbm.inventory.material.MaterialShapes;
import com.hbm.inventory.material.Mats;
import com.hbm.items.ModItems;
import com.hbm.items.machine.ItemChemicalDye;
import com.hbm.items.machine.ItemScraps;
import com.hbm.main.CraftingManager;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.item.ItemStack;

public class PowderRecipes {
   public static void register() {
      CraftingManager.addShapelessAuto(new ItemStack(ModItems.ballistite, 3), Items.gunpowder, OreDictManager.KNO.dust(), Items.sugar);
      CraftingManager.addShapelessAuto(new ItemStack(ModItems.ball_dynamite, 2), OreDictManager.KNO.dust(), Items.sugar, Blocks.sand, "ntmchemistryset");
      CraftingManager.addShapelessAuto(new ItemStack(ModItems.ball_tnt, 4), Fluids.AROMATICS.getDict(1000), OreDictManager.KNO.dust(), "ntmchemistryset");
      CraftingManager.addShapelessAuto(new ItemStack(ModItems.ingot_c4, 4), Fluids.UNSATURATEDS.getDict(1000), OreDictManager.KNO.dust(), "ntmchemistryset");
      CraftingManager.addShapelessAuto(new ItemStack(ModItems.powder_semtex_mix, 3), ModItems.solid_fuel, ModItems.cordite, OreDictManager.KNO.dust());
      CraftingManager.addShapelessAuto(new ItemStack(ModItems.powder_semtex_mix, 1), ModItems.solid_fuel, ModItems.ballistite, OreDictManager.KNO.dust());
      CraftingManager.addShapelessAuto(new ItemStack(Items.clay_ball, 4), "sand", ModItems.dust, ModItems.dust, Fluids.WATER.getDict(1000));
      CraftingManager.addShapelessAuto(new ItemStack(Items.clay_ball, 4), Blocks.clay);
      CraftingManager.addShapelessAuto(
         new ItemStack(ModItems.powder_cement, 4), OreDictManager.LIMESTONE.dust(), Items.clay_ball, Items.clay_ball, Items.clay_ball
      );
      CraftingManager.addShapelessAuto(new ItemStack(ModItems.ingot_steel_dusted, 1), OreDictManager.STEEL.ingot(), OreDictManager.COAL.dust());
      CraftingManager.addShapelessAuto(
         new ItemStack(ModItems.powder_bakelite, 2), Fluids.AROMATICS.getDict(1000), Fluids.PETROLEUM.getDict(1000), "ntmchemistryset"
      );
      CraftingManager.addShapelessAuto(new ItemStack(Items.gunpowder, 3), OreDictManager.S.dust(), OreDictManager.KNO.dust(), OreDictManager.COAL.gem());
      CraftingManager.addShapelessAuto(new ItemStack(Items.gunpowder, 3), OreDictManager.S.dust(), OreDictManager.KNO.dust(), new ItemStack(Items.coal, 1, 1));
      CraftingManager.addShapelessAuto(new ItemStack(Items.gunpowder, 3), OreDictManager.S.dust(), OreDictManager.KNO.dust(), OreDictManager.COAL.gem());
      CraftingManager.addShapelessAuto(new ItemStack(Items.gunpowder, 3), OreDictManager.S.dust(), OreDictManager.KNO.dust(), new ItemStack(Items.coal, 1, 1));
      CraftingManager.addShapelessAuto(new ItemStack(ModItems.powder_power, 3), "dustGlowstone", OreDictManager.DIAMOND.dust(), OreDictManager.MAGTUNG.dust());
      CraftingManager.addShapelessAuto(
         new ItemStack(ModItems.powder_nitan_mix, 6),
         OreDictManager.NP237.dust(),
         OreDictManager.I.dust(),
         OreDictManager.TH232.dust(),
         OreDictManager.AT.dust(),
         OreDictManager.ND.dust(),
         OreDictManager.CS.dust()
      );
      CraftingManager.addShapelessAuto(
         new ItemStack(ModItems.powder_nitan_mix, 6),
         OreDictManager.ST.dust(),
         OreDictManager.CO.dust(),
         OreDictManager.BR.dust(),
         OreDictManager.TS.dust(),
         OreDictManager.NB.dust(),
         OreDictManager.CE.dust()
      );
      CraftingManager.addShapelessAuto(
         new ItemStack(ModItems.powder_spark_mix, 3), OreDictManager.DESH.dust(), OreDictManager.EUPH.dust(), ModItems.powder_power
      );
      CraftingManager.addShapelessAuto(
         new ItemStack(ModItems.powder_meteorite, 4),
         OreDictManager.IRON.dust(),
         OreDictManager.CU.dust(),
         OreDictManager.LI.dust(),
         OreDictManager.NETHERQUARTZ.dust()
      );
      CraftingManager.addShapelessAuto(
         new ItemStack(ModItems.powder_thermite, 4),
         OreDictManager.IRON.dust(),
         OreDictManager.IRON.dust(),
         OreDictManager.IRON.dust(),
         OreDictManager.AL.dust()
      );
      CraftingManager.addShapelessAuto(
         new ItemStack(ModItems.powder_desh_mix, 1),
         OreDictManager.B.dustTiny(),
         OreDictManager.B.dustTiny(),
         OreDictManager.LA.dustTiny(),
         OreDictManager.LA.dustTiny(),
         OreDictManager.CE.dustTiny(),
         OreDictManager.CO.dustTiny(),
         OreDictManager.LI.dustTiny(),
         OreDictManager.ND.dustTiny(),
         OreDictManager.NB.dustTiny()
      );
      CraftingManager.addShapelessAuto(
         new ItemStack(ModItems.powder_desh_mix, 9),
         OreDictManager.B.dust(),
         OreDictManager.B.dust(),
         OreDictManager.LA.dust(),
         OreDictManager.LA.dust(),
         OreDictManager.CE.dust(),
         OreDictManager.CO.dust(),
         OreDictManager.LI.dust(),
         OreDictManager.ND.dust(),
         OreDictManager.NB.dust()
      );
      CraftingManager.addShapelessAuto(
         new ItemStack(ModItems.powder_desh_ready, 1), ModItems.powder_desh_mix, ModItems.ingot_mercury, ModItems.ingot_mercury, OreDictManager.COAL.dust()
      );
      CraftingManager.addShapelessAuto(
         ItemScraps.create(new Mats.MaterialStack(Mats.MAT_MINGRADE, MaterialShapes.INGOT.q(2))), OreDictManager.CU.dust(), OreDictManager.REDSTONE.dust()
      );
      CraftingManager.addShapelessAuto(
         ItemScraps.create(new Mats.MaterialStack(Mats.MAT_MAGTUNG, MaterialShapes.INGOT.q(1))), OreDictManager.W.dust(), OreDictManager.SA326.nugget()
      );
      CraftingManager.addShapelessAuto(
         ItemScraps.create(new Mats.MaterialStack(Mats.MAT_TCALLOY, MaterialShapes.INGOT.q(1))), OreDictManager.STEEL.dust(), OreDictManager.TC99.nugget()
      );
      CraftingManager.addShapelessAuto(
         ItemScraps.create(new Mats.MaterialStack(Mats.MAT_STEEL, MaterialShapes.INGOT.q(1))), OreDictManager.IRON.dust(), OreDictManager.COAL.dust()
      );
      CraftingManager.addShapelessAuto(
         ItemScraps.create(new Mats.MaterialStack(Mats.MAT_STEEL, MaterialShapes.INGOT.q(4))),
         OreDictManager.IRON.dust(),
         OreDictManager.IRON.dust(),
         OreDictManager.IRON.dust(),
         OreDictManager.IRON.dust(),
         OreDictManager.COAL.dust(),
         OreDictManager.COAL.dust(),
         OreDictManager.COAL.dust(),
         OreDictManager.COAL.dust()
      );
      CraftingManager.addShapelessAuto(new ItemStack(ModItems.powder_flux, 1), new ItemStack(Items.coal, 1, 1), "sand");
      CraftingManager.addShapelessAuto(new ItemStack(ModItems.powder_flux, 2), OreDictManager.COAL.dust(), "sand");
      CraftingManager.addShapelessAuto(new ItemStack(ModItems.powder_flux, 4), OreDictManager.F.dust(), "sand");
      CraftingManager.addShapelessAuto(new ItemStack(ModItems.powder_flux, 8), OreDictManager.PB.dust(), OreDictManager.S.dust(), "sand");
      CraftingManager.addShapelessAuto(new ItemStack(ModItems.powder_flux, 12), OreDictManager.LIMESTONE.dust(), "sand");
      CraftingManager.addShapelessAuto(new ItemStack(ModItems.powder_flux, 12), OreDictManager.CA.dust(), "sand");
      CraftingManager.addShapelessAuto(new ItemStack(ModItems.powder_flux, 16), OreDictManager.BORAX.dust(), "sand");
      CraftingManager.addShapelessAuto(
         new ItemStack(ModItems.powder_fertilizer, 4),
         OreDictManager.CA.dust(),
         OreDictManager.P_RED.dust(),
         OreDictManager.KNO.dust(),
         OreDictManager.S.dust()
      );
      CraftingManager.addShapelessAuto(
         new ItemStack(ModItems.powder_fertilizer, 4),
         OreDictManager.ANY_ASH.any(),
         OreDictManager.P_RED.dust(),
         OreDictManager.KNO.dust(),
         OreDictManager.S.dust()
      );
      if (GeneralConfig.enableLBSM && GeneralConfig.enableLBSMSimpleCrafting) {
         CraftingManager.addShapelessAuto(new ItemStack(ModItems.powder_red_copper, 2), OreDictManager.REDSTONE.dust(), OreDictManager.CU.dust());
         CraftingManager.addShapelessAuto(new ItemStack(ModItems.powder_dura_steel, 2), OreDictManager.STEEL.dust(), OreDictManager.W.dust());
         CraftingManager.addShapelessAuto(new ItemStack(ModItems.powder_dura_steel, 2), OreDictManager.STEEL.dust(), OreDictManager.CO.dust());
         CraftingManager.addShapelessAuto(
            new ItemStack(ModItems.powder_dura_steel, 4),
            OreDictManager.IRON.dust(),
            OreDictManager.COAL.dust(),
            OreDictManager.W.dust(),
            OreDictManager.W.dust()
         );
         CraftingManager.addShapelessAuto(
            new ItemStack(ModItems.powder_dura_steel, 4),
            OreDictManager.IRON.dust(),
            OreDictManager.COAL.dust(),
            OreDictManager.CO.dust(),
            OreDictManager.CO.dust()
         );
         CraftingManager.addRecipeAuto(new ItemStack(ModItems.ingot_firebrick, 4), "BN", "NB", 'B', Items.brick, 'N', Items.netherbrick);
      }

      CraftingManager.addShapelessAuto(
         OreDictManager.DictFrame.fromOne(ModItems.chemical_dye, ItemChemicalDye.EnumChemDye.GRAY, 2),
         OreDictManager.DictFrame.fromOne(ModItems.chemical_dye, ItemChemicalDye.EnumChemDye.BLACK),
         OreDictManager.DictFrame.fromOne(ModItems.chemical_dye, ItemChemicalDye.EnumChemDye.WHITE)
      );
      CraftingManager.addShapelessAuto(
         OreDictManager.DictFrame.fromOne(ModItems.chemical_dye, ItemChemicalDye.EnumChemDye.SILVER, 2),
         OreDictManager.DictFrame.fromOne(ModItems.chemical_dye, ItemChemicalDye.EnumChemDye.GRAY),
         OreDictManager.DictFrame.fromOne(ModItems.chemical_dye, ItemChemicalDye.EnumChemDye.WHITE)
      );
      CraftingManager.addShapelessAuto(
         OreDictManager.DictFrame.fromOne(ModItems.chemical_dye, ItemChemicalDye.EnumChemDye.ORANGE, 2),
         OreDictManager.DictFrame.fromOne(ModItems.chemical_dye, ItemChemicalDye.EnumChemDye.RED),
         OreDictManager.DictFrame.fromOne(ModItems.chemical_dye, ItemChemicalDye.EnumChemDye.YELLOW)
      );
      CraftingManager.addShapelessAuto(
         OreDictManager.DictFrame.fromOne(ModItems.chemical_dye, ItemChemicalDye.EnumChemDye.LIME, 2),
         OreDictManager.DictFrame.fromOne(ModItems.chemical_dye, ItemChemicalDye.EnumChemDye.GREEN),
         OreDictManager.DictFrame.fromOne(ModItems.chemical_dye, ItemChemicalDye.EnumChemDye.WHITE)
      );
      CraftingManager.addShapelessAuto(
         OreDictManager.DictFrame.fromOne(ModItems.chemical_dye, ItemChemicalDye.EnumChemDye.CYAN, 2),
         OreDictManager.DictFrame.fromOne(ModItems.chemical_dye, ItemChemicalDye.EnumChemDye.BLUE),
         OreDictManager.DictFrame.fromOne(ModItems.chemical_dye, ItemChemicalDye.EnumChemDye.GREEN)
      );
      CraftingManager.addShapelessAuto(
         OreDictManager.DictFrame.fromOne(ModItems.chemical_dye, ItemChemicalDye.EnumChemDye.PURPLE, 2),
         OreDictManager.DictFrame.fromOne(ModItems.chemical_dye, ItemChemicalDye.EnumChemDye.RED),
         OreDictManager.DictFrame.fromOne(ModItems.chemical_dye, ItemChemicalDye.EnumChemDye.BLUE)
      );
      CraftingManager.addShapelessAuto(
         OreDictManager.DictFrame.fromOne(ModItems.chemical_dye, ItemChemicalDye.EnumChemDye.BROWN, 2),
         OreDictManager.DictFrame.fromOne(ModItems.chemical_dye, ItemChemicalDye.EnumChemDye.ORANGE),
         OreDictManager.DictFrame.fromOne(ModItems.chemical_dye, ItemChemicalDye.EnumChemDye.BLACK)
      );
      CraftingManager.addShapelessAuto(
         OreDictManager.DictFrame.fromOne(ModItems.chemical_dye, ItemChemicalDye.EnumChemDye.MAGENTA, 2),
         OreDictManager.DictFrame.fromOne(ModItems.chemical_dye, ItemChemicalDye.EnumChemDye.PINK),
         OreDictManager.DictFrame.fromOne(ModItems.chemical_dye, ItemChemicalDye.EnumChemDye.PURPLE)
      );
      CraftingManager.addShapelessAuto(
         OreDictManager.DictFrame.fromOne(ModItems.chemical_dye, ItemChemicalDye.EnumChemDye.LIGHTBLUE, 2),
         OreDictManager.DictFrame.fromOne(ModItems.chemical_dye, ItemChemicalDye.EnumChemDye.BLUE),
         OreDictManager.DictFrame.fromOne(ModItems.chemical_dye, ItemChemicalDye.EnumChemDye.WHITE)
      );
      CraftingManager.addShapelessAuto(
         OreDictManager.DictFrame.fromOne(ModItems.chemical_dye, ItemChemicalDye.EnumChemDye.PINK, 2),
         OreDictManager.DictFrame.fromOne(ModItems.chemical_dye, ItemChemicalDye.EnumChemDye.RED),
         OreDictManager.DictFrame.fromOne(ModItems.chemical_dye, ItemChemicalDye.EnumChemDye.WHITE)
      );
      CraftingManager.addShapelessAuto(
         OreDictManager.DictFrame.fromOne(ModItems.chemical_dye, ItemChemicalDye.EnumChemDye.GREEN, 2),
         OreDictManager.DictFrame.fromOne(ModItems.chemical_dye, ItemChemicalDye.EnumChemDye.BLUE),
         OreDictManager.DictFrame.fromOne(ModItems.chemical_dye, ItemChemicalDye.EnumChemDye.YELLOW)
      );

      for (int i = 0; i < 16; i++) {
         CraftingManager.addShapelessAuto(
            new ItemStack(ModItems.crayon, 4, i), new ItemStack(ModItems.chemical_dye, 1, i), OreDictManager.ANY_TAR.any(), Items.paper
         );
      }
   }
}
