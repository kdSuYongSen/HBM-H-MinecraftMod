package com.hbm.items.tool;

import api.hbm.energymk2.IBatteryItem;
import com.hbm.util.BobMathUtil;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import java.util.List;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Item.ToolMaterial;
import net.minecraft.nbt.NBTTagCompound;

public class ItemToolAbilityPower extends ItemToolAbility implements IBatteryItem {
   public long maxPower = 1L;
   public long chargeRate;
   public long consumption;

   public ItemToolAbilityPower(
      float damage, double movement, ToolMaterial material, ItemToolAbility.EnumToolType type, long maxPower, long chargeRate, long consumption
   ) {
      super(damage, movement, material, type);
      this.maxPower = maxPower;
      this.chargeRate = chargeRate;
      this.consumption = consumption;
      this.setMaxDamage(1);
   }

   @Override
   public void chargeBattery(ItemStack stack, long i) {
      if (stack.getItem() instanceof ItemToolAbilityPower) {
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
      if (stack.getItem() instanceof ItemToolAbilityPower) {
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
      if (stack.getItem() instanceof ItemToolAbilityPower) {
         if (stack.hasTagCompound()) {
            stack.stackTagCompound.setLong("charge", stack.stackTagCompound.getLong("charge") - i);
         } else {
            stack.stackTagCompound = new NBTTagCompound();
            stack.stackTagCompound.setLong("charge", this.maxPower - i);
         }

         if (stack.stackTagCompound.getLong("charge") < 0L) {
            stack.stackTagCompound.setLong("charge", 0L);
         }
      }
   }

   @Override
   public long getCharge(ItemStack stack) {
      if (stack.getItem() instanceof ItemToolAbilityPower) {
         if (stack.hasTagCompound()) {
            return stack.stackTagCompound.getLong("charge");
         } else {
            stack.stackTagCompound = new NBTTagCompound();
            stack.stackTagCompound.setLong("charge", ((ItemToolAbilityPower)stack.getItem()).maxPower);
            return stack.stackTagCompound.getLong("charge");
         }
      } else {
         return 0L;
      }
   }

   @SideOnly(Side.CLIENT)
   @Override
   public void addInformation(ItemStack stack, EntityPlayer player, List list, boolean ext) {
      list.add("Charge: " + BobMathUtil.getShortNumber(this.getCharge(stack)) + " / " + BobMathUtil.getShortNumber(this.maxPower));
      super.addInformation(stack, player, list, ext);
   }

   public boolean showDurabilityBar(ItemStack stack) {
      return this.getCharge(stack) < this.maxPower;
   }

   public double getDurabilityForDisplay(ItemStack stack) {
      return 1.0 - (double)this.getCharge(stack) / this.maxPower;
   }

   @Override
   public boolean canOperate(ItemStack stack) {
      return this.getCharge(stack) >= this.consumption;
   }

   @Override
   public long getMaxCharge(ItemStack stack) {
      return this.maxPower;
   }

   @Override
   public long getChargeRate(ItemStack stack) {
      return this.chargeRate;
   }

   @Override
   public long getDischargeRate(ItemStack stack) {
      return 0L;
   }

   public void setDamage(ItemStack stack, int damage) {
      this.dischargeBattery(stack, damage * this.consumption);
   }

   public boolean isDamageable() {
      return true;
   }
}
