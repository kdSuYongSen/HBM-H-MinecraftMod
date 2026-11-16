package com.hbm.inventory.fluid.tank;

import api.hbm.fluidmk2.IFillableItem;
import com.hbm.handler.ArmorModHandler;
import com.hbm.inventory.fluid.FluidType;
import net.minecraft.item.ItemArmor;
import net.minecraft.item.ItemStack;

public class FluidLoaderFillableItem extends FluidLoadingHandler {
   @Override
   public boolean fillItem(ItemStack[] slots, int in, int out, FluidTank tank) {
      return this.fill(slots[in], tank);
   }

   public boolean fill(ItemStack stack, FluidTank tank) {
      if (tank.pressure != 0) {
         return false;
      } else if (stack == null) {
         return false;
      } else {
         FluidType type = tank.getTankType();
         if (stack.getItem() instanceof ItemArmor && ArmorModHandler.hasMods(stack)) {
            for (ItemStack mod : ArmorModHandler.pryMods(stack)) {
               if (mod != null && mod.getItem() instanceof IFillableItem) {
                  this.fill(mod, tank);
               }
            }
         }

         if (!(stack.getItem() instanceof IFillableItem)) {
            return false;
         } else {
            IFillableItem fillable = (IFillableItem)stack.getItem();
            if (fillable.acceptsFluid(type, stack)) {
               tank.setFill(fillable.tryFill(type, tank.getFill(), stack));
            }

            return true;
         }
      }
   }

   @Override
   public boolean emptyItem(ItemStack[] slots, int in, int out, FluidTank tank) {
      return this.empty(slots[in], tank);
   }

   public boolean empty(ItemStack stack, FluidTank tank) {
      FluidType type = tank.getTankType();
      if (stack.getItem() instanceof ItemArmor && ArmorModHandler.hasMods(stack)) {
         for (ItemStack mod : ArmorModHandler.pryMods(stack)) {
            if (mod != null && mod.getItem() instanceof IFillableItem) {
               this.empty(mod, tank);
            }
         }
      }

      if (!(stack.getItem() instanceof IFillableItem)) {
         return false;
      } else {
         IFillableItem fillable = (IFillableItem)stack.getItem();
         if (fillable.providesFluid(type, stack)) {
            tank.setFill(tank.getFill() + fillable.tryEmpty(type, tank.getMaxFill() - tank.getFill(), stack));
         }

         return tank.getFill() == tank.getMaxFill();
      }
   }
}
