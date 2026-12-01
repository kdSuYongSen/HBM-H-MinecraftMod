// 移植自 HBM: Space 1.0.27_X5645_H261: com/hbm/items/weapon/ItemCustomRocket.java（1:1，仅重写包名）
package com.hbm.hashup.space.items.weapon;

import com.hbm.hashup.space.handler.RocketStruct;
import com.hbm.items.ISatChip;
import com.hbm.items.ModItems;
import com.hbm.util.i18n.I18nUtil;
import java.util.List;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.EnumChatFormatting;
import com.hbm.hashup.space.content.SpaceItems;

public class ItemCustomRocket extends Item implements ISatChip {
   public static ItemStack build(RocketStruct rocket) {
      ItemStack stack = new ItemStack(SpaceItems.rocket_custom);
      stack.stackTagCompound = new NBTTagCompound();
      rocket.writeToNBT(stack.stackTagCompound);
      return stack;
   }

   public static ItemStack build(RocketStruct rocket, boolean hasFuel) {
      ItemStack stack = build(rocket);
      setFuel(stack, hasFuel);
      return stack;
   }

   public static RocketStruct get(ItemStack stack) {
      return stack != null && stack.getItem() instanceof ItemCustomRocket && stack.stackTagCompound != null
         ? RocketStruct.readFromNBT(stack.stackTagCompound)
         : null;
   }

   public static boolean hasFuel(ItemStack stack) {
      return stack != null && stack.stackTagCompound != null ? stack.stackTagCompound.getBoolean("hasFuel") : false;
   }

   public static void setFuel(ItemStack stack, boolean hasFuel) {
      if (stack != null) {
         if (stack.stackTagCompound == null) {
            stack.stackTagCompound = new NBTTagCompound();
         }

         stack.stackTagCompound.setBoolean("hasFuel", hasFuel);
      }
   }

   public void addInformation(ItemStack stack, EntityPlayer player, List list, boolean bool) {
      RocketStruct rocket = get(stack);
      if (rocket != null) {
         list.add(EnumChatFormatting.BOLD + "Payload: " + EnumChatFormatting.GRAY + I18nUtil.resolveKey(rocket.capsule.part.getUnlocalizedName() + ".name"));
         list.add(EnumChatFormatting.BOLD + "Stages: " + EnumChatFormatting.GRAY + rocket.stages.size());
         if (hasFuel(stack)) {
            list.add(EnumChatFormatting.GRAY + "Is fully fueled");
         }

         if (this.getFreq(stack) != 0) {
            list.add(EnumChatFormatting.BOLD + "Satellite Frequency: " + EnumChatFormatting.GRAY + this.getFreq(stack));
         }
      }
   }
}
