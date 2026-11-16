package com.hbm.wiaj.cannery;

import com.hbm.wiaj.JarScript;
import net.minecraft.item.ItemStack;

public abstract class CanneryBase {
   public static final int[] colorCopper = new int[]{-144760, -2786225, -5553629, -15065310};
   public static final int[] colorGold = new int[]{-544, -338358, -2320877, -15065310};
   public static final int[] colorBlue = new int[]{-5907969, -12997377, -15045465, -15065310};
   public static final int[] colorGrey = new int[]{-3026479, -7237231, -10658467, -13619658};

   public abstract ItemStack getIcon();

   public abstract String getName();

   public abstract JarScript createScript();

   public CanneryBase[] seeAlso() {
      return new CanneryBase[0];
   }
}
