package com.hbm.items.tool;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.item.ItemSword;
import net.minecraft.item.Item.ToolMaterial;
import net.minecraft.world.World;

public class BigSword extends ItemSword {
   public World worldObj;
   public double posX;
   public double posY;
   public double posZ;

   public BigSword(ToolMaterial p_i45356_1_) {
      super(p_i45356_1_);
   }

   @SideOnly(Side.CLIENT)
   public boolean isFull3D() {
      return true;
   }

   public ItemStack onItemRightClick(ItemStack itemStack, World world, EntityPlayer Entityplayer) {
      return itemStack;
   }
}
