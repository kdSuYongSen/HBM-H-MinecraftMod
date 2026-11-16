package com.hbm.items.machine;

import com.hbm.items.ItemEnumMulti;
import com.hbm.util.EnumUtil;
import com.hbm.util.function.Function;
import java.util.List;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.util.EnumChatFormatting;

public class ItemPWRFuel extends ItemEnumMulti {
   public ItemPWRFuel() {
      super(ItemPWRFuel.EnumPWRFuel.class, true, true);
   }

   public void addInformation(ItemStack stack, EntityPlayer player, List list, boolean bool) {
      ItemPWRFuel.EnumPWRFuel num = EnumUtil.grabEnumSafely(ItemPWRFuel.EnumPWRFuel.class, stack.getItemDamage());
      String color = EnumChatFormatting.GOLD + "";
      String reset = EnumChatFormatting.RESET + "";
      list.add(color + "Heat per flux: " + reset + num.heatEmission + " TU");
      list.add(color + "Reaction function: " + reset + num.function.getLabelForFuel());
      list.add(color + "Fuel type: " + reset + num.function.getDangerFromFuel());
   }

   public static enum EnumPWRFuel {
      MEU(5.0, new Function.FunctionLogarithmic(600.0).withDiv(2500.0)),
      HEU233(7.5, new Function.FunctionSqrt(25.0)),
      HEU235(7.5, new Function.FunctionSqrt(22.5)),
      MEN(7.5, new Function.FunctionLogarithmic(675.0).withDiv(2500.0)),
      HEN237(7.5, new Function.FunctionSqrt(27.5)),
      MOX(7.5, new Function.FunctionLogarithmic(600.0).withDiv(2500.0)),
      MEP(7.5, new Function.FunctionLogarithmic(675.0).withDiv(2500.0)),
      HEP239(10.0, new Function.FunctionSqrt(22.5)),
      HEP241(10.0, new Function.FunctionSqrt(25.0)),
      MEA(7.5, new Function.FunctionLogarithmic(750.0).withDiv(2500.0)),
      HEA242(10.0, new Function.FunctionSqrt(25.0)),
      HES326(12.5, new Function.FunctionSqrt(27.5)),
      HES327(12.5, new Function.FunctionSqrt(30.0)),
      BFB_AM_MIX(2.5, new Function.FunctionSqrt(15.0), 2.5E8),
      BFB_PU241(2.5, new Function.FunctionSqrt(15.0), 2.5E8);

      public double yield = 1.0E9;
      public double heatEmission;
      public Function function;

      private EnumPWRFuel(double heatEmission, Function function, double yield) {
         this.heatEmission = heatEmission;
         this.function = function;
      }

      private EnumPWRFuel(double heatEmission, Function function) {
         this(heatEmission, function, 1.0E9);
      }
   }
}
