package com.hbm.items.machine;

import com.hbm.items.ModItems;
import com.hbm.main.MainRegistry;
import com.hbm.tileentity.machine.rbmk.IRBMKFluxReceiver;
import com.hbm.tileentity.machine.rbmk.RBMKDials;
import com.hbm.util.i18n.I18nUtil;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.function.BiFunction;
import java.util.function.Function;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.EnumChatFormatting;
import net.minecraft.util.MathHelper;
import net.minecraft.world.World;

public class ItemRBMKRod extends Item {
   public ItemRBMKPellet pellet;
   public String fullName = "";
   public double reactivity;
   public double selfRate;
   public ItemRBMKRod.EnumBurnFunc function = ItemRBMKRod.EnumBurnFunc.LOG_TEN;
   public ItemRBMKRod.EnumDepleteFunc depFunc = ItemRBMKRod.EnumDepleteFunc.GENTLE_SLOPE;
   public double xGen = 0.5;
   public double xBurn = 50.0;
   public double heat = 1.0;
   public double yield;
   public double meltingPoint = 1000.0;
   public double diffusion = 0.02;
   public IRBMKFluxReceiver.NType nType = IRBMKFluxReceiver.NType.SLOW;
   public IRBMKFluxReceiver.NType rType = IRBMKFluxReceiver.NType.FAST;
   public int colorTint = 3164197;
   public double heatCoeffStart = 0.0;
   public double heatCoeffLength = 0.0;
   public static List<ItemRBMKRod> craftableRods = new ArrayList<>();
   public boolean specialFluxCurve = false;
   BiFunction<Double, Double, Double> ratioCurve;
   BiFunction<Double, Double, Double> fluxCurve;

   public ItemRBMKRod(ItemRBMKPellet pellet) {
      this(pellet.fullName);
      this.pellet = pellet;
      craftableRods.add(this);
   }

   public ItemRBMKRod(String fullName) {
      this.fullName = fullName;
      this.setContainerItem(ModItems.rbmk_fuel_empty);
      this.setMaxStackSize(1);
      this.setCreativeTab(MainRegistry.controlTab);
   }

   public ItemRBMKRod setTint(int tint) {
      this.colorTint = tint;
      return this;
   }

   public ItemRBMKRod setYield(double yield) {
      this.yield = yield;
      return this;
   }

   public ItemRBMKRod setStats(double funcEnd) {
      return this.setStats(funcEnd, 0.0);
   }

   public ItemRBMKRod setStats(double funcEnd, double selfRate) {
      this.reactivity = funcEnd;
      this.selfRate = selfRate;
      return this;
   }

   public ItemRBMKRod setFunction(ItemRBMKRod.EnumBurnFunc func) {
      this.function = func;
      return this;
   }

   public ItemRBMKRod setDepletionFunction(ItemRBMKRod.EnumDepleteFunc func) {
      this.depFunc = func;
      return this;
   }

   public ItemRBMKRod setHeatCoeff(double start, double length) {
      this.heatCoeffStart = start;
      this.heatCoeffLength = length;
      return this;
   }

   public ItemRBMKRod setXenon(double gen, double burn) {
      this.xGen = gen;
      this.xBurn = burn;
      return this;
   }

   public ItemRBMKRod setHeat(double heat) {
      this.heat = heat;
      return this;
   }

   public ItemRBMKRod setDiffusion(double diffusion) {
      this.diffusion = diffusion;
      return this;
   }

   public ItemRBMKRod setMeltingPoint(double meltingPoint) {
      this.meltingPoint = meltingPoint;
      return this;
   }

   public ItemRBMKRod setNeutronTypes(IRBMKFluxReceiver.NType nType, IRBMKFluxReceiver.NType rType) {
      this.nType = nType;
      this.rType = rType;
      return this;
   }

