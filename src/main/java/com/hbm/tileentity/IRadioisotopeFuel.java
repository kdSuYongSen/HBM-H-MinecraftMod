package com.hbm.tileentity;

import com.hbm.config.VersatileConfig;
import com.hbm.interfaces.HalfLifeType;
import com.hbm.util.BobMathUtil;
import com.hbm.util.i18n.I18nUtil;
import java.util.List;
import java.util.Locale;
import javax.annotation.CheckForNull;
import javax.annotation.Nonnull;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;

public interface IRadioisotopeFuel {
   String lifeKey = "PELLET_DEPLETION";

   long getMaxLifespan();

   @CheckForNull
   ItemStack getDecayItem();

   IRadioisotopeFuel setDecays(@Nonnull ItemStack var1, long var2);

   boolean getDoesDecay();

   short getHeat();

   static short getScaledPower(IRadioisotopeFuel fuel, ItemStack stack) {
      return (short)Math.ceil(fuel.getHeat() * fuel.getLifespan(stack) * fuel.getMaxLifespan());
   }

   @CheckForNull
   static IRadioisotopeFuel getInstance(Item item) {
      return item instanceof IRadioisotopeFuel ? (IRadioisotopeFuel)item : null;
   }

   @CheckForNull
   static IRadioisotopeFuel getInstance(ItemStack stack) {
      return stack == null ? null : getInstance(stack.getItem());
   }

   default void decay(ItemStack stack) {
      if (stack != null && stack.getItem() instanceof IRadioisotopeFuel) {
         if (!((IRadioisotopeFuel)stack.getItem()).getDoesDecay()) {
            return;
         }

         if (stack.hasTagCompound()) {
            stack.stackTagCompound.setLong("PELLET_DEPLETION", this.getLifespan(stack) - 1L);
         } else {
            stack.stackTagCompound = new NBTTagCompound();
            stack.stackTagCompound.setLong("PELLET_DEPLETION", this.getMaxLifespan());
         }
      }
   }

   default long getLifespan(ItemStack stack) {
      if (stack == null || !(stack.getItem() instanceof IRadioisotopeFuel)) {
         return 0L;
      } else if (stack.hasTagCompound()) {
         return stack.stackTagCompound.getLong("PELLET_DEPLETION");
      } else {
         stack.stackTagCompound = new NBTTagCompound();
         stack.stackTagCompound.setLong("PELLET_DEPLETION", this.getMaxLifespan());
         return this.getMaxLifespan();
      }
   }

   static ItemStack handleDecay(ItemStack stack, IRadioisotopeFuel instance) {
      if (instance.getDoesDecay() && VersatileConfig.rtgDecay()) {
         if (instance.getLifespan(stack) <= 0L) {
            return instance.getDecayItem();
         }

         instance.decay(stack);
      }

      return stack;
   }

   static long getLifespan(float halfLife, HalfLifeType type, boolean realYears) {
      float life = 0.0F;
      switch (type) {
         case LONG:
            life = 48000 * (realYears ? 365 : 100) * 100 * halfLife;
            break;
         case MEDIUM:
            life = 48000 * (realYears ? 365 : 100) * halfLife;
            break;
         case SHORT:
            life = 48000.0F * halfLife;
      }

      return (long)life;
   }

   static void addTooltip(List<String> tooltip, ItemStack stack, boolean showAdv) {
      IRadioisotopeFuel instance = (IRadioisotopeFuel)stack.getItem();
      tooltip.add(
         I18nUtil.resolveKey(
            "desc.item.rtgHeat", instance.getDoesDecay() && VersatileConfig.scaleRTGPower() ? getScaledPower(instance, stack) : instance.getHeat()
         )
      );
      if (instance.getDoesDecay()) {
         tooltip.add(
            I18nUtil.resolveKey(
               "desc.item.rtgDecay", I18nUtil.resolveKey(instance.getDecayItem().getUnlocalizedName() + ".name"), instance.getDecayItem().stackSize
            )
         );
         tooltip.add(BobMathUtil.toPercentage((float)instance.getLifespan(stack), (float)instance.getMaxLifespan()));
         if (showAdv) {
            tooltip.add("EXTENDED INFO:");
            tooltip.add(String.format(Locale.US, "%s / %s ticks", instance.getLifespan(stack), instance.getMaxLifespan()));
            String[] timeLeft = BobMathUtil.ticksToDate(instance.getLifespan(stack));
            String[] maxLife = BobMathUtil.ticksToDate(instance.getMaxLifespan());
            tooltip.add(String.format(Locale.US, "Time remaining: %s y, %s d, %s h", timeLeft));
            tooltip.add(String.format(Locale.US, "Maximum life: %s y, %s d, %s h", maxLife));
         }
      }
   }

   static double getDuraBar(ItemStack stack) {
      IRadioisotopeFuel instance = (IRadioisotopeFuel)stack.getItem();
      return 1.0 - (double)instance.getLifespan(stack) / instance.getMaxLifespan();
   }
}
