package com.hbm.module.machine;

import api.hbm.energymk2.IEnergyHandlerMK2;
import com.hbm.inventory.fluid.tank.FluidTank;
import com.hbm.inventory.recipes.loader.GenericRecipe;
import com.hbm.inventory.recipes.loader.GenericRecipes;
import com.hbm.items.machine.ItemBlueprints;
import cpw.mods.fml.common.network.ByteBufUtils;
import io.netty.buffer.ByteBuf;
import java.util.List;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;

public abstract class ModuleMachineBase {
   public int index;
   public IEnergyHandlerMK2 battery;
   public ItemStack[] slots;
   public int[] inputSlots;
   public int[] outputSlots;
   public FluidTank[] inputTanks;
   public FluidTank[] outputTanks;
   protected String recipe = "null";
   public double progress;
   public boolean didProcess = false;
   public boolean markDirty = false;
   public boolean restrictedMode = false;

   public ModuleMachineBase(int index, IEnergyHandlerMK2 battery, ItemStack[] slots) {
      this.index = index;
      this.battery = battery;
      this.slots = slots;
   }

   public void setupTanks(GenericRecipe recipe) {
      if (recipe != null) {
         for (int i = 0; i < this.inputTanks.length; i++) {
            if (recipe.inputFluid != null && recipe.inputFluid.length > i) {
               this.inputTanks[i].conform(recipe.inputFluid[i]);
            } else {
               this.inputTanks[i].resetTank();
            }
         }

         for (int ix = 0; ix < this.outputTanks.length; ix++) {
            if (recipe.outputFluid != null && recipe.outputFluid.length > ix) {
               this.outputTanks[ix].conform(recipe.outputFluid[ix]);
            } else {
               this.outputTanks[ix].resetTank();
            }
         }
      }
   }

   public boolean canProcess(GenericRecipe recipe, double speed, double power) {
      if (recipe == null) {
         return false;
      } else {
         if (recipe.autoSwitchGroup != null && this.inputSlots.length > 0 && this.slots[this.inputSlots[0]] != null) {
            ItemStack itemToSwitchBy = this.slots[this.inputSlots[0]];
            List<GenericRecipe> recipes = (List<GenericRecipe>) this.getRecipeSet().autoSwitchGroups.get(recipe.autoSwitchGroup);
            if (recipes != null) {
               for (GenericRecipe nextRec : recipes) {
                  if (!nextRec.getInternalName().equals(this.recipe) && nextRec.inputItem != null && nextRec.inputItem[0].matchesRecipe(itemToSwitchBy, true)) {
                     this.recipe = nextRec.getInternalName();
                     return false;
                  }
               }
            }
         }

         if (power != 1.0 && this.battery.getPower() < recipe.power * power) {
            return false;
         } else if (power == 1.0 && this.battery.getPower() < recipe.power) {
            return false;
         } else {
            return !this.hasInput(recipe) ? false : this.canFitOutput(recipe);
         }
      }
   }

   protected boolean hasInput(GenericRecipe recipe) {
      if (recipe.inputItem != null) {
         for (int i = 0; i < Math.min(recipe.inputItem.length, this.inputSlots.length); i++) {
            if (!recipe.inputItem[i].matchesRecipe(this.slots[this.inputSlots[i]], false)) {
               return false;
            }
         }
      }

      if (recipe.inputFluid != null) {
         for (int ix = 0; ix < Math.min(recipe.inputFluid.length, this.inputTanks.length); ix++) {
            if (this.inputTanks[ix].getFill() < recipe.inputFluid[ix].fill) {
               return false;
            }
         }
      }

      return true;
   }

   protected boolean canFitOutput(GenericRecipe recipe) {
      if (recipe.outputItem != null) {
         for (int i = 0; i < Math.min(recipe.outputItem.length, this.outputSlots.length); i++) {
            ItemStack stack = this.slots[this.outputSlots[i]];
            if (stack != null) {
               GenericRecipes.IOutput output = recipe.outputItem[i];
               if (output.possibleMultiOutput()) {
                  return false;
               }

               ItemStack single = output.getSingle();
               if (single == null) {
                  return false;
               }

               if (stack.getItem() != single.getItem()) {
                  return false;
               }

               if (stack.getItemDamage() != single.getItemDamage()) {
                  return false;
               }

               if (stack.stackSize + single.stackSize > stack.getMaxStackSize()) {
                  return false;
               }
            }
         }
      }

      if (recipe.outputFluid != null) {
         for (int ix = 0; ix < Math.min(recipe.outputFluid.length, this.outputTanks.length); ix++) {
            if (recipe.outputFluid[ix].fill + this.outputTanks[ix].getFill() > this.outputTanks[ix].getMaxFill()) {
               return false;
            }
         }
      }

      return true;
   }

   public void process(GenericRecipe recipe, double speed, double power) {
      if (this.restrictedMode) {
         speed *= 0.25;
      }

      this.battery.setPower(this.battery.getPower() - (power == 1.0 ? recipe.power : (long)(recipe.power * power)));
      double step = Math.min(speed / recipe.duration, 1.0);
      this.progress += step;
      if (this.progress >= 1.0) {
         this.consumeInput(recipe);
         this.produceItem(recipe);
         if (this.canProcess(recipe, speed, power)) {
            this.progress--;
         } else {
            this.progress = 0.0;
         }
      }
   }

