package com.hbm.items.weapon.sedna.impl;

import com.hbm.items.ICustomizable;
import com.hbm.items.weapon.sedna.GunConfig;
import com.hbm.items.weapon.sedna.ItemGunBaseNT;
import com.hbm.items.weapon.sedna.mods.XWeaponModManager;
import com.hbm.util.ChatBuilder;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import java.util.List;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.EnumChatFormatting;
import net.minecraft.world.World;

public class ItemGunNI4NI extends ItemGunBaseNT implements ICustomizable {
   public static final String KEY_COIN_COUNT = "coincount";
   public static final String KEY_COIN_CHARGE = "coincharge";

   public ItemGunNI4NI(ItemGunBaseNT.WeaponQuality quality, GunConfig... cfg) {
      super(quality, cfg);
   }

   @Override
   public void onUpdate(ItemStack stack, World world, Entity entity, int slot, boolean isHeld) {
      super.onUpdate(stack, world, entity, slot, isHeld);
      if (!world.isRemote) {
         int maxCoin = 4;
         if (XWeaponModManager.hasUpgrade(stack, 0, 220)) {
            maxCoin += 2;
         }

         if (XWeaponModManager.hasUpgrade(stack, 0, 221)) {
            maxCoin += 2;
         }

         if (getCoinCount(stack) < maxCoin) {
            setCoinCharge(stack, getCoinCharge(stack) + 1);
            if (getCoinCharge(stack) >= 80) {
               setCoinCharge(stack, 0);
               int newCount = getCoinCount(stack) + 1;
               setCoinCount(stack, newCount);
               if (isHeld) {
                  world.playSoundAtEntity(entity, "hbm:item.techBoop", 1.0F, 1.0F + (float)newCount / maxCoin);
               }
            }
         }
      }
   }

   @SideOnly(Side.CLIENT)
   @Override
   public void addInformation(ItemStack stack, EntityPlayer player, List list, boolean ext) {
      list.add("Now, don't get the wrong idea.");
      list.add("I " + EnumChatFormatting.RED + "fucking hate " + EnumChatFormatting.GRAY + "this game.");
      list.add("I didn't do this for you, I did it for sea.");
      super.addInformation(stack, player, list, ext);
   }

   @Override
   public void customize(EntityPlayer player, ItemStack stack, String... args) {
      if (args.length == 0) {
         resetColors(stack);
         player.addChatComponentMessage(ChatBuilder.start("Colors reset!").color(EnumChatFormatting.GREEN).flush());
      } else if (args.length != 3) {
         resetColors(stack);
         player.addChatComponentMessage(ChatBuilder.start("Requires three hexadecimal colors!").color(EnumChatFormatting.RED).flush());
      } else {
         try {
            int dark = Integer.parseInt(args[0], 16);
            int light = Integer.parseInt(args[1], 16);
            int grip = Integer.parseInt(args[2], 16);
            if (dark < 0 || dark > 16777215 || light < 0 || light > 16777215 || grip < 0 || grip > 16777215) {
               player.addChatComponentMessage(ChatBuilder.start("Colors must range from 0 to FFFFFF!").color(EnumChatFormatting.RED).flush());
               return;
            }

            setColors(stack, dark, light, grip);
            player.addChatComponentMessage(ChatBuilder.start("Colors set!").color(EnumChatFormatting.GREEN).flush());
         } catch (Throwable var7) {
            player.addChatComponentMessage(ChatBuilder.start(var7.getLocalizedMessage()).color(EnumChatFormatting.RED).flush());
         }
      }
   }

   public static void resetColors(ItemStack stack) {
      if (stack.hasTagCompound()) {
         stack.stackTagCompound.removeTag("colors");
      }
   }

   public static void setColors(ItemStack stack, int dark, int light, int grip) {
      if (!stack.hasTagCompound()) {
         stack.stackTagCompound = new NBTTagCompound();
      }

      stack.stackTagCompound.setIntArray("colors", new int[]{dark, light, grip});
   }

   public static int[] getColors(ItemStack stack) {
      if (stack.hasTagCompound() && stack.stackTagCompound.hasKey("colors")) {
         int[] colors = stack.stackTagCompound.getIntArray("colors");
         return colors.length != 3 ? null : colors;
      } else {
         return null;
      }
   }

   public static int getCoinCount(ItemStack stack) {
      return getValueInt(stack, "coincount");
   }

   public static void setCoinCount(ItemStack stack, int value) {
      setValueInt(stack, "coincount", value);
   }

   public static int getCoinCharge(ItemStack stack) {
      return getValueInt(stack, "coincharge");
   }

   public static void setCoinCharge(ItemStack stack, int value) {
      setValueInt(stack, "coincharge", value);
   }
}
