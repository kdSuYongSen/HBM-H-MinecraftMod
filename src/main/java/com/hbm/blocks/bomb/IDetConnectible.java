package com.hbm.blocks.bomb;

import net.minecraft.block.Block;
import net.minecraft.world.IBlockAccess;
import net.minecraftforge.common.util.ForgeDirection;

public interface IDetConnectible {
   default boolean canConnectToDetCord(IBlockAccess world, int x, int y, int z, ForgeDirection dir) {
      return true;
   }

   static boolean isConnectible(IBlockAccess world, int x, int y, int z, ForgeDirection dir) {
      Block b = world.getBlock(x, y, z);
      return b instanceof IDetConnectible ? ((IDetConnectible)b).canConnectToDetCord(world, x, y, z, dir) : false;
   }
}
