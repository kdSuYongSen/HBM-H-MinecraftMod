package com.hbm.items.armor;

import com.hbm.items.weapon.sedna.ItemGunBaseNT;
import net.minecraft.item.ItemStack;

public interface IPARanged {
   void clickPrimary(ItemStack var1, ItemGunBaseNT.LambdaContext var2);

   void clickSecondary(ItemStack var1, ItemGunBaseNT.LambdaContext var2);
}
