package com.hbm.items.machine;

import api.hbm.energymk2.IBatteryItem;
import com.hbm.interfaces.IOrderedEnum;
import com.hbm.items.ItemEnumMulti;
import com.hbm.items.ModItems;
import com.hbm.main.MainRegistry;
import com.hbm.util.BobMathUtil;
import com.hbm.util.EnumUtil;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import java.util.List;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.EnumChatFormatting;
import net.minecraft.util.ResourceLocation;

public class ItemBatteryPack extends ItemEnumMulti implements IBatteryItem {
   public ItemBatteryPack() {
      super(ItemBatteryPack.EnumBatteryPack.class, true, false);
      this.setMaxStackSize(1);
      this.setCreativeTab(MainRegistry.controlTab);
   }

   @Override
   public void chargeBattery(ItemStack stack, long i) {
      if (stack.hasTagCompound()) {
         stack.stackTagCompound.setLong("charge", stack.stackTagCompound.getLong("charge") + i);
      } else {
         stack.stackTagCompound = new NBTTagCompound();
         stack.stackTagCompound.setLong("charge", i);
      }
   }

   @Override
   public void setCharge(ItemStack stack, long i) {
      if (stack.hasTagCompound()) {
         stack.stackTagCompound.setLong("charge", i);
      } else {
         stack.stackTagCompound = new NBTTagCompound();
         stack.stackTagCompound.setLong("charge", i);
      }
   }

   @Override
   public void dischargeBattery(ItemStack stack, long i) {
      if (stack.hasTagCompound()) {
         stack.stackTagCompound.setLong("charge", stack.stackTagCompound.getLong("charge") - i);
      } else {
         stack.stackTagCompound = new NBTTagCompound();
         stack.stackTagCompound.setLong("charge", 0L);
      }
   }

   @Override
   public long getCharge(ItemStack stack) {
      if (stack.hasTagCompound()) {
         return stack.stackTagCompound.getLong("charge");
      } else {
         stack.stackTagCompound = new NBTTagCompound();
         stack.stackTagCompound.setLong("charge", 0L);
         return stack.stackTagCompound.getLong("charge");
      }
   }

   @Override
   public long getMaxCharge(ItemStack stack) {
      ItemBatteryPack.EnumBatteryPack pack = EnumUtil.grabEnumSafely(ItemBatteryPack.EnumBatteryPack.class, stack.getItemDamage());
      return pack.capacity;
   }

   @Override
   public long getChargeRate(ItemStack stack) {
      ItemBatteryPack.EnumBatteryPack pack = EnumUtil.grabEnumSafely(ItemBatteryPack.EnumBatteryPack.class, stack.getItemDamage());
      return pack.chargeRate;
   }

   @Override
   public long getDischargeRate(ItemStack stack) {
      ItemBatteryPack.EnumBatteryPack pack = EnumUtil.grabEnumSafely(ItemBatteryPack.EnumBatteryPack.class, stack.getItemDamage());
      return pack.dischargeRate;
   }

   public boolean showDurabilityBar(ItemStack stack) {
      return this.getDurabilityForDisplay(stack) != 0.0;
   }

   public double getDurabilityForDisplay(ItemStack stack) {
      return 1.0 - (double)this.getCharge(stack) / this.getMaxCharge(stack);
   }

