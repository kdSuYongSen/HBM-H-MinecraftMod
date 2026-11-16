package com.hbm.items.armor;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;

public interface IArmorDisableModel {
   boolean disablesPart(EntityPlayer var1, ItemStack var2, IArmorDisableModel.EnumPlayerPart var3);

   public static enum EnumPlayerPart {
      HEAD,
      HAT,
      BODY,
      LEFT_ARM,
      RIGHT_ARM,
      LEFT_LEG,
      RIGHT_LEG;
   }
}
