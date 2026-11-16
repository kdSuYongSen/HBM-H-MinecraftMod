package com.hbm.items.weapon.sedna.hud;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraftforge.client.event.RenderGameOverlayEvent.ElementType;
import net.minecraftforge.client.event.RenderGameOverlayEvent.Pre;

public interface IHUDComponent {
   int getComponentHeight(EntityPlayer var1, ItemStack var2);

   void renderHUDComponent(Pre var1, ElementType var2, EntityPlayer var3, ItemStack var4, int var5, int var6);
}
