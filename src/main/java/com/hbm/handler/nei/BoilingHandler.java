package com.hbm.handler.nei;

import com.hbm.blocks.ModBlocks;
import com.hbm.inventory.fluid.FluidType;
import com.hbm.inventory.fluid.Fluids;
import com.hbm.inventory.fluid.trait.FT_Heatable;
import com.hbm.items.machine.ItemFluidIcon;
import java.util.HashMap;
import net.minecraft.item.ItemStack;

public class BoilingHandler extends NEIUniversalHandler {
   public BoilingHandler() {
      super(
         ModBlocks.machine_boiler.getLocalizedName(),
         new ItemStack[]{new ItemStack(ModBlocks.machine_boiler), new ItemStack(ModBlocks.machine_industrial_boiler)},
         generateRecipes()
      );
   }

   @Override
   public String getKey() {
      return "ntmBoiling";
   }

   public static HashMap<Object, Object> generateRecipes() {
      HashMap<Object, Object> recipes = new HashMap<>();

      for (FluidType type : Fluids.getInNiceOrder()) {
         if (type.hasTrait(FT_Heatable.class)) {
            FT_Heatable trait = type.getTrait(FT_Heatable.class);
            if (trait.getEfficiency(FT_Heatable.HeatingType.BOILER) > 0.0) {
               FT_Heatable.HeatingStep step = trait.getFirstStep();
               recipes.put(ItemFluidIcon.make(type, step.amountReq), ItemFluidIcon.make(step.typeProduced, step.amountProduced));
            }
         }
      }

      return recipes;
   }
}
