package com.hbm.items.machine;

import api.hbm.energymk2.IBatteryItem;
import com.hbm.util.BobMathUtil;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import java.util.List;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;

public class ItemBattery extends Item implements IBatteryItem {
   protected long maxCharge;
   protected long chargeRate;
   protected long dischargeRate;

   public ItemBattery(long dura, long chargeRate, long dischargeRate) {
      this.maxCharge = dura;
      this.chargeRate = chargeRate;
      this.dischargeRate = dischargeRate;
   }

   public void addInformation(ItemStack itemstack, EntityPlayer player, List list, boolean bool) {
      long charge = this.maxCharge;
      if (itemstack.hasTagCompound()) {
         charge = this.getCharge(itemstack);
      }

      list.add("Energy stored: " + BobMathUtil.getShortNumber(charge) + "/" + BobMathUtil.getShortNumber(this.maxCharge) + "HE");
      list.add("Charge rate: " + BobMathUtil.getShortNumber(this.chargeRate) + "HE/t");
      list.add("Discharge rate: " + BobMathUtil.getShortNumber(this.dischargeRate) + "HE/t");
   }

   @Override
   public void chargeBattery(ItemStack stack, long i) {
      if (stack.getItem() instanceof ItemBattery) {
         if (stack.hasTagCompound()) {
            stack.stackTagCompound.setLong("charge", stack.stackTagCompound.getLong("charge") + i);
         } else {
            stack.stackTagCompound = new NBTTagCompound();
            stack.stackTagCompound.setLong("charge", i);
         }
      }
   }

   @Override
   public void setCharge(ItemStack stack, long i) {
      if (stack.getItem() instanceof ItemBattery) {
         if (stack.hasTagCompound()) {
            stack.stackTagCompound.setLong("charge", i);
         } else {
            stack.stackTagCompound = new NBTTagCompound();
            stack.stackTagCompound.setLong("charge", i);
         }
      }
   }

   @Override
   public void dischargeBattery(ItemStack stack, long i) {
      if (stack.getItem() instanceof ItemBattery) {
         if (stack.hasTagCompound()) {
            stack.stackTagCompound.setLong("charge", stack.stackTagCompound.getLong("charge") - i);
         } else {
            stack.stackTagCompound = new NBTTagCompound();
            stack.stackTagCompound.setLong("charge", this.maxCharge - i);
         }
      }
   }

   @Override
   public long getCharge(ItemStack stack) {
      if (stack.getItem() instanceof ItemBattery) {
         if (stack.hasTagCompound()) {
            return stack.stackTagCompound.getLong("charge");
         } else {
            stack.stackTagCompound = new NBTTagCompound();
            stack.stackTagCompound.setLong("charge", ((ItemBattery)stack.getItem()).maxCharge);
            return stack.stackTagCompound.getLong("charge");
         }
      } else {
         return 0L;
      }
   }

   @Override
   public long getMaxCharge(ItemStack stack) {
      return this.maxCharge;
   }

   @Override
   public long getChargeRate(ItemStack stack) {
      return this.chargeRate;
   }

   @Override
   public long getDischargeRate(ItemStack stack) {
      return this.dischargeRate;
   }

   public static ItemStack getEmptyBattery(Item item) {
      if (item instanceof ItemBattery) {
         ItemStack stack = new ItemStack(item);
         stack.stackTagCompound = new NBTTagCompound();
         stack.stackTagCompound.setLong("charge", 0L);
         return stack.copy();
      } else {
         return null;
      }
   }

   public static ItemStack getFullBattery(Item item) {
      if (item instanceof ItemBattery) {
         ItemStack stack = new ItemStack(item);
         stack.stackTagCompound = new NBTTagCompound();
         stack.stackTagCompound.setLong("charge", ((ItemBattery)item).getMaxCharge(stack));
         return stack.copy();
      } else {
         return new ItemStack(item);
      }
   }

   public boolean showDurabilityBar(ItemStack stack) {
      return true;
   }

   public double getDurabilityForDisplay(ItemStack stack) {
      return 1.0 - (double)this.getCharge(stack) / this.getMaxCharge(stack);
   }

   @SideOnly(Side.CLIENT)
   public void getSubItems(Item item, CreativeTabs tab, List list) {
      if (this.chargeRate > 0L) {
         list.add(getEmptyBattery(item));
      }

      if (this.dischargeRate > 0L) {
         list.add(getFullBattery(item));
      }
   }
}
