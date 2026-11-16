package com.hbm.tileentity;

import com.google.common.annotations.Beta;
import com.hbm.config.VersatileConfig;
import com.hbm.interfaces.Untested;
import java.util.ArrayList;
import java.util.HashMap;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;

public interface IRTGUser {
   int getHeat();

   Class<? extends IRadioisotopeFuel> getDesiredClass();

   default boolean isItemValid(Item itemIn) {
      return itemIn instanceof IRadioisotopeFuel && this.getDesiredClass().isAssignableFrom(itemIn.getClass());
   }

   static short getPower(IRadioisotopeFuel fuel, ItemStack stack) {
      return VersatileConfig.scaleRTGPower() ? IRadioisotopeFuel.getScaledPower(fuel, stack) : fuel.getHeat();
   }

   default int updateRTGs(ItemStack[] inventory, int[] rtgIn) {
      int newHeat = 0;

      for (int slot : rtgIn) {
         if (inventory[slot] != null && this.isItemValid(inventory[slot].getItem())) {
            IRadioisotopeFuel pellet = (IRadioisotopeFuel)inventory[slot].getItem();
            newHeat += getPower(pellet, inventory[slot]);
            inventory[slot] = IRadioisotopeFuel.handleDecay(inventory[slot], pellet);
         }
      }

      return newHeat;
   }

   default int updateRTGs(ItemStack[] inventory) {
      int newHeat = 0;

      for (int slot = 0; slot < inventory.length; slot++) {
         if (inventory[slot] != null && this.isItemValid(inventory[slot].getItem())) {
            IRadioisotopeFuel pellet = (IRadioisotopeFuel)inventory[slot].getItem();
            newHeat += getPower(pellet, inventory[slot]);
            inventory[slot] = IRadioisotopeFuel.handleDecay(inventory[slot], pellet);
         }
      }

      return newHeat;
   }

   @Untested
   @Beta
   default int updateRTGs(ArrayList<ItemStack> rtgList) {
      int newHeat = 0;

      for (ItemStack pellet : rtgList) {
         IRadioisotopeFuel fuel = (IRadioisotopeFuel)pellet.getItem();
         newHeat += getPower(fuel, pellet);
         if (fuel.getDoesDecay()) {
            if (fuel.getLifespan(pellet) <= 0L) {
               rtgList.remove(pellet);
            } else {
               fuel.decay(pellet);
            }
         }
      }

      return newHeat;
   }

   @Untested
   @Beta
   default int updateRTGs(ArrayList<ItemStack> rtgList, ArrayList<ItemStack> deplList) {
      int newHeat = 0;

      for (ItemStack pellet : rtgList) {
         IRadioisotopeFuel fuel = (IRadioisotopeFuel)pellet.getItem();
         newHeat += getPower(fuel, pellet);
         if (fuel.getDoesDecay() && fuel.getLifespan(pellet) <= 0L) {
            rtgList.remove(pellet);
            boolean alreadyExists = false;
            ItemStack decayItem = fuel.getDecayItem();

            for (int i = 0; i < deplList.size(); i++) {
               if (deplList.get(i).getItem() == decayItem.getItem()
                  && deplList.get(i).getItemDamage() == decayItem.getItemDamage()
                  && deplList.get(i).stackSize + decayItem.stackSize <= decayItem.getMaxStackSize()) {
                  alreadyExists = true;
               } else if (deplList.get(i).stackSize + decayItem.stackSize > decayItem.getMaxStackSize()) {
                  continue;
               }

               if (alreadyExists) {
                  break;
               }
            }

            if (alreadyExists) {
               for (int i = 0; i < deplList.size(); i++) {
                  if (deplList.get(i).getItem() == decayItem.getItem()
                     && deplList.get(i).getItemDamage() == decayItem.getItemDamage()
                     && deplList.get(i).stackSize + decayItem.stackSize <= decayItem.getMaxStackSize()) {
                     ItemStack var10000 = deplList.get(i);
                     var10000.stackSize = var10000.stackSize + decayItem.stackSize;
                  }
               }
            } else {
               deplList.add(fuel.getDecayItem());
            }
         }
      }

      return newHeat;
   }

   @Untested
   @Beta
   default int updateRTGs(ItemStack[] inventory, HashMap<Item, IRadioisotopeFuel> fuelMap) {
      int newHeat = 0;

      for (int slot = 0; slot < inventory.length; slot++) {
         if (inventory[slot] != null && IRadioisotopeFuel.getInstance(inventory[slot]) != null && fuelMap.containsKey(inventory[slot].getItem())) {
            IRadioisotopeFuel fuel = IRadioisotopeFuel.getInstance(inventory[slot]);
            newHeat += getPower(fuel, inventory[slot]);
            inventory[slot] = IRadioisotopeFuel.handleDecay(inventory[slot], fuel);
         }
      }

      return newHeat;
   }
}
