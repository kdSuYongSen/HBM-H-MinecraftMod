package com.hbm.tileentity.network;

import api.hbm.fluidmk2.FluidNode;
import api.hbm.fluidmk2.IFluidPipeMK2;
import com.hbm.inventory.fluid.FluidType;
import com.hbm.inventory.fluid.Fluids;
import com.hbm.uninos.UniNodespace;
import com.hbm.util.fauxpointtwelve.BlockPos;
import net.minecraftforge.common.util.ForgeDirection;

public class TileEntityPipeExhaustAnchor extends TileEntityPipelineBase implements IFluidPipeMK2 {
   protected FluidNode[] nodes = new FluidNode[3];
   protected FluidType[] smokes = new FluidType[]{Fluids.SMOKE, Fluids.SMOKE_LEADED, Fluids.SMOKE_POISON};

   @Override
   public TileEntityPipelineBase.NetworkType getNetworkType() {
      return TileEntityPipelineBase.NetworkType.EXHAUST;
   }

   @Override
   public FluidNode createNode(FluidType type) {
      return this.initNode(new FluidNode(type.getNetworkProvider(), new BlockPos(this.xCoord, this.yCoord, this.zCoord)));
   }

   @Override
   public boolean canConnect(FluidType type, ForgeDirection dir) {
      return this.getOppositeDir() == dir && (type == Fluids.SMOKE || type == Fluids.SMOKE_LEADED || type == Fluids.SMOKE_POISON);
   }

   public void updateEntity() {
      if (!this.worldObj.isRemote) {
         for (int i = 0; i < this.smokes.length; i++) {
            this.updateNode(i);
         }
      }
   }

   @Override
   protected void addNodeConnection(int x, int y, int z) {
      for (int i = 0; i < this.smokes.length; i++) {
         this.updateNode(i);
         this.linkNode(this.nodes[i], x, y, z);
      }
   }

   @Override
   protected void destroyNode(int x, int y, int z) {
      for (int i = 0; i < this.smokes.length; i++) {
         UniNodespace.destroyNode(this.worldObj, x, y, z, this.smokes[i].getNetworkProvider());
      }
   }

   private void updateNode(int i) {
      this.nodes[i] = this.ensureNode(this.nodes[i], this.smokes[i].getNetworkProvider(), () -> this.createNode(this.smokes[i]));
   }
}
