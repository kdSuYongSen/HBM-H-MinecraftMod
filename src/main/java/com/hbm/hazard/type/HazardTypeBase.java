package com.hbm.hazard.type;

import com.hbm.hazard.modifier.HazardModifier;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import java.util.List;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.item.EntityItem;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;

public abstract class HazardTypeBase {
   public abstract void onUpdate(EntityLivingBase var1, float var2, ItemStack var3);

   public abstract void updateEntity(EntityItem var1, float var2);

   @SideOnly(Side.CLIENT)
   public abstract void addHazardInformation(EntityPlayer var1, List var2, float var3, ItemStack var4, List<HazardModifier> var5);
}
