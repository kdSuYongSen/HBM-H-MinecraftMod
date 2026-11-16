package com.hbm.wiaj.cannery;

import com.hbm.blocks.ModBlocks;
import com.hbm.blocks.generic.BlockNTMFlower;
import com.hbm.inventory.OreDictManager;
import com.hbm.inventory.RecipesCommon;
import com.hbm.items.ItemEnums;
import com.hbm.items.ModItems;
import java.util.HashMap;

public class Jars {
   public static HashMap<RecipesCommon.ComparableStack, CanneryBase> canneries = new HashMap<>();

   public static void initJars() {
      canneries.put(new RecipesCommon.ComparableStack(ModBlocks.heater_firebox), new CanneryFirebox());
      canneries.put(new RecipesCommon.ComparableStack(ModBlocks.machine_stirling), new CanneryStirling());
      canneries.put(new RecipesCommon.ComparableStack(ModBlocks.machine_stirling_steel), new CanneryStirling());
      canneries.put(new RecipesCommon.ComparableStack(ModBlocks.machine_gascent), new CanneryCentrifuge());
      canneries.put(new RecipesCommon.ComparableStack(ModBlocks.machine_fel), new CannerySILEX());
      canneries.put(new RecipesCommon.ComparableStack(ModBlocks.machine_silex), new CannerySILEX());
      canneries.put(new RecipesCommon.ComparableStack(ModBlocks.foundry_channel), new CanneryFoundryChannel());
      canneries.put(new RecipesCommon.ComparableStack(ModBlocks.machine_crucible), new CanneryCrucible());
      canneries.put(
         new RecipesCommon.ComparableStack(OreDictManager.DictFrame.fromOne(ModItems.plant_item, ItemEnums.EnumPlantType.MUSTARDWILLOW)), new CanneryWillow()
      );
      canneries.put(
         new RecipesCommon.ComparableStack(OreDictManager.DictFrame.fromOne(ModBlocks.plant_flower, BlockNTMFlower.EnumFlowerType.CD0)), new CanneryWillow()
      );
   }
}
