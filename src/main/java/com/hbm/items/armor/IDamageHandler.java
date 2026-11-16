package com.hbm.items.armor;

import net.minecraft.item.ItemStack;
import net.minecraftforge.event.entity.living.LivingHurtEvent;

public interface IDamageHandler {
   void handleDamage(LivingHurtEvent var1, ItemStack var2);
}