   public double burn(World world, ItemStack stack, double inFlux) {
      inFlux += this.selfRate;
      if (RBMKDials.getXenon(world)) {
         double xenon = getPoison(stack);
         xenon -= this.xenonBurnFunc(inFlux);
         inFlux *= 1.0 - getPoisonLevel(stack);
         xenon += this.xenonGenFunc(inFlux);
         if (xenon < 0.0) {
            xenon = 0.0;
         }

         if (xenon > 100.0) {
            xenon = 100.0;
         }

         setPoison(stack, xenon);
      }

      double mult = 1.0;
      double coreHeat = getCoreHeat(stack);
      if (this.heatCoeffStart != 0.0 && coreHeat >= this.heatCoeffStart) {
         double prog = (coreHeat - this.heatCoeffStart) / this.heatCoeffLength;
         if (prog > 1.0) {
            prog = 1.0;
         }

         mult = Math.sin((prog * Math.PI + Math.PI) / 2.0);
      }

      double outFlux = this.reactivityFunc(inFlux, getEnrichment(stack) * mult) * RBMKDials.getReactivityMod(world);
      if (RBMKDials.getDepletion(world)) {
         double y = getYield(stack);
         y -= inFlux;
         if (y < 0.0) {
            y = 0.0;
         }

         setYield(stack, y);
      }

      coreHeat += outFlux * this.heat;
      setCoreHeat(stack, this.rectify(coreHeat));
      return outFlux;
   }

   private double rectify(double num) {
      if (num > 1000000.0) {
         num = 1000000.0;
      }

      if (num < 20.0 || Double.isNaN(num)) {
         num = 20.0;
      }

      return num;
   }

   public void updateHeat(World world, ItemStack stack, double mod) {
      double coreHeat = getCoreHeat(stack);
      double hullHeat = getHullHeat(stack);
      if (coreHeat > hullHeat) {
         double mid = (coreHeat - hullHeat) / 2.0;
         coreHeat -= mid * this.diffusion * RBMKDials.getFuelDiffusionMod(world) * mod;
         hullHeat += mid * this.diffusion * RBMKDials.getFuelDiffusionMod(world) * mod;
         setCoreHeat(stack, this.rectify(coreHeat));
         setHullHeat(stack, this.rectify(hullHeat));
      }
   }

   public double provideHeat(World world, ItemStack stack, double heat, double mod) {
      double hullHeat = getHullHeat(stack);
      if (hullHeat > this.meltingPoint) {
         double coreHeat = getCoreHeat(stack);
         double avg = (heat + hullHeat + coreHeat) / 3.0;
         setCoreHeat(stack, avg);
         setHullHeat(stack, avg);
         return avg - heat;
      } else if (hullHeat <= heat) {
         return 0.0;
      } else {
         double ret = (hullHeat - heat) / 2.0;
         ret *= RBMKDials.getFuelHeatProvision(world) * mod;
         hullHeat -= ret;
         setHullHeat(stack, hullHeat);
         return ret;
      }
   }

   public double reactivityFunc(double in, double enrichment) {
      double flux = in * this.reactivityModByEnrichment(enrichment);
      switch (this.function) {
         case PASSIVE:
            return this.selfRate * enrichment;
         case LOG_TEN:
            return Math.log10(flux + 1.0) * 0.5 * this.reactivity;
         case PLATEU:
            return (1.0 - Math.pow(Math.E, -flux / 25.0)) * this.reactivity;
         case ARCH:
            return Math.max((flux - flux * flux / 10000.0) / 100.0 * this.reactivity, 0.0);
         case SIGMOID:
            return this.reactivity / (1.0 + Math.pow(Math.E, -(flux - 50.0) / 10.0));
         case SQUARE_ROOT:
            return Math.sqrt(flux) * this.reactivity / 10.0;
         case LINEAR:
            return flux / 100.0 * this.reactivity;
         case QUADRATIC:
            return flux * flux / 10000.0 * this.reactivity;
         case EXPERIMENTAL:
            return flux * (Math.sin(flux) + 1.0) * this.reactivity;
         default:
            return 0.0;
      }
   }

