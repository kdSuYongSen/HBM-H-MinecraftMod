package com.hbm.items.machine;

import api.hbm.energymk2.IBatteryItem;
import com.hbm.items.ItemEnumMulti;
import com.hbm.main.MainRegistry;
import com.hbm.util.BobMathUtil;
import com.hbm.util.EnumUtil;
import com.hbm.util.i18n.I18nUtil;
import java.util.List;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.util.EnumChatFormatting;

public class ItemBatterySC extends ItemEnumMulti implements IBatteryItem {
   public ItemBatterySC() {
      super(ItemBatterySC.EnumBatterySC.class, true, true);
      this.setMaxStackSize(1);
      this.setCreativeTab(MainRegistry.controlTab);
   }

   @Override
   public void chargeBattery(ItemStack stack, long i) {
   }

   @Override
   public void setCharge(ItemStack stack, long i) {
   }

   @Override
   public void dischargeBattery(ItemStack stack, long i) {
   }

   @Override
   public long getChargeRate(ItemStack stack) {
      return 0L;
   }

   @Override
   public long getCharge(ItemStack stack) {
      return this.getMaxCharge(stack);
   }

   @Override
   public long getDischargeRate(ItemStack stack) {
      return this.getMaxCharge(stack);
   }

   @Override
   public long getMaxCharge(ItemStack stack) {
      ItemBatterySC.EnumBatterySC pack = EnumUtil.grabEnumSafely(ItemBatterySC.EnumBatterySC.class, stack.getItemDamage());
      return pack.power;
   }

   public void addInformation(ItemStack stack, EntityPlayer player, List list, boolean bool) {
      ItemBatterySC.EnumBatterySC pack = EnumUtil.grabEnumSafely(ItemBatterySC.EnumBatterySC.class, stack.getItemDamage());
      if (pack.power > 0L) {
         list.add(EnumChatFormatting.YELLOW + "Discharge rate: " + BobMathUtil.getShortNumber(pack.power) + "HE/t");
      }

      for (String line : I18nUtil.resolveKeyArray(this.getUnlocalizedName() + ".desc")) {
         list.add(EnumChatFormatting.RED + line);
      }
   }

   public static enum EnumBatterySC {
      EMPTY(0L),
      WASTE(150L),
      RA226(200L),
      TC99(500L),
      CO60(750L),
      PU238(1000L),
      PO210(1250L),
      AU198(1500L),
      PB209(2000L),
      AM241(2500L);

      public long power;

      private EnumBatterySC(long power) {
         this.power = power;
      }
   }
}
