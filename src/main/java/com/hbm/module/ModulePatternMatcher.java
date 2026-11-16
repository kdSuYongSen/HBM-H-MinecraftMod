package com.hbm.module;

import com.hbm.items.special.ItemBedrockOreNew;
import com.hbm.util.BufferUtil;
import com.hbm.util.ItemStackUtil;
import io.netty.buffer.ByteBuf;
import java.util.List;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.EnumChatFormatting;
import net.minecraft.world.World;

public class ModulePatternMatcher {
   public static final String MODE_EXACT = "exact";
   public static final String MODE_WILDCARD = "wildcard";
   public static final String MODE_BEDROCK = "bedrock";
   public String[] modes;

   public ModulePatternMatcher() {
      this.modes = new String[1];
   }

   public ModulePatternMatcher(int count) {
      this.modes = new String[count];
   }

   public void initPatternSmart(World world, ItemStack stack, int i) {
      if (!world.isRemote) {
         if (stack == null) {
            this.modes[i] = null;
         } else {
            List<String> names = ItemStackUtil.getOreDictNames(stack);
            if (!this.iterateAndCheck(names, i, "ingot")) {
               if (!this.iterateAndCheck(names, i, "block")) {
                  if (!this.iterateAndCheck(names, i, "dust")) {
                     if (!this.iterateAndCheck(names, i, "nugget")) {
                        if (!this.iterateAndCheck(names, i, "plate")) {
                           if (stack.getItem() instanceof ItemBedrockOreNew) {
                              this.modes[i] = "bedrock";
                           } else if (stack.getHasSubtypes()) {
                              this.modes[i] = "exact";
                           } else {
                              this.modes[i] = "wildcard";
                           }
                        }
                     }
                  }
               }
            }
         }
      }
   }

   private boolean iterateAndCheck(List<String> names, int i, String prefix) {
      for (String s : names) {
         if (s.startsWith(prefix)) {
            this.modes[i] = s;
            return true;
         }
      }

      return false;
   }

   public void initPatternStandard(World world, ItemStack stack, int i) {
      if (!world.isRemote) {
         if (stack == null) {
            this.modes[i] = null;
         } else {
            if (stack.getItem() instanceof ItemBedrockOreNew) {
               this.modes[i] = "bedrock";
            } else if (stack.getHasSubtypes()) {
               this.modes[i] = "exact";
            } else {
               this.modes[i] = "wildcard";
            }
         }
      }
   }

   public void nextMode(World world, ItemStack pattern, int i) {
      if (!world.isRemote) {
         if (pattern == null) {
            this.modes[i] = null;
         } else {
            if (this.modes[i] == null) {
               this.modes[i] = "exact";
            } else if ("exact".equals(this.modes[i])) {
               if (pattern.getItem() instanceof ItemBedrockOreNew) {
                  this.modes[i] = "bedrock";
               } else {
                  this.modes[i] = "wildcard";
               }
            } else if ("bedrock".equals(this.modes[i])) {
               this.modes[i] = "wildcard";
            } else if ("wildcard".equals(this.modes[i])) {
               List<String> names = ItemStackUtil.getOreDictNames(pattern);
               if (names.isEmpty()) {
                  this.modes[i] = "exact";
               } else {
                  this.modes[i] = names.get(0);
               }
            } else {
               List<String> names = ItemStackUtil.getOreDictNames(pattern);
               if (names.size() >= 2 && !this.modes[i].equals(names.get(names.size() - 1))) {
                  for (int j = 0; j < names.size() - 1; j++) {
                     if (this.modes[i].equals(names.get(j))) {
                        this.modes[i] = names.get(j + 1);
                        return;
                     }
                  }
               } else {
                  this.modes[i] = "exact";
               }
            }
         }
      }
   }

   public boolean isValidForFilter(ItemStack filter, int index, ItemStack input) {
      String mode = this.modes[index];
      if (mode == null) {
         mode = "exact";
         this.modes[index] = "exact";
      }

      switch (mode) {
         case "exact":
            return input.isItemEqual(filter);
         case "wildcard":
            return input.getItem() == filter.getItem();
         case "bedrock":
            if (input.getItem() != filter.getItem()) {
               return false;
            } else {
               if (!(input.getItem() instanceof ItemBedrockOreNew)) {
                  return false;
               }

               return ((ItemBedrockOreNew)input.getItem()).getGrade(input.getItemDamage())
                  == ((ItemBedrockOreNew)filter.getItem()).getGrade(filter.getItemDamage());
            }
         default:
            List<String> keys = ItemStackUtil.getOreDictNames(input);
            return keys.contains(mode);
      }
   }

   public void readFromNBT(NBTTagCompound nbt) {
      for (int i = 0; i < this.modes.length; i++) {
         if (nbt.hasKey("mode" + i)) {
            this.modes[i] = nbt.getString("mode" + i);
         } else {
            this.modes[i] = null;
         }
      }
   }

   public void writeToNBT(NBTTagCompound nbt) {
      for (int i = 0; i < this.modes.length; i++) {
         if (this.modes[i] != null) {
            nbt.setString("mode" + i, this.modes[i]);
         }
      }
   }

   public void serialize(ByteBuf buf) {
      for (int i = 0; i < this.modes.length; i++) {
         BufferUtil.writeString(buf, this.modes[i]);
      }
   }

   public void deserialize(ByteBuf buf) {
      for (int i = 0; i < this.modes.length; i++) {
         this.modes[i] = BufferUtil.readString(buf);
      }
   }

   public static String getLabel(String mode) {
      switch (mode) {
         case "exact":
            return EnumChatFormatting.YELLOW + "Item and meta match";
         case "wildcard":
            return EnumChatFormatting.YELLOW + "Item matches";
         case "bedrock":
            return EnumChatFormatting.YELLOW + "Item and bedrock grade match";
         default:
            return EnumChatFormatting.YELLOW + "Ore dict key matches: " + mode;
      }
   }
}
