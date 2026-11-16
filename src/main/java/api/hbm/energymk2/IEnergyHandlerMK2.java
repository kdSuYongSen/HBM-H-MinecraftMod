package api.hbm.energymk2;

import api.hbm.tile.ILoadedTile;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.Vec3;

public interface IEnergyHandlerMK2 extends IEnergyConnectorMK2, ILoadedTile {
   boolean particleDebug = false;

   long getPower();

   void setPower(long var1);

   long getMaxPower();

   default Vec3 getDebugParticlePosMK2() {
      TileEntity te = (TileEntity)this;
      return Vec3.createVectorHelper(te.xCoord + 0.5, te.yCoord + 1, te.zCoord + 0.5);
   }

   default void provideInfoForECMK2(NBTTagCompound data) {
      data.setLong("energy", this.getPower());
      data.setLong("capacity", this.getMaxPower());
   }
}
