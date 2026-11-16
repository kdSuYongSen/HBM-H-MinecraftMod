package com.hbm.items.armor;

import api.hbm.energymk2.IBatteryItem;
import com.hbm.handler.ArmorModHandler;
import com.hbm.util.BobMathUtil;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import java.util.List;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.item.ItemArmor.ArmorMaterial;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.world.World;

public class ArmorFSBPowered extends ArmorFSB implements IBatteryItem {
   public long maxPower = 1L;
   public long chargeRate;
   public long consumption;
   public long drain;

   public ArmorFSBPowered(ArmorMaterial material, int slot, String texture, long maxPower, long chargeRate, long consumption, long drain) {
      super(material, slot, texture);
      this.maxPower = maxPower;
      this.chargeRate = chargeRate;
      this.consumption = consumption;
      this.drain = drain;
   }

   @SideOnly(Side.CLIENT)
   @Override
   public void addInformation(ItemStack stack, EntityPlayer player, List list, boolean ext) {
      list.add("Charge: " + BobMathUtil.getShortNumber(this.getCharge(stack)) + " / " + BobMathUtil.getShortNumber(this.getMaxCharge(stack)));
      super.addInformation(stack, player, list, ext);
   }

   @Override
   public boolean isArmorEnabled(ItemStack stack) {
      return this.getCharge(stack) > 0L;
   }

   @Override
   public void chargeBattery(ItemStack stack, long i) {
      if (stack.getItem() instanceof ArmorFSBPowered) {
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
      if (stack.getItem() instanceof ArmorFSBPowered) {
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
      if (stack.getItem() instanceof ArmorFSBPowered) {
         if (stack.hasTagCompound()) {
            stack.stackTagCompound.setLong("charge", stack.stackTagCompound.getLong("charge") - i);
         } else {
            stack.stackTagCompound = new NBTTagCompound();
            stack.stackTagCompound.setLong("charge", this.getMaxCharge(stack) - i);
         }

         if (stack.stackTagCompound.getLong("charge") < 0L) {
            stack.stackTagCompound.setLong("charge", 0L);
         }
      }
   }

   @Override
   public long getCharge(ItemStack stack) {
      if (stack.getItem() instanceof ArmorFSBPowered) {
         if (stack.hasTagCompound()) {
            return Math.min(stack.stackTagCompound.getLong("charge"), this.getMaxCharge(stack));
         } else {
            stack.stackTagCompound = new NBTTagCompound();
            stack.stackTagCompound.setLong("charge", this.getMaxCharge(stack));
            return stack.stackTagCompound.getLong("charge");
         }
      } else {
         return 0L;
      }
   }

   public boolean showDurabilityBar(ItemStack stack) {
      return this.getCharge(stack) < this.getMaxCharge(stack);
   }

   public double getDurabilityForDisplay(ItemStack stack) {
      return 1.0 - (double)this.getCharge(stack) / this.getMaxCharge(stack);
   }

   @Override
   public long getMaxCharge(ItemStack stack) {
      if (ArmorModHandler.hasMods(stack)) {
         ItemStack mod = ArmorModHandler.pryMod(stack, 8);
         if (mod != null && mod.getItem() instanceof ItemModBattery) {
            return (long)(this.maxPower * ((ItemModBattery)mod.getItem()).mod);
         }
      }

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

   @Override
   public void onArmorTick(World world, EntityPlayer player, ItemStack itemStack) {
      super.onArmorTick(world, player, itemStack);
      if (this.drain > 0L && ArmorFSB.hasFSBArmor(player) && !player.capabilities.isCreativeMode) {
         this.dischargeBattery(itemStack, this.drain);
      }
   }
}
