package com.hbm.items.armor;

import api.hbm.fluidmk2.IFillableItem;
import com.hbm.inventory.fluid.FluidType;
import com.hbm.util.BobMathUtil;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import java.util.List;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.item.ItemArmor.ArmorMaterial;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.world.World;

public class ArmorFSBFueled extends ArmorFSB implements IFillableItem {
   FluidType fuelType;
   public int maxFuel = 1;
   public int fillRate;
   public int consumption;
   public int drain;

   public ArmorFSBFueled(ArmorMaterial material, int slot, String texture, FluidType fuelType, int maxFuel, int fillRate, int consumption, int drain) {
      super(material, slot, texture);
      this.fuelType = fuelType;
      this.fillRate = fillRate;
      this.consumption = consumption;
      this.drain = drain;
      this.maxFuel = maxFuel;
   }

   @Override
   public int getFill(ItemStack stack) {
      if (stack.stackTagCompound == null) {
         stack.stackTagCompound = new NBTTagCompound();
         this.setFill(stack, this.maxFuel);
         return this.maxFuel;
      } else {
         return stack.stackTagCompound.getInteger("fuel");
      }
   }

   public void setFill(ItemStack stack, int fill) {
      if (stack.stackTagCompound == null) {
         stack.stackTagCompound = new NBTTagCompound();
      }

      stack.stackTagCompound.setInteger("fuel", fill);
   }

   public int getMaxFill(ItemStack stack) {
      return this.maxFuel;
   }

   public int getLoadSpeed(ItemStack stack) {
      return this.fillRate;
   }

   public int getUnloadSpeed(ItemStack stack) {
      return 0;
   }

   public void setDamage(ItemStack stack, int damage) {
      this.setFill(stack, Math.max(this.getFill(stack) - damage * this.consumption, 0));
   }

   @Override
   public boolean isArmorEnabled(ItemStack stack) {
      return this.getFill(stack) > 0;
   }

   @Override
   public void onArmorTick(World world, EntityPlayer player, ItemStack stack) {
      super.onArmorTick(world, player, stack);
      if (this.drain > 0 && ArmorFSB.hasFSBArmor(player) && !player.capabilities.isCreativeMode && world.getTotalWorldTime() % 10L == 0L) {
         this.setFill(stack, Math.max(this.getFill(stack) - this.drain, 0));
      }
   }

   @SideOnly(Side.CLIENT)
   @Override
   public void addInformation(ItemStack stack, EntityPlayer player, List list, boolean ext) {
      list.add(
         this.fuelType.getLocalizedName() + ": " + BobMathUtil.getShortNumber(this.getFill(stack)) + " / " + BobMathUtil.getShortNumber(this.getMaxFill(stack))
      );
      super.addInformation(stack, player, list, ext);
   }

   public boolean showDurabilityBar(ItemStack stack) {
      return this.getFill(stack) < this.getMaxFill(stack);
   }

   public double getDurabilityForDisplay(ItemStack stack) {
      return 1.0 - (double)this.getFill(stack) / this.getMaxFill(stack);
   }

   @Override
   public boolean acceptsFluid(FluidType type, ItemStack stack) {
      return type == this.fuelType;
   }

   @Override
   public int tryFill(FluidType type, int amount, ItemStack stack) {
      if (!this.acceptsFluid(type, stack)) {
         return amount;
      } else {
         int toFill = Math.min(amount, this.fillRate);
         toFill = Math.min(toFill, this.maxFuel - this.getFill(stack));
         this.setFill(stack, this.getFill(stack) + toFill);
         return amount - toFill;
      }
   }

   @Override
   public boolean providesFluid(FluidType type, ItemStack stack) {
      return false;
   }

   @Override
   public int tryEmpty(FluidType type, int amount, ItemStack stack) {
      return 0;
   }

   @Override
   public FluidType getFirstFluidType(ItemStack stack) {
      return null;
   }
}
