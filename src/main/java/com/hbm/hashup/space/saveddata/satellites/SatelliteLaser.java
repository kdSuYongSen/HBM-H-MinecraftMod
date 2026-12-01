// 移植自 HBM: Space 1.0.27_X5645_H261: com/hbm/saveddata/satellites/SatelliteLaser.java（1:1，仅重写包名）
package com.hbm.hashup.space.saveddata.satellites;

import com.hbm.entity.logic.EntityDeathBlast;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.world.World;

public class SatelliteLaser extends Satellite {
   public long lastOp;

   public SatelliteLaser() {
      this.ifaceAcs.add(Satellite.InterfaceActions.HAS_MAP);
      this.ifaceAcs.add(Satellite.InterfaceActions.SHOW_COORDS);
      this.ifaceAcs.add(Satellite.InterfaceActions.CAN_CLICK);
      this.satIface = Satellite.Interfaces.SAT_PANEL;
   }

   @Override
   public void writeToNBT(NBTTagCompound nbt) {
      nbt.setLong("lastOp", this.lastOp);
   }

   @Override
   public void readFromNBT(NBTTagCompound nbt) {
      this.lastOp = nbt.getLong("lastOp");
   }

   @Override
   public void onClick(World world, int x, int z) {
      if (this.lastOp + 10000L < System.currentTimeMillis()) {
         this.lastOp = System.currentTimeMillis();
         int y = world.getHeightValue(x, z);
         EntityDeathBlast blast = new EntityDeathBlast(world);
         blast.posX = x;
         blast.posY = y;
         blast.posZ = z;
         world.spawnEntityInWorld(blast);
      }
   }

   @Override
   protected float[] getColor() {
      return new float[]{0.221F, 0.663F, 1.0F, 1.0F};
   }
}
