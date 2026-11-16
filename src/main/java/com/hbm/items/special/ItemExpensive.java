package com.hbm.items.special;

import com.hbm.items.ItemEnumMulti;
import com.hbm.items.ItemEnums;
import java.util.List;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.util.EnumChatFormatting;

public class ItemExpensive extends ItemEnumMulti {
   public ItemExpensive() {
      super(ItemEnums.EnumExpensiveType.class, true, true);
   }

   public void addInformation(ItemStack itemstack, EntityPlayer player, List list, boolean bool) {
      list.add(EnumChatFormatting.RED + "Expensive mode item");
   }
}
