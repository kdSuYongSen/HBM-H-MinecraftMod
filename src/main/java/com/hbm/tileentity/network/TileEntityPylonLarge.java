package com.hbm.tileentity.network;

import net.minecraft.util.Vec3;

public class TileEntityPylonLarge extends TileEntityPylonBase {
   @Override
   public TileEntityPylonBase.ConnectionType getConnectionType() {
      return TileEntityPylonBase.ConnectionType.QUAD;
   }

   @Override
   public Vec3[] getMountPos() {
      double topOff = 0.8125;
      double sideOff = 3.375;
      Vec3 vec = Vec3.createVectorHelper(sideOff, 0.0, 0.0);
      switch (this.getBlockMetadata() - 10) {
         case 2:
            vec.rotateAroundY(0.0F);
            break;
         case 3:
            vec.rotateAroundY((float) (Math.PI / 2));
            break;
         case 4:
            vec.rotateAroundY((float) (Math.PI / 4));
            break;
         case 5:
            vec.rotateAroundY((float) (Math.PI * 3.0 / 4.0));
      }

      return new Vec3[]{
         Vec3.createVectorHelper(0.5 + vec.xCoord, 11.5 + topOff, 0.5 + vec.zCoord),
         Vec3.createVectorHelper(0.5 + vec.xCoord, 11.5 - topOff, 0.5 + vec.zCoord),
         Vec3.createVectorHelper(0.5 - vec.xCoord, 11.5 + topOff, 0.5 - vec.zCoord),
         Vec3.createVectorHelper(0.5 - vec.xCoord, 11.5 - topOff, 0.5 - vec.zCoord)
      };
   }

   @Override
   public double getMaxWireLength() {
      return 100.0;
   }
}
