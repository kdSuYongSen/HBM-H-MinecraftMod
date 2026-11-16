package com.hbm.items.tool;

import com.hbm.entity.mob.EntityQuackos;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.world.World;

public class ItemPeas extends Item {
   public ItemStack onItemRightClick(ItemStack stack, World world, EntityPlayer player) {
      if (!player.capabilities.isCreativeMode) {
         stack.stackSize--;
      }

      for (EntityQuackos ducc : world.getEntitiesWithinAABB(EntityQuackos.class, player.boundingBox.expand(50.0, 50.0, 50.0))) {
         ducc.despawn();
      }

      return stack;
   }
}
