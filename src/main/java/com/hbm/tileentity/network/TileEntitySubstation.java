package com.hbm.tileentity.network;

import api.hbm.energymk2.Nodespace;
import com.hbm.lib.Library;
import com.hbm.util.fauxpointtwelve.BlockPos;
import com.hbm.util.fauxpointtwelve.DirPos;
import net.minecraft.util.Vec3;
import net.minecraftforge.common.util.ForgeDirection;

public class TileEntitySubstation extends TileEntityPylonBase {
   @Override
   public TileEntityPylonBase.ConnectionType getConnectionType() {
      return TileEntityPylonBase.ConnectionType.QUAD;
   }

   @Override
   public Vec3[] getMountPos() {
      double topOff = 5.25;
      Vec3 vec = Vec3.createVectorHelper(1.0, 0.0, 0.0);
      switch (this.getBlockMetadata() - 10) {
         case 2:
            vec.rotateAroundY(0.0F);
            break;
         case 3:
            vec.rotateAroundY(0.0F);
            break;
         case 4:
            vec.rotateAroundY((float) (Math.PI / 2));
            break;
         case 5:
            vec.rotateAroundY((float) (Math.PI / 2));
      }

      return new Vec3[]{
         Vec3.createVectorHelper(0.5 + vec.xCoord * 0.5, topOff, 0.5 + vec.zCoord * 0.5),
         Vec3.createVectorHelper(0.5 + vec.xCoord * 1.5, topOff, 0.5 + vec.zCoord * 1.5),
         Vec3.createVectorHelper(0.5 - vec.xCoord * 0.5, topOff, 0.5 - vec.zCoord * 0.5),
         Vec3.createVectorHelper(0.5 - vec.xCoord * 1.5, topOff, 0.5 - vec.zCoord * 1.5)
      };
   }

   @Override
   public Vec3 getConnectionPoint() {
      return Vec3.createVectorHelper(this.xCoord + 0.5, this.yCoord + 5.25, this.zCoord + 0.5);
   }

   @Override
   public double getMaxWireLength() {
      return 20.0;
   }

   @Override
   public Nodespace.PowerNode createNode() {
      Nodespace.PowerNode node = new Nodespace.PowerNode(
            new BlockPos(super.xCoord, super.yCoord, super.zCoord),
            new BlockPos(super.xCoord + 1, super.yCoord, super.zCoord + 1),
            new BlockPos(super.xCoord + 1, super.yCoord, super.zCoord - 1),
            new BlockPos(super.xCoord - 1, super.yCoord, super.zCoord + 1),
            new BlockPos(super.xCoord - 1, super.yCoord, super.zCoord - 1)
         )
         .setConnections(
            new DirPos(this.xCoord, this.yCoord, this.zCoord, ForgeDirection.UNKNOWN),
            new DirPos(this.xCoord + 2, this.yCoord, this.zCoord - 1, Library.POS_X),
            new DirPos(this.xCoord + 2, this.yCoord, this.zCoord + 1, Library.POS_X),
            new DirPos(this.xCoord - 2, this.yCoord, this.zCoord - 1, Library.NEG_X),
            new DirPos(this.xCoord - 2, this.yCoord, this.zCoord + 1, Library.NEG_X),
            new DirPos(this.xCoord - 1, this.yCoord, this.zCoord + 2, Library.POS_Z),
            new DirPos(this.xCoord + 1, this.yCoord, this.zCoord + 2, Library.POS_Z),
            new DirPos(this.xCoord - 1, this.yCoord, this.zCoord - 2, Library.NEG_Z),
            new DirPos(this.xCoord + 1, this.yCoord, this.zCoord - 2, Library.NEG_Z)
         );

      for (int[] pos : this.connected) {
         node.addConnection(new DirPos(pos[0], pos[1], pos[2], ForgeDirection.UNKNOWN));
      }

      return node;
   }
}
