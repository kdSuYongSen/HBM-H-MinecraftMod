package com.hbm.items.machine;

import com.hbm.items.ItemEnumMulti;
import com.hbm.util.BobMathUtil;
import com.hbm.util.EnumUtil;
import com.hbm.util.i18n.I18nUtil;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.EnumChatFormatting;

public class ItemPileRodMK2 extends ItemEnumMulti {
   public static final String KEY_NBT_DEPLETION = "depletion";

   public ItemPileRodMK2() {
      super(ItemPileRodMK2.EnumPileRod.class, true, true);
   }

   public void addInformation(ItemStack stack, EntityPlayer player, List list, boolean bool) {
      ItemPileRodMK2.EnumPileRod rod = EnumUtil.grabEnumSafely(ItemPileRodMK2.EnumPileRod.class, stack.getItemDamage());
      if (rod.life > 0.0) {
         list.add("Lifetime: " + (int)Math.round(rod.life));
         double depletion = getDepletionPercent(stack);
         if (depletion > 0.0) {
            list.add("Depletion: " + (int)Math.round(depletion) + "%");
         }
      }

      for (String loc : I18nUtil.autoBreak(Minecraft.getMinecraft().fontRenderer, I18nUtil.resolveKey(this.getUnlocalizedName(stack) + ".desc"), 225)) {
         list.add(EnumChatFormatting.YELLOW + loc);
      }
   }

   public boolean showDurabilityBar(ItemStack stack) {
      return this.getDurabilityForDisplay(stack) > 0.0;
   }

   public double getDurabilityForDisplay(ItemStack stack) {
      ItemPileRodMK2.EnumPileRod rod = EnumUtil.grabEnumSafely(ItemPileRodMK2.EnumPileRod.class, stack.getItemDamage());
      double life = rod.life;
      return life <= 0.0 ? 0.0 : getDepletion(stack) / life;
   }

   public static double getDepletionPercent(ItemStack stack) {
      if (stack == null) {
         return 0.0;
      } else {
         ItemPileRodMK2.EnumPileRod rod = EnumUtil.grabEnumSafely(ItemPileRodMK2.EnumPileRod.class, stack.getItemDamage());
         double life = rod.life;
         return life <= 0.0 ? 0.0 : getDepletion(stack) / life * 100.0;
      }
   }

   public static double getDepletion(ItemStack stack) {
      return !stack.hasTagCompound() ? 0.0 : stack.stackTagCompound.getDouble("depletion");
   }

   public static void setDepletion(ItemStack stack, double depletion) {
      if (!stack.hasTagCompound()) {
         stack.stackTagCompound = new NBTTagCompound();
      }

      stack.stackTagCompound.setDouble("depletion", depletion);
   }

   public static double getReactivity(ItemStack stack, double inFlux) {
      ItemPileRodMK2.EnumPileRod rod = EnumUtil.grabEnumSafely(ItemPileRodMK2.EnumPileRod.class, stack.getItemDamage());
      double outFlux = rod.neutronSource;
      if (rod.reactionMult > 0.0) {
         outFlux += BobMathUtil.squirt(inFlux) * rod.reactionMult;
      }

      return outFlux;
   }

   public static double getHeatPerNeutron(ItemStack stack) {
      ItemPileRodMK2.EnumPileRod rod = EnumUtil.grabEnumSafely(ItemPileRodMK2.EnumPileRod.class, stack.getItemDamage());
      return rod.heatMult;
   }

   public static ItemStack react(ItemStack stack, double inFlux) {
      ItemPileRodMK2.EnumPileRod rod = EnumUtil.grabEnumSafely(ItemPileRodMK2.EnumPileRod.class, stack.getItemDamage());
      if (rod.life <= 0.0) {
         return stack;
      } else {
         double dep = getDepletion(stack) + inFlux;
         if (dep < rod.life) {
            setDepletion(stack, dep);
            return stack;
         } else {
            return new ItemStack(stack.getItem(), 1, rod.turnsInto);
         }
      }
   }

   public static enum EnumPileRod {
      RA226BE(1.0),
      PO210BE(1.0),
      ZR(0.0, 0.0, 0.0, 2),
      NU(1.0, 25000.0, 0.25, 4),
      PU239(1.0, 500.0, 0.5, 5),
      RGP(1.0, 1000.0, 0.5, 6),
      WASTE(1.0, 0.0, 1.5, 6),
      THORIUM(1.0, 35000.0, 0.25, 8),
      THORIUM_FUEL(1.0, 2000.0, 0.5, 6);

      public double reactionMult = 1.0;
      public double life = 1000.0;
      public double heatMult = 0.0;
      public double neutronSource = 0.0;
      public int turnsInto;

      private EnumPileRod(double neutronSource) {
         this.neutronSource = neutronSource;
         this.reactionMult = 0.0;
         this.life = 0.0;
         this.heatMult = 0.0;
      }

      private EnumPileRod(double reaction, double life, double heat, int turnsInto) {
         this.reactionMult = reaction;
         this.life = life;
         this.heatMult = heat;
         this.turnsInto = turnsInto;
      }
   }
}
