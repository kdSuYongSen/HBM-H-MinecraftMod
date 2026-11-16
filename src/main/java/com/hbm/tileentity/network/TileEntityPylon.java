package com.hbm.tileentity.network;

import api.hbm.energymk2.Nodespace;
import com.hbm.lib.Library;
import com.hbm.util.fauxpointtwelve.BlockPos;
import com.hbm.util.fauxpointtwelve.DirPos;
import net.minecraft.util.Vec3;
import net.minecraftforge.common.util.ForgeDirection;

public class TileEntityPylon extends TileEntityPylonBase {
   @Override
   public void updateEntity() {
      if (!this.worldObj.isRemote && this.getBlockMetadata() == 0) {
         this.worldObj.setBlockMetadataWithNotify(this.xCoord, this.yCoord, this.zCoord, 12, 3);
      }

      super.updateEntity();
   }

   @Override
   public TileEntityPylonBase.ConnectionType getConnectionType() {
      return TileEntityPylonBase.ConnectionType.SINGLE;
   }

   @Override
   public Vec3[] getMountPos() {
      return new Vec3[]{Vec3.createVectorHelper(0.5, 5.5, 0.5)};
   }

   @Override
   public double getMaxWireLength() {
      return 25.0;
   }

   @Override
   public boolean canConnect(ForgeDirection dir) {
      return dir != ForgeDirection.DOWN;
   }

   @Override
   public Nodespace.PowerNode createNode() {
      Nodespace.PowerNode node = new Nodespace.PowerNode(new BlockPos(super.xCoord, super.yCoord, super.zCoord))
         .setConnections(
            new DirPos(this.xCoord, this.yCoord, this.zCoord, ForgeDirection.UNKNOWN),
            new DirPos(this.xCoord + 1, this.yCoord, this.zCoord, Library.POS_X),
            new DirPos(this.xCoord - 1, this.yCoord, this.zCoord, Library.NEG_X),
            new DirPos(this.xCoord, this.yCoord, this.zCoord + 1, Library.POS_Z),
            new DirPos(this.xCoord, this.yCoord, this.zCoord - 1, Library.NEG_Z)
         );

      for (int[] pos : this.connected) {
         node.addConnection(new DirPos(pos[0], pos[1], pos[2], ForgeDirection.UNKNOWN));
      }

      return node;
   }
}
