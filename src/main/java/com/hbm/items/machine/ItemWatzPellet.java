package com.hbm.items.machine;

import com.hbm.items.ItemEnumMulti;
import com.hbm.items.ModItems;
import com.hbm.main.MainRegistry;
import com.hbm.render.icon.RGBMutatorInterpolatedComponentRemap;
import com.hbm.render.icon.TextureAtlasSpriteMutatable;
import com.hbm.util.EnumUtil;
import com.hbm.util.function.Function;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import java.util.List;
import java.util.Locale;
import net.minecraft.client.renderer.texture.IIconRegister;
import net.minecraft.client.renderer.texture.TextureMap;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.EnumChatFormatting;
import net.minecraft.util.IIcon;
import net.minecraft.world.World;

public class ItemWatzPellet extends ItemEnumMulti {
   public ItemWatzPellet() {
      super(ItemWatzPellet.EnumWatzType.class, true, true);
      this.setMaxStackSize(16);
      this.setCreativeTab(MainRegistry.controlTab);
   }

   @SideOnly(Side.CLIENT)
   @Override
   public void registerIcons(IIconRegister reg) {
      Enum[] enums = this.theEnum.getEnumConstants();
      this.icons = new IIcon[enums.length];
      if (reg instanceof TextureMap) {
         TextureMap map = (TextureMap)reg;

         for (int i = 0; i < ItemWatzPellet.EnumWatzType.values().length; i++) {
            ItemWatzPellet.EnumWatzType type = ItemWatzPellet.EnumWatzType.values()[i];
            String placeholderName = this.getIconString() + "-" + type.name() + this.getUnlocalizedName();
            int light = this == ModItems.watz_pellet_depleted ? desaturate(type.colorLight) : type.colorLight;
            int dark = this == ModItems.watz_pellet_depleted ? desaturate(type.colorDark) : type.colorDark;
            TextureAtlasSpriteMutatable mutableIcon = new TextureAtlasSpriteMutatable(
               placeholderName, new RGBMutatorInterpolatedComponentRemap(13816530, 3355443, light, dark)
            );
            map.setTextureEntry(placeholderName, mutableIcon);
            this.icons[i] = mutableIcon;
         }
      }

      this.itemIcon = reg.registerIcon(this.getIconString());
   }

   public static int desaturate(int color) {
      int r = (color & 0xFF0000) >> 16;
      int g = (color & 0xFF00) >> 8;
      int b = color & 0xFF;
      int avg = (r + g + b) / 3;
      double approach = 0.9;
      double mult = 0.75;
      r = (int)(r - (r - avg) * approach);
      g = (int)(g - (g - avg) * approach);
      b = (int)(b - (b - avg) * approach);
      r = (int)(r * mult);
      g = (int)(g * mult);
      b = (int)(b * mult);
      return r << 16 | g << 8 | b;
   }

   @SideOnly(Side.CLIENT)
   @Override
   public IIcon getIconFromDamage(int meta) {
      IIcon icon = super.getIconFromDamage(meta);
      return icon == null ? this.itemIcon : icon;
   }

   public void addInformation(ItemStack stack, EntityPlayer player, List list, boolean bool) {
      if (this == ModItems.watz_pellet) {
         ItemWatzPellet.EnumWatzType num = EnumUtil.grabEnumSafely(ItemWatzPellet.EnumWatzType.class, stack.getItemDamage());
         list.add(EnumChatFormatting.GREEN + "Depletion: " + String.format(Locale.US, "%.1f", this.getDurabilityForDisplay(stack) * 100.0) + "%");
         String color = EnumChatFormatting.GOLD + "";
         String reset = EnumChatFormatting.RESET + "";
         if (num.passive > 0.0) {
            list.add(color + "Base fission rate: " + reset + num.passive);
            list.add(EnumChatFormatting.RED + "Self-igniting!");
         }

         if (num.heatEmission > 0.0) {
            list.add(color + "Heat per flux: " + reset + num.heatEmission + " TU");
         }

         if (num.burnFunc != null) {
            list.add(color + "Reaction function: " + reset + num.burnFunc.getLabelForFuel());
            list.add(color + "Fuel type: " + reset + num.burnFunc.getDangerFromFuel());
         }

         if (num.heatDiv != null) {
            list.add(color + "Thermal multiplier: " + reset + num.heatDiv.getLabelForFuel() + " TU\u207b\u00b9");
         }

         if (num.absorbFunc != null) {
            list.add(color + "Flux capture: " + reset + num.absorbFunc.getLabelForFuel());
         }
      }
   }

