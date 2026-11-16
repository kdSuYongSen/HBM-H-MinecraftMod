package com.hbm.items.food;

import com.hbm.items.ModItems;
import java.util.List;
import java.util.Random;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.EnumAction;
import net.minecraft.item.ItemFood;
import net.minecraft.item.ItemStack;
import net.minecraft.potion.Potion;
import net.minecraft.potion.PotionEffect;
import net.minecraft.world.World;

public class ItemMuchoMango extends ItemFood {
   Random rand = new Random();

   public ItemMuchoMango(int hunger) {
      super(hunger, true);
      this.setAlwaysEdible();
   }

   protected void onFoodEaten(ItemStack stack, World world, EntityPlayer player) {
      if (!world.isRemote) {
         player.addPotionEffect(new PotionEffect(Potion.moveSpeed.id, 200));
      }
   }

   public void addInformation(ItemStack itemstack, EntityPlayer player, List list, boolean bool) {
      if (this == ModItems.mucho_mango) {
         list.add("The Comically Large Can");
      }
   }

   public int getMaxItemUseDuration(ItemStack p_77626_1_) {
      return 200;
   }

   public EnumAction getItemUseAction(ItemStack p_77661_1_) {
      return EnumAction.drink;
   }

   public ItemStack onItemRightClick(ItemStack stack, World world, EntityPlayer player) {
      player.setItemInUse(stack, this.getMaxItemUseDuration(stack));
      return stack;
   }
}
