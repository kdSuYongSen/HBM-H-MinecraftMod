package com.hbm.tileentity.machine.pile;

import com.hbm.handler.neutron.NeutronNodeWorld;
import com.hbm.handler.neutron.PileNeutronHandler;
import com.hbm.util.fauxpointtwelve.BlockPos;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.Vec3;

@Deprecated
public abstract class TileEntityPileBase extends TileEntity {
   public abstract void updateEntity();

   public void invalidate() {
      super.invalidate();
      NeutronNodeWorld.removeNode(this.worldObj, new BlockPos(this));
   }

   public void onChunkUnload() {
      super.onChunkUnload();
      NeutronNodeWorld.removeNode(this.worldObj, new BlockPos(this));
   }

   protected void castRay(int flux) {
      BlockPos pos = new BlockPos(this);
      if (flux == 0) {
         NeutronNodeWorld.removeNode(this.worldObj, pos);
      } else {
         NeutronNodeWorld.StreamWorld streamWorld = NeutronNodeWorld.getOrAddWorld(this.worldObj);
         PileNeutronHandler.PileNeutronNode node = (PileNeutronHandler.PileNeutronNode)streamWorld.getNode(pos);
         if (node == null) {
            node = PileNeutronHandler.makeNode(streamWorld, this);
            streamWorld.addNode(node);
         }

         Vec3 neutronVector = Vec3.createVectorHelper(1.0, 0.0, 0.0);
         neutronVector.rotateAroundZ((float)((Math.PI * 2) * this.worldObj.rand.nextDouble()));
         neutronVector.rotateAroundY((float)((Math.PI * 2) * this.worldObj.rand.nextDouble()));
         neutronVector.rotateAroundX((float)((Math.PI * 2) * this.worldObj.rand.nextDouble()));
         new PileNeutronHandler.PileNeutronStream(node, neutronVector, flux);
      }
   }
}