   public boolean showDurabilityBar(ItemStack stack) {
      return this == ModItems.watz_pellet && this.getDurabilityForDisplay(stack) > 0.0;
   }

   public double getDurabilityForDisplay(ItemStack stack) {
      return 1.0 - getEnrichment(stack);
   }

   public static double getEnrichment(ItemStack stack) {
      ItemWatzPellet.EnumWatzType num = EnumUtil.grabEnumSafely(ItemWatzPellet.EnumWatzType.class, stack.getItemDamage());
      return getYield(stack) / num.yield;
   }

   public static double getYield(ItemStack stack) {
      return getDouble(stack, "yield");
   }

   public static void setYield(ItemStack stack, double yield) {
      setDouble(stack, "yield", yield);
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
      ItemWatzPellet.EnumWatzType num = EnumUtil.grabEnumSafely(ItemWatzPellet.EnumWatzType.class, stack.getItemDamage());
      stack.stackTagCompound = new NBTTagCompound();
      setYield(stack, num.yield);
   }

   public void onCreated(ItemStack stack, World world, EntityPlayer player) {
      if (this == ModItems.watz_pellet) {
         setNBTDefaults(stack);
      }
   }

   public static enum EnumWatzType {
      SCHRABIDIUM(3342335, 23644, 2000.0, 20.0, 0.01, new Function.FunctionLinear(1.5), new Function.FunctionSqrtFalling(10.0), null),
      HES(6741206, 145715, 1750.0, 20.0, 0.005, new Function.FunctionLinear(1.25), new Function.FunctionSqrtFalling(15.0), null),
      MES(13363935, 2639676, 1500.0, 15.0, 0.0025, new Function.FunctionLinear(1.15), new Function.FunctionSqrtFalling(15.0), null),
      LES(11252904, 790789, 1250.0, 15.0, 0.00125, new Function.FunctionLinear(1.0), new Function.FunctionSqrtFalling(20.0), null),
      HEN(10924710, 200451, 0.0, 10.0, 5.0E-4, new Function.FunctionSqrt(100.0), new Function.FunctionSqrtFalling(10.0), null),
      MEU(12699581, 2830887, 0.0, 10.0, 5.0E-4, new Function.FunctionSqrt(75.0), new Function.FunctionSqrtFalling(10.0), null),
      MEP(10134432, 1120791, 0.0, 15.0, 5.0E-4, new Function.FunctionSqrt(150.0), new Function.FunctionSqrtFalling(10.0), null),
      LEAD(10921650, 197391, 0.0, 0.0, 0.0025, null, null, new Function.FunctionSqrt(10.0)),
      BORON(12437714, 2700350, 0.0, 0.0, 0.0025, null, null, new Function.FunctionLinear(10.0)),
      DU(12699581, 2830887, 0.0, 0.0, 0.0025, null, null, new Function.FunctionQuadratic(1.0, 1.0).withDiv(100.0)),
      NQD(4934475, 1184274, 2000.0, 20.0, 0.01, new Function.FunctionLinear(2.0), new Function.FunctionSqrt(0.04).withOff(625.0), null),
      NQR(2960685, 723723, 2500.0, 30.0, 0.01, new Function.FunctionLinear(1.5), new Function.FunctionSqrt(0.04).withOff(625.0), null);

      public double yield = 5.0E8;
      public int colorLight;
      public int colorDark;
      public double mudContent;
      public double passive;
      public double heatEmission;
      public Function burnFunc;
      public Function heatDiv;
      public Function absorbFunc;

      private EnumWatzType(
         int colorLight,
         int colorDark,
         double passive,
         double heatEmission,
         double mudContent,
         Function burnFunction,
         Function heatDivisor,
         Function absorbFunction
      ) {
         this.colorLight = colorLight;
         this.colorDark = colorDark;
         this.passive = passive;
         this.heatEmission = heatEmission;
         this.mudContent = mudContent / 2.0;
         this.burnFunc = burnFunction;
         this.heatDiv = heatDivisor;
         this.absorbFunc = absorbFunction;
      }
   }
}