   public void addInformation(ItemStack itemstack, EntityPlayer player, List list, boolean bool) {
      long maxCharge = this.getMaxCharge(itemstack);
      long chargeRate = this.getChargeRate(itemstack);
      long dischargeRate = this.getDischargeRate(itemstack);
      long charge = maxCharge;
      if (itemstack.hasTagCompound()) {
         charge = this.getCharge(itemstack);
      }

      list.add(
         EnumChatFormatting.GREEN
            + "Energy stored: "
            + BobMathUtil.getShortNumber(charge)
            + "/"
            + BobMathUtil.getShortNumber(maxCharge)
            + "HE ("
            + charge * 1000L / maxCharge / 10.0
            + "%)"
      );
      list.add(EnumChatFormatting.YELLOW + "Charge rate: " + BobMathUtil.getShortNumber(chargeRate) + "HE/t");
      list.add(EnumChatFormatting.YELLOW + "Discharge rate: " + BobMathUtil.getShortNumber(dischargeRate) + "HE/t");
      list.add(EnumChatFormatting.GOLD + "Time for full charge: " + maxCharge / chargeRate / 20L / 60.0 + "min");
      list.add(EnumChatFormatting.GOLD + "Charge lasts for: " + maxCharge / dischargeRate / 20L / 60.0 + "min");
   }

   public static ItemStack makeEmptyBattery(ItemStack stack) {
      stack.stackTagCompound = new NBTTagCompound();
      stack.stackTagCompound.setLong("charge", 0L);
      return stack;
   }

   public static ItemStack makeFullBattery(ItemStack stack) {
      stack.stackTagCompound = new NBTTagCompound();
      stack.stackTagCompound.setLong("charge", ((ItemBatteryPack)stack.getItem()).getMaxCharge(stack));
      return stack;
   }

   @SideOnly(Side.CLIENT)
   @Override
   public void getSubItems(Item item, CreativeTabs tab, List list) {
      Enum[] order = this.theEnum.getEnumConstants();
      if (order[0] instanceof IOrderedEnum) {
         order = ((IOrderedEnum)order[0]).getOrder();
      }

      for (int i = 0; i < order.length; i++) {
         list.add(makeEmptyBattery(new ItemStack(item, 1, order[i].ordinal())));
         list.add(makeFullBattery(new ItemStack(item, 1, order[i].ordinal())));
      }
   }

   public static enum EnumBatteryPack {
      BATTERY_REDSTONE("battery_redstone", 100L, false),
      BATTERY_LEAD("battery_lead", 1000L, false),
      BATTERY_LITHIUM("battery_lithium", 10000L, false),
      BATTERY_SODIUM("battery_sodium", 50000L, false),
      BATTERY_SCHRABIDIUM("battery_schrabidium", 250000L, false),
      BATTERY_QUANTUM("battery_quantum", 1000000L, 72000L),
      CAPACITOR_COPPER("capacitor_copper", 1000L, true),
      CAPACITOR_GOLD("capacitor_gold", 10000L, true),
      CAPACITOR_NIOBIUM("capacitor_niobium", 100000L, true),
      CAPACITOR_TANTALUM("capacitor_tantalum", 500000L, true),
      CAPACITOR_BISMUTH("capacitor_bismuth", 2500000L, true),
      CAPACITOR_SPARK("capacitor_spark", 10000000L, true);

      public ResourceLocation texture;
      public long capacity;
      public long chargeRate;
      public long dischargeRate;

      private EnumBatteryPack(String tex, long dischargeRate, boolean capacitor) {
         this(tex, capacitor ? dischargeRate * 20L * 30L : dischargeRate * 20L * 60L * 15L, capacitor ? dischargeRate : dischargeRate * 10L, dischargeRate);
      }

      private EnumBatteryPack(String tex, long dischargeRate, long duration) {
         this(tex, dischargeRate * duration, dischargeRate * 10L, dischargeRate);
      }

      private EnumBatteryPack(String tex, long capacity, long chargeRate, long dischargeRate) {
         this.texture = new ResourceLocation("hbm", "textures/models/machines/" + tex + ".png");
         this.capacity = capacity;
         this.chargeRate = chargeRate;
         this.dischargeRate = dischargeRate;
      }

      public boolean isCapacitor() {
         return this.ordinal() > BATTERY_QUANTUM.ordinal();
      }

      public ItemStack stack() {
         return new ItemStack(ModItems.battery_pack, 1, this.ordinal());
      }
   }
}
