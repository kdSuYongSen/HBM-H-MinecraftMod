package com.hbm.render.block.ct;

import net.minecraft.block.Block;
import net.minecraft.util.IIcon;
import net.minecraft.world.IBlockAccess;
import net.minecraftforge.common.util.ForgeDirection;

public class CTContext {
   public static CTContext.CTFace[] faces;
   public static int[][][] access = new int[][][]{
      lcfs(ForgeDirection.SOUTH, ForgeDirection.WEST),
      lcfs(ForgeDirection.NORTH, ForgeDirection.WEST),
      lcfs(ForgeDirection.UP, ForgeDirection.EAST),
      lcfs(ForgeDirection.UP, ForgeDirection.WEST),
      lcfs(ForgeDirection.UP, ForgeDirection.NORTH),
      lcfs(ForgeDirection.UP, ForgeDirection.SOUTH)
   };

   private static int[][] lcfs(ForgeDirection up, ForgeDirection left) {
      ForgeDirection down = up.getOpposite();
      ForgeDirection right = left.getOpposite();
      return new int[][]{cfs(up, left), cfs(up), cfs(up, right), cfs(left), cfs(right), cfs(down, left), cfs(down), cfs(down, right)};
   }

   private static int[] cfs(ForgeDirection... dirs) {
      int x = 0;
      int y = 0;
      int z = 0;

      for (ForgeDirection dir : dirs) {
         x += dir.offsetX;
         y += dir.offsetY;
         z += dir.offsetZ;
      }

      return new int[]{x, y, z};
   }

   public static void loadContext(IBlockAccess world, int x, int y, int z, Block block) {
      faces = new CTContext.CTFace[6];

      for (int i = 0; i < 6; i++) {
         boolean[] cons = new boolean[8];
         int[][] dirs = access[i];

         for (int j = 0; j < 8; j++) {
            int[] coord = dirs[j];
            Block neighbor = world.getBlock(x + coord[0], y + coord[1], z + coord[2]);
            if (((IBlockCT)block).canConnect(world, x + coord[0], y + coord[1], z + coord[2], neighbor)) {
               cons[j] = true;
            }
         }

         int itl = 0 | cornerType(cons[3], cons[0], cons[1]);
         int itr = 1 | cornerType(cons[4], cons[2], cons[1]);
         int ibl = 2 | cornerType(cons[3], cons[5], cons[6]);
         int ibr = 3 | cornerType(cons[4], cons[7], cons[6]);
         faces[i] = new CTContext.CTFace(world, x, y, z, i, (IBlockCT)block, itl, itr, ibl, ibr);
      }
   }

   public static int cornerType(boolean hor, boolean corner, boolean vert) {
      if (vert && hor && corner) {
         return 4;
      } else if (vert && hor) {
         return 8;
      } else if (vert) {
         return 16;
      } else {
         return hor ? 12 : 0;
      }
   }

   public static boolean isContextLoaded() {
      return faces != null;
   }

   public static void dropContext() {
      faces = null;
   }

   public static class CTFace {
      IBlockAccess world;
      int x;
      int y;
      int z;
      int side;
      IBlockCT ct;
      int index_tl;
      int index_tr;
      int index_bl;
      int index_br;

      public CTFace() {
      }

      public CTFace(IBlockAccess world, int x, int y, int z, int side, IBlockCT block, int i, int j, int k, int l) {
         this.world = world;
         this.x = x;
         this.y = y;
         this.z = z;
         this.side = side;
         this.ct = block;
         this.index_tl = i;
         this.index_tr = j;
         this.index_bl = k;
         this.index_br = l;
      }

      public IIcon getTopLeft() {
         return this.ct.getFragments(this.world, this.x, this.y, this.z, this.side)[this.index_tl];
      }

      public IIcon getTopRight() {
         return this.ct.getFragments(this.world, this.x, this.y, this.z, this.side)[this.index_tr];
      }

      public IIcon getBottomLeft() {
         return this.ct.getFragments(this.world, this.x, this.y, this.z, this.side)[this.index_bl];
      }

      public IIcon getBottomRight() {
         return this.ct.getFragments(this.world, this.x, this.y, this.z, this.side)[this.index_br];
      }
   }
}