   public String getFuncDescription(ItemStack stack) {
      String function;
      switch (this.function) {
         case PASSIVE:
            function = EnumChatFormatting.RED + "" + this.selfRate;
            break;
         case LOG_TEN:
            function = "log10(%1$s + 1) * 0.5 * %2$s";
            break;
         case PLATEU:
            function = "(1 - e^(-%1$s / 25)) * %2$s";
            break;
         case ARCH:
            function = "(%1$s - %1$s\u00b2 / 10000) / 100 * %2$s [0;\u221e]";
            break;
         case SIGMOID:
            function = "%2$s / (1 + e^(-(%1$s - 50) / 10))";
            break;
         case SQUARE_ROOT:
            function = "sqrt(%1$s) * %2$s / 10";
            break;
         case LINEAR:
            function = "%1$s / 100 * %2$s";
            break;
         case QUADRATIC:
            function = "%1$s\u00b2 / 10000 * %2$s";
            break;
         case EXPERIMENTAL:
            function = "%1$s * (sin(%1$s) + 1) * %2$s";
            break;
         default:
            function = "ERROR";
      }

      double enrichment = getEnrichment(stack);
      String flux = this.selfRate > 0.0 ? "(x" + EnumChatFormatting.RED + " + " + this.selfRate + "" + EnumChatFormatting.WHITE + ")" : "x";
      if (enrichment < 1.0) {
         enrichment = this.reactivityModByEnrichment(enrichment);
         String enrichmentMod = EnumChatFormatting.YELLOW + "" + (int)(enrichment * 1000.0) / 1000.0 + EnumChatFormatting.WHITE;
         String enrichmentPer = EnumChatFormatting.GOLD + " (" + (int)(enrichment * 1000.0) / 10.0 + "%)";
         flux = "(" + flux + " * " + enrichmentMod + ")";
         return String.format(Locale.US, function, flux, this.reactivity).concat(enrichmentPer);
      } else {
         return String.format(Locale.US, function, flux, this.reactivity);
      }
   }

   public double reactivityModByEnrichment(double enrichment) {
      switch (this.depFunc) {
         case LINEAR:
         default:
            return enrichment;
         case STATIC:
            return 1.0;
         case BOOSTED_SLOPE:
            return enrichment + Math.sin((enrichment - 1.0) * (enrichment - 1.0) * Math.PI);
         case RAISING_SLOPE:
            return enrichment + Math.sin(enrichment * Math.PI) / 2.0;
         case GENTLE_SLOPE:
            return enrichment + Math.sin(enrichment * Math.PI) / 3.0;
      }
   }

   public double xenonGenFunc(double flux) {
      return flux * this.xGen;
   }

   public double xenonBurnFunc(double flux) {
      return flux * flux / this.xBurn;
   }

   public static double getEnrichment(ItemStack stack) {
      return getYield(stack) / ((ItemRBMKRod)stack.getItem()).yield;
   }

   public static double getPoisonLevel(ItemStack stack) {
      return getPoison(stack) / 100.0;
   }

   public ItemRBMKRod setFluxCurve(boolean bool) {
      this.specialFluxCurve = bool;
      return this;
   }

   public ItemRBMKRod setOutputRatioCurve(Function<Double, Double> func) {
      this.ratioCurve = (fluxRatioIn, depletion) -> func.apply(fluxRatioIn) * 1.0;
      return this;
   }

   public ItemRBMKRod setDepletionOutputRatioCurve(BiFunction<Double, Double, Double> func) {
      this.ratioCurve = func;
      return this;
   }

   public ItemRBMKRod setOutputFluxCurve(BiFunction<Double, Double, Double> func) {
      this.fluxCurve = func;
      return this;
   }

   public double fluxRatioOut(double fluxRatioIn, double depletion) {
      return MathHelper.clamp_double(this.ratioCurve.apply(fluxRatioIn, depletion), 0.0, 1.0);
   }

   public double fluxFromRatio(double quantity, double ratio) {
      return this.fluxCurve.apply(quantity, ratio);
   }

