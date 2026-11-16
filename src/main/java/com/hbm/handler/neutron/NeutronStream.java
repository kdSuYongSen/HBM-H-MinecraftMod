package com.hbm.handler.neutron;

import com.hbm.util.fauxpointtwelve.BlockPos;
import java.util.Iterator;
import net.minecraft.util.Vec3;
import net.minecraft.world.World;

public abstract class NeutronStream {
   public NeutronNode origin;
   public double fluxQuantity;
   public double fluxRatio;
   public NeutronStream.NeutronType type = NeutronStream.NeutronType.DUMMY;
   public Vec3 vector;
   protected BlockPos posInstance;
   private int i;

   public NeutronStream(NeutronNode origin, Vec3 vector) {
      this.origin = origin;
      this.vector = vector;
      this.posInstance = origin.pos.clone();
   }

   public NeutronStream(NeutronNode origin, Vec3 vector, double flux, double ratio, NeutronStream.NeutronType type) {
      this.origin = origin;
      this.vector = vector;
      this.posInstance = origin.pos.clone();
      this.fluxQuantity = flux;
      this.fluxRatio = ratio;
      this.type = type;
      NeutronNodeWorld.getOrAddWorld(origin.tile.getWorldObj()).addStream(this);
   }

   public Iterator<BlockPos> getBlocks(final int range) {
      this.i = 1;
      return new Iterator<BlockPos>() {
         @Override
         public boolean hasNext() {
            return NeutronStream.this.i <= range;
         }

         public BlockPos next() {
            int x = (int)Math.floor(0.5 + NeutronStream.this.vector.xCoord * NeutronStream.this.i);
            int z = (int)Math.floor(0.5 + NeutronStream.this.vector.zCoord * NeutronStream.this.i);
            NeutronStream.this.i++;
            return NeutronStream.this.posInstance
               .mutate(NeutronStream.this.origin.tile.xCoord + x, NeutronStream.this.origin.tile.yCoord, NeutronStream.this.origin.tile.zCoord + z);
         }
      };
   }

   public abstract void runStreamInteraction(World var1, NeutronNodeWorld.StreamWorld var2);

   public static enum NeutronType {
      DUMMY,
      RBMK,
      PILE;
   }
}
