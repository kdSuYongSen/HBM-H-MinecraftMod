package com.hbm.tileentity;

import com.hbm.lib.Library;
import net.minecraftforge.common.util.ForgeDirection;

public class TilePortShapes {
   public static TilePort.PortDef[] around(int x, int y, int z) {
      return new TilePort.PortDef[]{TilePort.PortDef.make(x, y, z, ForgeDirection.VALID_DIRECTIONS)};
   }

   public static TilePort.PortDef[] mixer(int x, int y, int z) {
      return new TilePort.PortDef[]{
         TilePort.PortDef.make(x, y, z, Library.POS_X, Library.NEG_X, Library.POS_Z, Library.NEG_Z, Library.NEG_Y),
         TilePort.PortDef.make(x, y + 2, z, Library.POS_Y)
      };
   }

   public static TilePort.PortDef[] horizontal(int x, int y, int z) {
      return new TilePort.PortDef[]{TilePort.PortDef.make(x, y, z, Library.POS_X, Library.NEG_X, Library.POS_Z, Library.NEG_Z, Library.NEG_Y)};
   }

   public static TilePort.PortDef[] assembler(int x, int y, int z) {
      return new TilePort.PortDef[]{
         TilePort.PortDef.make(x - 1, y, z - 1, Library.NEG_X, Library.NEG_Z),
         TilePort.PortDef.make(x + 0, y, z - 1, Library.NEG_Z),
         TilePort.PortDef.make(x + 1, y, z - 1, Library.POS_X, Library.NEG_Z),
         TilePort.PortDef.make(x + 1, y, z + 0, Library.POS_X),
         TilePort.PortDef.make(x + 1, y, z + 1, Library.POS_X, Library.POS_Z),
         TilePort.PortDef.make(x + 0, y, z + 1, Library.POS_Z),
         TilePort.PortDef.make(x - 1, y, z + 1, Library.NEG_X, Library.POS_Z),
         TilePort.PortDef.make(x - 1, y, z + 0, Library.NEG_X)
      };
   }

   public static TilePort.PortDef[] purex(int x, int y, int z) {
      return new TilePort.PortDef[]{
         TilePort.PortDef.make(x + 2, y, z - 1, Library.POS_X),
         TilePort.PortDef.make(x + 2, y, z + 0, Library.POS_X),
         TilePort.PortDef.make(x + 2, y, z + 1, Library.POS_X),
         TilePort.PortDef.make(x + 2, y, z + 2, Library.POS_X, Library.POS_Z),
         TilePort.PortDef.make(x + 1, y, z + 2, Library.POS_Z),
         TilePort.PortDef.make(x + 0, y, z + 2, Library.POS_Z),
         TilePort.PortDef.make(x - 1, y, z + 2, Library.POS_Z),
         TilePort.PortDef.make(x - 2, y, z + 2, Library.NEG_X, Library.POS_Z),
         TilePort.PortDef.make(x - 2, y, z + 1, Library.NEG_X),
         TilePort.PortDef.make(x - 2, y, z + 0, Library.NEG_X),
         TilePort.PortDef.make(x - 2, y, z - 1, Library.NEG_X),
         TilePort.PortDef.make(x - 2, y, z - 2, Library.NEG_X, Library.NEG_Z),
         TilePort.PortDef.make(x - 1, y, z - 2, Library.NEG_Z),
         TilePort.PortDef.make(x + 0, y, z - 2, Library.NEG_Z),
         TilePort.PortDef.make(x + 1, y, z - 2, Library.NEG_Z),
         TilePort.PortDef.make(x + 2, y, z - 2, Library.POS_X, Library.NEG_Z)
      };
   }

   public static TilePort.PortDef[] comboven(int x, int y, int z) {
      return new TilePort.PortDef[]{
         TilePort.PortDef.make(x - 1, y, z - 1, Library.NEG_X, Library.NEG_Z),
         TilePort.PortDef.make(x + 0, y, z - 1, Library.NEG_Z),
         TilePort.PortDef.make(x + 1, y, z - 1, Library.POS_X, Library.NEG_Z),
         TilePort.PortDef.make(x + 1, y, z + 0, Library.POS_X),
         TilePort.PortDef.make(x + 1, y, z + 1, Library.POS_X, Library.POS_Z),
         TilePort.PortDef.make(x + 0, y, z + 1, Library.POS_Z),
         TilePort.PortDef.make(x - 1, y, z + 1, Library.NEG_X, Library.POS_Z),
         TilePort.PortDef.make(x - 1, y, z + 0, Library.NEG_X),
         TilePort.PortDef.make(x - 1, y + 1, z - 1, Library.NEG_X, Library.NEG_Z),
         TilePort.PortDef.make(x + 0, y + 1, z - 1, Library.NEG_Z),
         TilePort.PortDef.make(x + 1, y + 1, z - 1, Library.POS_X, Library.NEG_Z),
         TilePort.PortDef.make(x + 1, y + 1, z + 0, Library.POS_X),
         TilePort.PortDef.make(x + 1, y + 1, z + 1, Library.POS_X, Library.POS_Z),
         TilePort.PortDef.make(x + 0, y + 1, z + 1, Library.POS_Z),
         TilePort.PortDef.make(x - 1, y + 1, z + 1, Library.NEG_X, Library.POS_Z),
         TilePort.PortDef.make(x - 1, y + 1, z + 0, Library.NEG_X)
      };
   }

