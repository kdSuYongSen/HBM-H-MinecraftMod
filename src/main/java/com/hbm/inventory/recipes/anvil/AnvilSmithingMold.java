package com.hbm.inventory.recipes.anvil;

import com.hbm.inventory.RecipesCommon;
import com.hbm.inventory.material.MaterialShapes;
import com.hbm.items.ModItems;
import com.hbm.util.ItemStackUtil;
import net.minecraft.item.ItemStack;

public class AnvilSmithingMold extends AnvilSmithingRecipe {
   RecipesCommon.OreDictStack matchesPrefix;
   ItemStack[] matchesStack;

   public AnvilSmithingMold(int meta, RecipesCommon.AStack demo, Object o) {
      super(1, new ItemStack(ModItems.mold, 1, meta), demo, new RecipesCommon.ComparableStack(ModItems.mold_base));
      if (o instanceof RecipesCommon.OreDictStack) {
         this.matchesPrefix = (RecipesCommon.OreDictStack)o;
      }

      if (o instanceof ItemStack[]) {
         this.matchesStack = (ItemStack[])o;
      }
   }

   @Override
   public boolean matches(ItemStack left, ItemStack right) {
      if (!this.doesStackMatch(right, this.right)) {
         return false;
      } else {
         if (this.matchesPrefix != null && left.stackSize == this.matchesPrefix.stacksize) {
            for (String name : ItemStackUtil.getOreDictNames(left)) {
               for (MaterialShapes shape : MaterialShapes.allShapes) {
                  for (String otherPrefix : shape.prefixes) {
                     if (otherPrefix.length() > this.matchesPrefix.name.length() && name.startsWith(otherPrefix)) {
                        return false;
                     }
                  }
               }

               if (name.startsWith(this.matchesPrefix.name)) {
                  return true;
               }
            }
         }

         if (this.matchesStack != null) {
            for (ItemStack stack : this.matchesStack) {
               if (left.getItem() == stack.getItem() && left.getItemDamage() == stack.getItemDamage() && left.stackSize == stack.stackSize) {
                  return true;
               }
            }
         }

         return false;
      }
   }

   @Override
   public int matchesInt(ItemStack left, ItemStack right) {
      return this.matches(left, right) ? 0 : -1;
   }

   @Override
   public int amountConsumed(int index, boolean mirrored) {
      return index;
   }
}
