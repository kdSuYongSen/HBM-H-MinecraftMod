package com.hbm.interfaces;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraftforge.client.event.RenderGameOverlayEvent.ElementType;
import net.minecraftforge.client.event.RenderGameOverlayEvent.Pre;

public interface IItemHUD {
   void renderHUD(Pre var1, ElementType var2, EntityPlayer var3, ItemStack var4);
}
