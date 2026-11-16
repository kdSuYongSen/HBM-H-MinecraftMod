package com.hbm.items.tool;

import com.hbm.lib.Library;
import com.hbm.main.StructureManager;
import java.util.List;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.MovingObjectPosition;
import net.minecraft.world.World;

public class ItemWandD extends Item {
   public ItemStack onItemRightClick(ItemStack stack, World world, EntityPlayer player) {
      if (world.isRemote) {
         return stack;
      } else {
         MovingObjectPosition pos = Library.rayTrace(player, 500.0, 1.0F, false, true, false);
         if (pos != null) {
            int y = world.getHeightValue(pos.blockX, pos.blockZ);
            StructureManager.crane.build(world, pos.blockX, y, pos.blockZ);
         }

         return stack;
      }
   }

   public void addInformation(ItemStack itemstack, EntityPlayer player, List list, boolean bool) {
      list.add("Used for debugging purposes.");
   }
}
