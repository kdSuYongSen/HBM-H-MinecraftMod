package com.hbm.tileentity.machine.rbmk;

import com.hbm.handler.neutron.NeutronNodeWorld;
import com.hbm.handler.neutron.RBMKNeutronHandler;
import com.hbm.util.Vec3NT;
import com.hbm.util.fauxpointtwelve.BlockPos;

public class TileEntityRBMKRodReaSim extends TileEntityRBMKRod {
   private BlockPos pos;

   @Override
   public String getName() {
      return "container.rbmkReaSim";
   }

   @Override
   public void spreadFlux(double flux, double ratio) {
      if (this.pos == null) {
         this.pos = new BlockPos(this);
      }

      if (flux == 0.0) {
         NeutronNodeWorld.removeNode(this.worldObj, this.pos);
      } else {
         NeutronNodeWorld.StreamWorld streamWorld = NeutronNodeWorld.getOrAddWorld(this.worldObj);
         RBMKNeutronHandler.RBMKNeutronNode node = (RBMKNeutronHandler.RBMKNeutronNode)streamWorld.getNode(this.pos);
         if (node == null) {
            node = RBMKNeutronHandler.makeNode(streamWorld, this);
            streamWorld.addNode(node);
         }

         Vec3NT vec = new Vec3NT(1.0, 0.0, 0.0);
         vec.rotateAroundYDeg(this.worldObj.rand.nextInt(4) * 9.0);

         for (int i = 0; i < 8; i++) {
            new RBMKNeutronHandler.RBMKNeutronStream(node, new Vec3NT(vec), flux * 0.75, ratio);
            vec.rotateAroundYDeg(45.0);
         }
      }
   }

   @Override
   public TileEntityRBMKConsole.ColumnType getConsoleType() {
      return TileEntityRBMKConsole.ColumnType.FUEL_SIM;
   }
}
