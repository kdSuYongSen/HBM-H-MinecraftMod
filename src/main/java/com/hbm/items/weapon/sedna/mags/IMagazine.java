package com.hbm.items.weapon.sedna.mags;

import com.hbm.items.ModItems;
import com.hbm.items.armor.ArmorTrenchmaster;
import com.hbm.items.tool.ItemCasingBag;
import com.hbm.items.weapon.sedna.BulletConfig;
import com.hbm.particle.SpentCasing;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.inventory.IInventory;
import net.minecraft.item.ItemStack;

public interface IMagazine<T> {
   T getType(ItemStack var1, IInventory var2);

   void setType(ItemStack var1, T var2);

   int getCapacity(ItemStack var1);

   int getAmount(ItemStack var1, IInventory var2);

   void setAmount(ItemStack var1, int var2);

   void useUpAmmo(ItemStack var1, IInventory var2, int var3);

   boolean canReload(ItemStack var1, IInventory var2);

   void initNewType(ItemStack var1, IInventory var2);

   void reloadAction(ItemStack var1, IInventory var2);

   ItemStack getIconForHUD(ItemStack var1, EntityPlayer var2);

   String reportAmmoStateForHUD(ItemStack var1, EntityPlayer var2);

   SpentCasing getCasing(ItemStack var1, IInventory var2);

   void setAmountBeforeReload(ItemStack var1, int var2);

   int getAmountBeforeReload(ItemStack var1);

   void setAmountAfterReload(ItemStack var1, int var2);

   int getAmountAfterReload(ItemStack var1);

   static void handleAmmoBag(IInventory inventory, BulletConfig config, int shotsFired) {
      if (config.casingItem != null && config.casingAmount > 0 && inventory instanceof InventoryPlayer) {
         InventoryPlayer inv = (InventoryPlayer)inventory;

         for (ItemStack stack : inv.mainInventory) {
            if (stack != null
               && stack.getItem() == ModItems.casing_bag
               && ItemCasingBag.pushCasing(stack, config.casingItem, 1.0F / config.casingAmount * 0.5F * shotsFired)) {
               return;
            }
         }
      }
   }

   static boolean shouldUseUpTrenchie(IInventory inv) {
      if (inv instanceof InventoryPlayer) {
         InventoryPlayer invPlayer = (InventoryPlayer)inv;
         boolean trenchie = ArmorTrenchmaster.isTrenchMaster(invPlayer.player);
         boolean aos = ArmorTrenchmaster.hasAoS(invPlayer.player);
         if (trenchie || aos) {
            return invPlayer.player.getRNG().nextInt(3) < 2;
         }
      }

      return true;
   }
}
