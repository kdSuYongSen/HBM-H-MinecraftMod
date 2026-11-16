package com.hbm.items.food;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.EnumAction;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.world.World;

public class ItemBDCL extends Item {
   public int getMaxItemUseDuration(ItemStack stack) {
      return 40;
   }

   public EnumAction getItemUseAction(ItemStack stack) {
      return EnumAction.drink;
   }

   public ItemStack onItemRightClick(ItemStack stack, World world, EntityPlayer player) {
      player.setItemInUse(stack, this.getMaxItemUseDuration(stack));
      return stack;
   }

   public ItemStack onEaten(ItemStack stack, World world, EntityPlayer player) {
      if (!player.capabilities.isCreativeMode) {
         stack.stackSize--;
      }

      return stack;
   }

   public void onUsingTick(ItemStack stack, EntityPlayer player, int count) {
      if (count % 5 == 0 && count >= 10) {
         player.playSound("hbm:player.gulp", 1.0F, 1.0F);
      }

      if (count == 1) {
         this.onEaten(stack, player.worldObj, player);
         player.clearItemInUse();
         player.itemInUseCount = 10;
         player.playSound("hbm:player.groan", 1.0F, 1.0F);
      } else {
         if (count <= 24 && count % 4 == 0) {
            player.itemInUseCount--;
         }
      }
   }
}
