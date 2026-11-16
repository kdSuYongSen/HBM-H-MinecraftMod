package com.hbm.tileentity.network;

import api.hbm.energymk2.Nodespace;
import com.hbm.blocks.ModBlocks;
import com.hbm.util.fauxpointtwelve.BlockPos;
import com.hbm.util.fauxpointtwelve.DirPos;
import net.minecraft.block.Block;
import net.minecraft.util.Vec3;
import net.minecraftforge.common.util.ForgeDirection;

public class TileEntityPylonMedium extends TileEntityPylonBase {
   @Override
   public TileEntityPylonBase.ConnectionType getConnectionType() {
      return TileEntityPylonBase.ConnectionType.TRIPLE;
   }

   @Override
   public Vec3[] getMountPos() {
      ForgeDirection dir = ForgeDirection.getOrientation(this.getBlockMetadata() - 10);
      double height = 7.5;
      return new Vec3[]{
         Vec3.createVectorHelper(0.5, height, 0.5),
         Vec3.createVectorHelper(0.5 + dir.offsetX, height, 0.5 + dir.offsetZ),
         Vec3.createVectorHelper(0.5 + dir.offsetX * 2, height, 0.5 + dir.offsetZ * 2)
      };
   }

   @Override
   public double getMaxWireLength() {
      return 45.0;
   }

   @Override
   public boolean canConnect(ForgeDirection dir) {
      return this.hasTransformer() ? ForgeDirection.getOrientation(this.getBlockMetadata() - 10).getOpposite() == dir : false;
   }

   @Override
   public Nodespace.PowerNode createNode() {
      Nodespace.PowerNode node = new Nodespace.PowerNode(new BlockPos(super.xCoord, super.yCoord, super.zCoord))
         .setConnections(new DirPos(this.xCoord, this.yCoord, this.zCoord, ForgeDirection.UNKNOWN));

      for (int[] pos : this.connected) {
         node.addConnection(new DirPos(pos[0], pos[1], pos[2], ForgeDirection.UNKNOWN));
      }

      if (this.hasTransformer()) {
         ForgeDirection dir = ForgeDirection.getOrientation(this.getBlockMetadata() - 10).getOpposite();
         node.addConnection(new DirPos(this.xCoord + dir.offsetX, this.yCoord, this.zCoord + dir.offsetZ, dir));
      }

      return node;
   }

   public boolean hasTransformer() {
      Block block = this.getBlockType();
      return block == ModBlocks.red_pylon_medium_wood_transformer || block == ModBlocks.red_pylon_medium_steel_transformer;
   }
}
