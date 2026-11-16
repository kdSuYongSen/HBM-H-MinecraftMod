package com.hbm.items.tool;

import com.hbm.items.ModItems;
import java.util.List;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.item.ItemSword;
import net.minecraft.item.Item.ToolMaterial;

public class ModSword extends ItemSword {
   public ModSword(ToolMaterial mat) {
      super(mat);
   }

   public void addInformation(ItemStack itemstack, EntityPlayer player, List list, boolean bool) {
      if (this == ModItems.pipe_lead) {
         list.add("I'm going to attempt a manual override on this wall.");
      }

      if (this == ModItems.reer_graar) {
         list.add("Call now!");
         list.add("555-10-3728-ZX7-INFINITE");
      }
   }
}
