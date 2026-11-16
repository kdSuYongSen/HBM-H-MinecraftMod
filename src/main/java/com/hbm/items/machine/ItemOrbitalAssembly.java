package com.hbm.items.machine;

import com.hbm.items.ISatChip;
import com.hbm.items.ItemEnumMulti;
import com.hbm.util.i18n.I18nUtil;
import java.util.List;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.util.EnumChatFormatting;

public class ItemOrbitalAssembly extends ItemEnumMulti implements ISatChip {
   public ItemOrbitalAssembly() {
      super(ItemOrbitalAssembly.EnumOrbitalAssembly.class, true, false);
   }

   public void addInformation(ItemStack stack, EntityPlayer player, List list, boolean bool) {
      list.add(EnumChatFormatting.AQUA + I18nUtil.resolveKey("satchip.frequency") + ": " + this.getFreq(stack));
   }

   public static enum EnumOrbitalAssembly {
      CRYSTAL_CIRCUIT;
   }
}
