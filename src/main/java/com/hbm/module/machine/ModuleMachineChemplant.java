package com.hbm.module.machine;

import api.hbm.energymk2.IEnergyHandlerMK2;
import com.hbm.inventory.fluid.tank.FluidTank;
import com.hbm.inventory.recipes.ChemicalPlantRecipes;
import com.hbm.inventory.recipes.loader.GenericRecipes;
import net.minecraft.item.ItemStack;

public class ModuleMachineChemplant extends ModuleMachineBase {
   public ModuleMachineChemplant(int index, IEnergyHandlerMK2 battery, ItemStack[] slots) {
      super(index, battery, slots);
      this.inputSlots = new int[3];
      this.outputSlots = new int[3];
      this.inputTanks = new FluidTank[3];
      this.outputTanks = new FluidTank[3];
   }

   @Override
   public GenericRecipes getRecipeSet() {
      return ChemicalPlantRecipes.INSTANCE;
   }

   public ModuleMachineChemplant itemInput(int a, int b, int c) {
      this.inputSlots[0] = a;
      this.inputSlots[1] = b;
      this.inputSlots[2] = c;
      return this;
   }

   public ModuleMachineChemplant itemOutput(int a, int b, int c) {
      this.outputSlots[0] = a;
      this.outputSlots[1] = b;
      this.outputSlots[2] = c;
      return this;
   }

   public ModuleMachineChemplant fluidInput(FluidTank a, FluidTank b, FluidTank c) {
      this.inputTanks[0] = a;
      this.inputTanks[1] = b;
      this.inputTanks[2] = c;
      return this;
   }

   public ModuleMachineChemplant fluidOutput(FluidTank a, FluidTank b, FluidTank c) {
      this.outputTanks[0] = a;
      this.outputTanks[1] = b;
      this.outputTanks[2] = c;
      return this;
   }
}
