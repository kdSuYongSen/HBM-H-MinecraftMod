package com.hbm.inventory.recipes;

import com.hbm.inventory.FluidStack;
import com.hbm.inventory.fluid.FluidType;
import com.hbm.inventory.fluid.Fluids;
import com.hbm.items.ModItems;
import com.hbm.items.machine.ItemFluidIcon;
import com.hbm.util.Tuple;
import java.util.HashMap;
import java.util.Map;
import java.util.Map.Entry;
import net.minecraft.item.ItemStack;

public class RadiolysisRecipes {
   private static Map<FluidType, Tuple.Pair<FluidStack, FluidStack>> radiolysis = new HashMap<>();

   public static Map<Object, Object[]> getRecipesForNEI() {
      Map<Object, Object[]> recipes = new HashMap<>();

      for (Entry entry : radiolysis.entrySet()) {
         Tuple.Pair<FluidStack, FluidStack> pair = (Tuple.Pair<FluidStack, FluidStack>)entry.getValue();
         ItemStack[] outputs = new ItemStack[2];
         if (pair.getKey().type == Fluids.NONE) {
            outputs[0] = new ItemStack(ModItems.nothing);
         } else {
            outputs[0] = ItemFluidIcon.make(pair.getKey().type, pair.getKey().fill);
         }

         if (pair.getValue().type == Fluids.NONE) {
            outputs[1] = new ItemStack(ModItems.nothing);
         } else {
            outputs[1] = ItemFluidIcon.make(pair.getValue().type, pair.getValue().fill);
         }

         recipes.put(ItemFluidIcon.make((FluidType)entry.getKey(), 100), outputs);
      }

      return recipes;
   }

   public static void registerRadiolysis() {
      radiolysis.put(Fluids.WATER, new Tuple.Pair<>(new FluidStack(80, Fluids.PEROXIDE), new FluidStack(20, Fluids.HYDROGEN)));
      Map<FluidType, Tuple.Pair<FluidStack, FluidStack>> cracking = CrackingRecipes.getCrackingRecipes();
      if (cracking.isEmpty()) {
         throw new IllegalStateException(
            "RefineryRecipes.getCrackingRecipes has yielded an empty map while registering the radiolysis recipes! Either the load order is broken or cracking recipes have been removed!"
         );
      } else {
         for (Entry<FluidType, Tuple.Pair<FluidStack, FluidStack>> recipe : cracking.entrySet()) {
            radiolysis.put(recipe.getKey(), recipe.getValue());
         }
      }
   }

   public static Tuple.Pair<FluidStack, FluidStack> getRadiolysis(FluidType input) {
      return radiolysis.get(input);
   }
}
