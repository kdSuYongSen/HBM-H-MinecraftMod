package com.hbm.tileentity.machine;

import com.hbm.config.MobConfig;
import com.hbm.main.MainRegistry;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.AxisAlignedBB;

public class TileEntityChimneyBrick extends TileEntityChimneyBase {
   AxisAlignedBB bb = null;

   @Override
   public void spawnParticles() {
      if (this.worldObj.getTotalWorldTime() % 2L == 0L) {
         NBTTagCompound fx = new NBTTagCompound();
         fx.setString("type", "tower");
         fx.setFloat("lift", 10.0F);
         fx.setFloat("base", 0.5F);
         fx.setFloat("max", 3.0F);
         fx.setInteger("life", 250 + this.worldObj.rand.nextInt(50));
         fx.setInteger("color", 4210752);
         fx.setDouble("posX", this.xCoord + 0.5);
         fx.setDouble("posY", this.yCoord + 12);
         fx.setDouble("posZ", this.zCoord + 0.5);
         MainRegistry.proxy.effectNT(fx);
      }
   }

   @Override
   public double getPollutionMod() {
      return MobConfig.rampantMode ? MobConfig.rampantSmokeStackOverride : 0.25;
   }

   public AxisAlignedBB getRenderBoundingBox() {
      if (this.bb == null) {
         this.bb = AxisAlignedBB.getBoundingBox(this.xCoord - 1, this.yCoord, this.zCoord - 1, this.xCoord + 2, this.yCoord + 13, this.zCoord + 2);
      }

      return this.bb;
   }

   @SideOnly(Side.CLIENT)
   public double getMaxRenderDistanceSquared() {
      return 65536.0;
   }
}
