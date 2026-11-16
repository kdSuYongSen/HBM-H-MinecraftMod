package com.hbm.handler.nei;

import com.hbm.blocks.ModBlocks;
import com.hbm.inventory.OreDictManager;
import com.hbm.inventory.fluid.FluidType;
import com.hbm.inventory.fluid.Fluids;
import com.hbm.items.ItemEnums;
import com.hbm.items.ModItems;
import com.hbm.items.machine.ItemFluidIcon;
import java.util.HashMap;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.item.ItemStack;

public class AshpitHandler extends NEIUniversalHandler {
   public AshpitHandler() {
      super(ModBlocks.machine_ashpit.getLocalizedName(), ModBlocks.machine_ashpit, getRecipes());
   }

   @Override
   public String getKey() {
      return "ntmAshpit";
   }

   public static HashMap getRecipes() {
      HashMap<Object, Object> recipes = new HashMap<>();
      ItemStack[] ovens = new ItemStack[]{new ItemStack(ModBlocks.heater_firebox), new ItemStack(ModBlocks.heater_oven)};
      ItemStack[] chimneys = new ItemStack[]{new ItemStack(ModBlocks.chimney_brick), new ItemStack(ModBlocks.chimney_industrial)};
      ItemStack[] coals = new ItemStack[]{new ItemStack(Items.coal, 1, 0), new ItemStack(ModItems.lignite), new ItemStack(ModItems.coke)};
      ItemStack[] wood = new ItemStack[]{
         new ItemStack(Blocks.log), new ItemStack(Blocks.log2), new ItemStack(Blocks.planks), new ItemStack(Blocks.sapling), new ItemStack(Items.coal, 1, 1)
      };
      ItemStack[] misc = new ItemStack[]{
         new ItemStack(ModItems.solid_fuel), new ItemStack(ModItems.scrap), new ItemStack(ModItems.dust), new ItemStack(ModItems.rocket_fuel)
      };
      FluidType[] smokes = new FluidType[]{Fluids.SMOKE, Fluids.SMOKE_LEADED, Fluids.SMOKE_POISON};
      recipes.put(new ItemStack[][]{ovens, coals}, OreDictManager.DictFrame.fromOne(ModItems.powder_ash, ItemEnums.EnumAshType.COAL));
      recipes.put(new ItemStack[][]{ovens, wood}, OreDictManager.DictFrame.fromOne(ModItems.powder_ash, ItemEnums.EnumAshType.WOOD));
      recipes.put(new ItemStack[][]{ovens, misc}, OreDictManager.DictFrame.fromOne(ModItems.powder_ash, ItemEnums.EnumAshType.MISC));

      for (FluidType smoke : smokes) {
         recipes.put(
            new ItemStack[][]{chimneys, {ItemFluidIcon.make(smoke, 2000)}}, OreDictManager.DictFrame.fromOne(ModItems.powder_ash, ItemEnums.EnumAshType.FLY)
         );
         recipes.put(
            new ItemStack[][]{{new ItemStack(ModBlocks.chimney_industrial)}, {ItemFluidIcon.make(smoke, 8000)}},
            OreDictManager.DictFrame.fromOne(ModItems.powder_ash, ItemEnums.EnumAshType.SOOT)
         );
      }

      return recipes;
   }
}
