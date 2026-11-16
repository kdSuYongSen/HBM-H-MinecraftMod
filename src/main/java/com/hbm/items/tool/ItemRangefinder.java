package com.hbm.items.tool;

import com.hbm.packet.PacketDispatcher;
import com.hbm.packet.toclient.PlayerInformPacket;
import com.hbm.util.ChatBuilder;
import com.hbm.util.Vec3NT;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.EnumChatFormatting;
import net.minecraft.util.MovingObjectPosition;
import net.minecraft.util.MovingObjectPosition.MovingObjectType;
import net.minecraft.world.World;

public class ItemRangefinder extends Item {
   public static final int META_POLARIZED = 1;

   public ItemStack onItemRightClick(ItemStack stack, World world, EntityPlayer player) {
      if (world.isRemote) {
         return stack;
      } else {
         Vec3NT start = new Vec3NT(player.posX, player.posY + player.eyeHeight, player.posZ);
         Vec3NT startOriginal = new Vec3NT(start);
         Vec3NT end = new Vec3NT(start).add(new Vec3NT(player.getLookVec()).multiply(300.0));
         MovingObjectPosition mop = world.func_147447_a(start, end, false, true, false);
         if (mop != null && mop.typeOfHit == MovingObjectType.BLOCK) {
            double dist = startOriginal.distanceTo(mop.hitVec);
            String msg = (int)(dist * 10.0) / 10.0 + "m";
            if (stack.getItemDamage() == 1) {
               msg = EnumChatFormatting.LIGHT_PURPLE + msg + EnumChatFormatting.RESET;
            }

            PacketDispatcher.wrapper.sendTo(new PlayerInformPacket(ChatBuilder.start(msg).flush(), 8, 5000), (EntityPlayerMP)player);
         }

         return stack;
      }
   }

   public String getItemStackDisplayName(ItemStack stack) {
      String name = super.getItemStackDisplayName(stack);
      if (stack.getItemDamage() == 1) {
         name = EnumChatFormatting.LIGHT_PURPLE + name + EnumChatFormatting.RESET;
      }

      return name;
   }
}
