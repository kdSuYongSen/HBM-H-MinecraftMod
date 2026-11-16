package com.hbm.items.machine;

import com.hbm.items.ItemEnumMulti;
import com.hbm.util.EnumUtil;
import java.util.List;
import java.util.Locale;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.util.EnumChatFormatting;

public class ItemPACoil extends ItemEnumMulti {
   public ItemPACoil() {
      super(ItemPACoil.EnumCoilType.class, true, true);
      this.setMaxStackSize(1);
   }

   public void addInformation(ItemStack stack, EntityPlayer player, List list, boolean bool) {
      ItemPACoil.EnumCoilType type = EnumUtil.grabEnumSafely(this.theEnum, stack.getItemDamage());
      list.add(
         EnumChatFormatting.BLUE
            + "Quadrupole operational range: "
            + EnumChatFormatting.RESET
            + String.format(Locale.US, "%,d", type.quadMin)
            + " - "
            + String.format(Locale.US, "%,d", type.quadMax)
      );
      list.add(
         EnumChatFormatting.BLUE
            + "Dipole operational range: "
            + EnumChatFormatting.RESET
            + String.format(Locale.US, "%,d", type.diMin)
            + " - "
            + String.format(Locale.US, "%,d", type.diMax)
      );
      list.add(EnumChatFormatting.BLUE + "Dipole minimum side length: " + EnumChatFormatting.RESET + type.diDistMin);
      list.add(EnumChatFormatting.RED + "Minimums not met result in a power draw penalty!");
      list.add(EnumChatFormatting.RED + "Maximums exceeded result in the particle crashing!");
      list.add(EnumChatFormatting.RED + "Particles will crash in dipoles if both penalties take effect!");
   }

   public static enum EnumCoilType {
      GOLD(0, 2200, 0, 2200, 15),
      NIOBIUM(1500, 8400, 1500, 8400, 21),
      BSCCO(7500, 15000, 7500, 15000, 27),
      CHLOROPHYTE(14500, 75000, 14500, 75000, 51);

      public int quadMin;
      public int quadMax;
      public int diMin;
      public int diMax;
      public int diDistMin;

      private EnumCoilType(int quadMin, int quadMax, int diMin, int diMax, int diDistMin) {
         this.quadMin = quadMin;
         this.quadMax = quadMax;
         this.diMin = diMin;
         this.diMax = diMax;
         this.diDistMin = diDistMin;
      }
   }
}
