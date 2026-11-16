package com.hbm.inventory.recipes;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.stream.JsonWriter;
import com.hbm.inventory.OreDictManager;
import com.hbm.inventory.RecipesCommon;
import com.hbm.inventory.fluid.Fluids;
import com.hbm.inventory.recipes.loader.SerializableRecipe;
import com.hbm.items.ItemEnums;
import com.hbm.items.ModItems;
import com.hbm.items.weapon.sedna.factory.GunFactory;
import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import net.minecraft.init.Items;
import net.minecraft.item.ItemStack;

public class AmmoPressRecipes extends SerializableRecipe {
   public static List<AmmoPressRecipes.AmmoPressRecipe> recipes = new ArrayList<>();

   @Override
   public void registerDefaults() {
      RecipesCommon.OreDictStack lead = new RecipesCommon.OreDictStack(OreDictManager.PB.ingot());
      RecipesCommon.OreDictStack nugget = new RecipesCommon.OreDictStack(OreDictManager.PB.nugget());
      RecipesCommon.OreDictStack flechette = new RecipesCommon.OreDictStack(OreDictManager.PB.bolt());
      RecipesCommon.OreDictStack steel = new RecipesCommon.OreDictStack(OreDictManager.STEEL.ingot());
      RecipesCommon.OreDictStack wSteel = new RecipesCommon.OreDictStack(OreDictManager.WEAPONSTEEL.ingot());
      RecipesCommon.OreDictStack copper = new RecipesCommon.OreDictStack(OreDictManager.CU.ingot());
      RecipesCommon.OreDictStack plastic = new RecipesCommon.OreDictStack(OreDictManager.ANY_PLASTIC.ingot());
      RecipesCommon.OreDictStack uranium = new RecipesCommon.OreDictStack(OreDictManager.U238.ingot());
      RecipesCommon.OreDictStack ferro = new RecipesCommon.OreDictStack(OreDictManager.FERRO.ingot());
      RecipesCommon.OreDictStack nb = new RecipesCommon.OreDictStack(OreDictManager.NB.ingot());
      RecipesCommon.OreDictStack smokeless = new RecipesCommon.OreDictStack(OreDictManager.ANY_SMOKELESS.dust());
      RecipesCommon.OreDictStack he = new RecipesCommon.OreDictStack(OreDictManager.ANY_HIGHEXPLOSIVE.ingot());
      RecipesCommon.OreDictStack wp = new RecipesCommon.OreDictStack(OreDictManager.P_WHITE.ingot());
      RecipesCommon.OreDictStack rp = new RecipesCommon.OreDictStack(OreDictManager.P_RED.dust());
      RecipesCommon.OreDictStack pipe = new RecipesCommon.OreDictStack(OreDictManager.STEEL.pipe());
      RecipesCommon.OreDictStack gunmetal = new RecipesCommon.OreDictStack(OreDictManager.GUNMETAL.plate());
      RecipesCommon.ComparableStack smokeful = new RecipesCommon.ComparableStack(Items.gunpowder);
      RecipesCommon.ComparableStack rocket = new RecipesCommon.ComparableStack(ModItems.rocket_fuel);
      RecipesCommon.ComparableStack cSmall = new RecipesCommon.ComparableStack(ModItems.casing, 1, ItemEnums.EnumCasingType.SMALL);
      RecipesCommon.ComparableStack cBig = new RecipesCommon.ComparableStack(ModItems.casing, 1, ItemEnums.EnumCasingType.LARGE);
      RecipesCommon.ComparableStack sSmall = new RecipesCommon.ComparableStack(ModItems.casing, 1, ItemEnums.EnumCasingType.SMALL_STEEL);
      RecipesCommon.ComparableStack sBig = new RecipesCommon.ComparableStack(ModItems.casing, 1, ItemEnums.EnumCasingType.LARGE_STEEL);
      RecipesCommon.ComparableStack bpShell = new RecipesCommon.ComparableStack(ModItems.casing, 1, ItemEnums.EnumCasingType.SHOTSHELL);
      RecipesCommon.ComparableStack pShell = new RecipesCommon.ComparableStack(ModItems.casing, 1, ItemEnums.EnumCasingType.BUCKSHOT);
      RecipesCommon.ComparableStack sShell = new RecipesCommon.ComparableStack(ModItems.casing, 1, ItemEnums.EnumCasingType.BUCKSHOT_ADVANCED);
      recipes.add(
         new AmmoPressRecipes.AmmoPressRecipe(
            OreDictManager.DictFrame.fromOne(ModItems.ammo_standard, GunFactory.EnumAmmo.M357_BP, 16),
            null,
            lead.copy(2),
            null,
            null,
            smokeful,
            null,
            null,
            cSmall,
            null
         )
      );
      recipes.add(
         new AmmoPressRecipes.AmmoPressRecipe(
            OreDictManager.DictFrame.fromOne(ModItems.ammo_standard, GunFactory.EnumAmmo.M357_SP, 8),
            null,
            lead,
            null,
            null,
            smokeless,
            null,
            null,
            cSmall,
            null
         )
      );
      recipes.add(
         new AmmoPressRecipes.AmmoPressRecipe(
            OreDictManager.DictFrame.fromOne(ModItems.ammo_standard, GunFactory.EnumAmmo.M357_FMJ, 8),
            null,
            steel,
            null,
            null,
            smokeless,
            null,
            null,
            cSmall,
            null
         )
      );
      recipes.add(
         new AmmoPressRecipes.AmmoPressRecipe(
            OreDictManager.DictFrame.fromOne(ModItems.ammo_standard, GunFactory.EnumAmmo.M357_JHP, 8),
            plastic,
            copper,
            null,
            null,
            smokeless,
            null,
            null,
            cSmall,
            null
         )
      );
      recipes.add(
         new AmmoPressRecipes.AmmoPressRecipe(
            OreDictManager.DictFrame.fromOne(ModItems.ammo_standard, GunFactory.EnumAmmo.M357_AP, 8),
            null,
            wSteel,
            null,
            null,
            smokeless.copy(2),
            null,
            null,
            sSmall,
            null
         )
      );
      recipes.add(
         new AmmoPressRecipes.AmmoPressRecipe(
            OreDictManager.DictFrame.fromOne(ModItems.ammo_standard, GunFactory.EnumAmmo.M357_EXPRESS, 8),
            null,
            steel,
            null,
            null,
            smokeless.copy(3),
            null,
            null,
            cSmall,
            null
         )
      );
      recipes.add(
         new AmmoPressRecipes.AmmoPressRecipe(
            OreDictManager.DictFrame.fromOne(ModItems.ammo_standard, GunFactory.EnumAmmo.M44_BP, 12),
            null,
            lead.copy(2),
            null,
            null,
            smokeful,
            null,
            null,
            cSmall,
            null
         )
      );
      recipes.add(
         new AmmoPressRecipes.AmmoPressRecipe(
            OreDictManager.DictFrame.fromOne(ModItems.ammo_standard, GunFactory.EnumAmmo.M44_SP, 6),
            null,
            lead,
            null,
            null,
            smokeless,
            null,
            null,
            cSmall,
            null
         )
      );
      recipes.add(
         new AmmoPressRecipes.AmmoPressRecipe(
            OreDictManager.DictFrame.fromOne(ModItems.ammo_standard, GunFactory.EnumAmmo.M44_FMJ, 6),
            null,
            steel,
            null,
            null,
            smokeless,
            null,
            null,
            cSmall,
            null
         )
      );
      recipes.add(
         new AmmoPressRecipes.AmmoPressRecipe(
            OreDictManager.DictFrame.fromOne(ModItems.ammo_standard, GunFactory.EnumAmmo.M44_JHP, 6),
            plastic,
            copper,
            null,
            null,
            smokeless,
            null,
            null,
            cSmall,
            null
         )
      );
      recipes.add(
         new AmmoPressRecipes.AmmoPressRecipe(
            OreDictManager.DictFrame.fromOne(ModItems.ammo_standard, GunFactory.EnumAmmo.M44_AP, 6),
            null,
            wSteel,
            null,
            null,
            smokeless.copy(2),
            null,
            null,
            sSmall,
            null
         )
      );
      recipes.add(
         new AmmoPressRecipes.AmmoPressRecipe(
            OreDictManager.DictFrame.fromOne(ModItems.ammo_standard, GunFactory.EnumAmmo.M44_EXPRESS, 6),
            null,
            steel,
            null,
            null,
            smokeless.copy(3),
            null,
            null,
            cSmall,
            null
         )
      );
      recipes.add(
         new AmmoPressRecipes.AmmoPressRecipe(
            OreDictManager.DictFrame.fromOne(ModItems.ammo_standard, GunFactory.EnumAmmo.P22_SP, 24),
            null,
            lead,
            null,
            null,
            smokeless,
            null,
            null,
            cSmall,
            null
         )
      );
      recipes.add(
         new AmmoPressRecipes.AmmoPressRecipe(
            OreDictManager.DictFrame.fromOne(ModItems.ammo_standard, GunFactory.EnumAmmo.P22_FMJ, 24),
            null,
            steel,
            null,
            null,
            smokeless,
            null,
            null,
            cSmall,
            null
         )
      );
      recipes.add(
         new AmmoPressRecipes.AmmoPressRecipe(
            OreDictManager.DictFrame.fromOne(ModItems.ammo_standard, GunFactory.EnumAmmo.P22_JHP, 24),
            plastic,
            copper,
            null,
            null,
            smokeless,
            null,
            null,
            cSmall,
            null
         )
      );
      recipes.add(
         new AmmoPressRecipes.AmmoPressRecipe(
            OreDictManager.DictFrame.fromOne(ModItems.ammo_standard, GunFactory.EnumAmmo.P22_AP, 24),
            null,
            wSteel,
            null,
            null,
            smokeless.copy(2),
            null,
            null,
            sSmall,
            null
         )
      );
      recipes.add(
         new AmmoPressRecipes.AmmoPressRecipe(
            OreDictManager.DictFrame.fromOne(ModItems.ammo_standard, GunFactory.EnumAmmo.P9_SP, 12),
            null,
            lead,
            null,
            null,
            smokeless,
            null,
            null,
            cSmall,
            null
         )
      );
      recipes.add(
         new AmmoPressRecipes.AmmoPressRecipe(
            OreDictManager.DictFrame.fromOne(ModItems.ammo_standard, GunFactory.EnumAmmo.P9_FMJ, 12),
            null,
            steel,
            null,
            null,
            smokeless,
            null,
            null,
            cSmall,
            null
         )
      );
      recipes.add(
         new AmmoPressRecipes.AmmoPressRecipe(
            OreDictManager.DictFrame.fromOne(ModItems.ammo_standard, GunFactory.EnumAmmo.P9_JHP, 12),
            plastic,
            copper,
            null,
            null,
            smokeless,
            null,
            null,
            cSmall,
            null
         )
      );
      recipes.add(
         new AmmoPressRecipes.AmmoPressRecipe(
            OreDictManager.DictFrame.fromOne(ModItems.ammo_standard, GunFactory.EnumAmmo.P9_AP, 12),
            null,
            wSteel,
            null,
            null,
            smokeless.copy(2),
            null,
            null,
            sSmall,
            null
         )
      );
      recipes.add(
         new AmmoPressRecipes.AmmoPressRecipe(
            OreDictManager.DictFrame.fromOne(ModItems.ammo_standard, GunFactory.EnumAmmo.P45_SP, 8),
            null,
            lead,
            null,
            null,
            smokeless,
            null,
            null,
            cSmall,
            null
         )
      );
      recipes.add(
         new AmmoPressRecipes.AmmoPressRecipe(
            OreDictManager.DictFrame.fromOne(ModItems.ammo_standard, GunFactory.EnumAmmo.P45_FMJ, 8),
            null,
            steel,
            null,
            null,
            smokeless,
            null,
            null,
            cSmall,
            null
         )
      );
      recipes.add(
         new AmmoPressRecipes.AmmoPressRecipe(
            OreDictManager.DictFrame.fromOne(ModItems.ammo_standard, GunFactory.EnumAmmo.P45_JHP, 8),
            plastic,
            copper,
            null,
            null,
            smokeless,
            null,
            null,
            cSmall,
            null
         )
      );
      recipes.add(
         new AmmoPressRecipes.AmmoPressRecipe(
            OreDictManager.DictFrame.fromOne(ModItems.ammo_standard, GunFactory.EnumAmmo.P45_AP, 8),
            null,
            wSteel,
            null,
            null,
            smokeless.copy(2),
            null,
            null,
            sSmall,
            null
         )
      );
      recipes.add(
         new AmmoPressRecipes.AmmoPressRecipe(
            OreDictManager.DictFrame.fromOne(ModItems.ammo_standard, GunFactory.EnumAmmo.P45_DU, 8),
            null,
            uranium,
            null,
            null,
            smokeless.copy(2),
            null,
            null,
            sSmall,
            null
         )
      );
      recipes.add(
         new AmmoPressRecipes.AmmoPressRecipe(
            OreDictManager.DictFrame.fromOne(ModItems.ammo_standard, GunFactory.EnumAmmo.R556_SP, 16),
            null,
            lead.copy(2),
            null,
            null,
            smokeless.copy(2),
            null,
            null,
            cSmall.copy(2),
            null
         )
      );
      recipes.add(
         new AmmoPressRecipes.AmmoPressRecipe(
            OreDictManager.DictFrame.fromOne(ModItems.ammo_standard, GunFactory.EnumAmmo.R556_FMJ, 16),
            null,
            steel.copy(2),
            null,
            null,
            smokeless.copy(2),
            null,
            null,
            cSmall.copy(2),
            null
         )
      );
      recipes.add(
         new AmmoPressRecipes.AmmoPressRecipe(
            OreDictManager.DictFrame.fromOne(ModItems.ammo_standard, GunFactory.EnumAmmo.R556_JHP, 16),
            plastic,
            copper.copy(2),
            null,
            null,
            smokeless.copy(2),
            null,
            null,
            cSmall.copy(2),
            null
         )
      );
      recipes.add(
         new AmmoPressRecipes.AmmoPressRecipe(
            OreDictManager.DictFrame.fromOne(ModItems.ammo_standard, GunFactory.EnumAmmo.R556_AP, 16),
            null,
            wSteel.copy(2),
            null,
            null,
            smokeless.copy(4),
            null,
            null,
            sSmall.copy(2),
            null
         )
      );
      recipes.add(
         new AmmoPressRecipes.AmmoPressRecipe(
            OreDictManager.DictFrame.fromOne(ModItems.ammo_standard, GunFactory.EnumAmmo.R762_SP, 12),
            null,
            lead.copy(2),
            null,
            null,
            smokeless.copy(2),
            null,
            null,
            cSmall.copy(2),
            null
         )
      );
      recipes.add(
         new AmmoPressRecipes.AmmoPressRecipe(
            OreDictManager.DictFrame.fromOne(ModItems.ammo_standard, GunFactory.EnumAmmo.R762_FMJ, 12),
            null,
            steel.copy(2),
            null,
            null,
            smokeless.copy(2),
            null,
            null,
            cSmall.copy(2),
            null
         )
      );
      recipes.add(
         new AmmoPressRecipes.AmmoPressRecipe(
            OreDictManager.DictFrame.fromOne(ModItems.ammo_standard, GunFactory.EnumAmmo.R762_JHP, 12),
            plastic,
            copper.copy(2),
            null,
            null,
            smokeless.copy(2),
            null,
            null,
            cSmall.copy(2),
            null
         )
      );
      recipes.add(
         new AmmoPressRecipes.AmmoPressRecipe(
            OreDictManager.DictFrame.fromOne(ModItems.ammo_standard, GunFactory.EnumAmmo.R762_AP, 12),
            null,
            wSteel.copy(2),
            null,
            null,
            smokeless.copy(4),
            null,
            null,
            sSmall.copy(2),
            null
         )
      );
      recipes.add(
         new AmmoPressRecipes.AmmoPressRecipe(
            OreDictManager.DictFrame.fromOne(ModItems.ammo_standard, GunFactory.EnumAmmo.R762_DU, 12),
            null,
            uranium.copy(2),
            null,
            null,
            smokeless.copy(4),
            null,
            null,
            sSmall.copy(2),
            null
         )
      );
      recipes.add(
         new AmmoPressRecipes.AmmoPressRecipe(
            OreDictManager.DictFrame.fromOne(ModItems.ammo_standard, GunFactory.EnumAmmo.R762_HE, 12),
            he,
            ferro,
            null,
            null,
            smokeless.copy(4),
            null,
            null,
            sSmall.copy(2),
            null
         )
      );
      recipes.add(
         new AmmoPressRecipes.AmmoPressRecipe(
            OreDictManager.DictFrame.fromOne(ModItems.ammo_standard, GunFactory.EnumAmmo.BMG50_SP, 12),
            null,
            lead.copy(2),
            null,
            null,
            smokeless.copy(3),
            null,
            null,
            cBig,
            null
         )
      );
      recipes.add(
         new AmmoPressRecipes.AmmoPressRecipe(
            OreDictManager.DictFrame.fromOne(ModItems.ammo_standard, GunFactory.EnumAmmo.BMG50_FMJ, 12),
            null,
            steel.copy(2),
            null,
            null,
            smokeless.copy(3),
            null,
            null,
            cBig,
            null
         )
      );
      recipes.add(
         new AmmoPressRecipes.AmmoPressRecipe(
            OreDictManager.DictFrame.fromOne(ModItems.ammo_standard, GunFactory.EnumAmmo.BMG50_JHP, 12),
            plastic,
            copper.copy(2),
            null,
            null,
            smokeless.copy(3),
            null,
            null,
            cBig,
            null
         )
      );
      recipes.add(
         new AmmoPressRecipes.AmmoPressRecipe(
            OreDictManager.DictFrame.fromOne(ModItems.ammo_standard, GunFactory.EnumAmmo.BMG50_AP, 12),
            null,
            wSteel.copy(2),
            null,
            null,
            smokeless.copy(6),
            null,
            null,
            sBig,
            null
         )
      );
      recipes.add(
         new AmmoPressRecipes.AmmoPressRecipe(
            OreDictManager.DictFrame.fromOne(ModItems.ammo_standard, GunFactory.EnumAmmo.BMG50_DU, 12),
            null,
            uranium.copy(2),
            null,
            null,
            smokeless.copy(6),
            null,
            null,
            sBig,
            null
         )
      );
      recipes.add(
         new AmmoPressRecipes.AmmoPressRecipe(
            OreDictManager.DictFrame.fromOne(ModItems.ammo_standard, GunFactory.EnumAmmo.BMG50_HE, 12),
            he,
            ferro,
            null,
            null,
            smokeless.copy(6),
            null,
            null,
            sBig,
            null
         )
      );
      recipes.add(
         new AmmoPressRecipes.AmmoPressRecipe(
            OreDictManager.DictFrame.fromOne(ModItems.ammo_standard, GunFactory.EnumAmmo.G12_BP, 6),
            null,
            nugget.copy(6),
            null,
            null,
            smokeful,
            null,
            null,
            bpShell,
            null
         )
      );
      recipes.add(
         new AmmoPressRecipes.AmmoPressRecipe(
            OreDictManager.DictFrame.fromOne(ModItems.ammo_standard, GunFactory.EnumAmmo.G12_BP_MAGNUM, 6),
            null,
            nugget.copy(8),
            null,
            null,
            smokeful,
            null,
            null,
            bpShell,
            null
         )
      );
      recipes.add(
         new AmmoPressRecipes.AmmoPressRecipe(
            OreDictManager.DictFrame.fromOne(ModItems.ammo_standard, GunFactory.EnumAmmo.G12_BP_SLUG, 6),
            null,
            lead,
            null,
            null,
            smokeful,
            null,
            null,
            bpShell,
            null
         )
      );
      recipes.add(
         new AmmoPressRecipes.AmmoPressRecipe(
            OreDictManager.DictFrame.fromOne(ModItems.ammo_standard, GunFactory.EnumAmmo.G12, 6),
            null,
            nugget.copy(6),
            null,
            null,
            smokeless,
            null,
            null,
            pShell,
            null
         )
      );
      recipes.add(
         new AmmoPressRecipes.AmmoPressRecipe(
            OreDictManager.DictFrame.fromOne(ModItems.ammo_standard, GunFactory.EnumAmmo.G12_SLUG, 6),
            null,
            lead,
            null,
            null,
            smokeless,
            null,
            null,
            pShell,
            null
         )
      );
      recipes.add(
         new AmmoPressRecipes.AmmoPressRecipe(
            OreDictManager.DictFrame.fromOne(ModItems.ammo_standard, GunFactory.EnumAmmo.G12_FLECHETTE, 6),
            null,
            flechette.copy(12),
            null,
            null,
            smokeless,
            null,
            null,
            pShell,
            null
         )
      );
      recipes.add(
         new AmmoPressRecipes.AmmoPressRecipe(
            OreDictManager.DictFrame.fromOne(ModItems.ammo_standard, GunFactory.EnumAmmo.G12_MAGNUM, 6),
            null,
            nugget.copy(8),
            null,
            null,
            smokeless,
            null,
            null,
            sShell,
            null
         )
      );
      recipes.add(
         new AmmoPressRecipes.AmmoPressRecipe(
            OreDictManager.DictFrame.fromOne(ModItems.ammo_standard, GunFactory.EnumAmmo.G12_EXPLOSIVE, 6),
            null,
            he,
            null,
            null,
            smokeless,
            null,
            null,
            sShell,
            null
         )
      );
      recipes.add(
         new AmmoPressRecipes.AmmoPressRecipe(
            OreDictManager.DictFrame.fromOne(ModItems.ammo_standard, GunFactory.EnumAmmo.G12_PHOSPHORUS, 6),
            null,
            wp,
            null,
            null,
            smokeless,
            null,
            null,
            sShell,
            null
         )
      );
      recipes.add(
         new AmmoPressRecipes.AmmoPressRecipe(
            OreDictManager.DictFrame.fromOne(ModItems.ammo_standard, GunFactory.EnumAmmo.G10, 4),
            null,
            nugget.copy(8),
            null,
            null,
            smokeless.copy(2),
            null,
            null,
            sShell,
            null
         )
      );
      recipes.add(
         new AmmoPressRecipes.AmmoPressRecipe(
            OreDictManager.DictFrame.fromOne(ModItems.ammo_standard, GunFactory.EnumAmmo.G10_SHRAPNEL, 4),
            plastic,
            nugget.copy(8),
            null,
            null,
            smokeless.copy(2),
            null,
            null,
            sShell,
            null
         )
      );
      recipes.add(
         new AmmoPressRecipes.AmmoPressRecipe(
            OreDictManager.DictFrame.fromOne(ModItems.ammo_standard, GunFactory.EnumAmmo.G10_DU, 4),
            null,
            uranium,
            null,
            null,
            smokeless.copy(2),
            null,
            null,
            sShell,
            null
         )
      );
      recipes.add(
         new AmmoPressRecipes.AmmoPressRecipe(
            OreDictManager.DictFrame.fromOne(ModItems.ammo_standard, GunFactory.EnumAmmo.G10_SLUG, 4),
            null,
            lead,
            null,
            null,
            smokeless.copy(2),
            null,
            null,
            sShell,
            null
         )
      );
      recipes.add(
         new AmmoPressRecipes.AmmoPressRecipe(
            OreDictManager.DictFrame.fromOne(ModItems.ammo_standard, GunFactory.EnumAmmo.G10_EXPLOSIVE, 4),
            he,
            ferro,
            null,
            null,
            smokeless.copy(2),
            null,
            null,
            sShell,
            null
         )
      );
      recipes.add(
         new AmmoPressRecipes.AmmoPressRecipe(
            OreDictManager.DictFrame.fromOne(ModItems.ammo_standard, GunFactory.EnumAmmo.G26_FLARE, 4), null, rp, null, null, smokeless, null, null, cBig, null
         )
      );
      RecipesCommon.ComparableStack dyn = new RecipesCommon.ComparableStack(ModItems.ball_dynamite);
      RecipesCommon.OreDictStack coplate = new RecipesCommon.OreDictStack(OreDictManager.CU.plate());
      RecipesCommon.OreDictStack diesel = new RecipesCommon.OreDictStack(Fluids.DIESEL.getDict(1000));
      recipes.add(
         new AmmoPressRecipes.AmmoPressRecipe(
            OreDictManager.DictFrame.fromOne(ModItems.ammo_standard, GunFactory.EnumAmmo.G40_HE, 4), null, dyn, null, null, smokeless, null, null, cBig, null
         )
      );
      recipes.add(
         new AmmoPressRecipes.AmmoPressRecipe(
            OreDictManager.DictFrame.fromOne(ModItems.ammo_standard, GunFactory.EnumAmmo.G40_HEAT, 4),
            coplate,
            he,
            null,
            null,
            smokeless,
            null,
            null,
            cBig,
            null
         )
      );
      recipes.add(
         new AmmoPressRecipes.AmmoPressRecipe(
            OreDictManager.DictFrame.fromOne(ModItems.ammo_standard, GunFactory.EnumAmmo.G40_DEMO, 4),
            null,
            he.copy(2),
            null,
            null,
            smokeless,
            null,
            null,
            cBig,
            null
         )
      );
      recipes.add(
         new AmmoPressRecipes.AmmoPressRecipe(
            OreDictManager.DictFrame.fromOne(ModItems.ammo_standard, GunFactory.EnumAmmo.G40_INC, 4),
            diesel,
            dyn,
            null,
            null,
            smokeless,
            null,
            null,
            cBig,
            null
         )
      );
      recipes.add(
         new AmmoPressRecipes.AmmoPressRecipe(
            OreDictManager.DictFrame.fromOne(ModItems.ammo_standard, GunFactory.EnumAmmo.G40_PHOSPHORUS, 4),
            wp,
            he,
            null,
            null,
            smokeless,
            null,
            null,
            cBig,
            null
         )
      );
      recipes.add(
         new AmmoPressRecipes.AmmoPressRecipe(
            OreDictManager.DictFrame.fromOne(ModItems.ammo_standard, GunFactory.EnumAmmo.ROCKET_HE, 2),
            null,
            dyn,
            null,
            null,
            cBig,
            null,
            null,
            smokeless.copy(3),
            null
         )
      );
      recipes.add(
         new AmmoPressRecipes.AmmoPressRecipe(
            OreDictManager.DictFrame.fromOne(ModItems.ammo_standard, GunFactory.EnumAmmo.ROCKET_HE, 2), null, dyn, null, null, cBig, null, null, rocket, null
         )
      );
      recipes.add(
         new AmmoPressRecipes.AmmoPressRecipe(
            OreDictManager.DictFrame.fromOne(ModItems.ammo_standard, GunFactory.EnumAmmo.ROCKET_HEAT, 2),
            coplate,
            he,
            null,
            null,
            cBig,
            null,
            null,
            smokeless.copy(3),
            null
         )
      );
      recipes.add(
         new AmmoPressRecipes.AmmoPressRecipe(
            OreDictManager.DictFrame.fromOne(ModItems.ammo_standard, GunFactory.EnumAmmo.ROCKET_HEAT, 2),
            coplate,
            he,
            null,
            null,
            cBig,
            null,
            null,
            rocket,
            null
         )
      );
      recipes.add(
         new AmmoPressRecipes.AmmoPressRecipe(
            OreDictManager.DictFrame.fromOne(ModItems.ammo_standard, GunFactory.EnumAmmo.ROCKET_DEMO, 2),
            null,
            he.copy(2),
            null,
            null,
            cBig,
            null,
            null,
            smokeless.copy(3),
            null
         )
      );
      recipes.add(
         new AmmoPressRecipes.AmmoPressRecipe(
            OreDictManager.DictFrame.fromOne(ModItems.ammo_standard, GunFactory.EnumAmmo.ROCKET_DEMO, 2),
            null,
            he.copy(2),
            null,
            null,
            cBig,
            null,
            null,
            rocket,
            null
         )
      );
      recipes.add(
         new AmmoPressRecipes.AmmoPressRecipe(
            OreDictManager.DictFrame.fromOne(ModItems.ammo_standard, GunFactory.EnumAmmo.ROCKET_INC, 2),
            diesel,
            dyn,
            null,
            null,
            cBig,
            null,
            null,
            smokeless.copy(3),
            null
         )
      );
      recipes.add(
         new AmmoPressRecipes.AmmoPressRecipe(
            OreDictManager.DictFrame.fromOne(ModItems.ammo_standard, GunFactory.EnumAmmo.ROCKET_INC, 2),
            diesel,
            dyn,
            null,
            null,
            cBig,
            null,
            null,
            rocket,
            null
         )
      );
      recipes.add(
         new AmmoPressRecipes.AmmoPressRecipe(
            OreDictManager.DictFrame.fromOne(ModItems.ammo_standard, GunFactory.EnumAmmo.ROCKET_PHOSPHORUS, 2),
            wp,
            he,
            null,
            null,
            cBig,
            null,
            null,
            smokeless.copy(3),
            null
         )
      );
      recipes.add(
         new AmmoPressRecipes.AmmoPressRecipe(
            OreDictManager.DictFrame.fromOne(ModItems.ammo_standard, GunFactory.EnumAmmo.ROCKET_PHOSPHORUS, 2),
            wp,
            he,
            null,
            null,
            cBig,
            null,
            null,
            rocket,
            null
         )
      );
      recipes.add(
         new AmmoPressRecipes.AmmoPressRecipe(
            OreDictManager.DictFrame.fromOne(ModItems.ammo_standard, GunFactory.EnumAmmo.ROCKET_MICRO, 9),
            null,
            dyn,
            null,
            null,
            cBig,
            null,
            null,
            smokeless.copy(2),
            null
         )
      );
      RecipesCommon.OreDictStack sPlate = new RecipesCommon.OreDictStack(OreDictManager.STEEL.plate());
      RecipesCommon.ComparableStack napalm = new RecipesCommon.ComparableStack(ModItems.canister_napalm);
      RecipesCommon.OreDictStack gas = new RecipesCommon.OreDictStack(Fluids.GAS.getDict(1000));
      RecipesCommon.OreDictStack bf = new RecipesCommon.OreDictStack(Fluids.BALEFIRE.getDict(1000));
      recipes.add(
         new AmmoPressRecipes.AmmoPressRecipe(
            OreDictManager.DictFrame.fromOne(ModItems.ammo_standard, GunFactory.EnumAmmo.FLAME_DIESEL, 1),
            null,
            sPlate,
            null,
            null,
            diesel,
            null,
            null,
            sPlate,
            null
         )
      );
      recipes.add(
         new AmmoPressRecipes.AmmoPressRecipe(
            OreDictManager.DictFrame.fromOne(ModItems.ammo_standard, GunFactory.EnumAmmo.FLAME_NAPALM, 1),
            null,
            sPlate,
            null,
            null,
            napalm,
            null,
            null,
            sPlate,
            null
         )
      );
      recipes.add(
         new AmmoPressRecipes.AmmoPressRecipe(
            OreDictManager.DictFrame.fromOne(ModItems.ammo_standard, GunFactory.EnumAmmo.FLAME_GAS, 1), null, sPlate, null, null, gas, null, null, sPlate, null
         )
      );
      recipes.add(
         new AmmoPressRecipes.AmmoPressRecipe(
            OreDictManager.DictFrame.fromOne(ModItems.ammo_standard, GunFactory.EnumAmmo.FLAME_BALEFIRE, 1),
            null,
            sPlate,
            null,
            null,
            bf,
            null,
            null,
            sPlate,
            null
         )
      );
      RecipesCommon.OreDictStack silicon = new RecipesCommon.OreDictStack(OreDictManager.SI.billet());
      recipes.add(
         new AmmoPressRecipes.AmmoPressRecipe(
            OreDictManager.DictFrame.fromOne(ModItems.ammo_standard, GunFactory.EnumAmmo.CAPACITOR, 4),
            null,
            plastic,
            null,
            null,
            silicon.copy(4),
            null,
            null,
            plastic,
            null
         )
      );
      recipes.add(
         new AmmoPressRecipes.AmmoPressRecipe(
            OreDictManager.DictFrame.fromOne(ModItems.ammo_standard, GunFactory.EnumAmmo.CAPACITOR_OVERCHARGE, 4),
            null,
            plastic,
            null,
            null,
            silicon.copy(6),
            null,
            null,
            plastic,
            null
         )
      );
      recipes.add(
         new AmmoPressRecipes.AmmoPressRecipe(
            OreDictManager.DictFrame.fromOne(ModItems.ammo_standard, GunFactory.EnumAmmo.CAPACITOR_IR, 4),
            null,
            plastic,
            null,
            null,
            nb,
            null,
            null,
            plastic,
            null
         )
      );
      RecipesCommon.OreDictStack lPlate = new RecipesCommon.OreDictStack(OreDictManager.PB.plate());
      recipes.add(
         new AmmoPressRecipes.AmmoPressRecipe(
            OreDictManager.DictFrame.fromOne(ModItems.ammo_standard, GunFactory.EnumAmmo.TAU_URANIUM, 16),
            null,
            lPlate,
            null,
            null,
            uranium,
            null,
            null,
            lPlate,
            null
         )
      );
      RecipesCommon.OreDictStack tungsten = new RecipesCommon.OreDictStack(OreDictManager.W.ingot());
      recipes.add(
         new AmmoPressRecipes.AmmoPressRecipe(
            OreDictManager.DictFrame.fromOne(ModItems.ammo_standard, GunFactory.EnumAmmo.COIL_TUNGSTEN, 4),
            null,
            null,
            null,
            null,
            tungsten,
            null,
            null,
            null,
            null
         )
      );
      recipes.add(
         new AmmoPressRecipes.AmmoPressRecipe(
            OreDictManager.DictFrame.fromOne(ModItems.ammo_standard, GunFactory.EnumAmmo.COIL_FERROURANIUM, 4),
            null,
            null,
            null,
            null,
            ferro,
            null,
            null,
            null,
            null
         )
      );
      RecipesCommon.ComparableStack shell = new RecipesCommon.ComparableStack(ModItems.assembly_nuke);
      RecipesCommon.ComparableStack tatb = new RecipesCommon.ComparableStack(ModItems.ball_tatb);
      RecipesCommon.OreDictStack plutonium = new RecipesCommon.OreDictStack(OreDictManager.PU239.nugget());
      recipes.add(
         new AmmoPressRecipes.AmmoPressRecipe(
            OreDictManager.DictFrame.fromOne(ModItems.ammo_standard, GunFactory.EnumAmmo.NUKE_STANDARD, 1),
            null,
            plutonium,
            null,
            null,
            shell,
            null,
            null,
            null,
            null
         )
      );
      recipes.add(
         new AmmoPressRecipes.AmmoPressRecipe(
            OreDictManager.DictFrame.fromOne(ModItems.ammo_standard, GunFactory.EnumAmmo.NUKE_DEMO, 1),
            null,
            plutonium.copy(2),
            null,
            null,
            shell,
            null,
            null,
            null,
            null
         )
      );
      recipes.add(
         new AmmoPressRecipes.AmmoPressRecipe(
            OreDictManager.DictFrame.fromOne(ModItems.ammo_standard, GunFactory.EnumAmmo.NUKE_HIGH, 1),
            null,
            plutonium.copy(4),
            null,
            null,
            shell,
            null,
            null,
            null,
            null
         )
      );
      recipes.add(
         new AmmoPressRecipes.AmmoPressRecipe(
            OreDictManager.DictFrame.fromOne(ModItems.ammo_standard, GunFactory.EnumAmmo.NUKE_TOTS, 1),
            null,
            plutonium.copy(2),
            null,
            null,
            tatb.copy(2),
            null,
            null,
            sPlate.copy(4),
            null
         )
      );
      recipes.add(
         new AmmoPressRecipes.AmmoPressRecipe(
            OreDictManager.DictFrame.fromOne(ModItems.ammo_standard, GunFactory.EnumAmmo.NUKE_HIVE, 1),
            null,
            he.copy(8),
            null,
            null,
            sBig.copy(2),
            null,
            null,
            sPlate.copy(4),
            null
         )
      );
      recipes.add(
         new AmmoPressRecipes.AmmoPressRecipe(
            OreDictManager.DictFrame.fromOne(ModItems.ammo_standard, GunFactory.EnumAmmo.NUKE_BALEFIRE, 1),
            null,
            new RecipesCommon.ComparableStack(ModItems.egg_balefire_shard),
            null,
            null,
            shell,
            null,
            null,
            null,
            null
         )
      );
      recipes.add(
         new AmmoPressRecipes.AmmoPressRecipe(
            OreDictManager.DictFrame.fromOne(ModItems.ammo_standard, GunFactory.EnumAmmo.CT_HOOK, 16),
            null,
            steel,
            null,
            null,
            pipe,
            null,
            null,
            smokeless,
            null
         )
      );
      recipes.add(
         new AmmoPressRecipes.AmmoPressRecipe(
            OreDictManager.DictFrame.fromOne(ModItems.ammo_standard, GunFactory.EnumAmmo.CT_MORTAR, 4),
            null,
            he.copy(4),
            null,
            null,
            pipe,
            null,
            null,
            smokeless,
            null
         )
      );
      recipes.add(
         new AmmoPressRecipes.AmmoPressRecipe(
            new ItemStack(ModItems.ammo_dgk), null, steel.copy(5), null, null, smokeless.copy(5), null, null, gunmetal.copy(5), null
         )
      );
   }

