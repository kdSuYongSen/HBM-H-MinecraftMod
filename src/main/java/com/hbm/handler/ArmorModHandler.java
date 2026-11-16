package com.hbm.handler;

import com.hbm.items.armor.ItemArmorMod;
import java.util.UUID;
import net.minecraft.item.ItemArmor;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;

public class ArmorModHandler {
   public static final int helmet_only = 0;
   public static final int plate_only = 1;
   public static final int legs_only = 2;
   public static final int boots_only = 3;
   public static final int servos = 4;
   public static final int cladding = 5;
   public static final int kevlar = 6;
   public static final int extra = 7;
   public static final int battery = 8;
   public static final int MOD_SLOTS = 9;
   public static final UUID[] UUIDs = new UUID[]{
      UUID.fromString("8d6e5c77-133e-4056-9c80-a9e42a1a0b65"),
      UUID.fromString("b1b7ee0e-1d14-4400-8037-f7f2e02f21ca"),
      UUID.fromString("30b50d2a-4858-4e5b-88d4-3e3612224238"),
      UUID.fromString("426ee0d0-7587-4697-aaef-4772ab202e78")
   };
   public static final UUID[] fixedUUIDs = new UUID[]{
      UUID.fromString("e572caf4-3e65-4152-bc79-c4d4048cbd29"),
      UUID.fromString("bed30902-8a6a-4769-9f65-2a9b67469fff"),
      UUID.fromString("baebf7b3-1eda-4a14-b233-068e2493e9a2"),
      UUID.fromString("28016c1b-d992-4324-9409-a9f9f0ffb85c")
   };
   public static final String MOD_COMPOUND_KEY = "ntm_armor_mods";
   public static final String MOD_SLOT_KEY = "mod_slot_";

   public static boolean isApplicable(ItemStack armor, ItemStack mod) {
      if (armor == null || mod == null) {
         return false;
      } else if (!(armor.getItem() instanceof ItemArmor)) {
         return false;
      } else if (!(mod.getItem() instanceof ItemArmorMod)) {
         return false;
      } else {
         int type = ((ItemArmor)armor.getItem()).armorType;
         ItemArmorMod aMod = (ItemArmorMod)mod.getItem();
         return type == 0 && aMod.helmet || type == 1 && aMod.chestplate || type == 2 && aMod.leggings || type == 3 && aMod.boots;
      }
   }

   public static void applyMod(ItemStack armor, ItemStack mod) {
      if (!armor.hasTagCompound()) {
         armor.stackTagCompound = new NBTTagCompound();
      }

      NBTTagCompound nbt = armor.getTagCompound();
      if (!nbt.hasKey("ntm_armor_mods")) {
         nbt.setTag("ntm_armor_mods", new NBTTagCompound());
      }

      NBTTagCompound mods = nbt.getCompoundTag("ntm_armor_mods");
      ItemArmorMod aMod = (ItemArmorMod)mod.getItem();
      int slot = aMod.type;
      NBTTagCompound cmp = new NBTTagCompound();
      mod.writeToNBT(cmp);
      mods.setTag("mod_slot_" + slot, cmp);
   }

   public static void removeMod(ItemStack armor, int slot) {
      if (armor != null) {
         if (!armor.hasTagCompound()) {
            armor.stackTagCompound = new NBTTagCompound();
         }

         NBTTagCompound nbt = armor.getTagCompound();
         if (!nbt.hasKey("ntm_armor_mods")) {
            nbt.setTag("ntm_armor_mods", new NBTTagCompound());
         }

         NBTTagCompound mods = nbt.getCompoundTag("ntm_armor_mods");
         mods.removeTag("mod_slot_" + slot);
         if (mods.hasNoTags()) {
            clearMods(armor);
         }
      }
   }

   public static void clearMods(ItemStack armor) {
      if (armor.hasTagCompound()) {
         NBTTagCompound nbt = armor.getTagCompound();
         nbt.removeTag("ntm_armor_mods");
      }
   }

   public static boolean hasMods(ItemStack armor) {
      if (!armor.hasTagCompound()) {
         return false;
      } else {
         NBTTagCompound nbt = armor.getTagCompound();
         return nbt.hasKey("ntm_armor_mods");
      }
   }

   public static ItemStack[] pryMods(ItemStack armor) {
      ItemStack[] slots = new ItemStack[9];
      if (!hasMods(armor)) {
         return slots;
      } else {
         NBTTagCompound nbt = armor.getTagCompound();
         NBTTagCompound mods = nbt.getCompoundTag("ntm_armor_mods");

         for (int i = 0; i < 9; i++) {
            NBTTagCompound cmp = mods.getCompoundTag("mod_slot_" + i);
            ItemStack stack = ItemStack.loadItemStackFromNBT(cmp);
            if (stack != null) {
               slots[i] = stack;
            } else {
               removeMod(armor, i);
            }
         }

         return slots;
      }
   }

   public static ItemStack pryMod(ItemStack armor, int slot) {
      if (!hasMods(armor)) {
         return null;
      } else {
         NBTTagCompound nbt = armor.getTagCompound();
         NBTTagCompound mods = nbt.getCompoundTag("ntm_armor_mods");
         NBTTagCompound cmp = mods.getCompoundTag("mod_slot_" + slot);
         ItemStack stack = ItemStack.loadItemStackFromNBT(cmp);
         if (stack != null) {
            return stack;
         } else {
            removeMod(armor, slot);
            return null;
         }
      }
   }
}
