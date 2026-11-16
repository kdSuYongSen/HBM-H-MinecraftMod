package com.hbm.tileentity;

import com.hbm.util.CompatExternal;
import java.util.ArrayList;
import net.minecraft.block.Block;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.world.World;

public interface IPersistentNBT {
   String NBT_PERSISTENT_KEY = "persistent";

   void writeNBT(NBTTagCompound var1);

   void readNBT(NBTTagCompound var1);

   default ArrayList<ItemStack> getDrops(Block b) {
      ArrayList<ItemStack> list = new ArrayList<>();
      ItemStack stack = new ItemStack(b);
      NBTTagCompound data = new NBTTagCompound();
      this.writeNBT(data);
      if (!data.hasNoTags()) {
         stack.stackTagCompound = data;
      }

      list.add(stack);
      return list;
   }

   static ArrayList<ItemStack> getDrops(World world, int x, int y, int z, Block b) {
      TileEntity tile = CompatExternal.getCoreFromPos(world, x, y, z);
      return tile instanceof IPersistentNBT ? ((IPersistentNBT)tile).getDrops(b) : new ArrayList<>();
   }

   static void restoreData(World world, int x, int y, int z, ItemStack stack) {
      try {
         if (!stack.hasTagCompound()) {
            return;
         }

         TileEntity tile = world.getTileEntity(x, y, z);
         if (!(tile instanceof IPersistentNBT)) {
            return;
         }

         IPersistentNBT persistent = (IPersistentNBT)tile;
         persistent.readNBT(stack.stackTagCompound);
      } catch (Exception var7) {
         var7.printStackTrace();
      }
   }
}
