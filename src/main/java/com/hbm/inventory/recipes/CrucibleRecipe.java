package com.hbm.inventory.recipes;

import com.hbm.inventory.material.Mats;
import com.hbm.inventory.recipes.loader.GenericRecipe;
import com.hbm.util.i18n.I18nUtil;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.item.ItemStack;
import net.minecraft.util.EnumChatFormatting;
import org.lwjgl.input.Keyboard;

public class CrucibleRecipe extends GenericRecipe {
   public Mats.MaterialStack[] input;
   public Mats.MaterialStack[] output;
   public int frequency = 1;

   public CrucibleRecipe(String name) {
      super(name);
   }

   public CrucibleRecipe setup(int frequency, ItemStack icon) {
      this.frequency = frequency;
      this.setIcon(icon);
      return this;
   }

   public CrucibleRecipe inputs(Mats.MaterialStack... input) {
      this.input = input;
      return this;
   }

   public CrucibleRecipe outputs(Mats.MaterialStack... output) {
      this.output = output;
      return this;
   }

   public int getInputAmount() {
      int content = 0;

      for (Mats.MaterialStack stack : this.input) {
         content += stack.amount;
      }

      return content;
   }

   @Override
   public List<String> print() {
      List<String> list = new ArrayList<>();
      this.header(list);
      this.input(list);
      this.output(list);
      return list;
   }

   @Override
   protected void input(List<String> list) {
      list.add(EnumChatFormatting.BOLD + I18nUtil.resolveKey("gui.recipe.input") + ":");

      for (Mats.MaterialStack stack : this.input) {
         list.add(I18nUtil.resolveKey(stack.material.getUnlocalizedName()) + ": " + Mats.formatAmount(stack.amount, Keyboard.isKeyDown(42)));
      }
   }

   @Override
   protected void output(List<String> list) {
      list.add(EnumChatFormatting.BOLD + I18nUtil.resolveKey("gui.recipe.output") + ":");

      for (Mats.MaterialStack stack : this.output) {
         list.add(I18nUtil.resolveKey(stack.material.getUnlocalizedName()) + ": " + Mats.formatAmount(stack.amount, Keyboard.isKeyDown(42)));
      }
   }
}