   public static TilePort.PortDef[] refinery(int x, int y, int z) {
      return new TilePort.PortDef[]{
         TilePort.PortDef.make(x - 1, y, z - 1, Library.NEG_X, Library.NEG_Z),
         TilePort.PortDef.make(x + 1, y, z - 1, Library.POS_X, Library.NEG_Z),
         TilePort.PortDef.make(x + 1, y, z + 1, Library.POS_X, Library.POS_Z),
         TilePort.PortDef.make(x - 1, y, z + 1, Library.NEG_X, Library.POS_Z)
      };
   }

   public static TilePort.PortDef[] flare(int x, int y, int z) {
      return new TilePort.PortDef[]{
         TilePort.PortDef.make(x + 0, y, z - 1, Library.NEG_Z),
         TilePort.PortDef.make(x + 1, y, z + 0, Library.POS_X),
         TilePort.PortDef.make(x + 0, y, z + 1, Library.POS_Z),
         TilePort.PortDef.make(x - 1, y, z + 0, Library.NEG_X)
      };
   }

   public static TilePort.PortDef[] solderer(int x, int y, int z, int meta) {
      ForgeDirection dir = ForgeDirection.getOrientation(meta - 10);
      ForgeDirection rot = dir.getRotation(ForgeDirection.UP);
      return new TilePort.PortDef[]{
         TilePort.PortDef.make(x, y, z, dir, rot.getOpposite()),
         TilePort.PortDef.make(x + rot.offsetX, y, z + rot.offsetZ, dir, rot),
         TilePort.PortDef.make(x - dir.offsetX, y, z - dir.offsetZ, dir.getOpposite(), rot.getOpposite()),
         TilePort.PortDef.make(x - dir.offsetX + rot.offsetX, y, z - dir.offsetZ + rot.offsetZ, dir.getOpposite(), rot)
      };
   }

   public static TilePort.PortDef[] condenser(int x, int y, int z, int meta) {
      ForgeDirection dir = ForgeDirection.getOrientation(meta - 10);
      ForgeDirection rot = dir.getRotation(ForgeDirection.UP);
      return new TilePort.PortDef[]{
         TilePort.PortDef.make(x + rot.offsetX * 3, y + 1, z + rot.offsetZ * 3, rot),
         TilePort.PortDef.make(x - rot.offsetX * 3, y + 1, z - rot.offsetZ * 3, rot.getOpposite()),
         TilePort.PortDef.make(x + dir.offsetX - rot.offsetX, y + 1, z + dir.offsetZ - rot.offsetZ, dir),
         TilePort.PortDef.make(x + dir.offsetX + rot.offsetX, y + 1, z + dir.offsetZ + rot.offsetZ, dir),
         TilePort.PortDef.make(x - dir.offsetX - rot.offsetX, y + 1, z - dir.offsetZ - rot.offsetZ, dir.getOpposite()),
         TilePort.PortDef.make(x - dir.offsetX + rot.offsetX, y + 1, z - dir.offsetZ + rot.offsetZ, dir.getOpposite())
      };
   }

   public static TilePort.PortDef[] auxTower(int x, int y, int z) {
      return new TilePort.PortDef[]{
         TilePort.PortDef.make(x + 0, y, z - 2, Library.NEG_Z),
         TilePort.PortDef.make(x + 2, y, z + 0, Library.POS_X),
         TilePort.PortDef.make(x + 0, y, z + 2, Library.POS_Z),
         TilePort.PortDef.make(x - 2, y, z + 0, Library.NEG_X)
      };
   }

   public static TilePort.PortDef[] bigTower(int x, int y, int z) {
      return new TilePort.PortDef[]{
         TilePort.PortDef.make(x - 3, y, z - 4, Library.NEG_Z),
         TilePort.PortDef.make(x + 0, y, z - 4, Library.NEG_Z),
         TilePort.PortDef.make(x + 3, y, z - 4, Library.NEG_Z),
         TilePort.PortDef.make(x + 4, y, z - 3, Library.POS_X),
         TilePort.PortDef.make(x + 4, y, z + 0, Library.POS_X),
         TilePort.PortDef.make(x + 4, y, z + 3, Library.POS_X),
         TilePort.PortDef.make(x - 3, y, z + 4, Library.POS_Z),
         TilePort.PortDef.make(x + 0, y, z + 4, Library.POS_Z),
         TilePort.PortDef.make(x + 3, y, z + 4, Library.POS_Z),
         TilePort.PortDef.make(x - 4, y, z - 3, Library.NEG_X),
         TilePort.PortDef.make(x - 4, y, z + 0, Library.NEG_X),
         TilePort.PortDef.make(x - 4, y, z + 3, Library.NEG_X)
      };
   }

   public static TilePort.PortDef[] liquefactor(int x, int y, int z) {
      return new TilePort.PortDef[]{
         TilePort.PortDef.make(x, y + 3, z, Library.POS_Y),
         TilePort.PortDef.make(x, y, z, Library.NEG_Y),
         TilePort.PortDef.make(x + 1, y + 1, z, Library.POS_X),
         TilePort.PortDef.make(x - 1, y + 1, z, Library.NEG_X),
         TilePort.PortDef.make(x, y + 1, z + 1, Library.POS_Z),
         TilePort.PortDef.make(x, y + 1, z - 1, Library.NEG_Z)
      };
   }
}
