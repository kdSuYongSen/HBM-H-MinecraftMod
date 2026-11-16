package com.hbm.items.tool;

import com.hbm.util.fauxpointtwelve.BlockPos;
import java.util.List;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.EnumChatFormatting;
import net.minecraft.world.World;

public abstract class ItemCoordinateBase extends Item {
   public static BlockPos getPosition(ItemStack stack) {
      return stack.hasTagCompound()
         ? new BlockPos(stack.stackTagCompound.getInteger("posX"), stack.stackTagCompound.getInteger("posY"), stack.stackTagCompound.getInteger("posZ"))
         : null;
   }

   public boolean onItemUse(ItemStack stack, EntityPlayer player, World world, int x, int y, int z, int side, float fX, float fY, float fZ) {
      if (this.canGrabCoordinateHere(world, x, y, z)) {
         if (!world.isRemote) {
            BlockPos pos = this.getCoordinates(world, x, y, z);
            if (!stack.hasTagCompound()) {
               stack.stackTagCompound = new NBTTagCompound();
            }

            stack.stackTagCompound.setInteger("posX", pos.getX());
            if (this.includeY()) {
               stack.stackTagCompound.setInteger("posY", pos.getY());
            }

            stack.stackTagCompound.setInteger("posZ", pos.getZ());
            this.onTargetSet(world, pos.getX(), pos.getY(), pos.getZ(), player);
         }

         return true;
      } else {
         return false;
      }
   }

   public abstract boolean canGrabCoordinateHere(World var1, int var2, int var3, int var4);

   public boolean includeY() {
      return true;
   }

   public BlockPos getCoordinates(World world, int x, int y, int z) {
      return new BlockPos(x, y, z);
   }

   public void onTargetSet(World world, int x, int y, int z, EntityPlayer player) {
   }

   public void addInformation(ItemStack stack, EntityPlayer player, List list, boolean bool) {
      if (stack.hasTagCompound()) {
         list.add("X: " + stack.stackTagCompound.getInteger("posX"));
         if (this.includeY()) {
            list.add("Y: " + stack.stackTagCompound.getInteger("posY"));
         }

         list.add("Z: " + stack.stackTagCompound.getInteger("posZ"));
      } else {
         list.add(EnumChatFormatting.RED + "No position set!");
      }
   }
}
