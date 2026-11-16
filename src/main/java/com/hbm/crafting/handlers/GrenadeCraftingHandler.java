package com.hbm.crafting.handlers;

import com.hbm.items.ModItems;
import com.hbm.items.weapon.grenade.ItemGrenadeExtra;
import com.hbm.items.weapon.grenade.ItemGrenadeFilling;
import com.hbm.items.weapon.grenade.ItemGrenadeFuze;
import com.hbm.items.weapon.grenade.ItemGrenadeShell;
import com.hbm.items.weapon.grenade.ItemGrenadeUniversal;
import com.hbm.util.EnumUtil;
import net.minecraft.inventory.InventoryCrafting;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.crafting.IRecipe;
import net.minecraft.world.World;

public class GrenadeCraftingHandler implements IRecipe {
   public boolean matches(InventoryCrafting inv, World world) {
      if (hasForeignObject(inv)) {
         return false;
      } else {
         ItemGrenadeShell.EnumGrenadeShell shell = getFirst(inv, ModItems.grenade_shell, ItemGrenadeShell.EnumGrenadeShell.class);
         ItemGrenadeFilling.EnumGrenadeFilling filling = getFirst(inv, ModItems.grenade_filling, ItemGrenadeFilling.EnumGrenadeFilling.class);
         if (filling != null && shell != null && !filling.compatibleShells.contains(shell)) {
            return false;
         } else {
            ItemGrenadeFuze.EnumGrenadeFuze fuze = getFirst(inv, ModItems.grenade_fuze, ItemGrenadeFuze.EnumGrenadeFuze.class);
            return shell != null && filling != null && fuze != null;
         }
      }
   }

   public ItemStack getCraftingResult(InventoryCrafting inv) {
      ItemGrenadeShell.EnumGrenadeShell shell = getFirst(inv, ModItems.grenade_shell, ItemGrenadeShell.EnumGrenadeShell.class);
      ItemGrenadeFilling.EnumGrenadeFilling filling = getFirst(inv, ModItems.grenade_filling, ItemGrenadeFilling.EnumGrenadeFilling.class);
      ItemGrenadeFuze.EnumGrenadeFuze fuze = getFirst(inv, ModItems.grenade_fuze, ItemGrenadeFuze.EnumGrenadeFuze.class);
      ItemGrenadeExtra.EnumGrenadeExtra extra = getFirst(inv, ModItems.grenade_extra, ItemGrenadeExtra.EnumGrenadeExtra.class);
      return ItemGrenadeUniversal.make(shell, filling, fuze, extra);
   }

   public int getRecipeSize() {
      return 4;
   }

   public static <T extends Enum> T getFirst(InventoryCrafting inv, Item itemType, Class<? extends T> type) {
      T firstShell = null;

      for (int i = 0; i < 9; i++) {
         ItemStack stack = inv.getStackInRowAndColumn(i % 3, i / 3);
         if (stack != null && stack.getItem() == itemType) {
            if (firstShell != null) {
               return null;
            }

            firstShell = EnumUtil.grabEnumSafely(type, stack.getItemDamage());
         }
      }

      return firstShell;
   }

   public static boolean hasForeignObject(InventoryCrafting inv) {
      int itemCount = 0;

      for (int i = 0; i < 9; i++) {
         ItemStack stack = inv.getStackInRowAndColumn(i % 3, i / 3);
         if (stack != null) {
            if (stack.getItem() != ModItems.grenade_shell
               && stack.getItem() != ModItems.grenade_filling
               && stack.getItem() != ModItems.grenade_fuze
               && stack.getItem() != ModItems.grenade_extra) {
               return true;
            }

            if (++itemCount > 4) {
               return true;
            }
         }
      }

      return false;
   }

   public ItemStack getRecipeOutput() {
      return new ItemStack(ModItems.grenade_universal);
   }
}
