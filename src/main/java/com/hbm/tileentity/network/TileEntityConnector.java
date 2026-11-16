package com.hbm.tileentity.network;

import api.hbm.energymk2.Nodespace;
import com.hbm.util.fauxpointtwelve.BlockPos;
import com.hbm.util.fauxpointtwelve.DirPos;
import net.minecraft.util.Vec3;
import net.minecraftforge.common.util.ForgeDirection;

public class TileEntityConnector extends TileEntityPylonBase {
   @Override
   public TileEntityPylonBase.ConnectionType getConnectionType() {
      return TileEntityPylonBase.ConnectionType.SINGLE;
   }

   @Override
   public Vec3[] getMountPos() {
      return new Vec3[]{Vec3.createVectorHelper(0.5, 0.5, 0.5)};
   }

   @Override
   public double getMaxWireLength() {
      return 10.0;
   }

   @Override
   public Nodespace.PowerNode createNode() {
      ForgeDirection dir = ForgeDirection.getOrientation(this.getBlockMetadata()).getOpposite();
      Nodespace.PowerNode node = new Nodespace.PowerNode(new BlockPos(super.xCoord, super.yCoord, super.zCoord))
         .setConnections(
            new DirPos(this.xCoord, this.yCoord, this.zCoord, ForgeDirection.UNKNOWN),
            new DirPos(this.xCoord + dir.offsetX, this.yCoord + dir.offsetY, this.zCoord + dir.offsetZ, dir)
         );

      for (int[] pos : this.connected) {
         node.addConnection(new DirPos(pos[0], pos[1], pos[2], ForgeDirection.UNKNOWN));
      }

      return node;
   }

   @Override
   public boolean canConnect(ForgeDirection dir) {
      return ForgeDirection.getOrientation(this.getBlockMetadata()).getOpposite() == dir;
   }
}