   protected void consumeInput(GenericRecipe recipe) {
      if (recipe.inputItem != null) {
         for (int i = 0; i < Math.min(recipe.inputItem.length, this.inputSlots.length); i++) {
            this.slots[this.inputSlots[i]].stackSize = this.slots[this.inputSlots[i]].stackSize - recipe.inputItem[i].stacksize;
            if (this.slots[this.inputSlots[i]].stackSize <= 0) {
               this.slots[this.inputSlots[i]] = null;
            }
         }
      }

      if (recipe.inputFluid != null) {
         for (int ix = 0; ix < Math.min(recipe.inputFluid.length, this.inputTanks.length); ix++) {
            this.inputTanks[ix].setFill(this.inputTanks[ix].getFill() - recipe.inputFluid[ix].fill);
         }
      }
   }

   protected void produceItem(GenericRecipe recipe) {
      if (recipe.outputItem != null) {
         for (int i = 0; i < Math.min(recipe.outputItem.length, this.outputSlots.length); i++) {
            ItemStack collapse = recipe.outputItem[i].collapse();
            if (this.slots[this.outputSlots[i]] == null) {
               this.slots[this.outputSlots[i]] = collapse;
            } else if (collapse != null) {
               this.slots[this.outputSlots[i]].stackSize = this.slots[this.outputSlots[i]].stackSize + collapse.stackSize;
            }
         }
      }

      if (recipe.outputFluid != null) {
         for (int ix = 0; ix < Math.min(recipe.outputFluid.length, this.outputTanks.length); ix++) {
            this.outputTanks[ix].setFill(this.outputTanks[ix].getFill() + recipe.outputFluid[ix].fill);
         }
      }

      this.markDirty = true;
   }

   public String getRecipeName() {
      return this.recipe;
   }

   public GenericRecipe getRecipe() {
      return (GenericRecipe)this.getRecipeSet().recipeNameMap.get(this.recipe);
   }

   public void setRecipe(String name, boolean ror) {
      this.recipe = name;
      this.restrictedMode = ror;
   }

   public abstract GenericRecipes getRecipeSet();

   public void update(double speed, double power, boolean extraCondition, ItemStack blueprint) {
      GenericRecipe recipe = this.getRecipe();
      if (recipe != null && recipe.isPooled() && !recipe.isPartOfPool(ItemBlueprints.grabPool(blueprint))) {
         this.didProcess = false;
         this.progress = 0.0;
         this.recipe = "null";
      } else {
         this.setupTanks(recipe);
         this.didProcess = false;
         this.markDirty = false;
         if (extraCondition && this.canProcess(recipe, speed, power)) {
            this.process(recipe, speed, power);
            this.didProcess = true;
         } else {
            this.progress = 0.0;
         }
      }
   }

   public boolean isItemValid(int slot, ItemStack stack) {
      GenericRecipe recipe = this.getRecipe();
      if (recipe == null) {
         return false;
      } else if (recipe.inputItem == null) {
         return false;
      } else {
         for (int i = 0; i < Math.min(this.inputSlots.length, recipe.inputItem.length); i++) {
            if (this.inputSlots[i] == slot && recipe.inputItem[i].matchesRecipe(stack, true)) {
               return true;
            }
         }

         if (recipe.autoSwitchGroup != null) {
            List<GenericRecipe> recipes = (List<GenericRecipe>) this.getRecipeSet().autoSwitchGroups.get(recipe.autoSwitchGroup);
            if (recipes != null) {
               for (GenericRecipe newRec : recipes) {
                  if (newRec.inputItem != null && this.inputSlots.length > 0 && this.inputSlots[0] == slot && newRec.inputItem[0].matchesRecipe(stack, true)) {
                     return true;
                  }
               }
            }
         }

         return false;
      }
   }

   public boolean isSlotClogged(int slot) {
      boolean isSlotValid = false;

      for (int i : this.inputSlots) {
         if (i == slot) {
            isSlotValid = true;
         }
      }

      if (!isSlotValid) {
         return false;
      } else {
         ItemStack stack = this.slots[slot];
         return stack == null ? false : !this.isItemValid(slot, stack);
      }
   }

   public void serialize(ByteBuf buf) {
      buf.writeDouble(this.progress);
      buf.writeBoolean(this.restrictedMode);
      ByteBufUtils.writeUTF8String(buf, this.recipe);
   }

   public void deserialize(ByteBuf buf) {
      this.progress = buf.readDouble();
      this.restrictedMode = buf.readBoolean();
      this.recipe = ByteBufUtils.readUTF8String(buf);
   }

   public void readFromNBT(NBTTagCompound nbt) {
      this.progress = nbt.getDouble("progress" + this.index);
      this.recipe = nbt.getString("recipe" + this.index);
      this.restrictedMode = nbt.getBoolean("restrictedMode");
   }

   public void writeToNBT(NBTTagCompound nbt) {
      nbt.setDouble("progress" + this.index, this.progress);
      nbt.setString("recipe" + this.index, this.recipe);
      nbt.setBoolean("restrictedMode", this.restrictedMode);
   }
}
