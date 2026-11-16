package com.hbm.items.food;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemFood;
import net.minecraft.item.ItemStack;
import net.minecraft.potion.Potion;
import net.minecraft.potion.PotionEffect;
import net.minecraft.world.World;

public class ItemSchnitzelVegan extends ItemFood {
   public ItemSchnitzelVegan(int hunger, boolean isDogFood) {
      super(hunger, isDogFood);
   }

   protected void onFoodEaten(ItemStack stack, World world, EntityPlayer player) {
      if (!world.isRemote) {
         player.addPotionEffect(new PotionEffect(Potion.blindness.id, 200, 0));
         player.addPotionEffect(new PotionEffect(Potion.confusion.id, 600, 0));
         player.addPotionEffect(new PotionEffect(Potion.hunger.id, 3600, 4));
         player.addPotionEffect(new PotionEffect(Potion.wither.id, 60, 0));
         player.setFire(100);
         player.motionY = 2.0;
      }
   }
}