   public void addInformation(ItemStack stack, EntityPlayer player, List list, boolean bool) {
      list.add(EnumChatFormatting.ITALIC + this.fullName);
      if (this == ModItems.rbmk_fuel_drx) {
         if (getHullHeat(stack) >= 50.0 || getCoreHeat(stack) >= 50.0) {
            list.add(EnumChatFormatting.GOLD + I18nUtil.resolveKey("desc.item.wasteCooling"));
         }

         if (this.selfRate > 0.0 || this.function == ItemRBMKRod.EnumBurnFunc.SIGMOID) {
            list.add(EnumChatFormatting.RED + I18nUtil.resolveKey("trait.rbmx.source"));
         }

         list.add(
            EnumChatFormatting.GREEN
               + I18nUtil.resolveKey("trait.rbmx.depletion", (int)((this.yield - getYield(stack)) / this.yield * 100000.0) / 1000.0 + "%")
         );
         list.add(EnumChatFormatting.DARK_PURPLE + I18nUtil.resolveKey("trait.rbmx.xenon", (int)(getPoison(stack) * 1000.0) / 1000.0 + "%"));
         list.add(EnumChatFormatting.BLUE + I18nUtil.resolveKey("trait.rbmx.splitsWith", I18nUtil.resolveKey(this.nType.unlocalized + ".x")));
         list.add(EnumChatFormatting.BLUE + I18nUtil.resolveKey("trait.rbmx.splitsInto", I18nUtil.resolveKey(this.rType.unlocalized + ".x")));
         list.add(EnumChatFormatting.YELLOW + I18nUtil.resolveKey("trait.rbmx.fluxFunc", EnumChatFormatting.WHITE + this.getFuncDescription(stack)));
         list.add(EnumChatFormatting.YELLOW + I18nUtil.resolveKey("trait.rbmx.funcType", this.function.title));
         list.add(EnumChatFormatting.YELLOW + I18nUtil.resolveKey("trait.rbmx.xenonGen", EnumChatFormatting.WHITE + "x * " + this.xGen));
         list.add(EnumChatFormatting.YELLOW + I18nUtil.resolveKey("trait.rbmx.xenonBurn", EnumChatFormatting.WHITE + "x\u00b2 / " + this.xBurn));
         list.add(EnumChatFormatting.GOLD + I18nUtil.resolveKey("trait.rbmx.heat", this.heat + "\u00b0C"));
         list.add(EnumChatFormatting.GOLD + I18nUtil.resolveKey("trait.rbmx.diffusion", this.diffusion + "\u00b9/\u00b2"));
         list.add(EnumChatFormatting.RED + I18nUtil.resolveKey("trait.rbmx.skinTemp", (int)(getHullHeat(stack) * 10.0) / 10.0 + "m"));
         list.add(EnumChatFormatting.RED + I18nUtil.resolveKey("trait.rbmx.coreTemp", (int)(getCoreHeat(stack) * 10.0) / 10.0 + "m"));
         list.add(EnumChatFormatting.DARK_RED + I18nUtil.resolveKey("trait.rbmx.melt", this.meltingPoint + "m"));
      } else {
         if (getHullHeat(stack) >= 50.0 || getCoreHeat(stack) >= 50.0) {
            list.add(EnumChatFormatting.GOLD + I18nUtil.resolveKey("desc.item.wasteCooling"));
         }

         if (this.selfRate > 0.0 || this.function == ItemRBMKRod.EnumBurnFunc.SIGMOID) {
            list.add(EnumChatFormatting.RED + I18nUtil.resolveKey("trait.rbmk.source"));
         }

         list.add(
            EnumChatFormatting.GREEN
               + I18nUtil.resolveKey("trait.rbmk.depletion", (int)((this.yield - getYield(stack)) / this.yield * 100000.0) / 1000.0 + "%")
         );
         list.add(EnumChatFormatting.DARK_PURPLE + I18nUtil.resolveKey("trait.rbmk.xenon", (int)(getPoison(stack) * 1000.0) / 1000.0 + "%"));
         list.add(EnumChatFormatting.BLUE + I18nUtil.resolveKey("trait.rbmk.splitsWith", I18nUtil.resolveKey(this.nType.unlocalized)));
         list.add(EnumChatFormatting.BLUE + I18nUtil.resolveKey("trait.rbmk.splitsInto", I18nUtil.resolveKey(this.rType.unlocalized)));
         list.add(EnumChatFormatting.YELLOW + I18nUtil.resolveKey("trait.rbmk.fluxFunc", EnumChatFormatting.WHITE + this.getFuncDescription(stack)));
         list.add(EnumChatFormatting.YELLOW + I18nUtil.resolveKey("trait.rbmk.funcType", this.function.title));
         list.add(EnumChatFormatting.YELLOW + I18nUtil.resolveKey("trait.rbmk.xenonGen", EnumChatFormatting.WHITE + "x * " + this.xGen));
         list.add(EnumChatFormatting.YELLOW + I18nUtil.resolveKey("trait.rbmk.xenonBurn", EnumChatFormatting.WHITE + "x\u00b2 / " + this.xBurn));
         list.add(EnumChatFormatting.GOLD + I18nUtil.resolveKey("trait.rbmk.heat", this.heat + "\u00b0C"));
         list.add(EnumChatFormatting.GOLD + I18nUtil.resolveKey("trait.rbmk.diffusion", this.diffusion + "\u00b9/\u00b2"));
         list.add(EnumChatFormatting.RED + I18nUtil.resolveKey("trait.rbmk.skinTemp", (int)(getHullHeat(stack) * 10.0) / 10.0 + "\u00b0C"));
         list.add(EnumChatFormatting.RED + I18nUtil.resolveKey("trait.rbmk.coreTemp", (int)(getCoreHeat(stack) * 10.0) / 10.0 + "\u00b0C"));
         list.add(EnumChatFormatting.DARK_RED + I18nUtil.resolveKey("trait.rbmk.melt", this.meltingPoint + "\u00b0C"));
      }

      super.addInformation(stack, player, list, bool);
   }

