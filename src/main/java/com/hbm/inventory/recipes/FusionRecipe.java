package com.hbm.inventory.recipes;

import com.hbm.inventory.recipes.loader.GenericRecipe;
import com.hbm.util.BobMathUtil;
import com.hbm.util.Clock;
import com.hbm.util.i18n.I18nUtil;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.FontRenderer;
import net.minecraft.util.EnumChatFormatting;

public class FusionRecipe extends GenericRecipe {
   public long ignitionTemp;
   public long outputTemp;
   public double neutronFlux;
   public float r = 1.0F;
   public float g = 0.2F;
   public float b = 0.6F;

   public FusionRecipe(String name) {
      super(name);
   }

   public FusionRecipe setInputEnergy(long ignitionTemp) {
      this.ignitionTemp = ignitionTemp;
      return this;
   }

   public FusionRecipe setOutputEnergy(long outputTemp) {
      this.outputTemp = outputTemp;
      return this;
   }

   public FusionRecipe setOutputFlux(double neutronFlux) {
      this.neutronFlux = neutronFlux;
      return this;
   }

   public FusionRecipe setRGB(float r, float g, float b) {
      this.r = r;
      this.g = g;
      this.b = b;
      return this;
   }

   @Override
   public List<String> print() {
      List<String> list = new ArrayList<>();
      list.add(EnumChatFormatting.YELLOW + this.getLocalizedName());
      this.duration(list);
      this.power(list);
      list.add(EnumChatFormatting.LIGHT_PURPLE + I18nUtil.resolveKey("gui.recipe.fusionIn") + ": " + BobMathUtil.getShortNumber(this.ignitionTemp) + "KyU/t");
      list.add(EnumChatFormatting.LIGHT_PURPLE + I18nUtil.resolveKey("gui.recipe.fusionOut") + ": " + BobMathUtil.getShortNumber(this.outputTemp) + "TU/t");
      list.add(EnumChatFormatting.LIGHT_PURPLE + I18nUtil.resolveKey("gui.recipe.fusionFlux") + ": " + (int)(this.neutronFlux * 10.0) / 10.0 + " flux/t");
      this.input(list);
      this.output(list);
      return list;
   }

   @Override
   public void printNEIExtras() {
      int side = 164;
      FontRenderer fontRenderer = Minecraft.getMinecraft().fontRenderer;
      String duration = BobMathUtil.getShortNumber(this.duration) + " ticks";
      fontRenderer.drawString(duration, side - fontRenderer.getStringWidth(duration), 45, 4210752);
      if (Clock.get_ms() % 2000L < 1000L) {
         String consumption = BobMathUtil.getShortNumber(this.power) + "HE/t";
         fontRenderer.drawString(consumption, side - fontRenderer.getStringWidth(consumption), 57, 4210752);
      } else {
         String temp = BobMathUtil.getShortNumber(this.ignitionTemp) + "Ky/t";
         fontRenderer.drawString(temp, side - fontRenderer.getStringWidth(temp), 57, 10485920);
      }
   }
}
