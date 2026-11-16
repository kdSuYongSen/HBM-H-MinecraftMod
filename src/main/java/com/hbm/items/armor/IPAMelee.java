package com.hbm.items.armor;

import com.hbm.items.weapon.sedna.ItemGunBaseNT;
import com.hbm.render.anim.AnimationEnums;
import com.hbm.render.anim.BusAnimation;
import net.minecraft.item.ItemStack;

public interface IPAMelee {
   void setupFirstPerson(ItemStack var1);

   void renderFirstPerson(ItemStack var1);

   BusAnimation playAnim(ItemStack var1, AnimationEnums.GunAnimation var2);

   void orchestra(ItemStack var1, ItemGunBaseNT.LambdaContext var2);

   void clickPrimary(ItemStack var1, ItemGunBaseNT.LambdaContext var2);

   void clickSecondary(ItemStack var1, ItemGunBaseNT.LambdaContext var2);
}
