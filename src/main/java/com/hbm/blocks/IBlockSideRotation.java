package com.hbm.blocks;

import cpw.mods.fml.client.registry.RenderingRegistry;
import net.minecraft.world.IBlockAccess;

public interface IBlockSideRotation {
   int renderID = RenderingRegistry.getNextAvailableRenderId();

   int getRotationFromSide(IBlockAccess var1, int var2, int var3, int var4, int var5);

   static int getRenderType() {
      return renderID;
   }

   static int topToBottom(int topRotation) {
      switch (topRotation) {
         case 1:
            return 2;
         case 2:
            return 1;
         default:
            return topRotation;
      }
   }

   static boolean isOpposite(int from, int to) {
      switch (from) {
         case 0:
            return to == 1;
         case 1:
            return to == 0;
         case 2:
            return to == 3;
         case 3:
            return to == 2;
         case 4:
            return to == 5;
         case 5:
            return to == 4;
         default:
            return false;
      }
   }
}
