package com.hbm.handler.nei;

import com.hbm.inventory.OreDictManager;
import com.hbm.items.ModItems;
import com.hbm.items.weapon.grenade.ItemGrenadeExtra;
import com.hbm.items.weapon.grenade.ItemGrenadeFilling;
import com.hbm.items.weapon.grenade.ItemGrenadeFuze;
import com.hbm.items.weapon.grenade.ItemGrenadeShell;
import com.hbm.items.weapon.grenade.ItemGrenadeUniversal;
import com.hbm.util.EnumUtil;
import java.util.ArrayList;
import net.minecraft.init.Blocks;
import net.minecraft.item.ItemStack;

public class GrenadeRecipeHandler extends NEIUniversalHandler {
   public GrenadeRecipeHandler() {
      super("Grenade Crafting", Blocks.crafting_table, new ArrayList());
   }

   @Override
   public String getKey() {
      return "ntmGrenade";
   }

   @Override
   public void loadCraftingRecipes(String outputId, Object... results) {
      if (outputId.equals(this.getKey())) {
         for (ItemGrenadeShell.EnumGrenadeShell shell : ItemGrenadeShell.EnumGrenadeShell.values()) {
            for (ItemGrenadeFilling.EnumGrenadeFilling filling : ItemGrenadeFilling.EnumGrenadeFilling.values()) {
               if (filling.compatibleShells.contains(shell)) {
                  for (ItemGrenadeFuze.EnumGrenadeFuze fuze : ItemGrenadeFuze.EnumGrenadeFuze.values()) {
                     this.addRecipe(shell, filling, fuze, null);

                     for (ItemGrenadeExtra.EnumGrenadeExtra extra : ItemGrenadeExtra.EnumGrenadeExtra.values()) {
                        this.addRecipe(shell, filling, fuze, extra);
                     }
                  }
               }
            }
         }
      } else {
         super.loadCraftingRecipes(outputId, results);
      }
   }

   @Override
   public void loadUsageRecipes(ItemStack ingredient) {
      if (ingredient.getItem() == ModItems.grenade_shell) {
         ItemGrenadeShell.EnumGrenadeShell shell = EnumUtil.grabEnumSafely(ItemGrenadeShell.EnumGrenadeShell.class, ingredient.getItemDamage());

         for (ItemGrenadeFilling.EnumGrenadeFilling filling : ItemGrenadeFilling.EnumGrenadeFilling.values()) {
            if (filling.compatibleShells.contains(shell)) {
               for (ItemGrenadeFuze.EnumGrenadeFuze fuze : ItemGrenadeFuze.EnumGrenadeFuze.values()) {
                  this.addRecipe(shell, filling, fuze, null);

                  for (ItemGrenadeExtra.EnumGrenadeExtra extra : ItemGrenadeExtra.EnumGrenadeExtra.values()) {
                     this.addRecipe(shell, filling, fuze, extra);
                  }
               }
            }
         }
      }

      if (ingredient.getItem() == ModItems.grenade_filling) {
         ItemGrenadeFilling.EnumGrenadeFilling fillingx = EnumUtil.grabEnumSafely(ItemGrenadeFilling.EnumGrenadeFilling.class, ingredient.getItemDamage());

         for (ItemGrenadeShell.EnumGrenadeShell shell : ItemGrenadeShell.EnumGrenadeShell.values()) {
            if (fillingx.compatibleShells.contains(shell)) {
               for (ItemGrenadeFuze.EnumGrenadeFuze fuze : ItemGrenadeFuze.EnumGrenadeFuze.values()) {
                  this.addRecipe(shell, fillingx, fuze, null);

                  for (ItemGrenadeExtra.EnumGrenadeExtra extra : ItemGrenadeExtra.EnumGrenadeExtra.values()) {
                     this.addRecipe(shell, fillingx, fuze, extra);
                  }
               }
            }
         }
      }

      if (ingredient.getItem() == ModItems.grenade_fuze) {
         ItemGrenadeFuze.EnumGrenadeFuze fuze = EnumUtil.grabEnumSafely(ItemGrenadeFuze.EnumGrenadeFuze.class, ingredient.getItemDamage());

         for (ItemGrenadeShell.EnumGrenadeShell shellx : ItemGrenadeShell.EnumGrenadeShell.values()) {
            for (ItemGrenadeFilling.EnumGrenadeFilling fillingx : ItemGrenadeFilling.EnumGrenadeFilling.values()) {
               if (fillingx.compatibleShells.contains(shellx)) {
                  this.addRecipe(shellx, fillingx, fuze, null);

                  for (ItemGrenadeExtra.EnumGrenadeExtra extra : ItemGrenadeExtra.EnumGrenadeExtra.values()) {
                     this.addRecipe(shellx, fillingx, fuze, extra);
                  }
               }
            }
         }
      }

      if (ingredient.getItem() == ModItems.grenade_extra) {
         ItemGrenadeExtra.EnumGrenadeExtra extra = EnumUtil.grabEnumSafely(ItemGrenadeExtra.EnumGrenadeExtra.class, ingredient.getItemDamage());

         for (ItemGrenadeShell.EnumGrenadeShell shellx : ItemGrenadeShell.EnumGrenadeShell.values()) {
            for (ItemGrenadeFilling.EnumGrenadeFilling fillingxx : ItemGrenadeFilling.EnumGrenadeFilling.values()) {
               if (fillingxx.compatibleShells.contains(shellx)) {
                  for (ItemGrenadeFuze.EnumGrenadeFuze fuze : ItemGrenadeFuze.EnumGrenadeFuze.values()) {
                     this.addRecipe(shellx, fillingxx, fuze, extra);
                  }
               }
            }
         }
      }
   }

   @Override
   public void loadCraftingRecipes(ItemStack result) {
      if (result != null && result.getItem() == ModItems.grenade_universal) {
         ItemGrenadeShell.EnumGrenadeShell shell = ItemGrenadeUniversal.getShell(result);
         ItemGrenadeFilling.EnumGrenadeFilling filling = ItemGrenadeUniversal.getFilling(result);
         ItemGrenadeFuze.EnumGrenadeFuze fuze = ItemGrenadeUniversal.getFuze(result);
         ItemGrenadeExtra.EnumGrenadeExtra extra = ItemGrenadeUniversal.getExtra(result);
         this.addRecipe(shell, filling, fuze, extra);
      }
   }

   public void addRecipe(
      ItemGrenadeShell.EnumGrenadeShell shell,
      ItemGrenadeFilling.EnumGrenadeFilling filling,
      ItemGrenadeFuze.EnumGrenadeFuze fuze,
      ItemGrenadeExtra.EnumGrenadeExtra extra
   ) {
      ItemStack[][] ins = new ItemStack[extra != null ? 4 : 3][1];
      ins[0][0] = OreDictManager.DictFrame.fromOne(ModItems.grenade_shell, shell);
      ins[1][0] = OreDictManager.DictFrame.fromOne(ModItems.grenade_filling, filling);
      ins[2][0] = OreDictManager.DictFrame.fromOne(ModItems.grenade_fuze, fuze);
      if (extra != null) {
         ins[3][0] = OreDictManager.DictFrame.fromOne(ModItems.grenade_extra, extra);
      }

      ItemStack[][] outs = new ItemStack[][]{{ItemGrenadeUniversal.make(shell, filling, fuze, extra)}};
      this.arecipes.add(new NEIUniversalHandler.RecipeSet(ins, outs, null));
   }
}
