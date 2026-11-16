package com.hbm.module.machine;

import api.hbm.energymk2.IEnergyHandlerMK2;
import com.hbm.inventory.fluid.tank.FluidTank;
import com.hbm.inventory.recipes.RockMillRecipes;
import com.hbm.inventory.recipes.loader.GenericRecipe;
import com.hbm.inventory.recipes.loader.GenericRecipes;
import com.hbm.util.BobMathUtil;
import net.minecraft.item.ItemStack;

public class ModuleMachineRockMill extends ModuleMachineBase {
   public ModuleMachineRockMill(int index, IEnergyHandlerMK2 battery, ItemStack[] slots) {
      super(index, battery, slots);
      this.inputSlots = new int[3];
      this.outputSlots = new int[3];
      this.inputTanks = new FluidTank[1];
      this.outputTanks = new FluidTank[1];
   }

   @Override
   public GenericRecipes getRecipeSet() {
      return RockMillRecipes.INSTANCE;
   }

   @Override
   public void setupTanks(GenericRecipe recipe) {
      super.setupTanks(recipe);
      if (recipe != null) {
         for (int i = 0; i < this.inputTanks.length; i++) {
            if (recipe.inputFluid != null && recipe.inputFluid.length > i) {
               this.inputTanks[i].changeTankSize(BobMathUtil.max(this.inputTanks[i].getFill(), recipe.inputFluid[i].fill * 2, 4000));
            }
         }

         for (int ix = 0; ix < this.outputTanks.length; ix++) {
            if (recipe.outputFluid != null && recipe.outputFluid.length > ix) {
               this.outputTanks[ix].changeTankSize(BobMathUtil.max(this.outputTanks[ix].getFill(), recipe.outputFluid[ix].fill * 2, 4000));
            }
         }
      }
   }

   public ModuleMachineRockMill itemInput(int from) {
      for (int i = 0; i < this.inputSlots.length; i++) {
         this.inputSlots[i] = from + i;
      }

      return this;
   }

   public ModuleMachineRockMill itemOutput(int from) {
      for (int i = 0; i < this.outputSlots.length; i++) {
         this.outputSlots[i] = from + i;
      }

      return this;
   }

   public ModuleMachineRockMill fluidInput(FluidTank a) {
      this.inputTanks[0] = a;
      return this;
   }

   public ModuleMachineRockMill fluidOutput(FluidTank a) {
      this.outputTanks[0] = a;
      return this;
   }
}