   public static HashMap getRecipes() {
      HashMap<Object, Object> recipes = new HashMap<>();

      for (AmmoPressRecipes.AmmoPressRecipe recipe : AmmoPressRecipes.recipes) {
         List<RecipesCommon.AStack> inputs = new ArrayList<>();

         for (RecipesCommon.AStack stack : recipe.input) {
            if (stack != null) {
               inputs.add(stack);
            }
         }

         recipes.put(inputs.toArray(new RecipesCommon.AStack[0]), recipe.output.copy());
      }

      return recipes;
   }

   @Override
   public String getFileName() {
      return "hbmAmmoPress.json";
   }

   @Override
   public String getComment() {
      return "Input array describes slots from left to right, top to bottom. Make sure the input array is exactly 9 elements long, empty slots are represented by null.";
   }

   @Override
   public Object getRecipeObject() {
      return recipes;
   }

   @Override
   public void deleteRecipes() {
      recipes.clear();
   }

   @Override
   public void readRecipe(JsonElement recipe) {
      JsonObject obj = (JsonObject)recipe;
      ItemStack output = readItemStack(obj.get("output").getAsJsonArray());
      JsonArray inputArray = obj.get("input").getAsJsonArray();
      RecipesCommon.AStack[] input = new RecipesCommon.AStack[9];

      for (int i = 0; i < 9; i++) {
         JsonElement element = inputArray.get(i);
         if (element.isJsonNull()) {
            input[i] = null;
         } else {
            input[i] = readAStack(element.getAsJsonArray());
         }
      }

      recipes.add(new AmmoPressRecipes.AmmoPressRecipe(output, input));
   }

   @Override
   public void writeRecipe(Object recipe, JsonWriter writer) throws IOException {
      AmmoPressRecipes.AmmoPressRecipe rec = (AmmoPressRecipes.AmmoPressRecipe)recipe;
      writer.name("output");
      writeItemStack(rec.output, writer);
      writer.name("input").beginArray();

      for (int i = 0; i < rec.input.length; i++) {
         if (rec.input[i] == null) {
            writer.nullValue();
         } else {
            writeAStack(rec.input[i], writer);
         }
      }

      writer.endArray();
   }

   public static class AmmoPressRecipe {
      public ItemStack output;
      public RecipesCommon.AStack[] input;

      public AmmoPressRecipe(ItemStack output, RecipesCommon.AStack... input) {
         this.output = output;
         this.input = input;
      }
   }
}
