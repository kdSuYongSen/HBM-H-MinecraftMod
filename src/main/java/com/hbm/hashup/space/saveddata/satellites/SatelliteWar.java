// 移植自 HBM: Space 1.0.27_X5645_H261: com/hbm/saveddata/satellites/SatelliteWar.java（1:1，仅重写包名）
package com.hbm.hashup.space.saveddata.satellites;

import com.hbm.hashup.space.dim.CelestialBody;
import io.netty.buffer.ByteBuf;
import net.minecraft.client.Minecraft;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.world.World;
import net.minecraftforge.client.model.IModelCustom;

public class SatelliteWar extends Satellite {
   public long lastOp;
   public float interp;
   public int cooldown;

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
   }

   public void fire() {
   }

   public void setTarget(CelestialBody body) {
   }

   public void fireAtTarget(CelestialBody body) {
   }

   public void playsound() {
      Minecraft.getMinecraft().thePlayer.playSound("hbmhashup:misc.fireflash", 10.0F, 1.0F);
   }

   @Override
   protected float[] getColor() {
      return new float[]{0.0F, 0.0F, 0.0F, 0.0F};
   }

   @Override
   public float getInterp() {
      return this.interp;
   }

   public int magSize() {
      return 0;
   }

   @Override
   public void serialize(ByteBuf buf) {
      buf.writeFloat(this.interp);
   }

   @Override
   public void deserialize(ByteBuf buf) {
      this.interp = buf.readFloat();
   }

   public IModelCustom getModel() {
      return null;
   }
}
