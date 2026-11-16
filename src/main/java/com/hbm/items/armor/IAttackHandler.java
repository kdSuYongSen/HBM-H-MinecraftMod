package com.hbm.items.armor;

import net.minecraft.item.ItemStack;
import net.minecraftforge.event.entity.living.LivingAttackEvent;

public interface IAttackHandler {
   void handleAttack(LivingAttackEvent var1, ItemStack var2);
}