   public static void setYield(ItemStack stack, double yield) {
      setDouble(stack, "yield", yield);
   }

   public static double getYield(ItemStack stack) {
      return stack.getItem() instanceof ItemRBMKRod ? getDouble(stack, "yield") : 0.0;
   }

   public static void setPoison(ItemStack stack, double xenon) {
      setDouble(stack, "xenon", xenon);
   }

   public static double getPoison(ItemStack stack) {
      return getDouble(stack, "xenon");
   }

   public static void setCoreHeat(ItemStack stack, double heat) {
      setDouble(stack, "core", heat);
   }

   public static double getCoreHeat(ItemStack stack) {
      return getDouble(stack, "core");
   }

   public static void setHullHeat(ItemStack stack, double heat) {
      setDouble(stack, "hull", heat);
   }

   public static double getHullHeat(ItemStack stack) {
      return getDouble(stack, "hull");
   }

   public boolean showDurabilityBar(ItemStack stack) {
      return this.getDurabilityForDisplay(stack) > 0.0;
   }

   public double getDurabilityForDisplay(ItemStack stack) {
      return 1.0 - getEnrichment(stack);
   }

   public static void setDouble(ItemStack stack, String key, double yield) {
      if (!stack.hasTagCompound()) {
         setNBTDefaults(stack);
      }

      stack.stackTagCompound.setDouble(key, yield);
   }

   public static double getDouble(ItemStack stack, String key) {
      if (!stack.hasTagCompound()) {
         setNBTDefaults(stack);
      }

      return stack.stackTagCompound.getDouble(key);
   }

   private static void setNBTDefaults(ItemStack stack) {
      stack.stackTagCompound = new NBTTagCompound();
      setYield(stack, ((ItemRBMKRod)stack.getItem()).yield);
      setCoreHeat(stack, 20.0);
      setHullHeat(stack, 20.0);
   }

   public void onCreated(ItemStack stack, World world, EntityPlayer player) {
      setNBTDefaults(stack);
   }

   public static enum EnumBurnFunc {
      PASSIVE(EnumChatFormatting.DARK_GREEN + "SAFE / PASSIVE"),
      LOG_TEN(EnumChatFormatting.YELLOW + "MEDIUM / LOGARITHMIC"),
      PLATEU(EnumChatFormatting.GREEN + "SAFE / EULER"),
      ARCH(EnumChatFormatting.RED + "DANGEROUS / NEGATIVE-QUADRATIC"),
      SIGMOID(EnumChatFormatting.GREEN + "SAFE / SIGMOID"),
      SQUARE_ROOT(EnumChatFormatting.YELLOW + "MEDIUM / SQUARE ROOT"),
      LINEAR(EnumChatFormatting.RED + "DANGEROUS / LINEAR"),
      QUADRATIC(EnumChatFormatting.RED + "DANGEROUS / QUADRATIC"),
      EXPERIMENTAL(EnumChatFormatting.RED + "EXPERIMENTAL / SINE SLOPE");

      public String title = "";

      private EnumBurnFunc(String title) {
         this.title = title;
      }
   }

   public static enum EnumDepleteFunc {
      LINEAR,
      RAISING_SLOPE,
      BOOSTED_SLOPE,
      GENTLE_SLOPE,
      STATIC;
   }
}
