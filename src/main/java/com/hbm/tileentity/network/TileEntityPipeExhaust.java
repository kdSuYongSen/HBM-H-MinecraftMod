package com.hbm.tileentity.network;

import api.hbm.fluidmk2.FluidNode;
import api.hbm.fluidmk2.IFluidPipeMK2;
import com.hbm.inventory.fluid.FluidType;
import com.hbm.inventory.fluid.Fluids;
import com.hbm.uninos.UniNodespace;
import net.minecraft.tileentity.TileEntity;
import net.minecraftforge.common.util.ForgeDirection;

public class TileEntityPipeExhaust extends TileEntity implements IFluidPipeMK2 {
   protected FluidNode[] nodes = new FluidNode[3];
   protected FluidType[] smokes = new FluidType[]{Fluids.SMOKE, Fluids.SMOKE_LEADED, Fluids.SMOKE_POISON};

   public FluidType[] getSmokes() {
      return this.smokes;
   }

   public void updateEntity() {
      if (!this.worldObj.isRemote) {
         for (int i = 0; i < this.getSmokes().length; i++) {
            if (this.nodes[i] == null || this.nodes[i].expired) {
               this.nodes[i] = (FluidNode)UniNodespace.getNode(this.worldObj, this.xCoord, this.yCoord, this.zCoord, this.getSmokes()[i].getNetworkProvider());
               if (this.nodes[i] == null || this.nodes[i].expired) {
                  this.nodes[i] = this.createNode(this.getSmokes()[i]);
                  UniNodespace.createNode(this.worldObj, this.nodes[i]);
               }
            }
         }
      }
   }

   public void invalidate() {
      super.invalidate();
      if (!this.worldObj.isRemote) {
         for (int i = 0; i < this.getSmokes().length; i++) {
            if (this.nodes[i] != null) {
               UniNodespace.destroyNode(this.worldObj, this.xCoord, this.yCoord, this.zCoord, this.getSmokes()[i].getNetworkProvider());
            }
         }
      }
   }

   @Override
   public boolean canConnect(FluidType type, ForgeDirection dir) {
      return dir != ForgeDirection.UNKNOWN && (type == Fluids.SMOKE || type == Fluids.SMOKE_LEADED || type == Fluids.SMOKE_POISON);
   }
}
