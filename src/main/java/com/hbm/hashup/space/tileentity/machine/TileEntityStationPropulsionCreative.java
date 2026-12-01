// 移植自 HBM: Space 1.0.27_X5645_H261: com/hbm/tileentity/machine/TileEntityStationPropulsionCreative.java（1:1，仅重写包名）
package com.hbm.hashup.space.tileentity.machine;

import com.hbm.hashup.space.api.tile.IPropulsion;
import com.hbm.hashup.space.dim.CelestialBody;
import java.util.List;
import net.minecraft.tileentity.TileEntity;

public class TileEntityStationPropulsionCreative extends TileEntity implements IPropulsion {
   private boolean hasRegistered = false;

   public void updateEntity() {
      if (CelestialBody.inOrbit(this.worldObj)) {
         if (!this.worldObj.isRemote && !this.hasRegistered) {
            this.registerPropulsion();
            this.hasRegistered = true;
         }
      }
   }

   public void invalidate() {
      super.invalidate();
      if (this.hasRegistered) {
         this.unregisterPropulsion();
         this.hasRegistered = false;
      }
   }

   public void onChunkUnload() {
      super.onChunkUnload();
      if (this.hasRegistered) {
         this.unregisterPropulsion();
         this.hasRegistered = false;
      }
   }

   @Override
   public TileEntity getTileEntity() {
      return this;
   }

   @Override
   public boolean canPerformBurn(int shipMass, double deltaV) {
      return true;
   }

   @Override
   public void addErrors(List<String> errors) {
   }

   @Override
   public float getThrust() {
      return 1.0E7F;
   }

   @Override
   public int startBurn() {
      return 20;
   }

   @Override
   public int endBurn() {
      return 20;
   }
}
